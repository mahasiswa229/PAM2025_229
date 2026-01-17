package com.example.iklink.data.model

data class Appointment(
    val id: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val date: String = "",      // Tanggal janji temu
    val notes: String = "",     // Keluhan singkat (opsional)
    val status: String = "PENDING" // Default: PENDING
)