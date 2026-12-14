package com.example.data

import androidx.annotation.Keep
import com.example.i18n.AppLanguage
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class OfferCategory { ALL, APPS, SURVEYS, SIGNUPS }

enum class TransactionType {
  EARNED,
  CONVERTED,
  WITHDRAWAL,
  ADMIN_ADJUSTMENT;

  companion object {
    fun safeFrom(raw: String?): TransactionType =
      entries.firstOrNull { it.name == raw } ?: EARNED
  }
}

enum class WithdrawalStatus {
  PENDING,
  APPROVED,
  REJECTED;

  companion object {
    fun safeFrom(raw: String?): WithdrawalStatus =
      entries.firstOrNull { it.name == raw } ?: PENDING
  }
}

enum class AccountStatus {
  ACTIVE,
  SUSPENDED;

  companion object {
    fun safeFrom(raw: String?): AccountStatus =
      entries.firstOrNull { it.name == raw } ?: ACTIVE
  }
}

enum class PayoutMethod(val displayName: String, val minCoins: Int) {
  UPI("UPI", 500),
  PAYPAL("PayPal", 1000),
  BANK("Bank Transfer", 1500),
  GIFT_CARD("Gift Voucher", 500);

  companion object {
    fun safeFrom(raw: String?): PayoutMethod =
      entries.firstOrNull { it.name == raw } ?: UPI
  }
}

enum class LedgerEntryType {
  REVENUE,
  EXPENSE;

  companion object {
    fun safeFrom(raw: String?): LedgerEntryType =
      entries.firstOrNull { it.name == raw } ?: REVENUE
  }
}

enum class LedgerCategory(val label: String, val defaultType: LedgerEntryType) {
  AD_REVENUE("Ad Revenue", LedgerEntryType.REVENUE),
  OFFERWALL_REVENUE("Offerwall Revenue", LedgerEntryType.REVENUE),
  SPONSOR_REVENUE("Sponsor Revenue", LedgerEntryType.REVENUE),
  PAYOUT_COST("Payout Cost", LedgerEntryType.EXPENSE),
  OPERATING_COST("Operating Cost", LedgerEntryType.EXPENSE);

  companion object {
    fun safeFrom(raw: String?): LedgerCategory =
      entries.firstOrNull { it.name == raw } ?: AD_REVENUE
  }
}

data class LocalizedText(
  val en: String,
  val bn: String,
  val hi: String,
) {
  fun resolve(language: AppLanguage): String = when (language) {
    AppLanguage.ENGLISH -> en
    AppLanguage.BENGALI -> bn
    AppLanguage.HINDI -> hi
  }
}

// Firestore Models (@Keep, @IgnoreExtraProperties, @DocumentId, no-arg defaults, no is-prefixed booleans)

@Keep
@IgnoreExtraProperties
data class FirestoreUserAccount(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val email: String = "",
  val referralCode: String = "",
  val referredBy: String? = null,
  val coins: Long = 0L,
  val diamonds: Long = 0L,
  val lifetimeCoins: Long = 0L,
  val streakDays: Long = 0L,
  val lastCheckInDay: String = "",
  val lastChestDay: String = "",
  val spinsRemaining: Long = 5L,
  val totalSpinsCount: Long = 0L,
  val totalTasksCompleted: Long = 0L,
  val completedVideoIds: List<String> = emptyList(),
  val completedOfferIds: List<String> = emptyList(),
  val claimedPartnerGameIds: List<String> = emptyList(),
  val claimedDiamondQuestIds: List<String> = emptyList(),
  val accountStatus: String = AccountStatus.ACTIVE.name,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreTransaction(
  @DocumentId val id: String = "",
  val userId: String = "",
  val titleEn: String = "",
  val titleBn: String = "",
  val titleHi: String = "",
  val coinsDelta: Long = 0L,
  val diamondsDelta: Long = 0L,
  val txType: String = TransactionType.EARNED.name,
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreWithdrawalRequest(
  @DocumentId val id: String = "",
  val userId: String = "",
  val userName: String = "",
  val userEmail: String = "",
  val method: String = PayoutMethod.UPI.name,
  val coinsAmount: Long = 0L,
  val estimatedValueInr: Double = 0.0,
  val destinationId: String = "",
  val status: String = WithdrawalStatus.PENDING.name,
  val adminNote: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreLedgerEntry(
  @DocumentId val id: String = "",
  val title: String = "",
  val category: String = LedgerCategory.AD_REVENUE.name,
  val entryType: String = LedgerEntryType.REVENUE.name,
  val amountUsd: Double = 0.0,
  val createdByUid: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreAdminMember(
  @DocumentId val id: String = "",
  val uid: String = "",
  val email: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

// Activity Catalog Models

data class VideoTask(
  val id: String,
  val title: LocalizedText,
  val sponsor: String,
  val durationLabel: String,
  val rewardCoins: Int,
  val watched: Boolean = false,
)

data class SuperOffer(
  val id: String,
  val title: LocalizedText,
  val description: LocalizedText,
  val category: OfferCategory,
  val rewardCoins: Int,
  val rewardDiamonds: Int,
  val steps: List<LocalizedText>,
  val completed: Boolean = false,
)

data class PartnerGame(
  val id: String,
  val title: LocalizedText,
  val genre: LocalizedText,
  val rewardCoins: Int,
  val claimed: Boolean = false,
)

data class DiamondQuest(
  val id: String,
  val title: LocalizedText,
  val subtitle: LocalizedText,
  val rewardDiamonds: Int,
  val claimed: Boolean = false,
)

data class SpinSegment(
  val label: String,
  val coins: Int = 0,
  val diamonds: Int = 0,
  val diamondPrize: Boolean = false,
)

data class WalletTransaction(
  val id: String,
  val title: LocalizedText,
  val timestamp: String,
  val coinsDelta: Int,
  val diamondsDelta: Int = 0,
  val type: TransactionType,
)

data class WithdrawalRequest(
  val id: String,
  val method: PayoutMethod,
  val coinsAmount: Int,
  val estimatedValueInr: Double,
  val destinationId: String,
  val timestamp: String,
  val status: WithdrawalStatus,
  val adminNote: String? = null,
)

data class RewardUiState(
  val isLoading: Boolean = true,
  val errorMessage: String? = null,
  val userId: String = "",
  val userName: String = "",
  val userEmail: String = "",
  val referralCode: String = "",
  val accountStatus: AccountStatus = AccountStatus.ACTIVE,
  val isAdminUser: Boolean = false,
  val language: AppLanguage = AppLanguage.ENGLISH,
  val darkTheme: Boolean = false,
  val soundHapticsEnabled: Boolean = true,
  val notificationsEnabled: Boolean = true,
  val coins: Int = 0,
  val diamonds: Int = 0,
  val lifetimeCoins: Int = 0,
  val streakDays: Int = 0,
  val dailyCheckInClaimed: Boolean = false,
  val spinsRemaining: Int = 0,
  val totalSpinsCount: Int = 0,
  val totalTasksCompleted: Int = 0,
  val dailyChestOpened: Boolean = false,
  val videoTasks: List<VideoTask> = RewardCatalog.videos,
  val superOffers: List<SuperOffer> = RewardCatalog.offers,
  val partnerGames: List<PartnerGame> = RewardCatalog.partnerGames,
  val diamondQuests: List<DiamondQuest> = RewardCatalog.diamondQuests,
  val transactions: List<WalletTransaction> = emptyList(),
  val withdrawalRequests: List<WithdrawalRequest> = emptyList(),
)

data class AdminPnlSummary(
  val totalRevenue: Double = 0.0,
  val totalExpenses: Double = 0.0,
  val netProfitLoss: Double = 0.0,
  val pendingPayoutLiability: Double = 0.0,
  val totalUsersCount: Int = 0,
  val totalCoinsInCirculation: Long = 0L,
  val pendingRequestsCount: Int = 0,
)

data class AdminDashboardUiState(
  val isLoading: Boolean = true,
  val errorMessage: String? = null,
  val users: List<FirestoreUserAccount> = emptyList(),
  val withdrawals: List<FirestoreWithdrawalRequest> = emptyList(),
  val ledgerEntries: List<FirestoreLedgerEntry> = emptyList(),
  val summary: AdminPnlSummary = AdminPnlSummary(),
)

object RewardCatalog {
  val spinSegments = listOf(
    SpinSegment("50 🪙", coins = 50),
    SpinSegment("5 💎", diamonds = 5, diamondPrize = true),
    SpinSegment("120 🪙", coins = 120),
    SpinSegment("25 🪙", coins = 25),
    SpinSegment("15 💎", diamonds = 15, diamondPrize = true),
    SpinSegment("200 🪙", coins = 200),
    SpinSegment("10 🪙", coins = 10),
    SpinSegment("10 💎", diamonds = 10, diamondPrize = true),
  )

  val videos = listOf(
    VideoTask(
      id = "v1",
      title = LocalizedText(
        en = "Next-Gen Smart Watch Preview",
        bn = "নেক্সট-জেন স্মার্টওয়াচ প্রিভিউ",
        hi = "नेक्स्ट-जेन स्मार्टवॉच प्रीव्यू",
      ),
      sponsor = "BlueTech Studio",
      durationLabel = "0:05",
      rewardCoins = 45,
    ),
    VideoTask(
      id = "v2",
      title = LocalizedText(
        en = "Cloud Gaming Tips & Tricks",
        bn = "ক্লাউড গেমিং টিপস ও ট্রিকস",
        hi = "क्लाउड गेमिंग टिप्स और ट्रिक्स",
      ),
      sponsor = "ArcadePulse",
      durationLabel = "0:05",
      rewardCoins = 60,
    ),
    VideoTask(
      id = "v3",
      title = LocalizedText(
        en = "Smart Finance Basics 2026",
        bn = "স্মার্ট ফাইন্যান্স বেসিকস ২০২৬",
        hi = "स्मार्ट फाइनेंस बेसिक्स 2026",
      ),
      sponsor = "FinWise Academy",
      durationLabel = "0:05",
      rewardCoins = 50,
    ),
    VideoTask(
      id = "v4",
      title = LocalizedText(
        en = "Minimalist Desk Setup Tour",
        bn = "মিনিমালিস্ট ডেস্ক সেটআপ ট্যুর",
        hi = "मिनिमलिस्ट डेस्क सेटअप टूर",
      ),
      sponsor = "Nordic Craft",
      durationLabel = "0:05",
      rewardCoins = 40,
    ),
    VideoTask(
      id = "v5",
      title = LocalizedText(
        en = "Weekend Travel Reel Highlights",
        bn = "উইকএন্ড ট্রাভেল হাইলাইটস",
        hi = "वीकेंड ट्रैवल हाइলাইट्स",
      ),
      sponsor = "SkyLine Media",
      durationLabel = "0:05",
      rewardCoins = 75,
    ),
  )

  val offers = listOf(
    SuperOffer(
      id = "o1",
      title = LocalizedText(
        en = "Try SkyNote Cloud Workspace",
        bn = "স্কাইনোট ক্লাউড ওয়ার্কস্পেস ব্যবহার করুন",
        hi = "स्काइनोट क्लाउड वर्कस्पेस आज़माएं",
      ),
      description = LocalizedText(
        en = "Explore 3 smart note templates inside the featured task.",
        bn = "ফিচার্ড টাস্কের মধ্যে ৩টি স্মার্ট নোট টেমপ্লেট দেখুন।",
        hi = "फ़ीचर्ड टास्क के भीतर 3 स्मार्ट नोट टेम्पलेट देखें।",
      ),
      category = OfferCategory.APPS,
      rewardCoins = 220,
      rewardDiamonds = 8,
      steps = listOf(
        LocalizedText("Open featured app card", "অ্যাপ কার্ড খুলুন", "ऐप कार्ड खोलें"),
        LocalizedText("Preview workspace layout", "ওয়ার্কস্পেস লেআউট দেখুন", "वर्कस्पेस लेआउट देखें"),
        LocalizedText("Tap complete to claim reward", "রিওয়ার্ড পেতে সম্পন্ন চাপুন", "रिवॉर्ड के लिए कम्प्लीट दबाएं"),
      ),
    ),
    SuperOffer(
      id = "o2",
      title = LocalizedText(
        en = "2-Minute Shopping Habits Survey",
        bn = "২ মিনিটের শপিং অভ্যাস সার্ভে",
        hi = "2-मिनट शॉपिंग हैबिट्स सर्वे",
      ),
      description = LocalizedText(
        en = "Share quick feedback on digital rewards preferences.",
        bn = "ডিজিটাল রিওয়ার্ড পছন্দ সম্পর্কে দ্রুত মতামত দিন।",
        hi = "डिजिटल रिवॉर्ड प्राथमिकताओं पर त्वरित फीडबैक दें।",
      ),
      category = OfferCategory.SURVEYS,
      rewardCoins = 180,
      rewardDiamonds = 5,
      steps = listOf(
        LocalizedText("Answer 3 quick preference items", "৩টি প্রশ্নের উত্তর দিন", "3 त्वरित प्रश्नों के उत्तर दें"),
        LocalizedText("Verify submission", "সাবমিশন যাচাই করুন", "सबमिशन सत्यापित करें"),
      ),
    ),
    SuperOffer(
      id = "o3",
      title = LocalizedText(
        en = "Create Profile on BlueFit",
        bn = "ব্লুফিট-এ প্রোফাইল তৈরি করুন",
        hi = "ब्लूफिट पर प्रोफ़ाइल बनाएं",
      ),
      description = LocalizedText(
        en = "Join the wellness tracker preview and unlock diamond bonus.",
        bn = "ওয়েলনেস ট্র্যাকার প্রিভিউতে যোগ দিয়ে ডায়মন্ড বোনাস পান।",
        hi = "वेलनेस ट्रैकर प्रीव्यू से जुड़कर डायमंड बोनस पाएं।",
      ),
      category = OfferCategory.SIGNUPS,
      rewardCoins = 300,
      rewardDiamonds = 12,
      steps = listOf(
        LocalizedText("Review partner onboarding checklist", "অনবোর্ডিং চেকলিস্ট দেখুন", "ऑनबोर्डिंग चेकलिस्ट देखें"),
        LocalizedText("Confirm signup milestone", "সাইনআপ নিশ্চিত করুন", "साइनअप कन्फ़र्म करें"),
      ),
    ),
    SuperOffer(
      id = "o4",
      title = LocalizedText(
        en = "Music Stream Discovery Quiz",
        bn = "মিউজিক স্ট্রিম ডিসকভারি কুইজ",
        hi = "म्यूजिक स्ट्रीम डिस्कवरी क्विज़",
      ),
      description = LocalizedText(
        en = "Rate your favorite audio genres for instant coin credit.",
        bn = "তাৎক্ষণিক কয়েনের জন্য পছন্দের মিউজিক রেট করুন।",
        hi = "तुरंत कॉइन पाने के लिए अपने पसंदीदा ऑडियो जॉनर रेट करें।",
      ),
      category = OfferCategory.SURVEYS,
      rewardCoins = 140,
      rewardDiamonds = 4,
      steps = listOf(
        LocalizedText("Select preferred audio categories", "পছন্দের অডিও বিভাগ বাছুন", "पसंदीदा ऑडियो श्रेणी चुनें"),
        LocalizedText("Submit feedback", "মতামত পাঠান", "फीडबैक सबमिट करें"),
      ),
    ),
  )

  val partnerGames = listOf(
    PartnerGame(
      id = "g1",
      title = LocalizedText("Sapphire Puzzle 2048", "স্যাফায়ার পাজল ২০৪৮", "सैफायर पज़ल 2048"),
      genre = LocalizedText("Brain & Logic", "ব্রেইন ও লজিক", "ब्रेन और लॉजिक"),
      rewardCoins = 110,
    ),
    PartnerGame(
      id = "g2",
      title = LocalizedText("Sky Racer Drift", "স্কাই রেসার ড্রিফট", "स्काई रेसर ड्रिफ्ट"),
      genre = LocalizedText("Arcade Racing", "আর্কেড রেসিং", "आर्केड रेसिंग"),
      rewardCoins = 130,
    ),
    PartnerGame(
      id = "g3",
      title = LocalizedText("Royal Word Stack", "রয়্যাল ওয়ার্ড স্ট্যাক", "रॉयल वर्ड स्टैक"),
      genre = LocalizedText("Word Challenge", "ওয়ার্ড চ্যালেঞ্জ", "वर्ड चैलेंज"),
      rewardCoins = 95,
    ),
  )

  val diamondQuests = listOf(
    DiamondQuest(
      id = "dq1",
      title = LocalizedText("Watch 2 Bonus Clips", "২টি বোনাস ক্লিপ দেখুন", "2 बोनस क्लिप देखें"),
      subtitle = LocalizedText("Video Explorer Milestone", "ভিডিও এক্সপ্লোরার মাইলস্টোন", "वीडियो एक्सप्लोरर माइलस्टोन"),
      rewardDiamonds = 10,
    ),
    DiamondQuest(
      id = "dq2",
      title = LocalizedText("Invite Friend Bonus", "বন্ধু আমন্ত্রণ বোনাস", "मित्र आमंत्रण बोनस"),
      subtitle = LocalizedText("Share your referral code", "আপনার রেফারেল কোড শেয়ার করুন", "अपना रेफ़रल कोड शेयर करें"),
      rewardDiamonds = 20,
    ),
    DiamondQuest(
      id = "dq3",
      title = LocalizedText("Spin Wheel Champion", "স্পিন হুইল চ্যাম্পিয়ন", "स्पिन व्हील चैंपियन"),
      subtitle = LocalizedText("Complete daily lucky wheel session", "দৈনিক লাকি হুইল সেশন সম্পন্ন করুন", "दैनिक लकी व्हील सेशन पूरा करें"),
      rewardDiamonds = 12,
    ),
  )
}
