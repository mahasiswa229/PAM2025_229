package com.example.iklink.view.staff

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.* // Mengimpor getValue dan setValue secara otomatis
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.iklink.viewmodel.StaffViewModel

@Composable
fun ManageAppointmentPage(viewModel: StaffViewModel = viewModel()) {
    // Delegasi 'by' memerlukan import androidx.compose.runtime.getValue
    val appointments by viewModel.appointments

    // Memfilter permintaan dengan status PENDING sesuai REQ-S03 [cite: 243]
    val pendingRequests = appointments.filter { it.status == "PENDING" }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Daftar Permintaan Janji Temu", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(pendingRequests) { request ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Pasien: ${request.patientName}", style = MaterialTheme.typography.titleMedium)
                        Text("Dokter: ${request.doctorName}")
                        Text("Tanggal: ${request.date}")

                        // Menampilkan catatan keluhan jika ada
                        if (request.notes.isNotEmpty()) {
                            Text("Keluhan: ${request.notes}", style = MaterialTheme.typography.bodySmall)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            // Aksi penolakan janji temu sesuai flowchart [cite: 386]
                            TextButton(onClick = {
                                viewModel.updateAppointmentStatus(request.id, "REJECTED") {}
                            }) {
                                Text("Tolak", color = Color.Red)
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Aksi konfirmasi janji temu sesuai flowchart [cite: 389]
                            Button(onClick = {
                                viewModel.updateAppointmentStatus(request.id, "CONFIRMED") {}
                            }) {
                                Text("Konfirmasi")
                            }
                        }
                    }
                }
            }
        }
    }
}