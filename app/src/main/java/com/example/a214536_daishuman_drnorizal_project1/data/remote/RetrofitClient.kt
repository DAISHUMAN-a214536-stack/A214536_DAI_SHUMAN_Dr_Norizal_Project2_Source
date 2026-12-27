
package com.example.a214536_daishuman_drnorizal_project1.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL =
        "https://world.openfoodfacts.org/"

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request()
                .newBuilder()
                .header(
                    "User-Agent",
                    "ZeroWasteBridge/1.0 (Android)"
                )
                .build()

            chain.proceed(request)
        }
        .build()

    val api: OpenFoodFactsApi by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(OpenFoodFactsApi::class.java)
    }
}
