
package com.example.a214536_daishuman_drnorizal_project1.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a214536_daishuman_drnorizal_project1.data.cloud.DonationEntity
import com.example.a214536_daishuman_drnorizal_project1.data.cloud.FirebaseAuthRepository
import com.example.a214536_daishuman_drnorizal_project1.data.cloud.FirebaseRepository
import kotlinx.coroutines.launch

@Composable
fun FirebaseConnectionTestScreen() {

    val authRepository = remember {
        FirebaseAuthRepository()
    }

    val firebaseRepository = remember {
        FirebaseRepository()
    }

    val coroutineScope = rememberCoroutineScope()

    var userId by remember {
        mutableStateOf<String?>(null)
    }

    var statusMessage by remember {
        mutableStateOf("Firebase connection not tested yet.")
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Top
    ) {

        Text(
            text = "Firebase Connection Test",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Step 1: Anonymous Authentication
        Button(
            onClick = {
                coroutineScope.launch {
                    isLoading = true
                    statusMessage = "Signing in anonymously..."

                    try {
                        val uid =
                            authRepository.signInAnonymously()

                        userId = uid

                        statusMessage =
                            "Anonymous login successful!\nUID: $uid"

                    } catch (e: Exception) {
                        statusMessage =
                            "Authentication failed: ${e.localizedMessage}"
                    } finally {
                        isLoading = false
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("1. Test Anonymous Login")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Display Firebase UID
        if (userId != null) {
            Text(
                text = "Firebase UID: $userId",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Step 2: Upload a test donation
        Button(
            onClick = {
                coroutineScope.launch {
                    isLoading = true
                    statusMessage = "Uploading test donation..."

                    try {
                        val currentUid =
                            authRepository.getCurrentUserId()
                                ?: throw IllegalStateException(
                                    "Please sign in first."
                                )

                        val testDonation = DonationEntity(
                            foodName = "TEST - Bread",
                            quantity = 2,
                            expiryDate = "2027-01-15",
                            donorName = "Test Donor",
                            donorId = currentUid,
                            location = "UKM",
                        )

                        val documentId =
                            firebaseRepository.addDonation(
                                testDonation
                            )

                        statusMessage =
                            "Firestore upload successful!\n" +
                                    "Document ID: $documentId"

                    } catch (e: Exception) {
                        statusMessage =
                            "Firestore upload failed: ${e.localizedMessage}"
                    } finally {
                        isLoading = false
                    }
                }
            },
            enabled = !isLoading && userId != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("2. Test Firestore Upload")
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (isLoading) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(8.dp))
        }

        Text(
            text = "Test Result",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = statusMessage,
            color = if (
                statusMessage.contains("successful", ignoreCase = true)
            ) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
    }
}
