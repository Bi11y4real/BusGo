package com.example.busgo.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Observer
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.busgo.navigation.Route
import com.example.busgo.ui.components.BottomNavBar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

// Data model updated to use URL string
data class RecentBooking(
    val id: String,
    val date: String,
    val route: String,
    val time: String,
    val imageUrl: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    onSearchClick: () -> Unit
) {
    val context = LocalContext.current

    // --- Form State ---
    var from by rememberSaveable { mutableStateOf("") }
    var to by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf("") }

    // --- Pickup State ---
    var pickup by rememberSaveable { mutableStateOf("") }
    var pickupLat by rememberSaveable { mutableStateOf<Double?>(null) }
    var pickupLng by rememberSaveable { mutableStateOf<Double?>(null) }

    // --- Dropdown State ---
    val kenyanTowns = listOf("Nairobi", "Mombasa", "Nakuru", "Kisumu", "Eldoret", "Thika", "Malindi", "Kitale", "Garissa", "Kakamega", "Nyeri", "Naivasha")
    var expandedFrom by remember { mutableStateOf(false) }
    var expandedTo by remember { mutableStateOf(false) }

    // --- Date Picker State ---
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    // --- Recent Bookings State ---
    var recentBookings by remember { mutableStateOf<List<RecentBooking>>(emptyList()) }
    var isLoadingHistory by remember { mutableStateOf(true) }

    // 🔹 1. Fetch Recent Bookings
    LaunchedEffect(Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            try {
                val db = FirebaseFirestore.getInstance()
                val snapshot = db.collection("bookings")
                    .whereEqualTo("userId", user.uid)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(5)
                    .get()
                    .await()

                val list = mutableListOf<RecentBooking>()
                for (doc in snapshot.documents) {
                    val busId = doc.getString("busId") ?: continue
                    val busDoc = db.collection("buses").document(busId).get().await()

                    val routeStr = "${busDoc.getString("from")} - ${busDoc.getString("to")}"
                    val dateStr = busDoc.getString("date") ?: ""
                    val timeStr = busDoc.getString("departureTime") ?: ""

                    // Fetch Image URL from Firestore
                    val imageUrl = busDoc.getString("imageUrl") ?: ""

                    list.add(RecentBooking(doc.id, dateStr, routeStr, timeStr, imageUrl))
                }
                recentBookings = list
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoadingHistory = false
            }
        } else {
            isLoadingHistory = false
        }
    }

    // 🔹 2. Handle Pickup Data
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

    // 🔹 3. Date Picker Dialog
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        date = formatter.format(Date(millis))
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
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
                // --- Header (Removed Profile Icon) ---
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Start, // Align to start
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("BookMyBus", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }

                Spacer(Modifier.height(16.dp))

                // --- FROM Dropdown ---
                ExposedDropdownMenuBox(
                    expanded = expandedFrom,
                    onExpandedChange = { expandedFrom = !expandedFrom },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = from,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("From") },
                        trailingIcon = {
                            Icon(if (expandedFrom) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null)
                        },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expandedFrom,
                        onDismissRequest = { expandedFrom = false }
                    ) {
                        kenyanTowns.forEach { town ->
                            DropdownMenuItem(
                                text = { Text(town) },
                                onClick = {
                                    from = town
                                    expandedFrom = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // --- TO Dropdown ---
                ExposedDropdownMenuBox(
                    expanded = expandedTo,
                    onExpandedChange = { expandedTo = !expandedTo },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = to,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("To") },
                        trailingIcon = {
                            Icon(if (expandedTo) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null)
                        },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expandedTo,
                        onDismissRequest = { expandedTo = false }
                    ) {
                        kenyanTowns.forEach { town ->
                            DropdownMenuItem(
                                text = { Text(town) },
                                onClick = {
                                    to = town
                                    expandedTo = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // --- Pickup Point ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    OutlinedTextField(
                        value = if (pickup.isNotEmpty()) pickup else "Tap to select pickup point",
                        onValueChange = {},
                        label = { Text("Pickup Point") },
                        readOnly = true,
                        enabled = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                navController.navigate("${Route.PickupMap.route}?from=${Uri.encode(from)}&to=${Uri.encode(to)}")
                            }
                    )
                }

                Spacer(Modifier.height(8.dp))

                // --- Date Picker ---
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = {},
                        readOnly = true,
                        enabled = true,
                        label = { Text("Date") },
                        trailingIcon = { Icon(Icons.Filled.CalendarToday, null) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showDatePicker = true }
                    )
                }

                Spacer(Modifier.height(24.dp))

                // --- Search Button ---
                Button(
                    onClick = {
                        if (from.isNotEmpty() && to.isNotEmpty() && date.isNotEmpty()) {
                            val route = "searchResults?from=${Uri.encode(from)}&to=${Uri.encode(to)}" +
                                    "&pickupLat=${pickupLat ?: ""}&pickupLng=${pickupLng ?: ""}" +
                                    "&date=${Uri.encode(date)}&passengers=1"
                            navController.navigate(route)
                        } else {
                            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00695C))
                ) {
                    Text("Search")
                }

                Spacer(Modifier.height(24.dp))

                // --- Recent Bookings Header ---
                Text("Recent Bookings", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(12.dp))
            }

            // --- Recent Bookings List ---
            if (isLoadingHistory) {
                item {
                    Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (recentBookings.isEmpty()) {
                item {
                    Text("No recent bookings found.", color = Color.Gray, modifier = Modifier.padding(8.dp))
                }
            } else {
                items(recentBookings) { booking ->
                    RecentBookingItem(booking)
                }
            }
        }
    }
}

@Composable
fun RecentBookingItem(booking: RecentBooking) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 🟢 Updated to use Coil AsyncImage
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(booking.imageUrl.ifBlank { "https://via.placeholder.com/150" }) // Fallback
                .crossfade(true)
                .build(),
            contentDescription = "Bus Image",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(70.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.LightGray)
        )

        Spacer(Modifier.width(12.dp))

        Column {
            Text(
                text = booking.route,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${booking.date} • ${booking.time}",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}