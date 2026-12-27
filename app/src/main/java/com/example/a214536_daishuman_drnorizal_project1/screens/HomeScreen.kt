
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.a214536_daishuman_drnorizal_project1.Routes

@Composable
fun HomeScreen(
    navController: NavController,
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Top,
    ) {

        // =====================================
        // 1. App Title
        // =====================================

        Text(
            text = "ZeroWasteBridge",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Reduce Food Waste, Share More Food.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        // =====================================
        // 2. Welcome Section
        // =====================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primaryContainer
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Welcome!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Manage your food, check expiry dates, " +
                            "and share extra food with your community."
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // =====================================
        // 3. Food API
        // =====================================

        Text(
            text = "Food Information",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                navController.navigate(Routes.FOOD_DETAILS)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Search Food by Barcode")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Search real food information using OpenFoodFacts API.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // =====================================
        // 4. Food Management
        // =====================================

        Text(
            text = "Food Management",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                navController.navigate(Routes.MY_FRIDGE)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("My Fridge")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                navController.navigate(Routes.ADD_FOOD)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Food")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                navController.navigate(Routes.SCANNER)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Scan Food")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // =====================================
        // 5. Food Donation
        // =====================================

        Text(
            text = "Food Donation",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                navController.navigate(Routes.DONATE)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Donate Food")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                navController.navigate(Routes.COMMUNITY)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Community Food Bank")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                navController.navigate(Routes.MY_DONATIONS)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("My Donations")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // =====================================
        // 6. SDG Information
        // =====================================

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "SDG 2 - Zero Hunger",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "ZeroWasteBridge supports food security " +
                            "by reducing food waste and connecting " +
                            "people with available food resources."
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
