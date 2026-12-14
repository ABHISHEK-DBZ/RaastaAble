package com.raastaable.app.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.raastaable.app.feature.auth.ForgotPasswordScreen
import com.raastaable.app.feature.auth.LoginScreen
import com.raastaable.app.feature.auth.RegistrationScreen
import com.raastaable.app.feature.dashboard.HomeDashboardScreen
import com.raastaable.app.feature.history.NotificationsScreen
import com.raastaable.app.feature.history.ObservationHistoryScreen
import com.raastaable.app.feature.map.AccessibilityMapScreen
import com.raastaable.app.feature.navigation.RouteDetailsScreen
import com.raastaable.app.feature.navigation.RoutePlannerScreen
import com.raastaable.app.feature.onboarding.OnboardingScreen
import com.raastaable.app.feature.onboarding.SplashScreen
import com.raastaable.app.feature.onboarding.WelcomeScreen
import com.raastaable.app.feature.profile.AccessibilityProfileScreen
import com.raastaable.app.feature.profile.ModelInfoScreen
import com.raastaable.app.feature.profile.OfflineSyncStatusScreen
import com.raastaable.app.feature.profile.PrivacyPermissionsScreen
import com.raastaable.app.feature.profile.ProfileScreen
import com.raastaable.app.feature.profile.SettingsScreen
import com.raastaable.app.feature.reporting.ReportBarrierScreen
import com.raastaable.app.feature.scanner.CameraScannerScreen
import com.raastaable.app.feature.scanner.DetectionResultsScreen
import com.raastaable.app.ui.viewmodel.AppViewModel
import com.raastaable.app.ui.viewmodel.MapAndRouteViewModel
import com.raastaable.app.ui.viewmodel.ScannerViewModel
import com.raastaable.core.data.preferences.ThemePreference
import com.raastaable.core.designsystem.theme.RaastaAbleTheme
import com.raastaable.core.domain.model.AccessibilityState
import com.raastaable.core.domain.model.BarrierType

private data class TopLevelTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelTabs = listOf(
    TopLevelTab(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    TopLevelTab(Routes.MAP, "Map", Icons.Rounded.Map, Icons.Outlined.Map),
    TopLevelTab(Routes.REPORT_BARRIER, "Report", Icons.Rounded.AddCircle, Icons.Outlined.AddCircleOutline),
    TopLevelTab(Routes.HISTORY, "Community", Icons.Rounded.Groups, Icons.Outlined.Groups),
    TopLevelTab(Routes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
)

@Composable
fun RaastaAbleAppRoot(
    appViewModel: AppViewModel = hiltViewModel(),
    scannerViewModel: ScannerViewModel = hiltViewModel(),
    mapViewModel: MapAndRouteViewModel = hiltViewModel()
) {
    val themePref by appViewModel.themePreference.collectAsStateWithLifecycle()
    val darkTheme = when (themePref) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    RaastaAbleTheme(darkTheme = darkTheme) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val currentUser by appViewModel.currentUser.collectAsStateWithLifecycle()
        val onboardingDone by appViewModel.onboardingCompleted.collectAsStateWithLifecycle()
        val syncSummary by appViewModel.syncSummary.collectAsStateWithLifecycle()
        val mobilityProfile by appViewModel.mobilityProfile.collectAsStateWithLifecycle()
        val consents by appViewModel.consents.collectAsStateWithLifecycle()
        val statusMessage by appViewModel.statusMessage.collectAsStateWithLifecycle()
        val isBusy by appViewModel.isBusy.collectAsStateWithLifecycle()

        val scannerState by scannerViewModel.uiState.collectAsStateWithLifecycle()
        val barriers by mapViewModel.barriers.collectAsStateWithLifecycle()
        val segments by mapViewModel.routeSegments.collectAsStateWithLifecycle()
        val observations by mapViewModel.userObservations.collectAsStateWithLifecycle()
        val routeOptions by mapViewModel.routeOptions.collectAsStateWithLifecycle()
        val selectedRouteIndex by mapViewModel.selectedRouteIndex.collectAsStateWithLifecycle()
        val reportFeedback by mapViewModel.reportFeedback.collectAsStateWithLifecycle()

        val snackbarHostState = remember { SnackbarHostState() }
        LaunchedEffect(statusMessage) {
            statusMessage?.let {
                snackbarHostState.showSnackbar(it)
                appViewModel.clearStatusMessage()
            }
        }
        LaunchedEffect(reportFeedback) {
            reportFeedback?.let {
                snackbarHostState.showSnackbar(it)
                mapViewModel.clearReportFeedback()
            }
        }

        val showBottomBar = currentRoute in topLevelTabs.map { it.route }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        topLevelTabs.forEach { tab ->
                            val selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = null
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Routes.SPLASH) {
                    SplashScreen(
                        onFinished = {
                            val target = when {
                                currentUser != null -> Routes.HOME
                                onboardingDone -> Routes.WELCOME
                                else -> Routes.ONBOARDING
                            }
                            navController.navigate(target) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        onContinue = {
                            appViewModel.completeOnboarding()
                            navController.navigate(Routes.WELCOME) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.WELCOME) {
                    WelcomeScreen(
                        isFirebaseConfigured = appViewModel.isFirebaseConfigured,
                        onContinueAsGuest = {
                            appViewModel.continueAsGuest {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.WELCOME) { inclusive = true }
                                }
                            }
                        },
                        onSignIn = { navController.navigate(Routes.LOGIN) },
                        onRegister = { navController.navigate(Routes.REGISTER) }
                    )
                }

                composable(Routes.LOGIN) {
                    LoginScreen(
                        isBusy = isBusy,
                        statusMessage = statusMessage,
                        onLogin = { email, pass ->
                            appViewModel.signIn(email, pass) {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.WELCOME) { inclusive = true }
                                }
                            }
                        },
                        onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.REGISTER) {
                    RegistrationScreen(
                        isBusy = isBusy,
                        statusMessage = statusMessage,
                        onRegister = { email, pass, name ->
                            appViewModel.register(email, pass, name) {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.WELCOME) { inclusive = true }
                                }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.FORGOT_PASSWORD) {
                    ForgotPasswordScreen(
                        isBusy = isBusy,
                        statusMessage = statusMessage,
                        onSendReset = { appViewModel.sendPasswordReset(it) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.HOME) {
                    HomeDashboardScreen(
                        user = currentUser,
                        mobilityProfile = mobilityProfile,
                        syncSummary = syncSummary,
                        modelState = scannerState.modelState,
                        observationCount = observations.size,
                        onScanSurroundings = { navController.navigate(Routes.CAMERA_SCANNER) },
                        onReportBarrier = { navController.navigate(Routes.REPORT_BARRIER) },
                        onExploreMap = { navController.navigate(Routes.MAP) },
                        onPlanRoute = { navController.navigate(Routes.ROUTE_PLANNER) },
                        onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                        onOpenProfile = { navController.navigate(Routes.PROFILE) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onOpenSyncStatus = { navController.navigate(Routes.OFFLINE_SYNC) },
                        onOpenModelInfo = { navController.navigate(Routes.MODEL_INFO) },
                        onOpenAccessibilityProfile = { navController.navigate(Routes.ACCESSIBILITY_PROFILE) }
                    )
                }

                composable(Routes.CAMERA_SCANNER) {
                    CameraScannerScreen(
                        uiState = scannerState,
                        onFilterSelected = { scannerViewModel.setFilter(it) },
                        onAnalyzeBitmap = { bmp ->
                            scannerViewModel.analyzeFrame(bmp) {
                                navController.navigate(Routes.DETECTION_RESULTS)
                            }
                        },
                        onManualReportFallback = { navController.navigate(Routes.REPORT_BARRIER) },
                        onOpenModelInfo = { navController.navigate(Routes.MODEL_INFO) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.DETECTION_RESULTS) {
                    DetectionResultsScreen(
                        uiState = scannerState,
                        onCreateReportFromDetection = { label, conf ->
                            mapViewModel.submitBarrierReport(
                                barrierType = BarrierType.fromWireName(label),
                                accessibilityState = AccessibilityState.REPORTED_BARRIER,
                                description = "AI-assisted camera observation ($label)",
                                latitude = 28.6328,
                                longitude = 77.2197,
                                localImagePath = null,
                                imageUploadConsented = false,
                                isPublicSubmission = false,
                                confidence = conf,
                                modelVersion = scannerState.modelInfo?.version,
                                onSaved = { navController.navigate(Routes.HISTORY) }
                            )
                        },
                        onManualReportFallback = { navController.navigate(Routes.REPORT_BARRIER) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.REPORT_BARRIER) {
                    ReportBarrierScreen(
                        onSubmitReport = { type, state, desc, lat, lon, consent, isPublic ->
                            mapViewModel.submitBarrierReport(
                                barrierType = type,
                                accessibilityState = state,
                                description = desc,
                                latitude = lat,
                                longitude = lon,
                                localImagePath = null,
                                imageUploadConsented = consent,
                                isPublicSubmission = isPublic,
                                onSaved = { navController.popBackStack() }
                            )
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.MAP) {
                    AccessibilityMapScreen(
                        barriers = barriers,
                        segments = segments,
                        onVerifySegment = { id, state -> mapViewModel.verifySegment(id, state) },
                        onPlanRoute = { navController.navigate(Routes.ROUTE_PLANNER) },
                        onReportBarrier = { navController.navigate(Routes.REPORT_BARRIER) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.ROUTE_PLANNER) {
                    RoutePlannerScreen(
                        segments = segments,
                        mobilityProfile = mobilityProfile,
                        onPlanRoutes = { start, end ->
                            mapViewModel.planRoutes(start, end)
                            navController.navigate(Routes.ROUTE_DETAILS)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.ROUTE_DETAILS) {
                    RouteDetailsScreen(
                        options = routeOptions,
                        selectedIndex = selectedRouteIndex,
                        onSelectOption = { mapViewModel.selectRoute(it) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.HISTORY) {
                    ObservationHistoryScreen(
                        observations = observations,
                        onDeleteObservation = { mapViewModel.deleteObservation(it) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.NOTIFICATIONS) {
                    NotificationsScreen(
                        syncSummary = syncSummary,
                        isFirebaseConfigured = appViewModel.isFirebaseConfigured,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.ACCESSIBILITY_PROFILE) {
                    AccessibilityProfileScreen(
                        existing = mobilityProfile,
                        onSave = { aid, slope, ramps, stairs, kerbs, kerbCm, simplified, emphasize ->
                            appViewModel.saveMobilityProfile(
                                aid, slope, ramps, stairs, kerbs, kerbCm, simplified, emphasize
                            ) {
                                navController.popBackStack()
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.PROFILE) {
                    ProfileScreen(
                        user = currentUser,
                        onOpenAccessibilityProfile = { navController.navigate(Routes.ACCESSIBILITY_PROFILE) },
                        onOpenPrivacy = { navController.navigate(Routes.PRIVACY_PERMISSIONS) },
                        onOpenSyncStatus = { navController.navigate(Routes.OFFLINE_SYNC) },
                        onSignOut = {
                            appViewModel.signOut {
                                navController.navigate(Routes.WELCOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        themePreference = themePref,
                        onThemeChange = { appViewModel.setTheme(it) },
                        onOpenPrivacy = { navController.navigate(Routes.PRIVACY_PERMISSIONS) },
                        onOpenModelInfo = { navController.navigate(Routes.MODEL_INFO) },
                        onOpenSyncStatus = { navController.navigate(Routes.OFFLINE_SYNC) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.PRIVACY_PERMISSIONS) {
                    PrivacyPermissionsScreen(
                        consents = consents,
                        onToggleConsent = { type, granted -> appViewModel.updateConsent(type, granted) },
                        onDeleteLocalData = {
                            appViewModel.deleteAllLocalData {
                                navController.navigate(Routes.WELCOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.OFFLINE_SYNC) {
                    OfflineSyncStatusScreen(
                        summary = syncSummary,
                        isFirebaseConfigured = appViewModel.isFirebaseConfigured,
                        isBusy = isBusy,
                        onSyncNow = { appViewModel.triggerSyncNow() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.MODEL_INFO) {
                    ModelInfoScreen(
                        modelInfo = scannerState.modelInfo,
                        onReinitialize = { scannerViewModel.initializeEngine() },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
