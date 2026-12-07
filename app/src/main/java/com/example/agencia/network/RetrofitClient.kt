package com.example.agencia.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    var BASE_URL = "http://localhost:8080/"
    var testInterceptor: Interceptor? = null

    val api: ApiService
        get() {
            val clientBuilder = OkHttpClient.Builder()
            testInterceptor?.let { clientBuilder.addInterceptor(it) }

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(clientBuilder.build())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
}