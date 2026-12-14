package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.MaxRewardRepository
import com.example.data.attemptAutoSignIn
import com.example.data.authStateFlow
import com.example.data.onGoogleSignInClicked
import com.example.data.signOutWithCleanup
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.EarnDiamondsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PlayGamesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpinAndWinScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SuperOffersScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WatchAndEarnScreen
import com.example.ui.screens.WithdrawalScreen
import com.example.ui.theme.MaxRewardTheme
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AppPrefsViewModel
import com.example.ui.viewmodel.MaxRewardViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

private data class TopLevelTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun MaxRewardApp(
  prefsViewModel: AppPrefsViewModel = viewModel(),
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val prefs by prefsViewModel.prefsState.collectAsStateWithLifecycle()
  val strings = stringsFor(prefs.language)

  val authFlow = remember { Firebase.auth.authStateFlow() }
  val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

  var splashMinElapsed by remember { mutableStateOf(false) }
  var autoSignInChecked by remember { mutableStateOf(Firebase.auth.currentUser != null) }
  var isSigningIn by remember { mutableStateOf(false) }
  var authError by rememberSaveable { mutableStateOf<String?>(null) }
  var pendingDisplayName by rememberSaveable { mutableStateOf("") }
  var pendingReferralCode by rememberSaveable { mutableStateOf("") }
  var adminPortalRequested by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    if (Firebase.auth.currentUser == null) {
      attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = {
          autoSignInChecked = true
        },
        onUnauthenticated = {
          autoSignInChecked = true
        },
        scope = scope,
      )
    } else {
      autoSignInChecked = true
    }
  }

  val showSplash = !splashMinElapsed || !autoSignInChecked

  CompositionLocalProvider(LocalAppStrings provides strings) {
    MaxRewardTheme(darkTheme = prefs.darkTheme) {
      if (showSplash) {
        SplashScreen(
          onSplashComplete = { splashMinElapsed = true },
        )
      } else if (currentUser == null) {
        AuthScreen(
          currentLanguage = prefs.language,
          isSigningIn = isSigningIn,
          authError = authError,
          onSelectLanguage = prefsViewModel::setLanguage,
          onClearError = { authError = null },
          onUserLogin = {
            pendingDisplayName = ""
            pendingReferralCode = ""
            adminPortalRequested = false
            isSigningIn = true
            authError = null
            onGoogleSignInClicked(
              context = context,
              credentialManager = credentialManager,
              onAuthSuccess = {
                isSigningIn = false
              },
              onAuthError = { msg ->
                isSigningIn = false
                authError = msg
              },
              scope = scope,
              onAuthCancelled = {
                isSigningIn = false
              },
            )
          },
          onUserSignUp = { displayNameInput, referralInput ->
            pendingDisplayName = displayNameInput.trim()
            pendingReferralCode = referralInput.trim()
            adminPortalRequested = false
            isSigningIn = true
            authError = null
            onGoogleSignInClicked(
              context = context,
              credentialManager = credentialManager,
              onAuthSuccess = {
                isSigningIn = false
              },
              onAuthError = { msg ->
                isSigningIn = false
                authError = msg
              },
              scope = scope,
              onAuthCancelled = {
                isSigningIn = false
              },
            )
          },
          onAdminGoogleSignIn = {
            pendingDisplayName = ""
            pendingReferralCode = ""
            adminPortalRequested = true
            isSigningIn = true
            authError = null
            onGoogleSignInClicked(
              context = context,
              credentialManager = credentialManager,
              onAuthSuccess = {
                isSigningIn = false
              },
              onAuthError = { msg ->
                isSigningIn = false
                adminPortalRequested = false
                authError = msg
              },
              scope = scope,
              onAuthCancelled = {
                isSigningIn = false
                adminPortalRequested = false
              },
            )
          },
        )
      } else {
        val signedInUser = currentUser!!
        key(signedInUser.uid) {
          AuthenticatedMaxRewardContent(
            user = signedInUser,
            prefsViewModel = prefsViewModel,
            pendingDisplayName = pendingDisplayName,
            pendingReferralCode = pendingReferralCode,
            adminPortalRequested = adminPortalRequested,
            onExitAdminPortal = { adminPortalRequested = false },
            onUnauthorizedAdmin = {
              authError = strings.adminUnauthorizedError
              adminPortalRequested = false
              pendingDisplayName = ""
              pendingReferralCode = ""
              signOutWithCleanup(credentialManager, scope)
            },
            onSignOut = {
              adminPortalRequested = false
              pendingDisplayName = ""
              pendingReferralCode = ""
              signOutWithCleanup(credentialManager, scope)
            },
          )
        }
      }
    }
  }
}

@Composable
private fun AuthenticatedMaxRewardContent(
  user: FirebaseUser,
  prefsViewModel: AppPrefsViewModel,
  pendingDisplayName: String,
  pendingReferralCode: String,
  adminPortalRequested: Boolean,
  onExitAdminPortal: () -> Unit,
  onUnauthorizedAdmin: () -> Unit,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current
  val strings = LocalAppStrings.current
  val repository = remember(user.uid) { MaxRewardRepository(context.applicationContext) }

  var adminGateVerified by remember(user.uid, adminPortalRequested) { mutableStateOf<Boolean?>(null) }

  LaunchedEffect(user.uid, adminPortalRequested) {
    if (adminPortalRequested) {
      val result = repository.checkAndBootstrapAdmin(user)
      if (result.getOrDefault(false)) {
        adminGateVerified = true
      } else {
        adminGateVerified = false
        onUnauthorizedAdmin()
      }
    } else {
      adminGateVerified = null
    }
  }

  if (adminPortalRequested) {
    if (adminGateVerified == true) {
      val adminViewModel: AdminViewModel = viewModel(
        key = "admin_${user.uid}",
        factory = viewModelFactory {
          initializer { AdminViewModel(repository) }
        },
      )
      val adminUiState by adminViewModel.uiState.collectAsStateWithLifecycle()
      AdminPanelScreen(
        uiState = adminUiState,
        onAdjustUserBalance = adminViewModel::adjustUserBalance,
        onToggleUserStatus = adminViewModel::toggleUserStatus,
        onReviewWithdrawal = adminViewModel::reviewWithdrawal,
        onAddLedgerEntry = adminViewModel::addLedgerEntry,
        onDeleteLedgerEntry = adminViewModel::deleteLedgerEntry,
        onClearError = adminViewModel::clearError,
        onSwitchToUserApp = onExitAdminPortal,
        onSignOut = onSignOut,
      )
    } else {
      SplashScreen()
    }
    return
  }

  val rewardViewModel: MaxRewardViewModel = viewModel(
    key = user.uid,
    factory = viewModelFactory {
      initializer {
        MaxRewardViewModel(
          repository = repository,
          currentUserId = user.uid,
          firebaseUser = user,
          prefsFlow = prefsViewModel.prefsState,
          pendingReferralCode = pendingReferralCode,
          pendingDisplayName = pendingDisplayName,
        )
      }
    },
  )
  val uiState by rewardViewModel.uiState.collectAsStateWithLifecycle()

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = backStackEntry?.destination
  val currentRoute = currentDestination?.route
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.errorMessage) {
    val err = uiState.errorMessage
    if (!err.isNullOrBlank()) {
      snackbarHostState.showSnackbar(err)
      rewardViewModel.clearError()
    }
  }

  val topLevelTabs = listOf(
    TopLevelTab(
      route = Routes.HOME,
      label = strings.navHome,
      selectedIcon = Icons.Rounded.Home,
      unselectedIcon = Icons.Outlined.Home,
      testTag = "nav_tab_home",
    ),
    TopLevelTab(
      route = Routes.OFFERS_TAB,
      label = strings.navOffers,
      selectedIcon = Icons.Rounded.LocalOffer,
      unselectedIcon = Icons.Outlined.LocalOffer,
      testTag = "nav_tab_offers",
    ),
    TopLevelTab(
      route = Routes.WALLET_TAB,
      label = strings.navWallet,
      selectedIcon = Icons.Rounded.AccountBalanceWallet,
      unselectedIcon = Icons.Outlined.AccountBalanceWallet,
      testTag = "nav_tab_wallet",
    ),
    TopLevelTab(
      route = Routes.PROFILE_TAB,
      label = strings.navProfile,
      selectedIcon = Icons.Rounded.Person,
      unselectedIcon = Icons.Outlined.Person,
      testTag = "nav_tab_profile",
    ),
  )

  val showTopLevelNav = currentRoute in topLevelTabs.map { it.route }

  fun navigateTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      bottomBar = {
        if (showTopLevelNav && !useRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
          ) {
            topLevelTabs.forEach { tab ->
              val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = MaterialTheme.colorScheme.primary,
                  selectedTextColor = MaterialTheme.colorScheme.primary,
                  indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (showTopLevelNav && useRail) {
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            topLevelTabs.forEach { tab ->
              val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label, maxLines = 1) },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          NavHost(
            navController = navController,
            startDestination = Routes.HOME,
          ) {
            // 3. Home Dashboard
            composable(Routes.HOME) {
              HomeDashboardScreen(
                uiState = uiState,
                onClaimDailyCheckIn = rewardViewModel::claimDailyCheckIn,
                onNavigateWatchEarn = { navController.navigate(Routes.WATCH_EARN) },
                onNavigateSuperOffers = { navController.navigate(Routes.SUPER_OFFERS) },
                onNavigatePlayGames = { navController.navigate(Routes.PLAY_GAMES) },
                onNavigateEarnDiamonds = { navController.navigate(Routes.EARN_DIAMONDS) },
                onNavigateSpinWin = { navController.navigate(Routes.SPIN_WIN) },
                onNavigateWallet = { navController.navigate(Routes.WALLET) },
                onNavigateWithdrawal = { navController.navigate(Routes.WITHDRAWAL) },
                onNavigateSettings = { navController.navigate(Routes.SETTINGS) },
              )
            }

            // Bottom-bar Super Offers tab
            composable(Routes.OFFERS_TAB) {
              SuperOffersScreen(
                uiState = uiState,
                showBackButton = false,
                onCompleteOffer = rewardViewModel::completeSuperOffer,
                onBack = { navController.popBackStack() },
                onOpenWallet = { navController.navigate(Routes.WALLET) },
              )
            }

            // Bottom-bar Wallet tab
            composable(Routes.WALLET_TAB) {
              WalletScreen(
                uiState = uiState,
                showBackButton = false,
                onBack = { navController.popBackStack() },
                onNavigateWithdrawal = { navController.navigate(Routes.WITHDRAWAL) },
                onNavigateEarnDiamonds = { navController.navigate(Routes.EARN_DIAMONDS) },
              )
            }

            // 11. Profile
            composable(Routes.PROFILE_TAB) {
              ProfileScreen(
                uiState = uiState,
                onUpdateName = rewardViewModel::updateUserName,
                onOpenWallet = { navController.navigate(Routes.WALLET) },
                onOpenAdminPanel = { navController.navigate(Routes.ADMIN_PANEL) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onSignOut = onSignOut,
              )
            }

            // 4. Watch & Earn
            composable(Routes.WATCH_EARN) {
              WatchAndEarnScreen(
                uiState = uiState,
                onCompleteVideo = rewardViewModel::completeVideoTask,
                onBack = { navController.popBackStack() },
                onOpenWallet = { navController.navigate(Routes.WALLET) },
              )
            }

            // 5. Super Offers (pushed)
            composable(Routes.SUPER_OFFERS) {
              SuperOffersScreen(
                uiState = uiState,
                showBackButton = true,
                onCompleteOffer = rewardViewModel::completeSuperOffer,
                onBack = { navController.popBackStack() },
                onOpenWallet = { navController.navigate(Routes.WALLET) },
              )
            }

            // 6. Play Games & Earn
            composable(Routes.PLAY_GAMES) {
              PlayGamesScreen(
                uiState = uiState,
                onMiniGameReward = rewardViewModel::creditMiniGameReward,
                onClaimPartnerGame = rewardViewModel::claimPartnerGame,
                onBack = { navController.popBackStack() },
                onOpenWallet = { navController.navigate(Routes.WALLET) },
              )
            }

            // 7. Earn Diamonds
            composable(Routes.EARN_DIAMONDS) {
              EarnDiamondsScreen(
                uiState = uiState,
                onOpenChest = rewardViewModel::openDailyDiamondChest,
                onClaimQuest = rewardViewModel::claimDiamondQuest,
                onConvertDiamonds = rewardViewModel::convertDiamondsToCoins,
                onBack = { navController.popBackStack() },
                onOpenWallet = { navController.navigate(Routes.WALLET) },
              )
            }

            // 8. Spin & Win
            composable(Routes.SPIN_WIN) {
              SpinAndWinScreen(
                uiState = uiState,
                onSpinWon = rewardViewModel::recordSpinOutcome,
                onGrantBonusSpins = rewardViewModel::grantBonusSpins,
                onBack = { navController.popBackStack() },
                onOpenWallet = { navController.navigate(Routes.WALLET) },
              )
            }

            // 9. Wallet (pushed)
            composable(Routes.WALLET) {
              WalletScreen(
                uiState = uiState,
                showBackButton = true,
                onBack = { navController.popBackStack() },
                onNavigateWithdrawal = { navController.navigate(Routes.WITHDRAWAL) },
                onNavigateEarnDiamonds = { navController.navigate(Routes.EARN_DIAMONDS) },
              )
            }

            // 10. Withdrawal
            composable(Routes.WITHDRAWAL) {
              WithdrawalScreen(
                uiState = uiState,
                onSubmitWithdrawal = rewardViewModel::submitWithdrawalRequest,
                onBack = { navController.popBackStack() },
                onOpenWallet = { navController.navigate(Routes.WALLET) },
              )
            }

            // 12. Settings
            composable(Routes.SETTINGS) {
              SettingsScreen(
                uiState = uiState,
                onSelectLanguage = prefsViewModel::setLanguage,
                onToggleDarkTheme = prefsViewModel::setDarkTheme,
                onToggleSoundHaptics = prefsViewModel::setSoundHaptics,
                onToggleNotifications = prefsViewModel::setNotifications,
                onBack = { navController.popBackStack() },
                onOpenWallet = { navController.navigate(Routes.WALLET) },
              )
            }

            // 13. Admin Panel (only accessible when uiState.isAdminUser is verified)
            composable(Routes.ADMIN_PANEL) {
              if (uiState.isAdminUser) {
                val adminViewModel: AdminViewModel = viewModel(
                  key = "admin_${user.uid}",
                  factory = viewModelFactory {
                    initializer { AdminViewModel(repository) }
                  },
                )
                val adminUiState by adminViewModel.uiState.collectAsStateWithLifecycle()
                AdminPanelScreen(
                  uiState = adminUiState,
                  onAdjustUserBalance = adminViewModel::adjustUserBalance,
                  onToggleUserStatus = adminViewModel::toggleUserStatus,
                  onReviewWithdrawal = adminViewModel::reviewWithdrawal,
                  onAddLedgerEntry = adminViewModel::addLedgerEntry,
                  onDeleteLedgerEntry = adminViewModel::deleteLedgerEntry,
                  onClearError = adminViewModel::clearError,
                  onSwitchToUserApp = { navController.popBackStack() },
                  onSignOut = onSignOut,
                )
              }
            }
          }
        }
      }
    }
  }
}
