
package com.example.a214536_daishuman_drnorizal_project1

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope

import com.example.a214536_daishuman_drnorizal_project1.data.database.AppDatabase
import com.example.a214536_daishuman_drnorizal_project1.data.entity.FoodEntity
import com.example.a214536_daishuman_drnorizal_project1.data.repository.FoodRepository

import com.example.a214536_daishuman_drnorizal_project1.data.remote.FoodApiResponse
import com.example.a214536_daishuman_drnorizal_project1.data.remote.RetrofitClient

import com.example.a214536_daishuman_drnorizal_project1.data.cloud.DonationEntity
import com.example.a214536_daishuman_drnorizal_project1.data.cloud.FirebaseRepository
import com.example.a214536_daishuman_drnorizal_project1.data.cloud.FirebaseAuthRepository

import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class FoodViewModel(application: Application) :
    AndroidViewModel(application) {

    // =====================================
    // 1. Room Database
    // =====================================

    private val database =
        AppDatabase.getDatabase(application)

    private val repository =
        FoodRepository(database.foodDao())

    // Store all food records from Room
    var foods by mutableStateOf<List<FoodEntity>>(emptyList())
        private set


    // =====================================
    // 2. OpenFoodFacts API States
    // =====================================

    // Store the API response
    var apiProduct by mutableStateOf<FoodApiResponse?>(null)
        private set

    // Check whether API is searching
    var isSearching by mutableStateOf(false)
        private set

    // Store API error message
    var apiError by mutableStateOf<String?>(null)
        private set


    // =====================================
    // 3. Firebase Repositories
    // =====================================

    private val firebaseRepository =
        FirebaseRepository()

    private val firebaseAuthRepository =
        FirebaseAuthRepository()

    // Donation loading state
    var isDonating by mutableStateOf(false)
        private set

    // Donation success message
    var donationMessage by mutableStateOf<String?>(null)
        private set

    // Donation error message
    var donationError by mutableStateOf<String?>(null)
        private set


    // =====================================
    // 4. Observe Room Database
    // =====================================

    init {
        viewModelScope.launch {
            repository.allFoods.collect { foodList ->
                foods = foodList
            }
        }
    }


    // =====================================
    // 5. Add Food to Room
    // =====================================

    fun addFood(
        barcode: String,
        productName: String,
        imageUrl: String?,
        expiryDate: String,
        quantity: Int
    ) {
        viewModelScope.launch {

            val food = FoodEntity(
                barcode = barcode.trim(),
                productName = productName.trim(),
                imageUrl = imageUrl,
                expiryDate = expiryDate,
                quantity = quantity,
                isDonated = false
            )

            repository.insertFood(food)
        }
    }


    // =====================================
    // 6. Delete Food from Room
    // =====================================

    fun deleteFood(food: FoodEntity) {
        viewModelScope.launch {
            repository.deleteFood(food)
        }
    }


    // =====================================
    // 7. Update Food in Room
    // =====================================

    fun updateFood(food: FoodEntity) {
        viewModelScope.launch {
            repository.updateFood(food)
        }
    }


    // =====================================
    // 8. Search Food using OpenFoodFacts API
    // =====================================

    fun searchFoodByBarcode(barcode: String) {

        // Check empty barcode
        if (barcode.isBlank()) {
            apiProduct = null
            apiError = "Please enter a barcode."
            return
        }

        viewModelScope.launch {

            isSearching = true
            apiError = null
            apiProduct = null

            try {

                // Send GET request to OpenFoodFacts
                val response =
                    RetrofitClient.api.getProductByBarcode(
                        barcode.trim()
                    )

                if (response.isSuccessful) {

                    val result = response.body()

                    // Check whether product exists
                    if (
                        result?.status == 1 &&
                        result.product != null
                    ) {
                        apiProduct = result

                    } else {
                        apiError =
                            "Product not found. Please try another barcode."
                    }

                } else {

                    apiError =
                        "Server error: ${response.code()}"
                }

            } catch (e: Exception) {

                apiError =
                    e.localizedMessage
                        ?: "Unable to connect to OpenFoodFacts."

            } finally {

                isSearching = false
            }
        }
    }


    // =====================================
    // 9. Clear API Search Result
    // =====================================

    fun clearApiResult() {
        apiProduct = null
        apiError = null
    }


    // =====================================
    // 10. Donate Food to Firebase
    // =====================================

    fun donateFood(
        food: FoodEntity,
        donorName: String,
        location: String
    ) {

        // Validate input
        if (
            donorName.isBlank() ||
            location.isBlank()
        ) {
            donationError =
                "Please enter your name and location."
            donationMessage = null
            return
        }

        // Prevent duplicate donation
        if (food.isDonated) {
            donationError =
                "This food has already been donated."
            donationMessage = null
            return
        }

        viewModelScope.launch {

            isDonating = true
            donationError = null
            donationMessage = null

            try {

                // Step 1: Sign in anonymously
                val userId =
                    firebaseAuthRepository.signInAnonymously()

                // Step 2: Create donation record
                val donation = DonationEntity(
                    foodName = food.productName,
                    quantity = food.quantity,
                    expiryDate = food.expiryDate,
                    donorName = donorName.trim(),
                    donorId = userId,
                    location = location.trim()
                )

                // Step 3: Upload donation to Firebase
                firebaseRepository.addDonation(donation)

                // Step 4: Update Room after successful upload
                repository.updateFood(
                    food.copy(isDonated = true)
                )

                donationMessage =
                    "Food donated successfully!"

            } catch (e: Exception) {

                donationError =
                    e.localizedMessage
                        ?: "Donation failed. Please try again."

            } finally {

                isDonating = false
            }
        }
    }


    // =====================================
    // 11. Clear Donation Status
    // =====================================

    fun clearDonationStatus() {
        donationMessage = null
        donationError = null
    }
}
