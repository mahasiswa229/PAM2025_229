package com.example.iklink.data.model

data class User(
    val uid: String = "",          // UID dari Firebase Auth [cite: 115]
    val email: String = "",
    val role: String = "",         // "PATIENT" atau "STAFF"
    val fullName: String = "",
    val phoneNumber: String = ""
)