
package com.example.a214536_daishuman_drnorizal_project1.data.cloud

import com.google.firebase.Timestamp

data class DonationEntity(
    val id: String = "",
    val foodName: String = "",
    val quantity: Int = 0,
    val expiryDate: String = "",
    val donorName: String = "",
    val donorId: String = "",
    val location: String = "",
    val createdAt: Timestamp? = null
)
