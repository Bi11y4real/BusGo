package com.example.busgo.model

data class Bus(
    val id: String = "",
    val from: String = "",
    val to: String = "",
    val date: String = "",
    val busCompany: String = "",
    val departureTime: String = "",
    val arrivalTime: String = "",
    val price: Int = 0,
    val availableSeats: Int = 0,
    val totalSeats: Int = 0,
    val routeStops: List<String> = emptyList(),
    val routePolyline: String? = null,
    val bookedSeats: List<String> = emptyList(),
    val imageUrl: String = ""
)
