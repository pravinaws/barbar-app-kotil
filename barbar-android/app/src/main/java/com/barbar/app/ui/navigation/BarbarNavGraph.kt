package com.barbar.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.barbar.app.ui.screens.*
import com.barbar.app.ui.theme.BarbarSkyBlue
import com.barbar.app.ui.theme.BarbarSurface
import com.barbar.app.ui.theme.BarbarTextMuted
import com.barbar.app.viewmodel.BarbarViewModel

@Composable
fun BarbarApp(viewModel: BarbarViewModel) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val customerTabRoutes = setOf("tab_home", "tab_at_home", "tab_at_salon", "tab_profile")
    val partnerTabRoutes = setOf("partner_dashboard", "partner_bookings", "partner_tally", "partner_schedule", "partner_store")

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (currentRoute in customerTabRoutes) {
                NavigationBar(containerColor = BarbarSurface, tonalElevation = 4.dp) {
                    val items = listOf(
                        Triple("tab_home", "Home", Icons.Default.Home),
                        Triple("tab_at_home", "At Home", Icons.Default.ContentCut),
                        Triple("tab_at_salon", "Salons", Icons.Default.Storefront),
                        Triple("tab_profile", "Profile", Icons.Default.Person)
                    )
                    items.forEach { (route, label, icon) ->
                        val selected = currentRoute == route
                        val disabled = !state.isServiceable && (route == "tab_at_home" || route == "tab_at_salon")
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != route) {
                                    navController.navigate(route) {
                                        popUpTo("tab_home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BarbarSkyBlue,
                                selectedTextColor = BarbarSkyBlue,
                                unselectedIconColor = if (disabled) Color.LightGray else BarbarTextMuted,
                                unselectedTextColor = if (disabled) Color.LightGray else BarbarTextMuted,
                                indicatorColor = Color.Transparent
                            )
                        )
                    }
                }
            } else if (currentRoute in partnerTabRoutes || currentRoute == "partner_billing") {
                val isExpired = state.salonDaysRemaining <= 0
                NavigationBar(containerColor = BarbarSurface, tonalElevation = 4.dp) {
                    val partnerItems = listOf(
                        Triple("partner_dashboard", "Dashboard", Icons.Default.Dashboard),
                        Triple("partner_bookings", "Bookings", Icons.Default.EventNote),
                        Triple("partner_tally", "Daily Tally", Icons.Default.ContentCut),
                        Triple("partner_store", "Catalog", Icons.Default.Inventory2),
                        Triple("partner_billing", "Renew", Icons.Default.CreditCard)
                    )
                    partnerItems.forEach { (route, label, icon) ->
                        val tabEnabled = !isExpired || route == "partner_billing"
                        NavigationBarItem(
                            selected = currentRoute == route,
                            enabled = tabEnabled,
                            onClick = {
                                if (tabEnabled && currentRoute != route) {
                                    navController.navigate(route) {
                                        popUpTo("partner_dashboard") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BarbarSkyBlue,
                                selectedTextColor = BarbarSkyBlue,
                                unselectedIconColor = if (tabEnabled) BarbarTextMuted else Color.LightGray,
                                unselectedTextColor = if (tabEnabled) BarbarTextMuted else Color.LightGray,
                                indicatorColor = Color.Transparent
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = "splash"
            ) {
                composable("splash") {
                    SplashScreen(
                        onFinished = {
                            val nextDest = when {
                                !state.isLoggedIn -> "login"
                                state.userRole == "SALON_OWNER" && state.salonDaysRemaining <= 0 -> "partner_billing"
                                state.userRole == "SALON_OWNER" -> "partner_dashboard"
                                else -> "tab_home"
                            }
                            navController.navigate(nextDest) {
                                popUpTo("splash") { inclusive = true }
                            }
                        }
                    )
                }

                composable("login") {
                    LoginScreen(
                        viewModel = viewModel,
                        onAuthenticated = { role ->
                            val dest = if (role == "SALON_OWNER") "partner_dashboard" else "tab_home"
                            navController.navigate(dest) {
                                popUpTo("login") { inclusive = true }
                            }
                        },
                        onOpenLegal = { slug -> navController.navigate("legal/$slug") }
                    )
                }

                // --- SALON PARTNER ROUTES ---
                composable("partner_dashboard") {
                    SalonDashboardScreen(
                        state = state,
                        viewModel = viewModel,
                        onOpenBookings = { navController.navigate("partner_bookings") },
                        onOpenSchedule = { navController.navigate("partner_schedule") },
                        onOpenStore = { navController.navigate("partner_store") },
                        onOpenTally = { navController.navigate("partner_tally") },
                        onOpenBilling = { navController.navigate("partner_billing") },
                        onLogout = {
                            navController.navigate("login") { popUpTo(0) { inclusive = true } }
                        }
                    )
                }
                composable("partner_billing") {
                    SalonRenewalScreen(
                        state = state,
                        viewModel = viewModel,
                        onRenewed = {
                            navController.navigate("partner_dashboard") {
                                popUpTo("partner_billing") { inclusive = true }
                            }
                        },
                        onLogout = {
                            navController.navigate("login") { popUpTo(0) { inclusive = true } }
                        }
                    )
                }
                composable("partner_tally") {
                    SalonTallyScreen(state = state, viewModel = viewModel, onBack = { navController.popBackStack() })
                }
                composable("partner_bookings") { SalonBookingsScreen(state = state, viewModel = viewModel) }
                composable("partner_leads") { SalonC2bLeadsScreen(state = state, viewModel = viewModel) }
                composable("partner_schedule") { SalonScheduleScreen(state = state, viewModel = viewModel) }
                composable("partner_store") { SalonStoreScreen(state = state, viewModel = viewModel) }

                // --- CUSTOMER C2B CUSTOM REQUESTS ---
                composable("customer_c2b") {
                    CustomerC2bScreen(
                        state = state,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onBooked = {
                            navController.navigate("bookings") {
                                popUpTo("customer_c2b") { inclusive = true }
                            }
                        }
                    )
                }

                composable("tab_home") {
                    HomeScreen(
                        state = state,
                        onOpenLocation = { navController.navigate("location") },
                        onOpenCart = { navController.navigate("cart") },
                        onOpenAtHome = { navController.navigate("tab_at_home") },
                        onOpenAtSalon = { navController.navigate("tab_at_salon") },
                        onOpenMembership = { navController.navigate("membership") }
                    )
                }

                composable("tab_at_home") {
                    AtHomeScreen(
                        state = state,
                        viewModel = viewModel,
                        onOpenCart = { navController.navigate("cart") },
                        onSwitchLocation = { navController.navigate("location") }
                    )
                }

                composable("tab_at_salon") {
                    AtSalonScreen(
                        state = state,
                        viewModel = viewModel,
                        onOpenCart = { navController.navigate("cart") },
                        onSwitchLocation = { navController.navigate("location") }
                    )
                }

                composable("tab_profile") {
                    ProfileScreen(
                        state = state,
                        onNavigate = { route -> navController.navigate(route) },
                        onLogout = {
                            viewModel.logout {
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                composable("location") {
                    SelectLocationScreen(
                        state = state,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("cart") {
                    CartScreen(
                        state = state,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onBookingConfirmed = {
                            navController.navigate("bookings") {
                                popUpTo("cart") { inclusive = true }
                            }
                        }
                    )
                }

                composable("bookings") {
                    BookingsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onCancelBooking = { viewModel.cancelBooking(it) },
                        onUploadSelfiePhotos = { id, uris -> viewModel.uploadHaircutSelfie(id, uris) }
                    )
                }

                composable("edit_profile") {
                    EditProfileScreen(
                        state = state,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onDeleteClick = { navController.navigate("delete_account") }
                    )
                }

                composable("notifications") {
                    NotificationsScreen(state = state, onBack = { navController.popBackStack() })
                }

                composable("settings") {
                    SettingsScreen(state = state, viewModel = viewModel, onBack = { navController.popBackStack() })
                }

                composable("membership") {
                    MembershipScreen(state = state, viewModel = viewModel, onBack = { navController.popBackStack() })
                }

                composable("refer_earn") {
                    ReferEarnScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSimulateReferral = { viewModel.claimReferralBonus() }
                    )
                }

                composable("support_tickets") {
                    SupportTicketsScreen(state = state, viewModel = viewModel, onBack = { navController.popBackStack() })
                }

                composable("safety_emergency") {
                    SafetyEmergencyScreen(state = state, viewModel = viewModel, onBack = { navController.popBackStack() })
                }

                composable("delete_account") {
                    DeleteAccountScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onDeleted = {
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable(
                    route = "legal/{slug}",
                    arguments = listOf(navArgument("slug") { type = NavType.StringType })
                ) { backStackEntry ->
                    val slug = backStackEntry.arguments?.getString("slug") ?: "about-us"
                    LegalScreen(slug = slug, onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
