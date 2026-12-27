
package com.example.a214536_daishuman_drnorizal_project1

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a214536_daishuman_drnorizal_project1.data.database.AppDatabase
import com.example.a214536_daishuman_drnorizal_project1.data.entity.RegistrationEntity
import com.example.a214536_daishuman_drnorizal_project1.data.repository.RegistrationRepository
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class RescueViewModel(application: Application) :
    AndroidViewModel(application) {

    // Connect to Room Database and Repository
    private val database = AppDatabase.getDatabase(application)

    private val repository =
        RegistrationRepository(database.registrationDao())

    // Original Lab 2 and Lab 4 registration form state
    var registration by mutableStateOf(RescueRegistration())
        private set

    // Preserve the welcome message after confirming registration
    var confirmedName by mutableStateOf("")
        private set

    // Keep the original registrations property for MainActivity
    // Records are now loaded from the Room database
    var registrations by mutableStateOf<List<RescueRegistration>>(emptyList())
        private set

    // Observe Room database changes automatically
    init {
        viewModelScope.launch {
            repository.allRegistrations.collect { entities ->

                registrations = entities.map { entity ->
                    RescueRegistration(
                        volunteerName = entity.volunteerName,
                        rescueArea = entity.rescueArea
                    )
                }
            }
        }
    }

    // Update volunteer name
    fun updateName(name: String) {
        registration = registration.copy(
            volunteerName = name
        )
    }

    // Update rescue area
    fun updateArea(area: String) {
        registration = registration.copy(
            rescueArea = area
        )
    }

    // Save registration into Room Database
    fun confirmRegistration(onSaved: () -> Unit = {}) {

        val record = RescueRegistration(
            volunteerName = registration.volunteerName.trim(),
            rescueArea = registration.rescueArea.trim()
        )

        if (record.volunteerName.isBlank() ||
            record.rescueArea.isBlank()
        ) {
            return
        }

        viewModelScope.launch {

            val entity = RegistrationEntity(
                volunteerName = record.volunteerName,
                rescueArea = record.rescueArea
            )

            // Insert record into Room
            repository.insert(entity)

            // Preserve original welcome message
            confirmedName = record.volunteerName

            // Navigate only after the database insert succeeds
            onSaved()
        }
    }
}
