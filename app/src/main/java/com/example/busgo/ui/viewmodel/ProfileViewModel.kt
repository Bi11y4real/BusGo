package com.example.busgo.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class ProfileViewModel : ViewModel() {
    var userName = mutableStateOf("Keith Austine")
    var userEmail = mutableStateOf("keith@example.com")
    var profilePicUrl = mutableStateOf("https://i.pravatar.cc/150?img=3")

    fun updateProfile(name: String, email: String) {
        userName.value = name
        userEmail.value = email
    }
}
