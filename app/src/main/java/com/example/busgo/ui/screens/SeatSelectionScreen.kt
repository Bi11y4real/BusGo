package com.example.busgo.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.busgo.data.BusRepository
import com.example.busgo.model.Bus
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeatSelectionScreen(
    navController: NavController,
    busId: String
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var bus by remember { mutableStateOf<Bus?>(null) }
    var loading by remember { mutableStateOf(true) }
    var bookedSeats by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedSeats by remember { mutableStateOf<List<String>>(emptyList()) }

    // 🔹 Load bus data from Firestore
    LaunchedEffect(busId) {
        try {
            val snapshot = FirebaseFirestore.getInstance()
                .collection("buses")
                .document(busId)
                .get()
                .await()

            val busData = snapshot.toObject(Bus::class.java)
            bus = busData
            bookedSeats = busData?.bookedSeats ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to load bus info", Toast.LENGTH_SHORT).show()
        } finally {
            loading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Select Seats") })
        },
        bottomBar = {
            if (selectedSeats.isNotEmpty()) {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            val success = BusRepository.bookSeats(busId, selectedSeats)
                            if (success) {
                                Toast.makeText(
                                    context,
                                    "✅ Seats booked successfully!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                // Go to passenger details screen or back
                                val selected = selectedSeats.joinToString(",")
                                navController.navigate("passengerDetails/$busId/$selected")
                            } else {
                                Toast.makeText(
                                    context,
                                    "❌ Booking failed. Please try again.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text("Continue (${selectedSeats.size} seats selected)")
                }
            }
        }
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

            bus == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Bus not found")
            }

            else -> {
                val totalSeats = bus!!.totalSeats
                val seatLabels = generateSeatLabels(totalSeats)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(12.dp)
                ) {
                    Text(
                        "${bus!!.from} → ${bus!!.to}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Departure: ${bus!!.departureTime}")
                    Spacer(modifier = Modifier.height(16.dp))

                    // 🪑 Seat grid
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(seatLabels) { seat ->
                            val isBooked = bookedSeats.contains(seat)
                            val isSelected = selectedSeats.contains(seat)
                            val backgroundColor = when {
                                isBooked -> Color.Gray
                                isSelected -> Color(0xFF4CAF50)
                                else -> Color.LightGray
                            }

                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(backgroundColor, shape = MaterialTheme.shapes.small)
                                    .clickable(enabled = !isBooked) {
                                        selectedSeats = if (isSelected) {
                                            selectedSeats - seat
                                        } else {
                                            selectedSeats + seat
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    seat,
                                    color = if (isBooked) Color.White else Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Helper to generate seat labels like 1A, 1B, ... */
fun generateSeatLabels(totalSeats: Int): List<String> {
    val labels = mutableListOf<String>()
    val letters = listOf("A", "B", "C", "D")
    for (row in 1..(totalSeats / 4 + 1)) {
        for (col in letters) {
            val seatNum = "${row}${col}"
            labels.add(seatNum)
            if (labels.size >= totalSeats) return labels
        }
    }
    return labels
}
