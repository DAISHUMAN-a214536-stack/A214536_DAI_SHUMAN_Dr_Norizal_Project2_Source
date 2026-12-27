
package com.example.a214536_daishuman_drnorizal_project1.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a214536_daishuman_drnorizal_project1.data.cloud.DonationEntity
import com.example.a214536_daishuman_drnorizal_project1.data.cloud.FirebaseAuthRepository
import com.example.a214536_daishuman_drnorizal_project1.data.cloud.FirebaseRepository
import kotlinx.coroutines.flow.collect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyDonationsScreen(
    onBack: () -> Unit
) {
    val firebaseRepository = remember { FirebaseRepository() }
    val authRepository = remember { FirebaseAuthRepository() }

    var myDonations by remember {
        mutableStateOf<List<DonationEntity>>(emptyList())
    }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            // Sign in and get the current user's UID
            val currentUserId =
                authRepository.signInAnonymously()

            // Listen to Firebase donations and filter by UID
            firebaseRepository.getDonations().collect { allDonations ->
                myDonations = allDonations.filter {
                    it.donorId == currentUserId
                }

                isLoading = false
                errorMessage = null
            }
        } catch (e: Exception) {
            errorMessage = e.localizedMessage
                ?: "Unable to load your donations."
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Donations") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "View the food items you have donated.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "My Total Donations: ${myDonations.size}",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                errorMessage != null -> {
                    Text(
                        text = errorMessage ?: "Unknown error",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                myDonations.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("You have not donated any food yet.")
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = myDonations,
                            key = { donation -> donation.id }
                        ) { donation ->
                            MyDonationCard(donation = donation)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyDonationCard(
    donation: DonationEntity
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = donation.foodName,
                style = MaterialTheme.typography.titleMedium
            )

            Text("Quantity: ${donation.quantity}")
            Text("Expiry Date: ${donation.expiryDate}")
            Text("Donor: ${donation.donorName}")
            Text("Location: ${donation.location}")
        }
    }
}
