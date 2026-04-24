package com.example.myapplication

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.theme.*
import com.example.myapplication.ui.viewmodel.*
import com.google.firebase.auth.FirebaseAuth

data class NavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val NAV_ITEMS = listOf(
    NavItem("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavItem("map", "Map", Icons.Filled.Map, Icons.Outlined.Map),
    NavItem("itinerary", "AI Plan", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavItem("scanner", "Scanner", Icons.Filled.QrCodeScanner, Icons.Outlined.QrCodeScanner),
    NavItem("passport", "Passport", Icons.Filled.CardTravel, Icons.Outlined.CardTravel),
)

// Top-level routes that show the bottom nav bar
val BOTTOM_NAV_ROUTES = (NAV_ITEMS.map { it.route } + listOf("explore", "calendar")).toSet()

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()

    // Determine start destination based on login state
    val startDestination = if (auth.currentUser != null) "home" else "login"

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route?.substringBefore("/")

    val showBottomBar = currentRoute in BOTTOM_NAV_ROUTES

    Scaffold(
        containerColor = NavyBlue,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = SurfaceDark,
                    tonalElevation = 0.dp
                ) {
                    NAV_ITEMS.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(item.label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Saffron,
                                selectedTextColor = Saffron,
                                indicatorColor = Saffron.copy(alpha = 0.15f),
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // ── Login ────────────────────────────────────────────────
            composable("login") {
                LoginScreen(onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                })
            }

            // ── Home ─────────────────────────────────────────────────
            composable("home") {
                val homeViewModel: HomeViewModel = hiltViewModel()
                val gem by homeViewModel.gemOfTheDay.collectAsState()
                HomeScreen(
                    onNavigateToMap = { navController.navigate("map") },
                    onNavigateToItinerary = { navController.navigate("itinerary") },
                    onNavigateToScanner = { navController.navigate("scanner") },
                    onNavigateToCalendar = { navController.navigate("calendar") },
                    onNavigateToExplore = { navController.navigate("explore") },
                    gemOfTheDay = gem
                )
            }

            // ── Map (Hidden Gems) — bottom nav tab ───────────────────
            composable("map") {
                val mapViewModel: MapViewModel = hiltViewModel()
                val uiState by mapViewModel.uiState.collectAsState()
                MapScreen(
                    uiState = uiState,
                    onNavigateBack = { navController.navigate("home") {
                        popUpTo("home") { inclusive = false }
                    }},
                    onRefresh = { mapViewModel.refreshSites() },
                    onAddToItinerary = { siteName ->
                        val encoded = java.net.URLEncoder.encode(siteName, "UTF-8")
                        navController.navigate("itinerary_place/$encoded")
                    }
                )
            }

            // ── Explore (Discovery feed) ─────────────────────────────
            composable("explore") {
                ExploreScreen(
                    onNavigateToItinerary = { siteName ->
                        val encoded = java.net.URLEncoder.encode(siteName, "UTF-8")
                        navController.navigate("itinerary_place/$encoded")
                    }
                )
            }

            // ── AI Itinerary (plain) ──────────────────────────────────
            composable("itinerary") {
                ItineraryScreen(
                    onNavigateBack = { navController.popBackStack() },
                    prefillLocation = ""
                )
            }

            // ── AI Itinerary (prefilled from map/explore/calendar) ────
            composable(
                route = "itinerary_place/{location}",
                arguments = listOf(navArgument("location") { type = NavType.StringType; defaultValue = "" })
            ) { back ->
                val raw = back.arguments?.getString("location") ?: ""
                val decoded = try { java.net.URLDecoder.decode(raw, "UTF-8") } catch (e: Exception) { raw }
                ItineraryScreen(
                    onNavigateBack = { navController.popBackStack() },
                    prefillLocation = decoded
                )
            }

            // ── Scanner ───────────────────────────────────────────────
            composable("scanner") {
                ScannerScreen(onNavigateBack = { navController.popBackStack() })
            }

            // ── Heritage Passport ─────────────────────────────────────
            composable("passport") {
                PassportScreen(onSignOut = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                })
            }

            // ── Cultural Calendar ─────────────────────────────────────
            composable("calendar") {
                CulturalCalendarScreen(
                    onGenerateItinerary = { location ->
                        val encoded = java.net.URLEncoder.encode(location, "UTF-8")
                        navController.navigate("itinerary_place/$encoded")
                    }
                )
            }
        }
    }
}
