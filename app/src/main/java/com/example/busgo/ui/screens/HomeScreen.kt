package com.example.busgo.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.busgo.R
import com.example.busgo.navigation.Route
import com.example.busgo.ui.components.BottomNavBar
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.Observer
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import android.net.Uri


data class Booking(val date: String, val route: String, val time: String, val imageRes: Int)

@Composable
fun HomeScreen(
    navController: NavHostController,
    onSearchClick: () -> Unit
) {
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    var pickup by rememberSaveable { mutableStateOf("") }
    var pickupLat by rememberSaveable { mutableStateOf<Double?>(null) }
    var pickupLng by rememberSaveable { mutableStateOf<Double?>(null) }
    var date by remember { mutableStateOf("") }
    var passengers by remember { mutableStateOf(1) }
    val context = LocalContext.current

    val recentBookings = remember {
        listOf(
            Booking("01-02-2025", "Nairobi - Nakuru", "12:00 PM - 4:00 PM", R.drawable.ic_busgo_logo),
            Booking("05-12-2024", "Nairobi - Mombasa", "8:00 AM - 2:00 PM", R.drawable.ic_busgo_logo)
        )
    }

    // Observe saved state (from PickupMapScreen)
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val savedStateHandle = currentBackStackEntry?.savedStateHandle

    DisposableEffect(savedStateHandle) {
        val observerAddress = Observer<String> { newAddress ->
            if (!newAddress.isNullOrEmpty()) {
                pickup = newAddress
                savedStateHandle?.remove<String>("pickup_location_address")
            }
        }
        val observerLat = Observer<Double> { newLat -> pickupLat = newLat }
        val observerLng = Observer<Double> { newLng -> pickupLng = newLng }

        savedStateHandle?.getLiveData<String>("pickup_location_address")?.observeForever(observerAddress)
        savedStateHandle?.getLiveData<Double>("pickup_lat")?.observeForever(observerLat)
        savedStateHandle?.getLiveData<Double>("pickup_lng")?.observeForever(observerLng)

        onDispose {
            savedStateHandle?.getLiveData<String>("pickup_location_address")?.removeObserver(observerAddress)
            savedStateHandle?.getLiveData<Double>("pickup_lat")?.removeObserver(observerLat)
            savedStateHandle?.getLiveData<Double>("pickup_lng")?.removeObserver(observerLng)
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                currentRoute = Route.Home.route,
                onNavigate = { route ->
                    if (route != Route.Home.route) {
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
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("BookMyBus", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { navController.navigate(Route.Profile.route) }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                    }
                }

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = from,
                    onValueChange = { from = it },
                    label = { Text("From") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = to,
                    onValueChange = { to = it },
                    label = { Text("To") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                // Pickup point
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(65.dp)
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    OutlinedTextField(
                        value = if (pickup.isNotEmpty()) pickup else "Tap to select pickup point",
                        onValueChange = {},
                        label = { Text("Pickup Point") },
                        readOnly = true,
                        enabled = false,
                        modifier = Modifier.matchParentSize().alpha(0.9f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                navController.navigate(Route.PickupMap.route)
                            }
                    )
                }

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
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
                    onClick = {
                        if (from.isNotEmpty() && to.isNotEmpty() && date.isNotEmpty()) {
                            val route = "searchResults?from=${Uri.encode(from)}&to=${Uri.encode(to)}" +
                                    "&pickupLat=${pickupLat ?: ""}&pickupLng=${pickupLng ?: ""}" +
                                    "&date=${Uri.encode(date)}&passengers=$passengers"
                            navController.navigate(route)
                        } else {
                            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Search")
                }

                Spacer(Modifier.height(24.dp))
                Text("Recent Bookings", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
            }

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
