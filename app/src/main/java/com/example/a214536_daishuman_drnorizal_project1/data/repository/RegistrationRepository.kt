
package com.example.a214536_daishuman_drnorizal_project1.data.repository

import com.example.a214536_daishuman_drnorizal_project1.data.dao.RegistrationDao
import com.example.a214536_daishuman_drnorizal_project1.data.entity.RegistrationEntity
import kotlinx.coroutines.flow.Flow

class RegistrationRepository(
    private val registrationDao: RegistrationDao
) {

    val allRegistrations: Flow<List<RegistrationEntity>> =
        registrationDao.getAll()

    suspend fun insert(registration: RegistrationEntity) {
        registrationDao.insert(registration)
    }

    suspend fun deleteAll() {
        registrationDao.deleteAll()
    }
}
