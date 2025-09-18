package com.example.busgo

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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.busgo.navigation.Route
import com.example.busgo.ui.screens.*
import com.example.busgo.ui.theme.BusGoTheme
import com.google.accompanist.systemuicontroller.rememberSystemUiController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BusGoApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusGoApp() {
    val navController = rememberNavController()

    BusGoTheme {
        Scaffold { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Route.Onboarding.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Route.Onboarding.route) {
                    SystemBarColor(color = Color(0xFF4FC3F7)) // Light blue for onboarding
                    OnboardingScreen(onContinue = { navController.navigate(Route.Login.route) })
                }
                composable(Route.Login.route) {
                    SystemBarColor(color = MaterialTheme.colorScheme.primary)
                    LoginScreen(
                        onLoginClick = { navController.navigate(Route.Home.route) },
                        onSignUpClick = { navController.navigate(Route.Signup.route) },
                        onGoogleClick = { /* TODO: Google sign-in */ },
                        onForgotPasswordClick = { /* TODO: Forgot Password */ }
                    )
                }
                composable(Route.Signup.route) {
                    SystemBarColor(color = MaterialTheme.colorScheme.primary)
                    SignUpScreen(
                        onSignUpClick = { navController.navigate(Route.Home.route) },
                        onLoginClick = { navController.popBackStack(Route.Login.route, false) },
                        onGoogleClick = { /* TODO: Google sign-in */ }
                    )
                }
                composable(Route.Home.route) {
                    SystemBarColor(color = Color(0xFF00695C)) // Teal-green for Home
                    HomeScreen(
                        onSearchClick = { navController.navigate(Route.Results.route) },
                        onProfileClick = { navController.navigate(Route.Search.route) }
                    )
                }
                composable(Route.Search.route) {
                    SystemBarColor(color = MaterialTheme.colorScheme.primary)
                    SearchScreen(
                        onFindBuses = { navController.navigate(Route.Results.route) }
                    )
                }
                composable(Route.Results.route) {
                    SystemBarColor(color = MaterialTheme.colorScheme.primary)
                    ResultsScreen(
                        onChooseBus = { navController.navigate(Route.Seat.route) }
                    )
                }
                composable(Route.Seat.route) {
                    SystemBarColor(color = MaterialTheme.colorScheme.primary)
                    SeatSelectionScreen(
                        onSeatsConfirmed = { navController.navigate(Route.PickupMap.route) }
                    )
                }
                composable(Route.PickupMap.route) {
                    SystemBarColor(color = MaterialTheme.colorScheme.primary)
                    PickupMapScreen(
                        onPickupChosen = { navController.navigate(Route.Checkout.route) }
                    )
                }
                composable(Route.Checkout.route) {
                    SystemBarColor(color = MaterialTheme.colorScheme.primary)
                    CheckoutScreen(
                        onPaymentSuccess = { navController.navigate(Route.Ticket.route) }
                    )
                }
                composable(Route.Ticket.route) {
                    SystemBarColor(color = MaterialTheme.colorScheme.primary)
                    TicketScreen(
                        onDone = { navController.popBackStack(Route.Search.route, inclusive = false) }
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
        systemUiController.setStatusBarColor(
            color = color,
            darkIcons = false
        )
        systemUiController.setNavigationBarColor(
            color = color,
            darkIcons = false
        )
    }
}
