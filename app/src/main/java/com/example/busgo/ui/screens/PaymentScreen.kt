package com.example.busgo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    navController: NavController,
    busId: String,
    seats: String,
    name: String,
    phone: String
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Payment") }) },
        bottomBar = {
            Button(
                onClick = {
                    // 🟢 Navigate to processing screen instead of starting payment here
                    navController.navigate("paymentProcessing/$busId/$seats/$name/$phone")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Pay Now")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Confirm Payment", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Passenger: $name")
            Text("Phone: $phone")
            Text("Seats: $seats")
            Spacer(modifier = Modifier.height(16.dp))
            Text("Press pay to continue to M-Pesa payment.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
