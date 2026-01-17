package com.example.iklink.viewmodel

import androidx.lifecycle.ViewModel
import com.example.iklink.data.model.User
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.firestore

class RegisterViewModel : ViewModel() {
    private val auth = Firebase.auth
    private val db = Firebase.firestore


    fun registerUser(user: User, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(user.email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser

                    // Update Nama di Profil Auth
                    val profileUpdates = com.google.firebase.auth.userProfileChangeRequest {
                        displayName = user.fullName
                    }

                    firebaseUser?.updateProfile(profileUpdates)?.addOnCompleteListener { profileTask ->
                        if (profileTask.isSuccessful) {
                            // Simpan ke Firestore hanya jika update profil berhasil
                            db.collection("users").document(firebaseUser.uid).set(user)
                                .addOnSuccessListener { onResult(true, null) }
                                .addOnFailureListener { onResult(false, it.message) }
                        } else {
                            onResult(false, "Gagal memperbarui profil nama")
                        }
                    }
                } else {
                    onResult(false, task.exception?.message)
                }
            }
    }
}