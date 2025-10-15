package com.example.busgo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketDetailsScreen(
    title: String,
    date: String,
    time: String,
    seat: String,
    price: String,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ticket Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Bus: $title", style = MaterialTheme.typography.bodyLarge)
            Text(text = "Date: $date", style = MaterialTheme.typography.bodyLarge)
            Text(text = "Time: $time", style = MaterialTheme.typography.bodyLarge)
            Text(text = "Seat: $seat", style = MaterialTheme.typography.bodyLarge)
            Text(text = "Price: $price", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
