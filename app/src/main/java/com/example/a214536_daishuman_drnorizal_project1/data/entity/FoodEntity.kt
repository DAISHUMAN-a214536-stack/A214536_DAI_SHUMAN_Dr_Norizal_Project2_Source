package com.example.a214536_daishuman_drnorizal_project1.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "foods")
data class FoodEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val barcode: String,

    val productName: String,

    val imageUrl: String? = null,

    val expiryDate: String,

    val quantity: Int,

    val isDonated: Boolean = false
)