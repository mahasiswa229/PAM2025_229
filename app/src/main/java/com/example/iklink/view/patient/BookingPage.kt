package com.example.iklink.view.patient

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.iklink.data.model.Appointment
import com.example.iklink.viewmodel.PatientViewModel
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun BookingPage(
    doctorId: String,
    doctorName: String,
    viewModel: PatientViewModel = viewModel(),
    onSuccess: () -> Unit
) {
    val context = LocalContext.current
    val currentUser = Firebase.auth.currentUser

    // State untuk data dokter dan form
    val doctors by viewModel.doctors
    val selectedDoctor = doctors.find { it.id == doctorId }

    var dateText by remember { mutableStateOf("") }
    var timeText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val calendar = Calendar.getInstance()

    // 1. Inisialisasi TimePickerDialog (Simpel 24 Jam)
    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            timeText = String.format("%02d:%02d", hour, minute)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true // Menggunakan format 24 jam agar simpel
    )

    // 2. Inisialisasi DatePickerDialog
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            val selCal = Calendar.getInstance().apply { set(year, month, day) }
            dateText = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(selCal.time)

            // Setelah tanggal dipilih, langsung munculkan jam
            timePickerDialog.show()
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).apply {
        datePicker.minDate = System.currentTimeMillis() // Tidak bisa pilih hari kemarin
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Buat Janji Temu", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Dokter: $doctorName", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // Info Jadwal Dokter (Data dari AddDoctorPage)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Jadwal Praktik:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(text = selectedDoctor?.schedule ?: "Jadwal belum diatur", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Input Jadwal (Klik memicu DatePicker -> TimePicker)
        OutlinedTextField(
            value = if (dateText.isEmpty()) "" else "$dateText | Jam: $timeText",
            onValueChange = {},
            label = { Text("Pilih Tanggal & Jam") },
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { datePickerDialog.show() },
            enabled = false,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.Black,
                disabledBorderColor = Color.Gray,
                disabledLabelColor = Color.DarkGray
            ),
            trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Keluhan (Opsional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                if (dateText.isNotEmpty() && timeText.isNotEmpty()) {
                    val appointment = Appointment(
                        patientId = currentUser?.uid ?: "",
                        patientName = currentUser?.displayName ?: "Pasien",
                        doctorId = doctorId,
                        doctorName = doctorName,
                        date = "$dateText ($timeText)", // Disimpan dalam format rapi
                        notes = notes,
                        status = "PENDING"
                    )

                    viewModel.createAppointment(appointment) { success, error ->
                        if (success) {
                            Toast.makeText(context, "Permintaan dikirim!", Toast.LENGTH_SHORT).show()
                            onSuccess()
                        } else {
                            Toast.makeText(context, "Gagal: $error", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(context, "Harap pilih jadwal lengkap", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Konfirmasi Janji Temu")
        }
    }
}