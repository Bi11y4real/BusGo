package com.example.busgo.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.busgo.data.BusRepository
import com.example.busgo.model.Bus
import androidx.navigation.NavController


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    from: String,
    to: String,
    pickupLat: Double?,
    pickupLng: Double?,
    date: String,
    passengers: Int,
    navController: NavController
) {
    var busList by remember { mutableStateOf<List<Bus>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val context = LocalContext.current

    // ✅ Load available buses using pickup coordinates
    LaunchedEffect(from, to, pickupLat, pickupLng, date, passengers) {
        try {
            // Updated to include pickupLat & pickupLng
            busList = BusRepository.searchBuses(from, to, pickupLat, pickupLng, date, passengers)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error loading buses", Toast.LENGTH_SHORT).show()
        } finally {
            loading = false
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Available Buses") }) }
    ) { padding ->
        when {
            loading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            busList.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No buses found for this route.")
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // --- Trip Summary Header ---
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🚌 $from → $to",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        val pickupText = if (pickupLat != null && pickupLng != null)
                            "Pickup: (${pickupLat.format(5)}, ${pickupLng.format(5)})"
                        else "Pickup: Not selected"

                        Text(
                            text = "$pickupText | Date: $date | Passengers: $passengers",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                    }
                }

                // --- Bus List ---
                items(busList) { bus ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clickable { navController.navigate("seatSelection/${bus.id}") }
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(bus.busCompany, style = MaterialTheme.typography.titleMedium)
                            Text("${bus.from} → ${bus.to}")
                            Text("Departure: ${bus.departureTime}")
                            Text("Seats left: ${bus.availableSeats}")
                            Text("Price: ${bus.price} KES")
                        }
                    }
                }
            }
        }
    }
}

/** Helper: Format Double nicely */
private fun Double.format(decimals: Int) = "%.${decimals}f".format(this)
