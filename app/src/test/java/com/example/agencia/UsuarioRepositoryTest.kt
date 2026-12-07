package com.example.agencia

import com.example.agencia.network.ApiService
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class UsuarioRepositoryTest {
    // Dentro de tu clase de test ya existente, por ejemplo:
// class UsuarioRepositoryTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var testApi: ApiService

    @Before
    fun configurarRedTest() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val client = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()

        testApi = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    @After
    fun cerrarRedTest() {
        mockWebServer.shutdown()
    }
}