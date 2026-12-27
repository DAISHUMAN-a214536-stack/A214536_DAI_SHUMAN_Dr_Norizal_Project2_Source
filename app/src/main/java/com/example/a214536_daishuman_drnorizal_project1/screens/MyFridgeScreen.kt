
package com.example.a214536_daishuman_drnorizal_project1.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.example.a214536_daishuman_drnorizal_project1.FoodViewModel
import com.example.a214536_daishuman_drnorizal_project1.data.entity.FoodEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyFridgeScreen(
    foodViewModel: FoodViewModel,
    onBack: () -> Unit,
    onDonateClick: (FoodEntity) -> Unit
) {

    // Get food records from Room
    val foods = foodViewModel.foods

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("My Fridge")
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
                .padding(16.dp)
        ) {

            // Page description
            Text(
                text = "Manage your saved food items.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Food count
            Text(
                text = "Total Food Items: ${foods.size}",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Empty state
            if (foods.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Your fridge is empty.",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Add some food items to get started.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

            } else {

                // Display food records
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {

                    items(
                        items = foods,
                        key = { food -> food.id }
                    ) { food ->

                        FoodItemCard(
                            food = food,
                            onDonateClick = {
                                onDonateClick(food)
                            }
                        )
                    }
                }
            }
        }
    }
}


// =====================================
// Food Item Card
// =====================================

@Composable
fun FoodItemCard(
    food: FoodEntity,
    onDonateClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            // Food name
            Text(
                text = food.productName,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Food information
            Text(
                text = "Barcode: ${food.barcode}",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "Quantity: ${food.quantity}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Expiry Date: ${food.expiryDate}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Donation status
            if (food.isDonated) {

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = "Donated",
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        ),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

            } else {

                // Donate button
                Button(
                    onClick = onDonateClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Donate Food")
                }
            }
        }
    }
}
