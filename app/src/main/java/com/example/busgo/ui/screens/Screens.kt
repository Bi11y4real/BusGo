package com.example.busgo.ui.screens


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun SearchScreen(onFindBuses: () -> Unit) {
    CenteredColumn(title = "Search Buses", button = "Find buses", onClick = onFindBuses)
}


@Composable
fun ResultsScreen(onChooseBus: () -> Unit) {
    CenteredColumn(title = "Results", button = "Choose this bus", onClick = onChooseBus)
}


@Composable
fun SeatSelectionScreen(onSeatsConfirmed: () -> Unit) {
    CenteredColumn(title = "Seat Selection", button = "Confirm seats", onClick = onSeatsConfirmed)
}


@Composable
fun PickupMapScreen(onPickupChosen: () -> Unit) {
    CenteredColumn(title = "Pickup Point (Map)", button = "Confirm pickup", onClick = onPickupChosen)
}


@Composable
fun CheckoutScreen(onPaymentSuccess: () -> Unit) {
    CenteredColumn(title = "Checkout & Payment", button = "Pay now", onClick = onPaymentSuccess)
}


@Composable
fun TicketScreen(onDone: () -> Unit) {
    CenteredColumn(title = "Ticket (QR)", button = "Done", onClick = onDone)
}


@Composable
private fun CenteredColumn(title: String, button: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        Button(onClick = onClick, modifier = Modifier.padding(top = 16.dp)) {
            Text(text = button)
        }
    }
}