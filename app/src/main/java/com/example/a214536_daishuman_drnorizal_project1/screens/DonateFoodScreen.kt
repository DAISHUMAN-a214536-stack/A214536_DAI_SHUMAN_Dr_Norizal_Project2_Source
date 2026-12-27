package com.example.a214536_daishuman_drnorizal_project1.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a214536_daishuman_drnorizal_project1.FoodViewModel
import com.example.a214536_daishuman_drnorizal_project1.data.entity.FoodEntity

@Composable
fun DonateFoodScreen(
    food: FoodEntity,
    foodViewModel: FoodViewModel,
    onDonationComplete: () -> Unit
) {
    var donorName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    val isDonating = foodViewModel.isDonating
    val message = foodViewModel.donationMessage
    val error = foodViewModel.donationError

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Donate Food",
            style = MaterialTheme.typography.headlineSmall
        )

        Text("Food: ${food.productName}")
        Text("Quantity: ${food.quantity}")
        Text("Expiry Date: ${food.expiryDate}")

        OutlinedTextField(
            value = donorName,
            onValueChange = { donorName = it },
            label = { Text("Donor Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Donation Location") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                foodViewModel.donateFood(
                    food = food,
                    donorName = donorName,
                    location = location
                )
            },
            enabled = !isDonating && !food.isDonated,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (isDonating) "Uploading..."
                else "Confirm Donation"
            )
        }

        if (isDonating) {
            CircularProgressIndicator()
            Text("Uploading donation to Firebase...")
        }

        if (message != null) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary
            )

            Button(onClick = onDonationComplete) {
                Text("Back to My Fridge")
            }
        }

        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}