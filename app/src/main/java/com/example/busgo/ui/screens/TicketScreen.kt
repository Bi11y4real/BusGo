

package com.example.busgo.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.busgo.ui.model.Ticket

// Dummy data model for a Ticket
data class Ticket(
    val id: String,
    val busName: String,
    val date: String,
    val time: String,
    val seat: String,
    val price: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketsScreen(
    tickets: List<Ticket>,
    onTicketClick: (Ticket) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Tickets") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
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
