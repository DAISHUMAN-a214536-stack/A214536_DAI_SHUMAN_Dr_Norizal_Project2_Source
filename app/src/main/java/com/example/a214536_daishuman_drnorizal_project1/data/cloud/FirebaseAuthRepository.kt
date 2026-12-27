
package com.example.a214536_daishuman_drnorizal_project1.data.cloud

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val firebaseAuth: FirebaseAuth =
        FirebaseAuth.getInstance()
) {

    // Sign in anonymously
    suspend fun signInAnonymously(): String {

        val currentUser = firebaseAuth.currentUser

        // Reuse existing anonymous user if already signed in
        if (currentUser != null) {
            return currentUser.uid
        }

        // Create a new anonymous user
        val result = firebaseAuth
            .signInAnonymously()
            .await()

        return result.user?.uid
            ?: throw IllegalStateException(
                "Anonymous authentication failed."
            )
    }

    // Get current Firebase user ID
    fun getCurrentUserId(): String? {
        return firebaseAuth.currentUser?.uid
    }

    // Check whether a user is signed in
    fun isUserLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }
}
