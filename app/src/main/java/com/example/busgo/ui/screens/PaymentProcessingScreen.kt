package com.example.busgo.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun PaymentProcessingScreen(
    navController: NavController,
    busId: String,
    seats: String,
    name: String,
    phone: String
) {
    val context = LocalContext.current
    val firestore = FirebaseFirestore.getInstance()
    val selectedSeats = seats.split(",")
    val BASE_URL = "https://b9b764a52e21.ngrok-free.app"

    var totalFare by remember { mutableStateOf(0.0) }

    // 🟢 Load bus price and initiate payment safely here
    LaunchedEffect(Unit) {
        try {
            val snapshot = firestore.collection("buses").document(busId).get().await()
            val price = snapshot.getDouble("price") ?: 0.0
            totalFare = price * selectedSeats.size

            val sanitizedPhone = if (phone.startsWith("0")) phone.replaceFirst("0", "254") else phone
            val success = initiateMpesaPayment(BASE_URL, sanitizedPhone, totalFare, busId, selectedSeats)

            if (success) {
                val bookingData = hashMapOf(
                    "busId" to busId,
                    "name" to name,
                    "phone" to phone,
                    "seats" to selectedSeats,
                    "amount" to totalFare,
                    "timestamp" to System.currentTimeMillis()
                )

                firestore.collection("bookings").add(bookingData).await()

                val busRef = firestore.collection("buses").document(busId)
                firestore.runTransaction { transaction ->
                    val snapshotRef = transaction.get(busRef)
                    val currentBooked = snapshotRef.get("bookedSeats") as? List<String> ?: emptyList()
                    val updated = (currentBooked + selectedSeats).distinct()
                    transaction.update(busRef, "bookedSeats", updated)
                }.await()

                Toast.makeText(context, "✅ Payment initiated! Check M-Pesa.", Toast.LENGTH_LONG).show()
                navController.navigate("paymentSuccess/$busId") {
                    popUpTo("paymentProcessing/$busId/$seats/$name/$phone") { inclusive = true }
                }
            } else {
                Toast.makeText(context, "❌ Payment failed.", Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            }
        } catch (e: Exception) {
            Log.e("PaymentProcessing", "Error: ${e.message}", e)
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Payment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("Processing Payment...", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Please wait while we confirm your M-Pesa payment.", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator()
        }
    }
}

// ✅ Safe suspend function (copied from before)
suspend fun initiateMpesaPayment(
    baseUrl: String,
    phoneNumber: String,
    amount: Double,
    busId: String,
    seats: List<String>
): Boolean {
    return withContext(Dispatchers.IO) {
        try {
            val url = URL("$baseUrl/initiateStk")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
            }

            val payload = JSONObject().apply {
                put("phone", phoneNumber)
                put("amount", amount.toInt())
                put("busId", busId)
                put("seats", seats)
            }

            connection.outputStream.use { os ->
                os.write(payload.toString().toByteArray())
            }

            val responseCode = connection.responseCode
            val responseText = connection.inputStream.bufferedReader().use { it.readText() }
            Log.d("PaymentProcessing", "Response Code: $responseCode | Response: $responseText")

            responseCode in 200..299
        } catch (e: Exception) {
            Log.e("PaymentProcessing", "Error initiating M-Pesa: ${e.message}", e)
            false
        }
    }
}
