
package com.example.a214536_daishuman_drnorizal_project1.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "registrations")
data class RegistrationEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val volunteerName: String,

    val rescueArea: String,

    val createdAt: Long = System.currentTimeMillis()
)
