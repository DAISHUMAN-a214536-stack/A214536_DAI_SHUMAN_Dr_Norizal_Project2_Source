package com.example.a214536_daishuman_drnorizal_project1.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.a214536_daishuman_drnorizal_project1.data.entity.FoodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {

    @Insert
    suspend fun insertFood(food: FoodEntity)

    @Query("SELECT * FROM foods ORDER BY id DESC")
    fun getAllFoods(): Flow<List<FoodEntity>>

    @Delete
    suspend fun deleteFood(food: FoodEntity)

    @Update
    suspend fun updateFood(food: FoodEntity)
}