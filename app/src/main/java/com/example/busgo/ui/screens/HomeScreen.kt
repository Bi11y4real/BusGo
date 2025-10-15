package com.example.busgo.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.busgo.R

data class Booking(val date: String, val route: String, val time: String, val imageRes: Int)

@Composable
fun HomeScreen(
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    onTicketClick: () -> Unit
) {
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    var pickup by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var passengers by remember { mutableStateOf(1) }

    val recentBookings = listOf(
        Booking("01-02-2025", "Nairobi - Nakuru", "12:00 PM - 4:00 PM", R.drawable.ic_busgo_logo),
        Booking("05-12-2024", "Nairobi - Mombasa", "8:00 AM - 2:00 PM", R.drawable.ic_busgo_logo)
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(painterResource(R.drawable.ic_home), contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onTicketClick,
                    icon = { Icon(painterResource(R.drawable.ic_ticket), contentDescription = "Tickets") },
                    label = { Text("Tickets") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onProfileClick,
                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            item {
                // Top bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("BookMyBus", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onProfileClick) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Input fields
                OutlinedTextField(value = from, onValueChange = { from = it }, label = { Text("From") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = to, onValueChange = { to = it }, label = { Text("To") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = pickup, onValueChange = { pickup = it }, label = { Text("Pickup Point (Optional)") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date") }, modifier = Modifier.fillMaxWidth())

                Spacer(Modifier.height(16.dp))

                // Passengers selector
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Number of Passengers", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(16.dp))
                    IconButton(onClick = { if (passengers > 1) passengers-- }) {
                        Text("-", fontSize = 20.sp)
                    }
                    Text(passengers.toString(), fontSize = 18.sp, modifier = Modifier.padding(horizontal = 8.dp))
                    IconButton(onClick = { passengers++ }) {
                        Text("+", fontSize = 20.sp)
                    }
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = onSearchClick,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00695C))
                ) {
                    Text("Search")
                }

                Spacer(Modifier.height(24.dp))

                Text("Recent Bookings", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
            }

            // Recent bookings list
            items(recentBookings) { booking ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = booking.imageRes),
                        contentDescription = null,
                        modifier = Modifier.size(70.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(booking.date, fontSize = 14.sp, color = Color.Gray)
                        Text(booking.route, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text(booking.time, fontSize = 14.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}
