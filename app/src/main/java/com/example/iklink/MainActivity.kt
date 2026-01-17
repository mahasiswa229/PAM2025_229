package com.example.iklink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.iklink.view.auth.LoginPage
import com.example.iklink.view.auth.RegisterPage
import com.example.iklink.view.patient.AppointmentHistoryPage
import com.example.iklink.view.patient.BookingPage
import com.example.iklink.view.patient.DoctorListPage
import com.example.iklink.view.patient.PatientDashboard
import com.example.iklink.view.staff.ManageAppointmentPage
import com.example.iklink.view.staff.AddDoctorPage
import com.example.iklink.view.staff.StaffDashboard

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            iKlinkApp()
        }
    }
}

@Composable
fun iKlinkApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {
        // Jalur Login
        composable("login") {
            LoginPage(
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = { role ->
                    // Navigasi berdasarkan Role: STAFF atau PATIENT [cite: 135, 260]
                    val destination = if (role == "STAFF") "staff_dashboard" else "patient_dashboard"
                    navController.navigate(destination) {
                        popUpTo("login") { inclusive = true } // Hapus login dari backstack
                    }
                }
            )
        }

        // Jalur Registrasi
        composable("register") {
            RegisterPage(
                onRegisterSuccess = {
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }


        composable("patient_dashboard") {
            PatientDashboard(
                onLogout = {
                    navController.navigate("login") {
                        // Bersihkan semua riwayat navigasi agar user tidak bisa 'Back' ke dashboard
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToBooking = { id, name ->
                    navController.navigate("booking/$id/$name")
                }
            )
        }

// Rute booking harus berada di luar PatientDashboard (di NavHost utama)
        composable("booking/{doctorId}/{doctorName}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("doctorId") ?: ""
            val name = backStackEntry.arguments?.getString("doctorName") ?: ""
            BookingPage(
                doctorId = id,
                doctorName = name,
                onSuccess = { navController.popBackStack() }
            )
        }


        composable("staff_dashboard") {
            StaffDashboard(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}