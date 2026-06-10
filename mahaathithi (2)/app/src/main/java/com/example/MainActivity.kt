package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.MahaBlue
import com.example.ui.theme.MahaOrange
import com.example.ui.viewmodel.MahaViewModel
import androidx.compose.ui.platform.testTag
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.AccountCircle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MahaAthithiNavigationApp()
            }
        }
    }
}

@Composable
fun MahaAthithiNavigationApp() {
    val navController = rememberNavController()
    val viewModel: MahaViewModel = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Verify if bottom nav matches requirements (Dashboard, Search, Profile)
    val showBottomBar = currentRoute in listOf("dashboard", "search", "profile")

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MahaBlue,
                    contentColor = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.testTag("app_bottom_bar")
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "dashboard",
                        onClick = {
                            if (currentRoute != "dashboard") {
                                navController.navigate("dashboard") {
                                    popUpTo("dashboard") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                        label = { Text("Dashboard") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MahaBlue,
                            unselectedIconColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f),
                            selectedTextColor = MahaOrange,
                            unselectedTextColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f),
                            indicatorColor = MahaOrange
                        ),
                        modifier = Modifier.testTag("bottom_tab_dashboard")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "search",
                        onClick = {
                            if (currentRoute != "search") {
                                navController.navigate("search") {
                                    popUpTo("dashboard") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        label = { Text("Search") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MahaBlue,
                            unselectedIconColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f),
                            selectedTextColor = MahaOrange,
                            unselectedTextColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f),
                            indicatorColor = MahaOrange
                        ),
                        modifier = Modifier.testTag("bottom_tab_search")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "profile",
                        onClick = {
                            if (currentRoute != "profile") {
                                navController.navigate("profile") {
                                    popUpTo("dashboard") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile") },
                        label = { Text("Profile") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MahaBlue,
                            unselectedIconColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f),
                            selectedTextColor = MahaOrange,
                            unselectedTextColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f),
                            indicatorColor = MahaOrange
                        ),
                        modifier = Modifier.testTag("bottom_tab_profile")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("splash") {
                SplashScreen(
                    viewModel = viewModel,
                    onNavigateToLogin = {
                        navController.navigate("login") {
                            popUpTo("splash") { inclusive = true }
                        }
                    },
                    onNavigateToDashboard = {
                        navController.navigate("dashboard") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                )
            }

            composable("login") {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {
                        navController.navigate("dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }

            composable("dashboard") {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToSearch = { navController.navigate("search") },
                    onNavigateToQueue = { navController.navigate("offline_queue") },
                    onNavigateToProfile = { navController.navigate("profile") }
                )
            }

            composable("search") {
                SearchStakeholderScreen(
                    viewModel = viewModel,
                    onNavigateToDetails = { id ->
                        navController.navigate("details/$id")
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = "details/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) {
                StakeholderDetailsScreen(
                    viewModel = viewModel,
                    onNavigateToOtp = { navController.navigate("phone_verify") },
                    onNavigateToPhoto = { navController.navigate("photo_capture") },
                    onNavigateToVideo = { navController.navigate("video_capture") },
                    onNavigateToDocs = { navController.navigate("document_upload") },
                    onNavigateToFacilities = { navController.navigate("nearby_facilities") },
                    onNavigateToReview = { navController.navigate("review_submit") },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("phone_verify") {
                PhoneVerificationScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("photo_capture") {
                PhotoCaptureScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("video_capture") {
                VideoCaptureScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("document_upload") {
                DocumentUploadScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("nearby_facilities") {
                NearbyFacilitiesScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("review_submit") {
                ReviewSubmitScreen(
                    viewModel = viewModel,
                    onBackToHome = {
                        navController.navigate("dashboard") {
                            popUpTo("dashboard") { inclusive = false }
                        }
                    },
                    onBackToForm = { navController.popBackStack() }
                )
            }

            composable("offline_queue") {
                OfflineQueueScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("profile") {
                ProfileScreen(
                    viewModel = viewModel,
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo("dashboard") { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
