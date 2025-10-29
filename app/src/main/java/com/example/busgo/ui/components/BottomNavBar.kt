package com.example.busgo.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.example.busgo.R
import com.example.busgo.navigation.Route

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == Route.Home.route,
            onClick = { onNavigate(Route.Home.route) },
            icon = { Icon(painterResource(R.drawable.ic_home), contentDescription = "Home") },
            label = { Text("Home") }
        )

        NavigationBarItem(
            selected = currentRoute == Route.Ticket.route,
            onClick = { onNavigate(Route.Ticket.route) },
            icon = { Icon(painterResource(R.drawable.ic_ticket), contentDescription = "Tickets") },
            label = { Text("Tickets") }
        )

        NavigationBarItem(
            selected = currentRoute == Route.Profile.route,
            onClick = { onNavigate(Route.Profile.route) },
            icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile") },
            label = { Text("Profile") }
        )
    }
}
