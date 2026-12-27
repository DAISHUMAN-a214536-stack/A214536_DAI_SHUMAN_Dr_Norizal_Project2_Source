
package com.example.a214536_daishuman_drnorizal_project1.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a214536_daishuman_drnorizal_project1.FoodViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodDetailsScreen(
    foodViewModel: FoodViewModel,
    onBack: () -> Unit
) {
    var barcode by remember {
        mutableStateOf("")
    }

    val product = foodViewModel.apiProduct?.product
    val isSearching = foodViewModel.isSearching
    val error = foodViewModel.apiError

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Food Details")
                },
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
                .padding(20.dp),
            verticalArrangement = Arrangement.Top
        ) {

            OutlinedTextField(
                value = barcode,
                onValueChange = { barcode = it },
                label = {
                    Text("Enter Food Barcode")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    foodViewModel.searchFoodByBarcode(barcode)
                },
                enabled = !isSearching,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Search Food")
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (isSearching) {
                CircularProgressIndicator()
                Text("Searching food information...")
            }

            if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (product != null) {

                Text(
                    text = "Product Information",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "Name: ${product.productName ?: "Not available"}"
                )

                Text(
                    "Brand: ${product.brands ?: "Not available"}"
                )

                Text(
                    "Quantity: ${product.quantity ?: "Not available"}"
                )

                Text(
                    "Categories: ${product.categories ?: "Not available"}"
                )

                Text(
                    "Image URL: ${product.imageUrl ?: "Not available"}"
                )
            }
        }
    }
}
