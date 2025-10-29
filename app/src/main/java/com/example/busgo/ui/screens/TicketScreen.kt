package com.example.busgo.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.busgo.navigation.Route
import com.example.busgo.ui.components.BottomNavBar
import com.example.busgo.ui.model.Ticket

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketsScreen(
    navController: NavHostController,
    tickets: List<Ticket>,
    onTicketClick: (Ticket) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Tickets") }
            )
        },
        bottomBar = {
            BottomNavBar(
                currentRoute = Route.Ticket.route,
                onNavigate = { route ->
                    if (route != Route.Ticket.route) {
                        navController.navigate(route) {
                            popUpTo(Route.Home.route) { inclusive = false }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            items(tickets) { ticket ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clickable { onTicketClick(ticket) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(ticket.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Date: ${ticket.date}  Time: ${ticket.time}")
                        Text("Seat: ${ticket.seat}  Price: ${ticket.price}")
                    }
                }
            }
        }
    }
}
