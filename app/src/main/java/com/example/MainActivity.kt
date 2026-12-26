package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MailOutline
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptSilentGoogleSignIn
import com.example.auth.signOutGoogle
import com.example.data.EpdsRepository
import com.example.data.PriceTier
import com.example.data.ProPlanType
import com.example.data.UiState
import com.example.ui.EpdsAuthenticatedViewModel
import com.example.ui.components.AmbientStudioBackground
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthPromptDialog
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.OrderCheckoutDialog
import com.example.ui.screens.ProCheckoutDialog
import com.example.ui.screens.ShowcaseScreen
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EpdsOfficialTheme
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class EpdsDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Studio", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    DASHBOARD("Orders", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    CONTACT("Contact", Icons.Rounded.MailOutline, Icons.Outlined.MailOutline, "nav_contact"),
    ADMIN("Admin", Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "nav_admin")
}

private sealed interface PendingAction {
    data class OpenOrder(val tier: PriceTier) : PendingAction
    data class OpenPro(val plan: ProPlanType) : PendingAction
    data class OpenDestination(val dest: EpdsDestination) : PendingAction
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            EpdsOfficialTheme {
                EpdsAppRoot()
            }
        }
    }
}

@Composable
fun EpdsAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    var destination by remember { mutableStateOf(EpdsDestination.HOME) }
    var contactCustomDefault by remember { mutableStateOf(false) }

    var showAuthDialog by remember { mutableStateOf(false) }
    var authReason by remember { mutableStateOf("Sign in with your Google account to place orders, track Order History, or access Team Admin.") }
    var pendingAction by remember { mutableStateOf<PendingAction?>(null) }

    var orderDialogTier by remember { mutableStateOf<PriceTier?>(null) }
    var proDialogPlan by remember { mutableStateOf<ProPlanType?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptSilentGoogleSignIn(context, credentialManager, scope)
    }

    fun requireAuthThen(reason: String, action: PendingAction) {
        if (currentUser != null) {
            when (action) {
                is PendingAction.OpenOrder -> orderDialogTier = action.tier
                is PendingAction.OpenPro -> proDialogPlan = action.plan
                is PendingAction.OpenDestination -> destination = action.dest
            }
        } else {
            authReason = reason
            pendingAction = action
            showAuthDialog = true
        }
    }

    // Strict auth-gated ViewModel keyed by current user UID so Firestore listeners
    // never fire when signed out and cleanly dispose on sign-out/account switch.
    val activeUser = currentUser
    val authedVm: EpdsAuthenticatedViewModel?
    val userProfile: com.example.data.UserProfile?
    val isAdmin: Boolean
    val isActivePro: Boolean
    val proSub: com.example.data.ProSubscription?
    val proSupportConfig: com.example.data.ProSupportConfig?
    val userOrdersState: UiState<List<com.example.data.EditingOrder>>
    val userMessagesState: UiState<List<com.example.data.ContactMessage>>
    val allOrdersState: UiState<List<com.example.data.EditingOrder>>
    val allProSubsState: UiState<List<com.example.data.ProSubscription>>
    val allMessagesState: UiState<List<com.example.data.ContactMessage>>
    val adminsState: UiState<List<com.example.data.AdminMember>>
    val isBusy: Boolean
    val feedbackMessage: String?

    if (activeUser != null) {
        val vm: EpdsAuthenticatedViewModel = key(activeUser.uid) {
            viewModel(
                key = activeUser.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = FirebaseFirestore.getInstance(
                            app.getString(R.string.firestore_database_id)
                        )
                        val repo = EpdsRepository(db, Firebase.auth)
                        EpdsAuthenticatedViewModel(
                            repository = repo,
                            currentUserId = activeUser.uid,
                            userDisplayName = activeUser.displayName ?: "",
                            userEmail = activeUser.email ?: ""
                        )
                    }
                }
            )
        }
        authedVm = vm
        userProfile = vm.userProfile.collectAsStateWithLifecycle().value
        isAdmin = vm.isAdmin.collectAsStateWithLifecycle().value
        isActivePro = vm.isActivePro.collectAsStateWithLifecycle().value
        proSub = vm.userProSubscription.collectAsStateWithLifecycle().value
        proSupportConfig = vm.proSupportConfig.collectAsStateWithLifecycle().value
        userOrdersState = vm.userOrders.collectAsStateWithLifecycle().value
        userMessagesState = vm.userMessages.collectAsStateWithLifecycle().value
        allOrdersState = vm.allOrders.collectAsStateWithLifecycle().value
        allProSubsState = vm.allProSubscriptions.collectAsStateWithLifecycle().value
        allMessagesState = vm.allMessages.collectAsStateWithLifecycle().value
        adminsState = vm.adminMembers.collectAsStateWithLifecycle().value
        isBusy = vm.isBusy.collectAsStateWithLifecycle().value
        feedbackMessage = vm.feedbackMessage.collectAsStateWithLifecycle().value
    } else {
        authedVm = null
        userProfile = null
        isAdmin = false
        isActivePro = false
        proSub = null
        proSupportConfig = null
        userOrdersState = UiState.Success(emptyList())
        userMessagesState = UiState.Success(emptyList())
        allOrdersState = UiState.Success(emptyList())
        allProSubsState = UiState.Success(emptyList())
        allMessagesState = UiState.Success(emptyList())
        adminsState = UiState.Success(emptyList())
        isBusy = false
        feedbackMessage = null
    }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            authedVm?.clearFeedback()
        }
    }

    if (destination != EpdsDestination.HOME) {
        BackHandler { destination = EpdsDestination.HOME }
    }

    fun showNotice(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    AmbientStudioBackground(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = ObsidianSurface.copy(alpha = 0.96f),
                            tonalElevation = 0.dp
                        ) {
                            EpdsDestination.entries.forEach { dest ->
                                val selected = destination == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (dest == EpdsDestination.DASHBOARD || dest == EpdsDestination.ADMIN) {
                                            requireAuthThen(
                                                reason = if (dest == EpdsDestination.ADMIN) {
                                                    "Log in with an authorized team Google account to access the EPD'S OFFICIAL Admin Panel."
                                                } else {
                                                    "Sign in with Google to view your Order History, delivery times, and team remarks."
                                                },
                                                action = PendingAction.OpenDestination(dest)
                                            )
                                        } else {
                                            destination = dest
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ElectricCyan,
                                        selectedTextColor = ElectricCyan,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = DeepCyanContainer
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = ObsidianSurface.copy(alpha = 0.92f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                        ) {
                            EpdsDestination.entries.forEach { dest ->
                                val selected = destination == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (dest == EpdsDestination.DASHBOARD || dest == EpdsDestination.ADMIN) {
                                            requireAuthThen(
                                                reason = if (dest == EpdsDestination.ADMIN) {
                                                    "Log in with an authorized team Google account to access the Admin Panel."
                                                } else {
                                                    "Sign in with Google to view your Order History."
                                                },
                                                action = PendingAction.OpenDestination(dest)
                                            )
                                        } else {
                                            destination = dest
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ElectricCyan,
                                        selectedTextColor = ElectricCyan,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = DeepCyanContainer
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Crossfade(targetState = destination, label = "epds_screen") { screen ->
                            when (screen) {
                                EpdsDestination.HOME -> ShowcaseScreen(
                                    isSignedIn = currentUser != null,
                                    userName = currentUser?.displayName ?: currentUser?.email,
                                    firstVideoUsed = userProfile?.firstVideoUsed ?: false,
                                    isActivePro = isActivePro,
                                    proUrgentEmail = if (isActivePro) proSupportConfig?.urgentEmail else null,
                                    onOrderNow = { tier ->
                                        requireAuthThen(
                                            reason = "Please create an account / log in with Google before placing a video editing order.",
                                            action = PendingAction.OpenOrder(tier)
                                        )
                                    },
                                    onSelectProPlan = { plan ->
                                        requireAuthThen(
                                            reason = "Log in with Google to activate EPD'S OFFICIAL Pro (${plan.title}) with Google Pay.",
                                            action = PendingAction.OpenPro(plan)
                                        )
                                    },
                                    onOpenContact = { isCustom ->
                                        contactCustomDefault = isCustom
                                        destination = EpdsDestination.CONTACT
                                    },
                                    onOpenAuth = {
                                        authReason = "Log in with Google to place orders, track Order History, and unlock Pro perks."
                                        pendingAction = PendingAction.OpenDestination(EpdsDestination.DASHBOARD)
                                        showAuthDialog = true
                                    },
                                    onOpenDashboard = {
                                        requireAuthThen(
                                            reason = "Log in to open your Order History dashboard.",
                                            action = PendingAction.OpenDestination(EpdsDestination.DASHBOARD)
                                        )
                                    },
                                    onOpenAdmin = {
                                        requireAuthThen(
                                            reason = "Sign in with an authorized team Google account for Admin Panel access.",
                                            action = PendingAction.OpenDestination(EpdsDestination.ADMIN)
                                        )
                                    }
                                )

                                EpdsDestination.DASHBOARD -> {
                                    val vm = authedVm
                                    if (vm != null && currentUser != null) {
                                        DashboardScreen(
                                            userUid = vm.currentUserId,
                                            userName = vm.userDisplayName,
                                            userEmail = vm.userEmail,
                                            userProfile = userProfile,
                                            ordersState = userOrdersState,
                                            messagesState = userMessagesState,
                                            proSub = proSub,
                                            proSupportConfig = proSupportConfig,
                                            onNewOrder = { tier -> orderDialogTier = tier },
                                            onCancelOrder = { vm.cancelOrder(it) },
                                            onUpgradePro = { plan -> proDialogPlan = plan },
                                            onOpenContact = {
                                                contactCustomDefault = false
                                                destination = EpdsDestination.CONTACT
                                            },
                                            onSignOut = {
                                                signOutGoogle(credentialManager, scope) {
                                                    destination = EpdsDestination.HOME
                                                }
                                            },
                                            onCopiedNotice = ::showNotice
                                        )
                                    }
                                }

                                EpdsDestination.CONTACT -> ContactScreen(
                                    isCustomPricingDefault = contactCustomDefault,
                                    isSignedIn = currentUser != null,
                                    userEmail = currentUser?.email,
                                    isBusy = isBusy,
                                    onBack = { destination = EpdsDestination.HOME },
                                    onRequireAuth = {
                                        authReason = "Sign in with Google to send your message directly to our team."
                                        pendingAction = PendingAction.OpenDestination(EpdsDestination.CONTACT)
                                        showAuthDialog = true
                                    },
                                    onSubmitMessage = { subj, body, type ->
                                        authedVm?.submitContactMessage(subj, body, type) {
                                            destination = EpdsDestination.DASHBOARD
                                        }
                                    }
                                )

                                EpdsDestination.ADMIN -> {
                                    val vm = authedVm
                                    if (vm != null && currentUser != null) {
                                        AdminPanelScreen(
                                            isAdmin = isAdmin,
                                            currentUid = vm.currentUserId,
                                            currentEmail = vm.userEmail,
                                            ordersState = allOrdersState,
                                            proSubsState = allProSubsState,
                                            messagesState = allMessagesState,
                                            adminsState = adminsState,
                                            proSupportConfig = proSupportConfig,
                                            isBusy = isBusy,
                                            onUpdateOrder = { id, status, payStatus, delivery, remarks, done ->
                                                vm.updateOrderByAdmin(id, status, payStatus, delivery, remarks, done)
                                            },
                                            onUpdateProStatus = { uid, st -> vm.updateProStatusByAdmin(uid, st) },
                                            onUpdateMessage = { id, st, note, done ->
                                                vm.updateMessageByAdmin(id, st, note, done)
                                            },
                                            onSaveSupportConfig = { email, sla ->
                                                vm.saveProSupportConfig(email, sla)
                                            },
                                            onAddAdmin = { uid, label, done ->
                                                vm.addAdminMember(uid, label, done)
                                            },
                                            onRemoveAdmin = { uid -> vm.removeAdminMember(uid) },
                                            onCopiedNotice = ::showNotice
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

    if (showAuthDialog) {
        AuthPromptDialog(
            reasonText = authReason,
            onDismiss = {
                showAuthDialog = false
                pendingAction = null
            },
            onSignedIn = {
                showAuthDialog = false
                val action = pendingAction
                pendingAction = null
                currentUser = Firebase.auth.currentUser
                if (action != null) {
                    when (action) {
                        is PendingAction.OpenOrder -> orderDialogTier = action.tier
                        is PendingAction.OpenPro -> proDialogPlan = action.plan
                        is PendingAction.OpenDestination -> destination = action.dest
                    }
                }
            }
        )
    }

    orderDialogTier?.let { tier ->
        val vm = authedVm
        if (vm != null && currentUser != null) {
            OrderCheckoutDialog(
                initialTier = tier,
                firstVideoUsed = userProfile?.firstVideoUsed ?: false,
                isBusy = isBusy,
                onDismiss = { orderDialogTier = null },
                onSubmit = { videoType, priceTier, videoLink, details, paymentRef ->
                    vm.submitOrder(videoType, priceTier, videoLink, details, paymentRef) {
                        orderDialogTier = null
                        destination = EpdsDestination.DASHBOARD
                    }
                }
            )
        }
    }

    proDialogPlan?.let { plan ->
        val vm = authedVm
        if (vm != null && currentUser != null) {
            ProCheckoutDialog(
                initialPlan = plan,
                isBusy = isBusy,
                onDismiss = { proDialogPlan = null },
                onConfirmPro = { selectedPlan, payRef ->
                    vm.activateProPlan(selectedPlan, payRef) {
                        proDialogPlan = null
                        destination = EpdsDestination.DASHBOARD
                    }
                }
            )
        }
    }
}
