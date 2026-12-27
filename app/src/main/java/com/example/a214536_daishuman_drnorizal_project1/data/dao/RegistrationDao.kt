
package com.example.a214536_daishuman_drnorizal_project1.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.a214536_daishuman_drnorizal_project1.data.entity.RegistrationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistrationDao {

    @Insert
    suspend fun insert(registration: RegistrationEntity)

    @Query("SELECT * FROM registrations ORDER BY id DESC")
    fun getAll(): Flow<List<RegistrationEntity>>

    @Query("DELETE FROM registrations")
    suspend fun deleteAll()
}
