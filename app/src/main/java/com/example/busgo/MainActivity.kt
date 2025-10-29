package com.example.busgo

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.busgo.navigation.Route
import com.example.busgo.ui.model.Ticket
import com.example.busgo.ui.screens.*
import com.example.busgo.ui.theme.BusGoTheme
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.google.firebase.FirebaseApp
import com.example.busgo.data.AuthManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Initialize Firebase
        FirebaseApp.initializeApp(this)

        setContent {
            BusGoApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusGoApp() {
    val navController = rememberNavController()

    // ✅ Determine start screen based on login state
    val startDestination = if (AuthManager.currentUser != null) {
        Route.Home.route
    } else {
        Route.Onboarding.route
    }

    BusGoTheme {
        Scaffold { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding)
            ) {

                // 🚀 Onboarding
                composable(Route.Onboarding.route) {
                    SystemBarColor(Color(0xFF4FC3F7))
                    OnboardingScreen(
                        onContinue = { navController.navigate(Route.Login.route) }
                    )
                }

                // 🔐 Login
                composable(Route.Login.route) {
                    SystemBarColor(MaterialTheme.colorScheme.primary)
                    LoginScreen(
                        onLoginClick = { navController.navigate(Route.Home.route) },
                        onSignUpClick = { navController.navigate(Route.Signup.route) },
                        onGoogleClick = { /* TODO */ },
                        onForgotPasswordClick = { /* TODO */ }
                    )
                }

                // 📝 Sign Up
                composable(Route.Signup.route) {
                    SystemBarColor(MaterialTheme.colorScheme.primary)
                    SignUpScreen(
                        onSignUpClick = { navController.navigate(Route.Home.route) },
                        onLoginClick = { navController.popBackStack(Route.Login.route, false) },
                        onGoogleClick = { /* TODO */ }
                    )
                }

                // 🏠 Home
                composable(Route.Home.route) {
                    SystemBarColor(Color(0xFF00695C))
                    HomeScreen(
                        navController = navController,
                        onSearchClick = { navController.navigate(Route.Results.route) }
                    )
                }

                // 🔍 Search flow
                composable(Route.Search.route) {
                    SystemBarColor(MaterialTheme.colorScheme.primary)
                    SearchScreen(onFindBuses = { navController.navigate(Route.Results.route) })
                }

                composable(Route.Results.route) {
                    SystemBarColor(MaterialTheme.colorScheme.primary)
                    ResultsScreen(onChooseBus = { navController.navigate(Route.Seat.route) })
                }

                composable(Route.Seat.route) {
                    SystemBarColor(MaterialTheme.colorScheme.primary)
                    SeatSelectionScreen(onSeatsConfirmed = {
                        navController.navigate(Route.PickupMap.route)
                    })
                }

                composable(Route.PickupMap.route) {
                    SystemBarColor(MaterialTheme.colorScheme.primary)
                    PickupMapScreen(onPickupChosen = {
                        navController.navigate(Route.Checkout.route)
                    })
                }

                composable(Route.Checkout.route) {
                    SystemBarColor(MaterialTheme.colorScheme.primary)
                    CheckoutScreen(onPaymentSuccess = {
                        navController.navigate(Route.Ticket.route)
                    })
                }

                // 🎟️ Tickets
                composable(Route.Ticket.route) {
                    SystemBarColor(MaterialTheme.colorScheme.primary)
                    val tickets = listOf(
                        Ticket("Easy Coach", "2025-09-20", "09:00 AM", "A12", "$20"),
                        Ticket("Mash Poa", "2025-09-21", "01:30 PM", "B10", "$25"),
                        Ticket("Super Metro", "2025-09-22", "10:00 AM", "C03", "$18")
                    )
                    TicketsScreen(
                        navController = navController,
                        tickets = tickets,
                        onTicketClick = { ticket ->
                            val route = "${Route.TicketDetails.route}/" +
                                    "${Uri.encode(ticket.title)}/${Uri.encode(ticket.date)}/${Uri.encode(ticket.time)}/${Uri.encode(ticket.seat)}/${Uri.encode(ticket.price)}"
                            navController.navigate(route)
                        }
                    )
                }

                // 📄 Ticket Details
                composable(
                    route = "${Route.TicketDetails.route}/{title}/{date}/{time}/{seat}/{price}",
                    arguments = listOf(
                        navArgument("title") { type = NavType.StringType },
                        navArgument("date") { type = NavType.StringType },
                        navArgument("time") { type = NavType.StringType },
                        navArgument("seat") { type = NavType.StringType },
                        navArgument("price") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    TicketDetailsScreen(
                        title = backStackEntry.arguments?.getString("title") ?: "",
                        date = backStackEntry.arguments?.getString("date") ?: "",
                        time = backStackEntry.arguments?.getString("time") ?: "",
                        seat = backStackEntry.arguments?.getString("seat") ?: "",
                        price = backStackEntry.arguments?.getString("price") ?: "",
                        onBack = { navController.popBackStack() }
                    )
                }

                // 👤 Profile
                composable(Route.Profile.route) {
                    SystemBarColor(MaterialTheme.colorScheme.surface)
                    ProfileScreen(navController = navController)
                }

                // ⚙️ Settings
                composable(Route.Settings.route) {
                    SystemBarColor(MaterialTheme.colorScheme.surface)
                    SettingsScreen(
                        navController = navController,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

/**
 * 🔹 Helper composable to set system bar colors dynamically
 */
@Composable
fun SystemBarColor(color: Color) {
    val systemUiController = rememberSystemUiController()
    SideEffect {
        systemUiController.setStatusBarColor(color = color, darkIcons = false)
        systemUiController.setNavigationBarColor(color = color, darkIcons = false)
    }
}
