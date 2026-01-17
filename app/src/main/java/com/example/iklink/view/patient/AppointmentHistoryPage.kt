package com.example.iklink.view.patient

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.iklink.viewmodel.PatientViewModel
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

@Composable
fun AppointmentHistoryPage(viewModel: PatientViewModel = viewModel()) {
    val appointments by viewModel.appointments
    val currentUserId = Firebase.auth.currentUser?.uid
    val myAppointments = appointments.filter { it.patientId == currentUserId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Riwayat Janji Temu",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (myAppointments.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Belum ada janji temu.")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(myAppointments) { appt ->
                    AppointmentItem(appt = appt, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun AppointmentItem(
    appt: com.example.iklink.data.model.Appointment,
    viewModel: PatientViewModel
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var editedNotes by remember { mutableStateOf(appt.notes) }

    // Sinkronkan state lokal jika data di database berubah
    LaunchedEffect(appt.notes) {
        editedNotes = appt.notes
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = appt.doctorName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                // Label Status Berwarna
                val statusColor = when (appt.status) {
                    "CONFIRMED" -> Color(0xFF2E7D32)
                    "REJECTED" -> Color.Red
                    else -> Color(0xFFE65100) // PENDING
                }

                Text(
                    text = appt.status,
                    color = statusColor,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Tanggal: ${appt.date}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Keluhan: ${appt.notes}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

            // Tombol Aksi (Hanya jika PENDING)
            if (appt.status == "PENDING") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Batalkan")
                    }

                    TextButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit")
                    }
                }
            }
        }
    }

    // Dialog Edit
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Update Keluhan") },
            text = {
                OutlinedTextField(
                    value = editedNotes,
                    onValueChange = { editedNotes = it },
                    label = { Text("Keluhan Baru") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateAppointmentNotes(appt.id, editedNotes) { success, error ->
                        if (success) showEditDialog = false
                        else Toast.makeText(context, "Error: $error", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Batal") } }
        )
    }

    // Dialog Konfirmasi Batal
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Batalkan Janji?") },
            text = { Text("Apakah Anda yakin ingin membatalkan janji temu ini?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cancelAppointment(appt.id) { success, error ->
                            if (success) showDeleteConfirm = false
                            else Toast.makeText(context, "Error: $error", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Ya, Batal") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Tidak") } }
        )
    }
}