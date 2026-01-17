package com.example.iklink.view.patient

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue // PERBAIKAN: Pastikan ini ada
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

// Lokasi: app/src/main/java/com/example/iklink/view/patient/PatientDashboard.kt

@Composable
fun PatientDashboard(onLogout: () -> Unit, onNavigateToBooking: (String, String) -> Unit) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                NavigationBarItem(
                    icon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text("Cari") },
                    selected = currentRoute == "doctor_list",
                    onClick = { navController.navigate("doctor_list") { launchSingleTop = true } }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    label = { Text("Riwayat") },
                    selected = currentRoute == "history",
                    onClick = { navController.navigate("history") { launchSingleTop = true } }
                )
                // Tab Baru: Profil
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Profil") },
                    selected = currentRoute == "profile",
                    onClick = { navController.navigate("profile") { launchSingleTop = true } }
                )
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = "doctor_list", Modifier.padding(padding)) {
            composable("doctor_list") { DoctorListPage(onNavigateToBooking = onNavigateToBooking) }
            composable("history") { AppointmentHistoryPage() }
            composable("profile") { ProfilePage(onLogout = onLogout) } // Halaman Baru
        }
    }
}