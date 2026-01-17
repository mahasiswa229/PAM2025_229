package com.example.iklink.view.staff

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.iklink.view.patient.ProfilePage

@Composable
fun StaffDashboard(onLogout: () -> Unit) { // Tambahkan parameter onLogout
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Tab 1: Janji Temu
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    label = { Text("Janji Temu") },
                    selected = currentRoute == "manage_appointments",
                    onClick = { navController.navigate("manage_appointments") { launchSingleTop = true } }
                )

                // Tab 2: Dokter
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Dokter") },
                    selected = currentRoute == "add_doctor",
                    onClick = { navController.navigate("add_doctor") { launchSingleTop = true } }
                )

                // Tab 3: Profil & Logout
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Profil") },
                    selected = currentRoute == "profile",
                    onClick = { navController.navigate("profile") { launchSingleTop = true } }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "manage_appointments",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("manage_appointments") { ManageAppointmentPage() }
            composable("add_doctor") { AddDoctorPage() }
            composable("profile") {
                // Kita bisa gunakan ProfilePage yang sama dengan Pasien
                ProfilePage(onLogout = onLogout)
            }
        }
    }
}