package com.example.iklink.view.staff

import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.iklink.data.model.Doctor
import com.example.iklink.viewmodel.StaffViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDoctorPage(viewModel: StaffViewModel = viewModel()) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var spec by remember { mutableStateOf("") }

    // Dropdown States
    val days = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    var startDay by remember { mutableStateOf(days[0]) }
    var endDay by remember { mutableStateOf(days[4]) }
    var expandedStart by remember { mutableStateOf(false) }
    var expandedEnd by remember { mutableStateOf(false) }

    // Time States
    var startTime by remember { mutableStateOf("08:00") }
    var endTime by remember { mutableStateOf("15:00") }

    fun showTimePicker(isStart: Boolean) {
        TimePickerDialog(context, { _, h, m ->
            val formattedTime = String.format("%02d:%02d", h, m)
            if (isStart) startTime = formattedTime else endTime = formattedTime
        }, 8, 0, true).show()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Tambah Dokter Baru", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Lengkap Dokter") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("Spesialisasi") }, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(24.dp))
        Text("Atur Jadwal Praktik", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        // Row untuk Pilih Rentang Hari
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Pilih Hari Mulai
            ExposedDropdownMenuBox(expanded = expandedStart, onExpandedChange = { expandedStart = !expandedStart }, modifier = Modifier.weight(1f)) {
                OutlinedTextField(value = startDay, onValueChange = {}, readOnly = true, label = { Text("Mulai") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStart) }, modifier = Modifier.menuAnchor())
                ExposedDropdownMenu(expanded = expandedStart, onDismissRequest = { expandedStart = false }) {
                    days.forEach { day -> DropdownMenuItem(text = { Text(day) }, onClick = { startDay = day; expandedStart = false }) }
                }
            }
            // Pilih Hari Akhir
            ExposedDropdownMenuBox(expanded = expandedEnd, onExpandedChange = { expandedEnd = !expandedEnd }, modifier = Modifier.weight(1f)) {
                OutlinedTextField(value = endDay, onValueChange = {}, readOnly = true, label = { Text("Sampai") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEnd) }, modifier = Modifier.menuAnchor())
                ExposedDropdownMenu(expanded = expandedEnd, onDismissRequest = { expandedEnd = false }) {
                    days.forEach { day -> DropdownMenuItem(text = { Text(day) }, onClick = { endDay = day; expandedEnd = false }) }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Row untuk Pilih Rentang Jam
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = startTime, onValueChange = {}, label = { Text("Jam Buka") }, readOnly = true, modifier = Modifier.weight(1f).clickable { showTimePicker(true) }, enabled = false, colors = OutlinedTextFieldDefaults.colors(disabledTextColor = Color.Black, disabledBorderColor = Color.Gray))
            OutlinedTextField(value = endTime, onValueChange = {}, label = { Text("Jam Tutup") }, readOnly = true, modifier = Modifier.weight(1f).clickable { showTimePicker(false) }, enabled = false, colors = OutlinedTextFieldDefaults.colors(disabledTextColor = Color.Black, disabledBorderColor = Color.Gray))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (name.isNotEmpty() && spec.isNotEmpty()) {
                    val finalSchedule = "$startDay - $endDay | $startTime - $endTime"
                    val doctor = Doctor(name = name, specialization = spec, schedule = finalSchedule)
                    viewModel.addDoctor(doctor) { success, msg ->
                        if (success) Toast.makeText(context, "Dokter Berhasil Ditambah", Toast.LENGTH_SHORT).show()
                        else Toast.makeText(context, "Gagal: $msg", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Simpan Data Dokter") }
    }
}