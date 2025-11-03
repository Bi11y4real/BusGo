package com.example.busgo.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.location.Geocoder
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

@SuppressLint("MissingPermission")
@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PickupMapScreen(
    navHostController: NavHostController,
    onPickupChosen: (LatLng) -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val locationPermission = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    var selectedLocation by remember { mutableStateOf<LatLng?>(null) }
    var addressText by remember { mutableStateOf("Tap on the map to select a pickup point") }
    var isGeocoding by remember { mutableStateOf(false) }

    val mapProperties = MapProperties(
        isMyLocationEnabled = locationPermission.status == PermissionStatus.Granted
    )
    val mapUiSettings = MapUiSettings(zoomControlsEnabled = true)

    val markerState = rememberMarkerState()

    // 🔹 Request permission on launch
    LaunchedEffect(Unit) {
        if (locationPermission.status != PermissionStatus.Granted) {
            locationPermission.launchPermissionRequest()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Choose Pickup Location") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 🔹 Map display
            GoogleMap(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                properties = mapProperties,
                uiSettings = mapUiSettings,
                onMapClick = { latLng ->
                    selectedLocation = latLng
                    markerState.position = latLng

                    coroutineScope.launch {
                        isGeocoding = true
                        addressText = getAddressFromLatLng(context, latLng)
                        println("PickupMapScreen: geocoded -> $addressText")
                        isGeocoding = false
                    }
                }
            ) {
                selectedLocation?.let {
                    Marker(
                        state = markerState,
                        title = "Pickup Point"
                    )
                }
            }

            // 🔹 Loading indicator while geocoding
            if (isGeocoding) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // 🔹 Address display
            Text(
                text = addressText,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )

            // 🔹 Confirm button
            Button(
                onClick = {
                    selectedLocation?.let { latLng ->
                        // ✅ Save data to previousBackStackEntry (Home screen)
                        val prev = navHostController.previousBackStackEntry
                        prev?.savedStateHandle?.set("pickup_location_address", addressText)
                        prev?.savedStateHandle?.set("pickup_lat", latLng.latitude)
                        prev?.savedStateHandle?.set("pickup_lng", latLng.longitude)

                        println("PickupMapScreen: Saved pickup_address='$addressText' lat=${latLng.latitude} lng=${latLng.longitude}")

                        // Optional callback
                        onPickupChosen(latLng)

                        // Pop back to Home
                        navHostController.popBackStack()
                    }
                },
                enabled = selectedLocation != null && !isGeocoding,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Confirm Pickup")
            }
        }
    }
}

/** 🔹 Geocoding helper (runs on background thread) */
suspend fun getAddressFromLatLng(context: android.content.Context, latLng: LatLng): String {
    return withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                addresses[0].getAddressLine(0) ?: "Unknown location"
            } else {
                "Unknown location"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            "Unable to get address"
        }
    }
}
