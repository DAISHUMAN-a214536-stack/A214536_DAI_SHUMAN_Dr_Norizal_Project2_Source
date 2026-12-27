
package com.example.a214536_daishuman_drnorizal_project1.data.remote

import com.google.gson.annotations.SerializedName

data class FoodApiResponse(
    val status: Int,
    @SerializedName("status_verbose")
    val statusVerbose: String?,
    val product: ApiProduct?
)

data class ApiProduct(
    @SerializedName("product_name")
    val productName: String?,

    val brands: String?,

    @SerializedName("image_url")
    val imageUrl: String?,

    val quantity: String?,

    val categories: String?
)
