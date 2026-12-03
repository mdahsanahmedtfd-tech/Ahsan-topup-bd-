package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOut
import com.example.data.StarterCatalog
import com.example.data.StoreSettings
import com.example.data.TopUpRepository
import com.example.data.UiState
import com.example.ui.TopUpViewModel
import com.example.ui.components.FloatingLiveChatButton
import com.example.ui.components.LiveSupportDialog
import com.example.ui.components.StoreInfoModal
import com.example.ui.components.TopStickyAppBar
import com.example.ui.screens.AddMoneyScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyCodesScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductRechargeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.AhsanTopUpTheme
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.LightBorder
import com.example.ui.theme.MutedText
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

const val ROUTE_HOME = "home"
const val ROUTE_ADD_MONEY = "add_money"
const val ROUTE_ORDERS = "orders"
const val ROUTE_CODES = "codes"
const val ROUTE_PROFILE = "profile"

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val appTabs = listOf(
    NavTab(ROUTE_HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_tab_home"),
    NavTab(ROUTE_ADD_MONEY, R.string.nav_add_money, Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline, "nav_tab_add_money"),
    NavTab(ROUTE_ORDERS, R.string.nav_orders, Icons.Filled.Inventory2, Icons.Outlined.Inventory2, "nav_tab_orders"),
    NavTab(ROUTE_CODES, R.string.nav_codes, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tab_codes"),
    NavTab(ROUTE_PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_tab_profile")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.WHITE)
        )
        setContent {
            AhsanTopUpTheme {
                AhsanTopUpAppRoot()
            }
        }
    }
}

@Composable
fun AhsanTopUpAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val uidKey = user?.uid ?: "guest"
    val displayName = user?.displayName?.takeIf { it.isNotBlank() }
        ?: user?.email?.substringBefore("@")
        ?: "User"
    val email = user?.email ?: ""

    key(uidKey) {
        val viewModel: TopUpViewModel = viewModel(
            key = uidKey,
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY]) {
                        "APPLICATION_KEY missing from CreationExtras"
                    }
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    TopUpViewModel(
                        repository = TopUpRepository(db),
                        currentUserId = user?.uid,
                        userName = displayName,
                        userEmail = email
                    )
                }
            }
        )
        CustomerStoreScaffold(viewModel = viewModel)
    }
}

@Composable
private fun CustomerStoreScaffold(viewModel: TopUpViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val packagesState by viewModel.packagesState.collectAsStateWithLifecycle()
    val noticesState by viewModel.noticesState.collectAsStateWithLifecycle()
    val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
    val ticketsState by viewModel.ticketsState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    val adminCategoriesState by viewModel.adminCategoriesState.collectAsStateWithLifecycle()
    val adminPackagesState by viewModel.adminPackagesState.collectAsStateWithLifecycle()
    val adminOrdersState by viewModel.adminOrdersState.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val adminTicketsState by viewModel.adminTicketsState.collectAsStateWithLifecycle()

    val allCategories = (categoriesState as? UiState.Success)?.data
        ?.takeIf { it.isNotEmpty() }
        ?: StarterCatalog.categories

    var selectedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedCategory = selectedCategoryId?.let { id ->
        allCategories.firstOrNull { it.id == id }
    }
    var showAdminPanel by rememberSaveable { mutableStateOf(false) }

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var infoModalTitle by remember { mutableStateOf<String?>(null) }

    val triggerGoogleLogin: () -> Unit = {
        authError = null
        isSigningIn = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isSigningIn = false
                authError = null
            },
            onAuthError = { msg ->
                isSigningIn = false
                authError = msg
                scope.launch { snackbarHostState.showSnackbar(msg) }
            },
            scope = scope,
            onAuthCancelled = {
                isSigningIn = false
            }
        )
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

    val navigateTab: (String) -> Unit = { route ->
        selectedCategoryId = null
        showAdminPanel = false
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val settings = (settingsState as? UiState.Success)?.data ?: StoreSettings()
    val walletBalance = (profileState as? UiState.Success)?.data?.walletBalanceBdt ?: 0L
    val isAdminViewActive = showAdminPanel && viewModel.isOwnerAccount

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopStickyAppBar(
                    isSignedIn = viewModel.isSignedIn,
                    isOwnerAccount = viewModel.isOwnerAccount,
                    userName = viewModel.userName,
                    walletBalance = walletBalance,
                    storeName = settings.storeName,
                    taglineBn = settings.taglineBn,
                    logoUrl = settings.logoUrl,
                    onLogoClick = { navigateTab(ROUTE_HOME) },
                    onLoginClick = triggerGoogleLogin,
                    onProfileClick = { navigateTab(ROUTE_PROFILE) },
                    onAdminClick = {
                        selectedCategoryId = null
                        showAdminPanel = true
                    }
                )
            },
            bottomBar = {
                if (!useRail && !isAdminViewActive) {
                    androidx.compose.foundation.layout.Column {
                        HorizontalDivider(color = LightBorder, thickness = 1.dp)
                        NavigationBar(
                            containerColor = CardWhite,
                            tonalElevation = 0.dp
                        ) {
                            appTabs.forEach { tab ->
                                val selected = selectedCategory == null && currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            fontSize = 10.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CrimsonRed,
                                        selectedTextColor = CrimsonRed,
                                        unselectedIconColor = MutedText,
                                        unselectedTextColor = MutedText,
                                        indicatorColor = Color.Transparent
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail && !isAdminViewActive) {
                        NavigationRail(containerColor = CardWhite) {
                            appTabs.forEach { tab ->
                                val selected = selectedCategory == null && currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = CrimsonRed,
                                        selectedTextColor = CrimsonRed,
                                        unselectedIconColor = MutedText,
                                        unselectedTextColor = MutedText,
                                        indicatorColor = CrimsonRed.copy(alpha = 0.1f)
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        if (isAdminViewActive) {
                            AdminPanelScreen(
                                settingsState = settingsState,
                                categoriesState = adminCategoriesState,
                                packagesState = adminPackagesState,
                                ordersState = adminOrdersState,
                                usersState = adminUsersState,
                                ticketsState = adminTicketsState,
                                isSubmitting = isSubmitting,
                                onBack = { showAdminPanel = false },
                                onPublishStarterCatalog = { viewModel.publishStarterCatalog() },
                                onSaveSettings = { nextSettings ->
                                    viewModel.saveStoreSettingsAdmin(nextSettings)
                                },
                                onUpsertCategory = { id, title, banner, sub, badge, server, img, active, sort, created, onDone ->
                                    viewModel.upsertCategoryAdmin(id, title, banner, sub, badge, server, img, active, sort, created, onDone)
                                },
                                onDeleteCategory = { catId -> viewModel.deleteCategoryAdmin(catId) },
                                onUpsertPackage = { id, title, catId, diamonds, bonus, price, active, sort, desc, created, onDone ->
                                    viewModel.upsertPackageAdmin(id, title, catId, diamonds, bonus, price, active, sort, desc, created, onDone)
                                },
                                onDeletePackage = { pkgId -> viewModel.deletePackageAdmin(pkgId) },
                                onUpdateOrderStatus = { orderId, status, note, onDone ->
                                    viewModel.updateOrderStatusAdmin(orderId, status, note, onDone)
                                },
                                onUpdateUserWallet = { userId, newBal, onDone ->
                                    viewModel.updateUserWalletAdmin(userId, newBal, onDone)
                                },
                                onReplyTicket = { ticketId, status, reply, onDone ->
                                    viewModel.replyTicketAdmin(ticketId, status, reply, onDone)
                                }
                            )
                        } else if (selectedCategory != null) {
                            ProductRechargeScreen(
                                category = selectedCategory,
                                allCategories = allCategories,
                                isSignedIn = viewModel.isSignedIn,
                                isOwnerAccount = viewModel.isOwnerAccount,
                                packagesState = packagesState,
                                settingsState = settingsState,
                                profileState = profileState,
                                isSubmitting = isSubmitting,
                                onBack = { selectedCategoryId = null },
                                onSelectRelatedCategory = { nextCat ->
                                    selectedCategoryId = nextCat.id
                                },
                                onLoginClick = triggerGoogleLogin,
                                onPlaceOrder = { pkg, uid, method, sender, trxId, onDone ->
                                    viewModel.submitOrder(
                                        pkg = pkg,
                                        playerUid = uid,
                                        paymentMethod = method,
                                        senderNumber = sender,
                                        transactionId = trxId,
                                        onSuccess = {
                                            onDone()
                                            navigateTab(ROUTE_ORDERS)
                                        }
                                    )
                                },
                                onPublishStarterCatalog = { viewModel.publishStarterCatalog() },
                                onOpenSupportDialog = { showSupportDialog = true },
                                onOpenInfoModal = { infoModalTitle = it },
                                onCopyFeedback = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        } else {
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_HOME
                            ) {
                                composable(ROUTE_HOME) {
                                    HomeScreen(
                                        isSignedIn = viewModel.isSignedIn,
                                        categoriesState = categoriesState,
                                        settingsState = settingsState,
                                        noticesState = noticesState,
                                        ordersState = ordersState,
                                        onCategoryClick = { cat ->
                                            selectedCategoryId = cat.id
                                        },
                                        onLoginClick = triggerGoogleLogin,
                                        onOpenSupportDialog = { showSupportDialog = true },
                                        onOpenInfoModal = { infoModalTitle = it },
                                        onCopyFeedback = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    )
                                }

                                composable(ROUTE_ADD_MONEY) {
                                    AddMoneyScreen(
                                        isSignedIn = viewModel.isSignedIn,
                                        isSigningIn = isSigningIn,
                                        authError = authError,
                                        profileState = profileState,
                                        settingsState = settingsState,
                                        isSubmitting = isSubmitting,
                                        onSignInClick = triggerGoogleLogin,
                                        onSubmitWalletRequest = { subject, message, onDone ->
                                            viewModel.submitSupportTicket(subject, message, null, onDone)
                                        },
                                        onOpenSupportDialog = { showSupportDialog = true },
                                        onOpenInfoModal = { infoModalTitle = it },
                                        onCopyFeedback = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    )
                                }

                                composable(ROUTE_ORDERS) {
                                    OrdersScreen(
                                        isSignedIn = viewModel.isSignedIn,
                                        isSigningIn = isSigningIn,
                                        authError = authError,
                                        ordersState = ordersState,
                                        settingsState = settingsState,
                                        onSignInClick = triggerGoogleLogin,
                                        onCancelOrder = { orderId -> viewModel.cancelOrder(orderId) },
                                        onOpenSupportDialog = { showSupportDialog = true },
                                        onOpenInfoModal = { infoModalTitle = it },
                                        onCopyFeedback = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    )
                                }

                                composable(ROUTE_CODES) {
                                    MyCodesScreen(
                                        isSignedIn = viewModel.isSignedIn,
                                        isSigningIn = isSigningIn,
                                        authError = authError,
                                        ordersState = ordersState,
                                        settingsState = settingsState,
                                        onSignInClick = triggerGoogleLogin,
                                        onOpenSupportDialog = { showSupportDialog = true },
                                        onOpenInfoModal = { infoModalTitle = it },
                                        onCopyFeedback = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    )
                                }

                                composable(ROUTE_PROFILE) {
                                    ProfileScreen(
                                        isSignedIn = viewModel.isSignedIn,
                                        isSigningIn = isSigningIn,
                                        authError = authError,
                                        userName = viewModel.userName,
                                        userEmail = viewModel.userEmail,
                                        profileState = profileState,
                                        settingsState = settingsState,
                                        ticketsState = ticketsState,
                                        isOwnerAccount = viewModel.isOwnerAccount,
                                        isSubmitting = isSubmitting,
                                        onSignInClick = triggerGoogleLogin,
                                        onSavePlayerUid = { uidText -> viewModel.saveDefaultPlayerUid(uidText) },
                                        onPublishStarterCatalog = { viewModel.publishStarterCatalog() },
                                        onOpenAdminPanel = {
                                            selectedCategoryId = null
                                            showAdminPanel = true
                                        },
                                        onOpenSupportDialog = { showSupportDialog = true },
                                        onOpenInfoModal = { infoModalTitle = it },
                                        onCopyFeedback = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        },
                                        onSignOut = {
                                            signOut(credentialManager = credentialManager, scope = scope)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating "Live Chat" Blue Pill matching exact video bottom-right overlay
                if (!isAdminViewActive) {
                    FloatingLiveChatButton(
                        onClick = { showSupportDialog = true },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 14.dp, bottom = 14.dp)
                    )
                }
            }
        }
    }

    if (showSupportDialog) {
        LiveSupportDialog(
            whatsappNumber = settings.supportWhatsapp,
            supportEmail = settings.supportEmail,
            isSignedIn = viewModel.isSignedIn,
            isSubmitting = isSubmitting,
            onDismiss = { showSupportDialog = false },
            onSubmitComplaint = { subject, message, orderId, onDone ->
                viewModel.submitSupportTicket(subject, message, orderId, onDone)
            },
            onLoginRequested = triggerGoogleLogin,
            onFeedback = { msg ->
                scope.launch { snackbarHostState.showSnackbar(msg) }
            }
        )
    }

    infoModalTitle?.let { title ->
        StoreInfoModal(
            title = title,
            onDismiss = { infoModalTitle = null }
        )
    }
}
