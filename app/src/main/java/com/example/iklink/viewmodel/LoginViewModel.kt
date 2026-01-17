package com.example.iklink.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class LoginViewModel : ViewModel() {
    // Definisi Firebase Auth dan Firestore sesuai standar SDK [cite: 87, 122]
    private val auth = Firebase.auth
    private val db = Firebase.firestore

    fun loginUser(email: String, password: String, onResult: (Boolean, String?, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = task.result?.user?.uid ?: ""
                    // Mengambil role dari Firestore untuk menentukan akses [cite: 272, 273]
                    db.collection("users").document(uid).get()
                        .addOnSuccessListener { document ->
                            val role = document.getString("role")
                            onResult(true, role, null)
                        }
                        .addOnFailureListener {
                            onResult(false, null, it.message)
                        }
                } else {
                    onResult(false, null, task.exception?.message)
                }
            }
    }
}