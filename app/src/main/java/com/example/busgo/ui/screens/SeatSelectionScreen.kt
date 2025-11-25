package com.example.busgo.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.busgo.R // Ensure you have a steering wheel icon or use text
import com.example.busgo.model.Bus
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeatSelectionScreen(
    navController: NavController,
    busId: String
) {
    val context = LocalContext.current
    var bus by remember { mutableStateOf<Bus?>(null) }
    var loading by remember { mutableStateOf(true) }
    var bookedSeats by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedSeats by remember { mutableStateOf<List<String>>(emptyList()) }

    // 🔹 Load bus data (Just reading, no writing)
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
        } finally {
            loading = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Select Seats", fontWeight = FontWeight.Bold) })
        },
        bottomBar = {
            // Bottom Summary Section
            Surface(
                shadowElevation = 12.dp,
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Seats:", color = Color.Gray, fontSize = 14.sp)
                            Text(
                                if (selectedSeats.isEmpty()) "-" else selectedSeats.joinToString(", "),
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Amount:", color = Color.Gray, fontSize = 14.sp)
                            val price = bus?.price ?: 0
                            Text(
                                "KES ${selectedSeats.size * price}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color(0xFFD32F2F) // Red color like image
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            // 🟢 CRITICAL FIX: DO NOT BOOK HERE.
                            // Just navigate to next screen with seat numbers.
                            val selectedString = selectedSeats.joinToString(",")
                            navController.navigate("passengerDetails/$busId/$selectedString")
                        },
                        enabled = selectedSeats.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                    ) {
                        Text("Continue")
                    }
                }
            }
        }
    ) { padding ->
        if (loading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (bus != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Color(0xFFF5F5F5)) // Light grey background
                    .padding(16.dp)
            ) {

                // --- LEGEND ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LegendItem(color = Color.White, text = "Available", hasBorder = true)
                    LegendItem(color = Color(0xFF8BC34A), text = "Selected") // Light Green
                    LegendItem(color = Color.Gray, text = "Booked")
                }

                Spacer(Modifier.height(24.dp))

                // --- BUS LAYOUT CARD ---
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        // Driver Icon (Top Right)
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.TopEnd
                        ) {
                            // You can use a drawable or a vector icon here
                            Icon(
                                painter = painterResource(id = R.drawable.ic_steering_wheel), // Make sure you have this icon or use a default
                                contentDescription = "Driver",
                                modifier = Modifier.size(40.dp),
                                tint = Color.Black
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        // Seat Grid
                        val totalSeats = bus!!.totalSeats
                        // We generate a list that includes "AISLE" markers
                        val layoutList = generateBusLayout(totalSeats)

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(5), // 2 Seats + 1 Aisle + 2 Seats
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(layoutList) { item ->
                                if (item == "AISLE") {
                                    Spacer(modifier = Modifier.width(40.dp))
                                } else {
                                    val seatNum = item
                                    val isBooked = bookedSeats.contains(seatNum)
                                    val isSelected = selectedSeats.contains(seatNum)

                                    SeatItem(
                                        seatNumber = seatNum,
                                        status = when {
                                            isBooked -> SeatStatus.BOOKED
                                            isSelected -> SeatStatus.SELECTED
                                            else -> SeatStatus.AVAILABLE
                                        },
                                        onClick = {
                                            if (!isBooked) {
                                                selectedSeats = if (isSelected) {
                                                    selectedSeats - seatNum
                                                } else {
                                                    selectedSeats + seatNum
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- ENUMS & HELPERS ---

enum class SeatStatus { AVAILABLE, SELECTED, BOOKED }

@Composable
fun SeatItem(seatNumber: String, status: SeatStatus, onClick: () -> Unit) {
    val backgroundColor = when (status) {
        SeatStatus.AVAILABLE -> Color.White
        SeatStatus.SELECTED -> Color(0xFF8BC34A) // Green
        SeatStatus.BOOKED -> Color.Gray
    }

    val borderColor = if (status == SeatStatus.AVAILABLE) Color.LightGray else Color.Transparent
    val textColor = if (status == SeatStatus.AVAILABLE) Color.Black else Color.White

    Box(
        modifier = Modifier
            .height(50.dp)
            .width(40.dp)
            .border(
                width = if (status == SeatStatus.AVAILABLE) 1.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
            )
            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
            .background(backgroundColor)
            .clickable(enabled = status != SeatStatus.BOOKED) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // Little visual detail for the "armrest" or seat shape
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = seatNumber,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

@Composable
fun LegendItem(color: Color, text: String, hasBorder: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .border(if(hasBorder) 1.dp else 0.dp, Color.Gray, RoundedCornerShape(4.dp))
                .background(color, RoundedCornerShape(4.dp))
        )
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 12.sp, color = Color.Gray)
    }
}

// Generates list: ["1A", "1B", "AISLE", "1C", "1D", "2A"...]
fun generateBusLayout(totalSeats: Int): List<String> {
    val layout = mutableListOf<String>()
    val rows = (totalSeats / 4) + (if (totalSeats % 4 != 0) 1 else 0)

    for (i in 1..rows) {
        layout.add("${i}A")
        layout.add("${i}B")
        layout.add("AISLE") // Empty space column
        layout.add("${i}C")
        layout.add("${i}D")
    }
    return layout
}