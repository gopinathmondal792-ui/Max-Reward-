package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class MaxRewardRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id),
    ),
  )

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  fun todayUtcDateString(): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
      timeZone = TimeZone.getTimeZone("UTC")
    }
    return fmt.format(Date())
  }

  private fun buildReferralCode(uid: String): String {
    val clean = uid.filter { it.isLetterOrDigit() }.uppercase(Locale.US)
    val suffix = clean.takeLast(5).ifEmpty { "USER1" }
    return "MAX$suffix"
  }

  suspend fun ensureUserAccountInitialized(
    user: FirebaseUser,
    referralCodeInput: String = "",
    customDisplayName: String = "",
  ): Result<Unit> {
    val uid = user.uid
    val docPath = "users/$uid"
    return try {
      val currentUid = requireUserId()
      check(currentUid == uid) { "Signed-in user changed before initialization." }
      val userRef = db.collection("users").document(uid)
      val existingSnap = userRef.get().await()
      if (!existingSnap.exists()) {
        val cleanName = customDisplayName.trim().take(60).ifBlank {
          user.displayName?.trim()?.take(60) ?: ""
        }.ifBlank {
          user.email?.substringBefore("@")?.take(40) ?: "Max User"
        }
        val cleanEmail = (user.email?.trim()?.take(120) ?: "").ifBlank { "$uid@maxreward.app" }
        val cleanReferral = referralCodeInput.trim().uppercase(Locale.US).take(20)
        val hasWelcomeReferral = cleanReferral == "MAX2026"
        val starterCoins = if (hasWelcomeReferral) 250L else 0L

        val payload = buildMap<String, Any> {
          put("userId", uid)
          put("displayName", cleanName)
          put("email", cleanEmail)
          put("referralCode", buildReferralCode(uid))
          if (cleanReferral.isNotEmpty()) put("referredBy", cleanReferral)
          put("coins", starterCoins)
          put("diamonds", 0L)
          put("lifetimeCoins", starterCoins)
          put("streakDays", 0L)
          put("lastCheckInDay", "")
          put("lastChestDay", "")
          put("spinsRemaining", 5L)
          put("totalSpinsCount", 0L)
          put("totalTasksCompleted", 0L)
          put("completedVideoIds", emptyList<String>())
          put("completedOfferIds", emptyList<String>())
          put("claimedPartnerGameIds", emptyList<String>())
          put("claimedDiamondQuestIds", emptyList<String>())
          put("accountStatus", AccountStatus.ACTIVE.name)
          put("createdAt", FieldValue.serverTimestamp())
          put("updatedAt", FieldValue.serverTimestamp())
        }

        val batch = db.batch()
        batch.set(userRef, payload)
        if (starterCoins > 0L) {
          val txRef = userRef.collection("transactions").document()
          batch.set(
            txRef,
            mapOf(
              "userId" to uid,
              "titleEn" to "Referral Welcome Bonus",
              "titleBn" to "রেফারেল ওয়েলকাম বোনাস",
              "titleHi" to "रेफ़रल वेलकम बोनस",
              "coinsDelta" to starterCoins,
              "diamondsDelta" to 0L,
              "txType" to TransactionType.EARNED.name,
              "createdAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  fun observeUserAccount(userId: String): Flow<FirestoreUserAccount?> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Refusing cross-user account observation." }
    val docRef = db.collection("users").document(userId)
    emitAll(
      docRef.snapshots()
        .map { snap ->
          if (snap.exists()) {
            snap.toObject(FirestoreUserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else {
            null
          }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
          }
          throw error
        },
    )
  }

  fun observeTransactions(userId: String): Flow<List<FirestoreTransaction>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Refusing cross-user transaction observation." }
    val colRef = db.collection("users").document(userId).collection("transactions")
    emitAll(
      colRef.snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            FirestoreTransaction::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          ).sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
          }
          throw error
        },
    )
  }

  fun observeUserWithdrawals(userId: String): Flow<List<FirestoreWithdrawalRequest>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Refusing cross-user withdrawal observation." }
    val path = "withdrawal_requests"
    emitAll(
      db.collection(path)
        .whereEqualTo("userId", userId)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            FirestoreWithdrawalRequest::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          ).sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        },
    )
  }

  suspend fun updateDisplayName(userId: String, newName: String): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val clean = newName.trim()
      require(clean.length in 1..60) { "Name must be 1 to 60 characters" }
      db.document(path).update(
        mapOf(
          "displayName" to clean,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun claimDailyCheckIn(userId: String, account: FirestoreUserAccount): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val today = todayUtcDateString()
      if (account.lastCheckInDay == today) return Result.success(Unit)

      val nextStreak = (account.streakDays % 7L) + 1L
      val bonus = 50L
      val userRef = db.document(path)
      val txRef = userRef.collection("transactions").document()
      val batch = db.batch()
      batch.update(
        userRef,
        mapOf(
          "coins" to account.coins + bonus,
          "lifetimeCoins" to account.lifetimeCoins + bonus,
          "streakDays" to nextStreak,
          "lastCheckInDay" to today,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.set(
        txRef,
        mapOf(
          "userId" to uid,
          "titleEn" to "Daily Streak Check-In",
          "titleBn" to "দৈনিক স্ট্রিক চেক-ইন",
          "titleHi" to "दैनिक स्ट्रीक चेक-इन",
          "coinsDelta" to bonus,
          "diamondsDelta" to 0L,
          "txType" to TransactionType.EARNED.name,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun completeVideoTask(
    userId: String,
    video: VideoTask,
    account: FirestoreUserAccount,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      if (video.id in account.completedVideoIds) return Result.success(Unit)
      val reward = video.rewardCoins.toLong()
      val updatedIds = (account.completedVideoIds + video.id).distinct().take(50)

      val userRef = db.document(path)
      val txRef = userRef.collection("transactions").document()
      val batch = db.batch()
      batch.update(
        userRef,
        mapOf(
          "coins" to account.coins + reward,
          "lifetimeCoins" to account.lifetimeCoins + reward,
          "totalTasksCompleted" to account.totalTasksCompleted + 1L,
          "completedVideoIds" to updatedIds,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.set(
        txRef,
        mapOf(
          "userId" to uid,
          "titleEn" to "Watch & Earn: ${video.sponsor}",
          "titleBn" to "ভিডিও পুরস্কার: ${video.sponsor}",
          "titleHi" to "वीडियो रिवॉर्ड: ${video.sponsor}",
          "coinsDelta" to reward,
          "diamondsDelta" to 0L,
          "txType" to TransactionType.EARNED.name,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun completeSuperOffer(
    userId: String,
    offer: SuperOffer,
    account: FirestoreUserAccount,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      if (offer.id in account.completedOfferIds) return Result.success(Unit)
      val coinsReward = offer.rewardCoins.toLong()
      val diamondsReward = offer.rewardDiamonds.toLong()
      val updatedIds = (account.completedOfferIds + offer.id).distinct().take(50)

      val userRef = db.document(path)
      val txRef = userRef.collection("transactions").document()
      val batch = db.batch()
      batch.update(
        userRef,
        mapOf(
          "coins" to account.coins + coinsReward,
          "diamonds" to account.diamonds + diamondsReward,
          "lifetimeCoins" to account.lifetimeCoins + coinsReward,
          "totalTasksCompleted" to account.totalTasksCompleted + 1L,
          "completedOfferIds" to updatedIds,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.set(
        txRef,
        mapOf(
          "userId" to uid,
          "titleEn" to offer.title.en.take(120),
          "titleBn" to offer.title.bn.take(160),
          "titleHi" to offer.title.hi.take(160),
          "coinsDelta" to coinsReward,
          "diamondsDelta" to diamondsReward,
          "txType" to TransactionType.EARNED.name,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun creditMiniGameReward(
    userId: String,
    gameTitle: LocalizedText,
    earnedCoins: Int,
    account: FirestoreUserAccount,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val reward = earnedCoins.toLong().coerceIn(1L, 300L)
      val userRef = db.document(path)
      val txRef = userRef.collection("transactions").document()
      val batch = db.batch()
      batch.update(
        userRef,
        mapOf(
          "coins" to account.coins + reward,
          "lifetimeCoins" to account.lifetimeCoins + reward,
          "totalTasksCompleted" to account.totalTasksCompleted + 1L,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.set(
        txRef,
        mapOf(
          "userId" to uid,
          "titleEn" to gameTitle.en.take(120),
          "titleBn" to gameTitle.bn.take(160),
          "titleHi" to gameTitle.hi.take(160),
          "coinsDelta" to reward,
          "diamondsDelta" to 0L,
          "txType" to TransactionType.EARNED.name,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun claimPartnerGame(
    userId: String,
    game: PartnerGame,
    account: FirestoreUserAccount,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      if (game.id in account.claimedPartnerGameIds) return Result.success(Unit)
      val reward = game.rewardCoins.toLong()
      val updatedIds = (account.claimedPartnerGameIds + game.id).distinct().take(50)

      val userRef = db.document(path)
      val txRef = userRef.collection("transactions").document()
      val batch = db.batch()
      batch.update(
        userRef,
        mapOf(
          "coins" to account.coins + reward,
          "lifetimeCoins" to account.lifetimeCoins + reward,
          "totalTasksCompleted" to account.totalTasksCompleted + 1L,
          "claimedPartnerGameIds" to updatedIds,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.set(
        txRef,
        mapOf(
          "userId" to uid,
          "titleEn" to game.title.en.take(120),
          "titleBn" to game.title.bn.take(160),
          "titleHi" to game.title.hi.take(160),
          "coinsDelta" to reward,
          "diamondsDelta" to 0L,
          "txType" to TransactionType.EARNED.name,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun openDailyDiamondChest(
    userId: String,
    account: FirestoreUserAccount,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val today = todayUtcDateString()
      if (account.lastChestDay == today) return Result.success(Unit)

      val reward = 15L
      val userRef = db.document(path)
      val txRef = userRef.collection("transactions").document()
      val batch = db.batch()
      batch.update(
        userRef,
        mapOf(
          "diamonds" to account.diamonds + reward,
          "lastChestDay" to today,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.set(
        txRef,
        mapOf(
          "userId" to uid,
          "titleEn" to "Daily Diamond Chest",
          "titleBn" to "দৈনিক ডায়মন্ড চেস্ট",
          "titleHi" to "दैनिक डायमंड चेस्ट",
          "coinsDelta" to 0L,
          "diamondsDelta" to reward,
          "txType" to TransactionType.EARNED.name,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun claimDiamondQuest(
    userId: String,
    quest: DiamondQuest,
    account: FirestoreUserAccount,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      if (quest.id in account.claimedDiamondQuestIds) return Result.success(Unit)
      val reward = quest.rewardDiamonds.toLong()
      val updatedIds = (account.claimedDiamondQuestIds + quest.id).distinct().take(50)

      val userRef = db.document(path)
      val txRef = userRef.collection("transactions").document()
      val batch = db.batch()
      batch.update(
        userRef,
        mapOf(
          "diamonds" to account.diamonds + reward,
          "totalTasksCompleted" to account.totalTasksCompleted + 1L,
          "claimedDiamondQuestIds" to updatedIds,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.set(
        txRef,
        mapOf(
          "userId" to uid,
          "titleEn" to quest.title.en.take(120),
          "titleBn" to quest.title.bn.take(160),
          "titleHi" to quest.title.hi.take(160),
          "coinsDelta" to 0L,
          "diamondsDelta" to reward,
          "txType" to TransactionType.EARNED.name,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun convertDiamondsToCoins(
    userId: String,
    account: FirestoreUserAccount,
  ): Result<Boolean> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      if (account.diamonds < 10L) return Result.success(false)

      val userRef = db.document(path)
      val txRef = userRef.collection("transactions").document()
      val batch = db.batch()
      batch.update(
        userRef,
        mapOf(
          "diamonds" to account.diamonds - 10L,
          "coins" to account.coins + 100L,
          "lifetimeCoins" to account.lifetimeCoins + 100L,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.set(
        txRef,
        mapOf(
          "userId" to uid,
          "titleEn" to "Converted 10 Diamonds → 100 Coins",
          "titleBn" to "১০ ডায়মন্ড → ১০০ কয়েন রূপান্তর",
          "titleHi" to "10 डायमंड → 100 कॉइन रूपांतरण",
          "coinsDelta" to 100L,
          "diamondsDelta" to -10L,
          "txType" to TransactionType.CONVERTED.name,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
      Result.success(true)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun recordSpinOutcome(
    userId: String,
    segment: SpinSegment,
    account: FirestoreUserAccount,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      if (account.spinsRemaining <= 0L) return Result.failure(IllegalStateException("No spins left"))
      val coinsWin = segment.coins.toLong()
      val diamondsWin = segment.diamonds.toLong()

      val userRef = db.document(path)
      val txRef = userRef.collection("transactions").document()
      val batch = db.batch()
      batch.update(
        userRef,
        mapOf(
          "spinsRemaining" to (account.spinsRemaining - 1L).coerceAtLeast(0L),
          "totalSpinsCount" to account.totalSpinsCount + 1L,
          "coins" to account.coins + coinsWin,
          "diamonds" to account.diamonds + diamondsWin,
          "lifetimeCoins" to account.lifetimeCoins + coinsWin,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.set(
        txRef,
        mapOf(
          "userId" to uid,
          "titleEn" to "Spin & Win (${segment.label})",
          "titleBn" to "স্পিন ও জিতুন (${segment.label})",
          "titleHi" to "स्पिन और जीतें (${segment.label})",
          "coinsDelta" to coinsWin,
          "diamondsDelta" to diamondsWin,
          "txType" to TransactionType.EARNED.name,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun grantBonusSpins(
    userId: String,
    account: FirestoreUserAccount,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      db.document(path).update(
        mapOf(
          "spinsRemaining" to (account.spinsRemaining + 2L).coerceAtMost(1000L),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun submitWithdrawalRequest(
    userId: String,
    account: FirestoreUserAccount,
    method: PayoutMethod,
    coinsAmount: Int,
    destinationId: String,
  ): Result<Boolean> {
    val path = "withdrawal_requests"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val cleanDest = destinationId.trim()
      if (coinsAmount < method.minCoins || coinsAmount > account.coins || cleanDest.length !in 4..120) {
        return Result.success(false)
      }
      val amountLong = coinsAmount.toLong()
      val estimatedInr = coinsAmount / 100.0

      val userRef = db.collection("users").document(uid)
      val reqRef = db.collection(path).document()
      val txRef = userRef.collection("transactions").document()

      val batch = db.batch()
      batch.update(
        userRef,
        mapOf(
          "coins" to (account.coins - amountLong).coerceAtLeast(0L),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.set(
        reqRef,
        mapOf(
          "userId" to uid,
          "userName" to account.displayName.ifBlank { "Max User" }.take(60),
          "userEmail" to account.email.ifBlank { "$uid@maxreward.app" }.take(120),
          "method" to method.name,
          "coinsAmount" to amountLong,
          "estimatedValueInr" to estimatedInr,
          "destinationId" to cleanDest,
          "status" to WithdrawalStatus.PENDING.name,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.set(
        txRef,
        mapOf(
          "userId" to uid,
          "titleEn" to "Withdrawal Request (${method.displayName})",
          "titleBn" to "উইথড্রয়াল অনুরোধ (${method.displayName})",
          "titleHi" to "विथड्रॉल अनुरोध (${method.displayName})",
          "coinsDelta" to -amountLong,
          "diamondsDelta" to 0L,
          "txType" to TransactionType.WITHDRAWAL.name,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
      Result.success(true)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  // --- Admin Operations ---

  suspend fun checkAndBootstrapAdmin(user: FirebaseUser): Result<Boolean> {
    val uid = user.uid
    val path = "admins/$uid"
    return try {
      val currentUid = requireUserId()
      check(currentUid == uid)
      val adminRef = db.document(path)
      val snap = adminRef.get().await()
      if (snap.exists()) {
        return Result.success(true)
      }
      val email = user.email?.trim()?.lowercase(Locale.US)
      if (email == "gopinathmondal792@gmail.com" && user.isEmailVerified) {
        adminRef.set(
          mapOf(
            "uid" to uid,
            "email" to email,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
        return Result.success(true)
      }
      Result.success(false)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, path)
      Result.failure(e)
    }
  }

  fun observeAllUsers(): Flow<List<FirestoreUserAccount>> = flow {
    requireUserId()
    val path = "users"
    emitAll(
      db.collection(path)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            FirestoreUserAccount::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          ).sortedByDescending { it.lifetimeCoins }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        },
    )
  }

  fun observeAllWithdrawals(): Flow<List<FirestoreWithdrawalRequest>> = flow {
    requireUserId()
    val path = "withdrawal_requests"
    emitAll(
      db.collection(path)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            FirestoreWithdrawalRequest::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          ).sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        },
    )
  }

  fun observePlatformLedger(): Flow<List<FirestoreLedgerEntry>> = flow {
    requireUserId()
    val path = "platform_ledger"
    emitAll(
      db.collection(path)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            FirestoreLedgerEntry::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          ).sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        },
    )
  }

  suspend fun adminAdjustUserBalance(
    targetUser: FirestoreUserAccount,
    coinDelta: Long,
    diamondDelta: Long,
  ): Result<Unit> {
    val path = "users/${targetUser.userId}"
    return try {
      requireUserId()
      val newCoins = (targetUser.coins + coinDelta).coerceIn(0L, 100_000_000L)
      val newDiamonds = (targetUser.diamonds + diamondDelta).coerceIn(0L, 10_000_000L)
      val newLifetime = if (coinDelta > 0L) targetUser.lifetimeCoins + coinDelta else targetUser.lifetimeCoins

      val userRef = db.document(path)
      val txRef = userRef.collection("transactions").document()
      val batch = db.batch()
      batch.update(
        userRef,
        mapOf(
          "coins" to newCoins,
          "diamonds" to newDiamonds,
          "lifetimeCoins" to newLifetime,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.set(
        txRef,
        mapOf(
          "userId" to targetUser.userId,
          "titleEn" to "Admin Balance Adjustment",
          "titleBn" to "অ্যাডমিন ব্যালেন্স সমন্বয়",
          "titleHi" to "एडमिन बैलेंस समायोजन",
          "coinsDelta" to coinDelta,
          "diamondsDelta" to diamondDelta,
          "txType" to TransactionType.ADMIN_ADJUSTMENT.name,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun adminSetUserStatus(
    targetUserId: String,
    newStatus: AccountStatus,
  ): Result<Unit> {
    val path = "users/$targetUserId"
    return try {
      requireUserId()
      db.document(path).update(
        mapOf(
          "accountStatus" to newStatus.name,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun adminReviewWithdrawal(
    request: FirestoreWithdrawalRequest,
    approve: Boolean,
    note: String,
  ): Result<Unit> {
    val path = "withdrawal_requests/${request.id}"
    return try {
      val adminUid = requireUserId()
      if (WithdrawalStatus.safeFrom(request.status) != WithdrawalStatus.PENDING) {
        return Result.failure(IllegalStateException("Request already reviewed"))
      }

      val cleanNote = note.trim().take(200)
      val newStatus = if (approve) WithdrawalStatus.APPROVED.name else WithdrawalStatus.REJECTED.name
      val reqRef = db.document(path)
      val batch = db.batch()

      val updateMap = buildMap<String, Any> {
        put("status", newStatus)
        if (cleanNote.isNotEmpty()) put("adminNote", cleanNote)
        put("updatedAt", FieldValue.serverTimestamp())
      }
      batch.update(reqRef, updateMap)

      if (approve) {
        val ledgerRef = db.collection("platform_ledger").document()
        batch.set(
          ledgerRef,
          mapOf(
            "title" to "Payout: ${request.method} (${request.userName})".take(100),
            "category" to LedgerCategory.PAYOUT_COST.name,
            "entryType" to LedgerEntryType.EXPENSE.name,
            "amountUsd" to request.estimatedValueInr,
            "createdByUid" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
      } else {
        // Refund coins back to user on rejection
        val userRef = db.collection("users").document(request.userId)
        val userSnap = userRef.get().await()
        val currentCoins = userSnap.getLong("coins") ?: 0L
        batch.update(
          userRef,
          mapOf(
            "coins" to currentCoins + request.coinsAmount,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        val txRef = userRef.collection("transactions").document()
        batch.set(
          txRef,
          mapOf(
            "userId" to request.userId,
            "titleEn" to "Withdrawal Refund (${request.method})",
            "titleBn" to "উইথড্রয়াল রিফান্ড (${request.method})",
            "titleHi" to "विथड्रॉल रिफंड (${request.method})",
            "coinsDelta" to request.coinsAmount,
            "diamondsDelta" to 0L,
            "txType" to TransactionType.ADMIN_ADJUSTMENT.name,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
      }
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun adminAddLedgerEntry(
    title: String,
    category: LedgerCategory,
    entryType: LedgerEntryType,
    amountUsd: Double,
  ): Result<Unit> {
    val path = "platform_ledger"
    return try {
      val adminUid = requireUserId()
      val cleanTitle = title.trim().take(100)
      require(cleanTitle.length >= 2) { "Title must be at least 2 characters" }
      require(amountUsd >= 0.0) { "Amount must be non-negative" }

      db.collection(path).document().set(
        mapOf(
          "title" to cleanTitle,
          "category" to category.name,
          "entryType" to entryType.name,
          "amountUsd" to amountUsd,
          "createdByUid" to adminUid,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun adminDeleteLedgerEntry(entryId: String): Result<Unit> {
    val path = "platform_ledger/$entryId"
    return try {
      requireUserId()
      require(entryId.isNotBlank())
      db.document(path).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }
}
