package com.example.busgo.ui.screens

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.busgo.utils.QRCodeGenerator
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.io.OutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketDetailsScreen(
    navController: NavController,
    bookingId: String
) {
    val context = LocalContext.current
    val view = LocalView.current // Needed for screenshot capture
    val firestore = FirebaseFirestore.getInstance()

    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    // We use specific variables to ensure types are handled correctly
    var companyName by remember { mutableStateOf("Loading...") }
    var routeFrom by remember { mutableStateOf("") }
    var routeTo by remember { mutableStateOf("") }
    var ticketDate by remember { mutableStateOf("") }
    var ticketTime by remember { mutableStateOf("") }
    var seatNumbers by remember { mutableStateOf("") }
    var passengerCount by remember { mutableStateOf("1") }
    var totalAmount by remember { mutableStateOf("0") }

    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(bookingId) {
        try {
            // 1. Fetch Booking
            val bookingDoc = firestore.collection("bookings").document(bookingId).get().await()
            if (bookingDoc.exists()) {
                val bData = bookingDoc.data ?: emptyMap()

                // Safely get Booking fields (handle Number vs String)
                ticketDate = bData["date"]?.toString() ?: "N/A" // If saved in booking
                // If date wasn't in booking, we might need to get it from Bus

                val seats = bData["seats"] as? List<*>
                seatNumbers = seats?.joinToString(", ") ?: "N/A"
                passengerCount = (seats?.size ?: 1).toString()

                // Handle Amount (can be Long, Double, or String)
                val rawAmount = bData["amount"]
                totalAmount = rawAmount?.toString() ?: "0"

                // 2. Fetch Bus Details
                val busId = bData["busId"] as? String
                if (busId != null) {
                    val busDoc = firestore.collection("buses").document(busId).get().await()
                    val busData = busDoc.data ?: emptyMap()

                    companyName = busData["companyName"]?.toString() ?: "Bus Service"
                    routeFrom = busData["originName"]?.toString() ?: busData["from"]?.toString() ?: "Unknown"
                    routeTo = busData["destinationName"]?.toString() ?: busData["to"]?.toString() ?: "Unknown"
                    ticketTime = busData["departureTime"]?.toString() ?: "N/A"

                    // If date wasn't in booking, take from bus
                    if (ticketDate == "N/A" || ticketDate.isEmpty()) {
                        ticketDate = busData["departureDate"]?.toString() ?: busData["date"]?.toString() ?: "N/A"
                    }
                }

                // 3. Generate QR
                qrBitmap = QRCodeGenerator.generateQR(bookingId)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            companyName = "Error loading ticket"
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ticket Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background // ✅ Adapts to Dark Mode
    ) { innerPadding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // --- TICKET CARD (Content to be saved) ---
                // We wrap this in a Surface to ensure it captures correctly
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant, // ✅ Dark mode friendly card color
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // QR Code
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap!!.asImageBitmap(),
                                contentDescription = "QR Code",
                                modifier = Modifier
                                    .size(200.dp)
                                    .background(Color.White) // QR always needs white bg to scan
                                    .padding(8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Details
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Ticket Details",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        DetailRow("Bus Company", companyName)
                        DetailRow("Route", "$routeFrom → $routeTo")
                        DetailRow("Date", ticketDate)
                        DetailRow("Time", ticketTime)
                        DetailRow("Seat No", seatNumbers)
                        DetailRow("Passengers", "$passengerCount Person(s)")
                        DetailRow("Total Amount", "KES $totalAmount", isHighlight = true)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // --- Download Button ---
                Button(
                    onClick = {
                        // Capture the specific card or the whole screen
                        captureAndSaveImage(context, view)
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Download Ticket")
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String, isHighlight: Boolean = false) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f) // ✅ Dark mode text
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant // ✅ Dark mode text
        )
    }
}

// --- HELPER: Save Screen as Image ---
fun captureAndSaveImage(context: Context, view: View) {
    try {
        // 1. Create Bitmap from View
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        // Draw background manually because views often have transparent backgrounds
        canvas.drawColor(android.graphics.Color.WHITE)
        view.draw(canvas)

        // 2. Prepare MetaData for Gallery
        val filename = "BusGo_Ticket_${System.currentTimeMillis()}.jpg"
        var fos: OutputStream? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
            }
            val imageUri: Uri? = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            fos = imageUri?.let { context.contentResolver.openOutputStream(it) }
        } else {
            // For older Android versions (needs WRITE_EXTERNAL_STORAGE permission)
            val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val image = java.io.File(imagesDir, filename)
            fos = java.io.FileOutputStream(image)
        }

        // 3. Save
        fos?.use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
            Toast.makeText(context, "Ticket saved to Gallery!", Toast.LENGTH_LONG).show()
        }

    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Failed to save ticket: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}