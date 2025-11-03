package com.example.busgo.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    navController: NavController,
    busId: String,
    seats: String,
    name: String,
    phone: String
) {
    val context = LocalContext.current
    val firestore = FirebaseFirestore.getInstance()
    val coroutineScope = rememberCoroutineScope()

    var loading by remember { mutableStateOf(false) }
    var totalFare by remember { mutableStateOf(0.0) }
    val selectedSeats = seats.split(",")

    // 🔹 Load bus price for total fare
    LaunchedEffect(busId) {
        try {
            val snapshot = firestore.collection("buses").document(busId).get().await()
            val price = snapshot.getDouble("price") ?: 0.0
            totalFare = price * selectedSeats.size
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to load bus info", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Payment") })
        },
        bottomBar = {
            Button(
                onClick = {
                    coroutineScope.launch {
                        loading = true
                        try {
                            // Simulate payment delay
                            kotlinx.coroutines.delay(2000)

                            // ---- Payment Successful ----
                            // 1️⃣ Add booking record
                            val bookingData = hashMapOf(
                                "busId" to busId,
                                "name" to name,
                                "phone" to phone,
                                "seats" to selectedSeats,
                                "amount" to totalFare,
                                "timestamp" to System.currentTimeMillis()
                            )

                            firestore.collection("bookings").add(bookingData).await()

                            // 2️⃣ Update bus bookedSeats
                            val busRef = firestore.collection("buses").document(busId)
                            firestore.runTransaction { transaction ->
                                val snapshot = transaction.get(busRef)
                                val currentBooked = snapshot.get("bookedSeats") as? List<String> ?: emptyList()
                                val updated = (currentBooked + selectedSeats).distinct()
                                transaction.update(busRef, "bookedSeats", updated)
                            }.await()

                            Toast.makeText(context, "✅ Payment successful!", Toast.LENGTH_SHORT).show()
                            navController.navigate("bookingSuccess/$busId")
                        } catch (e: Exception) {
                            e.printStackTrace()
                            Toast.makeText(context, "❌ Payment failed", Toast.LENGTH_SHORT).show()
                        } finally {
                            loading = false
                        }
                    }
                },
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                if (loading) CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                else Text("Pay ${"%.0f".format(totalFare)} KES")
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
            Text("Amount: ${"%.0f".format(totalFare)} KES", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Press pay to simulate M-Pesa or card payment.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
