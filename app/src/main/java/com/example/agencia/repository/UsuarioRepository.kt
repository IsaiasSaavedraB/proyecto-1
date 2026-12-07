package com.example.agencia.repository

import com.example.agencia.model.LoginRequest
import com.example.agencia.model.RegistroRequest
import com.example.agencia.model.UsuarioResponse
import com.example.agencia.network.RetrofitClient

class UsuarioRepository {


    suspend fun registrar(nombre: String, correo: String, password: String): Result<UsuarioResponse> {
        return try {
            val response = RetrofitClient.api.registrarUsuario(
                RegistroRequest(nombre = nombre, email = correo, password = password)
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorBody = response.errorBody()?.string() ?: "Sin detalle"
                Result.failure(Exception("HTTP ${response.code()}: $errorBody"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("${e.javaClass.simpleName}: ${e.message}"))
        }
    }

    suspend fun login(correo: String, password: String): Result<UsuarioResponse> {
        return try {
            val response = RetrofitClient.api.login(
                LoginRequest(email = correo, password = password)
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Correo o contraseña incorrectos (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("No se pudo conectar con el servidor: ${e.javaClass.simpleName} - ${e.message}"))
        }
    }

    suspend fun obtenerUsuarios(): Result<List<UsuarioResponse>> {
        return try {
            val response = RetrofitClient.api.obtenerTodos()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al obtener usuarios"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerEjecutivos(): Result<List<UsuarioResponse>> {
        return try {
            val response = RetrofitClient.api.obtenerPorRol("USER")
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al obtener ejecutivos"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}