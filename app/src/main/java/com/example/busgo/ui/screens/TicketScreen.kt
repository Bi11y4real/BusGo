package com.example.busgo.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.busgo.navigation.Route
import com.example.busgo.ui.components.BottomNavBar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

data class TicketItem(
    val bookingId: String,
    val company: String,
    val route: String,
    val date: String,
    val time: String,
    val seats: String,
    val timestamp: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketsScreen(navController: NavController) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Upcoming, 1 = Past
    var upcomingTickets by remember { mutableStateOf<List<TicketItem>>(emptyList()) }
    var pastTickets by remember { mutableStateOf<List<TicketItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val db = FirebaseFirestore.getInstance()
            val auth = FirebaseAuth.getInstance()
            val currentUser = auth.currentUser

            // 1. Check if user is logged in
            if (currentUser == null) {
                Log.e("TicketsScreen", "User is NOT logged in.")
                errorMessage = "Please log in to view tickets."
                isLoading = false
                return@LaunchedEffect
            }

            val currentUserId = currentUser.uid
            Log.d("TicketsScreen", "🔍 Fetching tickets for User ID: $currentUserId")

            // 2. QUERY BY USER ID (Matches the "userId" field in your JSON dump)
            val bookingsSnapshot = db.collection("bookings")
                .whereEqualTo("userId", currentUserId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()

            Log.d("TicketsScreen", "🎉 Found ${bookingsSnapshot.size()} booking documents")

            val uList = mutableListOf<TicketItem>()
            val pList = mutableListOf<TicketItem>()
            val now = System.currentTimeMillis()

            for (doc in bookingsSnapshot.documents) {
                val busId = doc.getString("busId") ?: continue
                val bookingTime = doc.getLong("timestamp") ?: 0L

                // Handle seats array or string safely
                val seatsRaw = doc.get("seats")
                val seatsStr = if (seatsRaw is List<*>) {
                    seatsRaw.joinToString(", ")
                } else {
                    seatsRaw.toString()
                }

                // 3. Fetch Bus Details
                val busDoc = db.collection("buses").document(busId).get().await()

                val company = busDoc.getString("companyName") ?: "Bus Service"
                val route = "${busDoc.getString("from")} → ${busDoc.getString("to")}"
                val dateStr = busDoc.getString("date") ?: ""
                val timeStr = busDoc.getString("departureTime") ?: ""

                val ticket = TicketItem(
                    bookingId = doc.id,
                    company = company,
                    route = route,
                    date = dateStr,
                    time = timeStr,
                    seats = seatsStr,
                    timestamp = bookingTime
                )

                // 4. Separate Upcoming vs Past
                // Logic: If booked within the last 24 hours, show in Upcoming.
                // (Adjust this logic later to parse the actual Trip Date if needed)
                if (bookingTime > now - (24 * 60 * 60 * 1000)) {
                    uList.add(ticket)
                } else {
                    pList.add(ticket)
                }
            }
            upcomingTickets = uList
            pastTickets = pList

        } catch (e: Exception) {
            Log.e("TicketsScreen", "❌ Error fetching tickets", e)

            if (e.message?.contains("index") == true) {
                errorMessage = "System requires initialization. Check Logcat."
                Log.e("TicketsScreen", "⚠️ MISSING INDEX! Click the link in the Logcat error above.")
            } else {
                errorMessage = "Failed to load tickets."
            }
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("My Tickets", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            BottomNavBar(
                currentRoute = Route.Ticket.route,
                onNavigate = { route ->
                    if (route != Route.Ticket.route) navController.navigate(route)
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Upcoming") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Past") })
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (errorMessage != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
                }
            } else {
                val listToShow = if (selectedTab == 0) upcomingTickets else pastTickets

                if (listToShow.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            if (selectedTab == 0) "No upcoming trips" else "No past trips",
                            color = Color.Gray
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(listToShow) { ticket ->
                            TicketItemCard(ticket) {
                                navController.navigate("${Route.TicketDetails.route}/${ticket.bookingId}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TicketItemCard(ticket: TicketItem, onClick: () -> Unit) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Confirmed", color = Color(0xFF00695C), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(ticket.company, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(ticket.route, fontSize = 14.sp)
                Text("${ticket.date} • ${ticket.time}", fontSize = 12.sp, color = Color.Gray)

                if(ticket.seats.isNotEmpty()) {
                    Text("Seats: ${ticket.seats}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }

                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onClick, shape = RoundedCornerShape(50)) {
                    Text("View Ticket")
                }
            }
        }
    }
}