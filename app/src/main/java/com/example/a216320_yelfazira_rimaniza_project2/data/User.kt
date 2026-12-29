package com.example.a216320_yelfazira_rimaniza_project2.data

enum class UserRole { USER, VENDOR }

data class FoodUser(
    val id: String,
    val name: String,
    val email: String,
    // Passwords are handled only by Firebase Authentication and are never stored here.
    val password: String = "",
    val role: UserRole,
    val businessName: String = "",
    val ssmNumber: String = ""
)
