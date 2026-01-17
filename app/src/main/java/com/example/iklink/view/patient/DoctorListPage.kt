package com.example.iklink.view.patient

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.* // Ini penting untuk 'getValue' dan 'setValue'
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.iklink.viewmodel.PatientViewModel

@Composable
fun DoctorListPage(
    viewModel: PatientViewModel = viewModel(),
    onNavigateToBooking: (String, String) -> Unit
){
    // Delegasi 'by' memerlukan import androidx.compose.runtime.getValue
    val doctors by viewModel.doctors
    var searchQuery by remember { mutableStateOf("") }

    // Filter dokter berdasarkan nama atau spesialisasi (REQ-P02) [cite: 212]
    val filteredDoctors = doctors.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.specialization.contains(searchQuery, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Cari Dokter",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Nama atau Spesialisasi") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Menampilkan hasil pencarian dalam 3 detik sesuai standar performa (REQ-P02) [cite: 313]
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filteredDoctors) { doctor ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = doctor.name, style = MaterialTheme.typography.titleLarge)
                        Text(text = doctor.specialization, color = MaterialTheme.colorScheme.primary)
                        Text(text = "Jadwal: ${doctor.schedule}", style = MaterialTheme.typography.bodyMedium)

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(onClick = { onNavigateToBooking(doctor.id, doctor.name) }) {
                            Text("Buat Janji Temu")
                        }
                    }
                }
            }
        }
    }
}