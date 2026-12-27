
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
fun CommunityFoodBankScreen(
    onBack: () -> Unit
) {
    val firebaseRepository = remember { FirebaseRepository() }
    val authRepository = remember { FirebaseAuthRepository() }

    var donations by remember {
        mutableStateOf<List<DonationEntity>>(emptyList())
    }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Sign in first, then listen for community donations.
    LaunchedEffect(Unit) {
        try {
            authRepository.signInAnonymously()

            firebaseRepository.getDonations().collect { result ->
                donations = result
                isLoading = false
                errorMessage = null
            }
        } catch (e: Exception) {
            errorMessage = e.localizedMessage
                ?: "Unable to load community donations."
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Community Food Bank") },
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
                text = "Food donations shared by the community.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Total Donations: ${donations.size}",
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

                donations.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No community donations available yet.")
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = donations,
                            key = { donation -> donation.id }
                        ) { donation ->
                            DonationCard(donation = donation)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DonationCard(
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

            val createdAtText = donation.createdAt
                ?.toDate()
                ?.toString()
                ?: "Pending"

            Text(
                text = "Created At: $createdAtText",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
