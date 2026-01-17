package com.example.iklink.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.iklink.data.model.Appointment
import com.example.iklink.data.model.Doctor
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class PatientViewModel : ViewModel() {

    // Inisialisasi Firestore cukup satu kali
    private val db = Firebase.firestore

    // State untuk daftar Dokter
    private val _doctors = mutableStateOf<List<Doctor>>(emptyList())
    val doctors: State<List<Doctor>> = _doctors

    // State untuk daftar Janji Temu (History)
    private val _appointments = mutableStateOf<List<Appointment>>(emptyList())
    val appointments: State<List<Appointment>> = _appointments

    init {
        fetchDoctors()
        fetchAppointments() // Panggil agar data history langsung dimuat
    }

    private fun fetchDoctors() {
        // Mengambil data dokter secara real-time
        db.collection("doctors").addSnapshotListener { value, error ->
            if (error != null) return@addSnapshotListener
            if (value != null) {
                _doctors.value = value.toObjects(Doctor::class.java)
            }
        }
    }

    private fun fetchAppointments() {
        // Mengambil data janji temu secara real-time untuk ditampilkan di history
        db.collection("appointments").addSnapshotListener { value, error ->
            if (error != null) return@addSnapshotListener
            if (value != null) {
                _appointments.value = value.toObjects(Appointment::class.java)
            }
        }
    }

    // Fungsi untuk membuat janji temu baru
    fun createAppointment(appointment: Appointment, onResult: (Boolean, String?) -> Unit) {
        val docRef = db.collection("appointments").document()
        val finalAppointment = appointment.copy(id = docRef.id)

        docRef.set(finalAppointment)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { onResult(false, it.message) }
    }

    // Perbaiki signature fungsi agar menerima lambda dengan 2 parameter
    fun updateAppointmentNotes(
        appointmentId: String,
        newNotes: String,
        onResult: (Boolean, String?) -> Unit // Tambahkan String? untuk pesan error
    ) {
        db.collection("appointments").document(appointmentId)
            .update("notes", newNotes)
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { e ->
                onResult(false, e.message)
            }
    }

    fun cancelAppointment(appointmentId: String, onResult: (Boolean, String?) -> Unit) {
        db.collection("appointments").document(appointmentId)
            .delete()
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.message) }
    }
}