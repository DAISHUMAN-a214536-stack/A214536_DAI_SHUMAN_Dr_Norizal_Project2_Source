package com.example.a214536_daishuman_drnorizal_project1.data.repository

import com.example.a214536_daishuman_drnorizal_project1.data.dao.FoodDao
import com.example.a214536_daishuman_drnorizal_project1.data.entity.FoodEntity
import kotlinx.coroutines.flow.Flow

class FoodRepository(
    private val foodDao: FoodDao
) {

    val allFoods: Flow<List<FoodEntity>> =
        foodDao.getAllFoods()

    suspend fun insertFood(food: FoodEntity) {
        foodDao.insertFood(food)
    }

    suspend fun deleteFood(food: FoodEntity) {
        foodDao.deleteFood(food)
    }

    suspend fun updateFood(food: FoodEntity) {
        foodDao.updateFood(food)
    }
}