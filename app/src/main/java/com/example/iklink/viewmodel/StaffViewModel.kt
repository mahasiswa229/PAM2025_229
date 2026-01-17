package com.example.iklink.viewmodel

import androidx.compose.runtime.State // Tambahkan impor ini
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.iklink.data.model.Appointment
import com.example.iklink.data.model.Doctor
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class StaffViewModel : ViewModel() {
    private val db = Firebase.firestore

    // Menggunakan State dari Compose agar UI otomatis update (REQ-S01)
    private val _appointments = mutableStateOf<List<Appointment>>(emptyList())
    val appointments: State<List<Appointment>> = _appointments

    init {
        fetchAppointments()
    }

    private fun fetchAppointments() {
        // Mendengarkan perubahan data janji temu secara real-time (REQ-S01)
        db.collection("appointments").addSnapshotListener { value, _ ->
            if (value != null) {
                _appointments.value = value.toObjects(Appointment::class.java)
            }
        }
    }

    // Mengubah status janji temu menjadi CONFIRMED atau REJECTED (REQ-S04) [cite: 244]
    fun updateAppointmentStatus(id: String, newStatus: String, onResult: (Boolean) -> Unit) {
        db.collection("appointments").document(id)
            .update("status", newStatus)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun addDoctor(doctor: Doctor, onResult: (Boolean, String?) -> Unit) {
        val docRef = db.collection("doctors").document()
        val newDoctor = doctor.copy(id = docRef.id)

        docRef.set(newDoctor)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { onResult(false, it.message) }
    }
}