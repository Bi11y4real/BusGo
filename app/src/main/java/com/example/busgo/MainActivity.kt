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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.busgo.ui.model.Ticket
import com.example.busgo.ui.screens.*
import com.example.busgo.ui.theme.BusGoTheme
import com.google.accompanist.systemuicontroller.rememberSystemUiController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BusGoApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusGoApp() {
    val navController = rememberNavController()

    BusGoTheme {
        val systemUiController = rememberSystemUiController()
        val colorScheme = MaterialTheme.colorScheme

        // ✅ set status/navigation bar colors
        SideEffect {
            systemUiController.setSystemBarsColor(
                color = colorScheme.primary,
                darkIcons = false
            )
        }

        Scaffold { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Route.Onboarding.route,
                modifier = Modifier.padding(innerPadding)
            ) {

                // 🚀 Onboarding Screen
                composable(Route.Onboarding.route) {
                    OnboardingScreen(
                        onContinue = { navController.navigate(Route.Login.route) }
                    )
                }

                // 🔐 Login Screen
                composable(Route.Login.route) {
                    LoginScreen(
                        onLoginClick = { navController.navigate(Route.Home.route) },
                        onSignUpClick = { navController.navigate(Route.Signup.route) },
                        onGoogleClick = { /* TODO: Google Sign-in */ },
                        onForgotPasswordClick = { /* TODO: Forgot Password */ }
                    )
                }

                // 📝 Signup Screen
                composable(Route.Signup.route) {
                    SignUpScreen(
                        onSignUpClick = { navController.navigate(Route.Home.route) },
                        onLoginClick = { navController.popBackStack(Route.Login.route, false) },
                        onGoogleClick = { /* TODO: Google Sign-up */ }
                    )
                }

                // 🏠 Home Screen
                composable(Route.Home.route) {
                    HomeScreen(
                        onSearchClick = { /* TODO: Search screen */ },
                        onProfileClick = { /* TODO: Profile screen */ },
                        onTicketClick = { navController.navigate(Route.Ticket.route) }
                    )
                }

                // 🎟️ Tickets Screen
                composable(Route.Ticket.route) {
                    val tickets = listOf(
                        Ticket("Easy Coach", "2025-09-20", "09:00 AM", "A12", "$20"),
                        Ticket("Mash Poa", "2025-09-21", "01:30 PM", "B10", "$25"),
                        Ticket("Super Metro", "2025-09-22", "10:00 AM", "C03", "$18")
                    )

                    TicketsScreen(
                        tickets = tickets,
                        onTicketClick = { ticket ->
                            val t = Uri.encode(ticket.title)
                            val d = Uri.encode(ticket.date)
                            val ti = Uri.encode(ticket.time)
                            val s = Uri.encode(ticket.seat)
                            val p = Uri.encode(ticket.price)

                            navController.navigate(
                                "${Route.TicketDetails.route}/$t/$d/$ti/$s/$p"
                            )
                        }
                    )
                }

                // 📄 Ticket Details Screen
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
                    val title = backStackEntry.arguments?.getString("title") ?: ""
                    val date = backStackEntry.arguments?.getString("date") ?: ""
                    val time = backStackEntry.arguments?.getString("time") ?: ""
                    val seat = backStackEntry.arguments?.getString("seat") ?: ""
                    val price = backStackEntry.arguments?.getString("price") ?: ""

                    TicketDetailsScreen(
                        title = title,
                        date = date,
                        time = time,
                        seat = seat,
                        price = price,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

// 🧭 Routes
sealed class Route(val route: String) {
    object Onboarding : Route("onboarding")
    object Login : Route("login")
    object Signup : Route("signup")
    object Home : Route("home")
    object Ticket : Route("ticket")
    object TicketDetails : Route("ticketDetails")
}
