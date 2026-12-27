
package com.example.a214536_daishuman_drnorizal_project1.data.cloud

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseRepository(
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance()
) {

    // Firestore donations collection
    private val donationsCollection =
        firestore.collection("donations")

    // Upload a donation to Cloud Firestore
    suspend fun addDonation(
        donation: DonationEntity
    ): String {

        val donationData = hashMapOf(
            "foodName" to donation.foodName,
            "quantity" to donation.quantity,
            "expiryDate" to donation.expiryDate,
            "donorName" to donation.donorName,
            "donorId" to donation.donorId,
            "location" to donation.location,
            "createdAt" to FieldValue.serverTimestamp()
        )

        val document = donationsCollection
            .add(donationData)
            .await()

        return document.id
    }

    // Listen to community donations in real time
    fun getDonations(): Flow<List<DonationEntity>> =
        callbackFlow {

            val listener = donationsCollection
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    val donationList = snapshot
                        ?.documents
                        ?.mapNotNull { document ->

                            document.toObject(
                                DonationEntity::class.java
                            )?.copy(
                                id = document.id
                            )
                        }
                        ?: emptyList()

                    trySend(donationList)
                }

            awaitClose {
                listener.remove()
            }
        }
}
