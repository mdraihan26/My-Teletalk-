package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.ActivePack
import com.example.data.LocalAppStrings
import com.example.data.OfferCategory
import com.example.data.OfferItem
import com.example.data.SimBalanceHelper
import com.example.data.TelecomTransaction
import com.example.data.UiState
import com.example.data.UserAccount
import com.example.data.UserNotification
import com.example.data.local.LocalTeletalkRepository
import com.example.data.stringsFor
import com.example.ui.auth.PhoneAuthScreen
import com.example.ui.auth.SplashWelcomeScreen
import com.example.ui.navigation.Routes
import com.example.ui.navigation.TeletalkViewModel
import com.example.ui.theme.MyTeletalkTheme
import com.example.ui.theme.TeletalkGreen
import com.example.ui.theme.TeletalkGreenSoft

private data class BottomNavDest(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun MyTeletalkAppContent() {
    val context = LocalContext.current
    val repository = remember(context) { LocalTeletalkRepository(context.applicationContext) }

    var showSplash by remember { mutableStateOf(true) }
    var guestLang by remember { mutableStateOf("en") }
    var darkThemeEnabled by remember { mutableStateOf(false) }
    var activeUserId by remember { mutableStateOf<String?>(repository.getSavedSessionUserId()) }

    LaunchedEffect(Unit) {
        val saved = activeUserId
        if (saved != null && !repository.accountExists(saved)) {
            repository.clearSession()
            activeUserId = null
        }
    }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(durationMillis = 550),
        label = "splash_transition"
    ) { splashActive ->
        if (splashActive) {
            CompositionLocalProvider(LocalAppStrings provides stringsFor(guestLang)) {
                MyTeletalkTheme(darkTheme = darkThemeEnabled, languageCode = guestLang) {
                    SplashWelcomeScreen(onFinished = { showSplash = false })
                }
            }
        } else {
            val uid = activeUserId
            if (uid == null) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(guestLang)) {
                    MyTeletalkTheme(darkTheme = darkThemeEnabled, languageCode = guestLang) {
                        PhoneAuthScreen(
                            repository = repository,
                            languageCode = guestLang,
                            onToggleLanguage = { guestLang = if (guestLang == "bn") "en" else "bn" },
                            onLoginSuccess = { loggedInUserId ->
                                activeUserId = loggedInUserId
                            }
                        )
                    }
                }
            } else {
                key(uid) {
                    val vm: TeletalkViewModel = viewModel(
                        key = uid,
                        factory = viewModelFactory {
                            initializer {
                                TeletalkViewModel(repository = repository, currentUserId = uid)
                            }
                        }
                    )
                    AuthenticatedTeletalkShell(
                        viewModel = vm,
                        darkThemeEnabled = darkThemeEnabled,
                        onToggleDarkTheme = { darkThemeEnabled = !darkThemeEnabled },
                        onSignOut = {
                            repository.clearSession()
                            activeUserId = null
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedTeletalkShell(
    viewModel: TeletalkViewModel,
    darkThemeEnabled: Boolean,
    onToggleDarkTheme: () -> Unit,
    onSignOut: () -> Unit
) {
    val accountState by viewModel.accountState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val activePacksState by viewModel.activePacksState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val simSyncStatus by viewModel.simSyncStatus.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val callPhonePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.syncLiveSimBalance(context, silentOnFailure = false)
        } else {
            SimBalanceHelper.openDialerForBalance(context)
        }
    }

    val requestAutoSimSync: () -> Unit = {
        if (SimBalanceHelper.hasCallPhonePermission(context)) {
            viewModel.syncLiveSimBalance(context, silentOnFailure = false)
        } else {
            callPhonePermissionLauncher.launch(Manifest.permission.CALL_PHONE)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.autoSyncSimBalanceOnLogin(context)
    }

    val account = (accountState as? UiState.Success)?.data
        ?: UserAccount(displayName = "Teletalk Subscriber", phoneNumber = "")
    val transactions: List<TelecomTransaction> = (transactionsState as? UiState.Success)?.data ?: emptyList()
    val activePacks: List<ActivePack> = (activePacksState as? UiState.Success)?.data ?: emptyList()
    val notifications: List<UserNotification> = (notificationsState as? UiState.Success)?.data ?: emptyList()
    val unreadCount = notifications.count { !it.seen }

    val langCode = account.languageCode.ifBlank { "en" }
    val strings = stringsFor(langCode)
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    var initialOfferCategory by remember { mutableStateOf(OfferCategory.ALL) }
    var selectedOfferForBuy by remember { mutableStateOf<OfferItem?>(null) }
    var rechargePrefillAmount by remember { mutableStateOf<Int?>(null) }

    val openBuyOffer: (OfferItem) -> Unit = { offer ->
        selectedOfferForBuy = offer
        navController.navigate(Routes.BUY_OFFER)
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val bottomTabs = remember(langCode) {
        listOf(
            BottomNavDest(Routes.HOME, strings.home, Icons.Rounded.Home, Icons.Outlined.Home),
            BottomNavDest(Routes.OFFERS, strings.offers, Icons.Rounded.CardGiftcard, Icons.Outlined.CardGiftcard),
            BottomNavDest(Routes.PROFILE, strings.profile, Icons.Rounded.Person, Icons.Outlined.Person),
            BottomNavDest(Routes.RECHARGE, strings.recharge, Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
            BottomNavDest(Routes.MORE, strings.more, Icons.Rounded.Menu, Icons.Outlined.Menu)
        )
    }

    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateOffersWithCategory: (OfferCategory) -> Unit = { cat ->
        initialOfferCategory = cat
        navigateTab(Routes.OFFERS)
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        MyTeletalkTheme(darkTheme = darkThemeEnabled, languageCode = langCode) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showBottomBar) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            bottomTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TeletalkGreen,
                                        selectedTextColor = TeletalkGreen,
                                        indicatorColor = TeletalkGreenSoft,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    if (accountState is UiState.Loading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = TeletalkGreen)
                        }
                    } else {
                        NavHost(navController = navController, startDestination = Routes.HOME) {
                            composable(Routes.HOME) {
                                HomeScreen(
                                    account = account,
                                    unreadNotifications = unreadCount,
                                    simSyncStatus = simSyncStatus,
                                    onRequestAutoSimSync = requestAutoSimSync,
                                    onOpenBalanceDialer = { SimBalanceHelper.openDialerForBalance(context) },
                                    onSyncFromSmsText = { text, done -> viewModel.syncBalanceFromSmsText(text, done) },
                                    onUpdateManualBalance = { amount, done -> viewModel.updateManualBalance(amount, done) },
                                    onNavigateRecharge = { navigateTab(Routes.RECHARGE) },
                                    onNavigateOffers = navigateOffersWithCategory,
                                    onNavigateTeleplan = { navController.navigate(Routes.TELEPLAN) },
                                    onNavigateAlljobs = { navController.navigate(Routes.ALLJOBS) },
                                    onNavigateTransfer = { navController.navigate(Routes.BALANCE_TRANSFER) },
                                    onNavigateProfile = { navigateTab(Routes.PROFILE) },
                                    onNavigatePoints = { navController.navigate(Routes.TELEPOINTS) },
                                    onNavigateNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                    onNavigateSearch = { navController.navigate(Routes.SEARCH) },
                                    onNavigateGenZOffers = { navController.navigate(Routes.GENZ_OFFERS) },
                                    onOfferSelected = openBuyOffer
                                )
                            }
                            composable(Routes.OFFERS) {
                                OffersScreen(
                                    account = account,
                                    initialCategory = initialOfferCategory,
                                    showBackButton = true,
                                    onBack = { navigateTab(Routes.HOME) },
                                    onOfferSelected = openBuyOffer
                                )
                            }
                            composable(Routes.PROFILE) {
                                ProfileScreen(
                                    account = account,
                                    activePacks = activePacks,
                                    unreadNotifications = unreadCount,
                                    onUpdateProfile = { name, phone, email, gender, bday, addr, done ->
                                        viewModel.updateProfile(name, phone, email, gender, bday, addr, done)
                                    },
                                    onNavigatePoints = { navController.navigate(Routes.TELEPOINTS) },
                                    onNavigateNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                    onNavigateSearch = { navController.navigate(Routes.SEARCH) }
                                )
                            }
                            composable(Routes.RECHARGE) {
                                RechargeScreen(
                                    account = account,
                                    unreadNotifications = unreadCount,
                                    isBusy = isBusy,
                                    onRechargeSubmit = { phone, amount, done ->
                                        viewModel.recharge(account, phone, amount, done)
                                    },
                                    onNavigateProfile = { navigateTab(Routes.PROFILE) },
                                    onNavigatePoints = { navController.navigate(Routes.TELEPOINTS) },
                                    onNavigateNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                    onNavigateSearch = { navController.navigate(Routes.SEARCH) },
                                    prefillAmount = rechargePrefillAmount,
                                    onPrefillConsumed = { rechargePrefillAmount = null }
                                )
                            }
                            composable(Routes.MORE) {
                                MoreScreen(
                                    account = account,
                                    unreadNotifications = unreadCount,
                                    darkThemeEnabled = darkThemeEnabled,
                                    onToggleDarkTheme = onToggleDarkTheme,
                                    onToggleLanguage = { viewModel.toggleLanguage(langCode) },
                                    onNavigateRoute = { route ->
                                        if (route in bottomTabs.map { it.route }) navigateTab(route)
                                        else navController.navigate(route)
                                    },
                                    onNavigateOffers = navigateOffersWithCategory,
                                    onOfferSelected = openBuyOffer,
                                    onSignOut = onSignOut
                                )
                            }
                            composable(Routes.TELEPLAN) {
                                TeleplanScreen(
                                    account = account,
                                    onBack = { navController.popBackStack() },
                                    onActivatePlan = { dataMb, dataLabel, mins, sms, days, price, done ->
                                        viewModel.purchaseTeleplan(account, dataMb, dataLabel, mins, sms, days, price, done)
                                    }
                                )
                            }
                            composable(Routes.BALANCE_TRANSFER) {
                                BalanceTransferScreen(
                                    account = account,
                                    isBusy = isBusy,
                                    onBack = { navController.popBackStack() },
                                    onTransferConfirmed = { phone, amount, done ->
                                        viewModel.transferBalance(account, phone, amount, done)
                                    }
                                )
                            }
                            composable(Routes.ALLJOBS) {
                                AlljobsScreen(onBack = { navController.popBackStack() })
                            }
                            composable(Routes.USAGE_HISTORY) {
                                UsageHistoryScreen(
                                    transactions = transactions,
                                    onDelete = { viewModel.deleteTransaction(it) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(Routes.TELEPOINTS) {
                                TelePointsScreen(
                                    account = account,
                                    onRedeemOffer = openBuyOffer,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(Routes.NOTIFICATIONS) {
                                NotificationsScreen(
                                    notifications = notifications,
                                    onMarkSeen = { viewModel.markNotificationSeen(it) },
                                    onDelete = { viewModel.deleteNotification(it) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(Routes.SEARCH) {
                                SearchOffersScreen(
                                    onOfferSelected = openBuyOffer,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(Routes.REFER) {
                                ReferAndWinScreen(account = account, onBack = { navController.popBackStack() })
                            }
                            composable(Routes.RETAIL_LOCATIONS) {
                                LocationsScreen(strings.retailLocation, "Retail") { navController.popBackStack() }
                            }
                            composable(Routes.CARE_POINTS) {
                                LocationsScreen(strings.customerCarePoint, "Customer Care") { navController.popBackStack() }
                            }
                            composable(Routes.EMERGENCY_LOCATIONS) {
                                LocationsScreen(strings.emergencyLocation, null) { navController.popBackStack() }
                            }
                            composable(Routes.EMERGENCY_SERVICES) {
                                EmergencyServicesScreen(onBack = { navController.popBackStack() })
                            }
                            composable(Routes.WEATHER) {
                                WeatherScreen(city = account.address, onBack = { navController.popBackStack() })
                            }
                            composable(Routes.DIGITAL_SERVICES) {
                                DigitalServicesScreen(onBack = { navController.popBackStack() })
                            }
                            composable(Routes.ABOUT) {
                                AboutTeletalkScreen(onBack = { navController.popBackStack() })
                            }
                            composable(Routes.GENZ_OFFERS) {
                                GenZOffersScreen(
                                    onOfferSelected = openBuyOffer,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(Routes.BUY_OFFER) {
                                val offer = selectedOfferForBuy
                                if (offer == null) {
                                    LaunchedEffect(Unit) { navController.popBackStack() }
                                } else {
                                    BuyOfferScreen(
                                        account = account,
                                        offer = offer,
                                        isBusy = isBusy,
                                        onBuyConfirmed = {
                                            viewModel.purchaseOffer(account, offer) {
                                                navController.popBackStack()
                                            }
                                        },
                                        onRechargeClick = { suggestedAmount ->
                                            rechargePrefillAmount = suggestedAmount
                                            navController.popBackStack()
                                            navigateTab(Routes.RECHARGE)
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
