
package com.example.a214536_daishuman_drnorizal_project1.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a214536_daishuman_drnorizal_project1.FoodViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodScreen(
    foodViewModel: FoodViewModel,
    onBack: () -> Unit
) {
    var barcode by remember { mutableStateOf("") }
    var productName by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Food") },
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Add a food item to your fridge.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = barcode,
                onValueChange = { barcode = it },
                label = { Text("Barcode") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                label = { Text("Food Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it },
                label = { Text("Image URL (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = expiryDate,
                onValueChange = { expiryDate = it },
                label = { Text("Expiry Date (YYYY-MM-DD)") },
                placeholder = { Text("2027-01-15") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = quantity,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() }) {
                        quantity = newValue
                    }
                },
                label = { Text("Quantity") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val quantityValue = quantity.toIntOrNull()

                    when {
                        productName.isBlank() -> {
                            errorMessage = "Please enter the food name."
                        }

                        expiryDate.isBlank() -> {
                            errorMessage = "Please enter the expiry date."
                        }

                        !expiryDate.matches(
                            Regex("""\d{4}-\d{2}-\d{2}""")
                        ) -> {
                            errorMessage =
                                "Please use YYYY-MM-DD format."
                        }

                        quantityValue == null || quantityValue <= 0 -> {
                            errorMessage =
                                "Quantity must be greater than zero."
                        }

                        else -> {
                            foodViewModel.addFood(
                                barcode = barcode,
                                productName = productName,
                                imageUrl = imageUrl.ifBlank { null },
                                expiryDate = expiryDate,
                                quantity = quantityValue
                            )

                            errorMessage = null
                            onBack()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Food to My Fridge")
            }
        }
    }
}
