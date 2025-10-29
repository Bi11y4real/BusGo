package com.example.busgo.navigation

sealed class Route(val route: String) {
    object Onboarding : Route("onboarding")
    object Login : Route("login")
    object Signup : Route("signup")
    object Home : Route("home")
    object TicketDetails : Route("ticketDetails")

    object Profile : Route("profile")

    object Settings : Route("settings")

    object Search : Route("search")
    object Results : Route("results")
    object Seat : Route("seat")
    object PickupMap : Route("pickup_map")
    object Checkout : Route("checkout")
    object Ticket : Route("ticket")
}