package com.example.iklink.data.model

data class Doctor(
    val id: String = "",           // ID unik dokumen Firestore
    val name: String = "",         // Nama Dokter [cite: 212]
    val specialization: String = "",// Spesialisasi (contoh: Umum, Gigi) [cite: 212]
    val schedule: String = ""      // Jam Praktik
)