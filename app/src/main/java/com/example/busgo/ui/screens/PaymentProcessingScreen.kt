package com.example.busgo.ui.screens

import android.net.Uri
import android.util.Log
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
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import com.google.firebase.auth.FirebaseAuth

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

    // ⚠️ MAKE SURE THIS URL IS CORRECT AND ACTIVE IN NGROK TERMINAL
    val BASE_URL = "https://b70bd6048e74.ngrok-free.app"

    var timeLeft by remember { mutableStateOf(60) }
    var statusMessage by remember { mutableStateOf("Initiating STK Push...") }
    var checkoutRequestId by remember { mutableStateOf<String?>(null) }
    var listenerRegistration by remember { mutableStateOf<ListenerRegistration?>(null) }

    // Control flag to kill timer immediately upon response
    var paymentFinished by remember { mutableStateOf(false) }

    // 1. Timer Logic
    LaunchedEffect(Unit) {
        while (timeLeft > 0 && !paymentFinished) {
            delay(1000L)
            timeLeft--
        }

        if (timeLeft == 0 && !paymentFinished) {
            Log.e("PaymentProcessing", "❌ Timer expired. Navigating to failure.")
            listenerRegistration?.remove()
            val reason = Uri.encode("Timeout - Transaction took too long")
            navController.navigate("paymentFailed/$reason") {
                popUpTo("paymentProcessing/$busId/$seats/$name/$phone") { inclusive = true }
            }
        }
    }

    // 2. Initiate Payment
    LaunchedEffect(Unit) {
        try {
            Log.d("PaymentProcessing", "🚀 Fetching bus details for $busId...")
            val snapshot = firestore.collection("buses").document(busId).get().await()
            val price = snapshot.getDouble("price") ?: 0.0
            val totalFare = price * selectedSeats.size
            val sanitizedPhone = if (phone.startsWith("0")) phone.replaceFirst("0", "254") else phone

            Log.d("PaymentProcessing", "📡 Sending request to Node Server: $sanitizedPhone for $totalFare")

            // Call Helper
            val reqId = initiateMpesaPayment(BASE_URL, sanitizedPhone, totalFare, busId, selectedSeats)

            if (reqId != null) {
                Log.d("PaymentProcessing", "✅ Request ID received: $reqId. Waiting for callback...")
                checkoutRequestId = reqId
                statusMessage = "Check your phone. Enter M-Pesa PIN."
            } else {
                Log.e("PaymentProcessing", "❌ Failed to get Request ID (Node returned null)")
                paymentFinished = true
                val reason = Uri.encode("Could not initiate payment (Server Error)")
                navController.navigate("paymentFailed/$reason") {
                    popUpTo("paymentProcessing/$busId/$seats/$name/$phone") { inclusive = true }
                }
            }
        } catch (e: Exception) {
            Log.e("PaymentProcessing", "❌ CRITICAL ERROR: ${e.message}", e)
            paymentFinished = true
            val reason = Uri.encode(e.message ?: "Unknown Error")
            navController.navigate("paymentFailed/$reason") {
                popUpTo("paymentProcessing/$busId/$seats/$name/$phone") { inclusive = true }
            }
        }
    }

    // 3. Listen for Callback in Firestore
    LaunchedEffect(checkoutRequestId) {
        if (checkoutRequestId != null) {
            Log.d("PaymentProcessing", "👂 STARTING LISTENER for doc: transactions/$checkoutRequestId")

            val docRef = firestore.collection("transactions").document(checkoutRequestId!!)

            listenerRegistration = docRef.addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.e("PaymentProcessing", "❌ Firestore Listen Failed: ${e.message}")
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    Log.d("PaymentProcessing", "📩 SNAPSHOT RECEIVED: ${snapshot.data}")

                    val resultCode = snapshot.getLong("resultCode")?.toInt()
                    val resultDesc = snapshot.getString("resultDesc") ?: "Unknown Error"

                    if (resultCode != null) {
                        Log.d("PaymentProcessing", "🏁 Result Code Found: $resultCode")

                        // Stop everything
                        listenerRegistration?.remove()
                        paymentFinished = true

                        if (resultCode == 0) {
                            Log.d("PaymentProcessing", "✅ SUCCESS! Booking ticket now...")
                            saveBookingAndNavigate(navController, firestore, busId, seats, name, phone, selectedSeats)
                        } else {
                            Log.w("PaymentProcessing", "⚠️ FAILED: $resultDesc")
                            val safeReason = Uri.encode(resultDesc)
                            navController.navigate("paymentFailed/$safeReason") {
                                popUpTo("paymentProcessing/$busId/$seats/$name/$phone") { inclusive = true }
                            }
                        }
                    } else {
                        Log.d("PaymentProcessing", "⏳ Document exists but 'resultCode' is missing yet.")
                    }
                } else {
                    Log.d("PaymentProcessing", "⏳ Document does not exist yet (Normal while waiting).")
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { listenerRegistration?.remove() }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Filled.Payment, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(80.dp))
            Spacer(Modifier.height(16.dp))
            Text(text = "Time remaining: $timeLeft s", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
            Text(statusMessage, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator()
        }
    }
}

// --- HELPER FUNCTIONS ---

fun saveBookingAndNavigate(
    navController: NavController,
    firestore: FirebaseFirestore,
    busId: String,
    seats: String,
    name: String,
    phone: String,
    selectedSeats: List<String>
) {
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
    val bookingData = hashMapOf(
        "userId" to userId,
        "busId" to busId,
        "name" to name,
        "phone" to phone,
        "seats" to selectedSeats,
        "amount" to 0,
        "timestamp" to System.currentTimeMillis()
    )

    firestore.collection("bookings").add(bookingData)
        .addOnSuccessListener { documentReference ->

            val bookingId = documentReference.id // This is the ID we need!

            val busRef = firestore.collection("buses").document(busId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(busRef)
                val currentBooked = snapshot.get("bookedSeats") as? List<String> ?: emptyList()
                val updated = (currentBooked + selectedSeats).distinct()
                transaction.update(busRef, "bookedSeats", updated)
            }.addOnSuccessListener {
                Log.d("PaymentProcessing", "🎟️ Booking saved. ID: $bookingId")

                // 🟢 CHANGE 2: Pass bookingId instead of busId
                navController.navigate("paymentSuccess/$bookingId") {
                    popUpTo("paymentProcessing/$busId/$seats/$name/$phone") { inclusive = true }
                }
            }.addOnFailureListener { e ->
                Log.e("PaymentProcessing", "❌ Failed to update bus seats: ${e.message}")
            }
        }
        .addOnFailureListener { e ->
            Log.e("PaymentProcessing", "❌ Failed to add booking: ${e.message}")
        }
}

suspend fun initiateMpesaPayment(
    baseUrl: String,
    phoneNumber: String,
    amount: Double,
    busId: String,
    seats: List<String>
): String? {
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
            Log.d("PaymentProcessing", "🌍 Server Response ($responseCode): $responseText")

            if (responseCode in 200..299) {
                val jsonResponse = JSONObject(responseText)
                // Extract CheckoutRequestID
                val id = jsonResponse.optString("CheckoutRequestID", null)
                Log.d("PaymentProcessing", "🔑 Extracted ID: $id")
                id
            } else {
                Log.e("PaymentProcessing", "❌ Server Error: $responseText")
                null
            }
        } catch (e: Exception) {
            Log.e("PaymentProcessing", "❌ Network Error: ${e.message}", e)
            null
        }
    }
}