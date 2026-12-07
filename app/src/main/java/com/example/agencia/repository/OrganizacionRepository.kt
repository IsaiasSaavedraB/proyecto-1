package com.example.agencia.repository

import com.example.agencia.model.Organizacion
import com.example.agencia.network.OrganizacionRequest
import com.example.agencia.network.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class OrganizacionRepository {

    private val api = RetrofitClient.api
    private val _refreshTrigger = kotlinx.coroutines.flow.MutableStateFlow(0)

    fun obtenerTodas(): Flow<List<Organizacion>> = _refreshTrigger.map {
        try {
            val response = api.obtenerOrganizaciones()
            if (response.isSuccessful) response.body()?.map { it.toModel() } ?: emptyList()
            else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun buscarPorId(id: Int): Organizacion? {
        return try {
            val response = api.obtenerOrganizacionPorId(id.toLong())
            if (response.isSuccessful) response.body()?.toModel() else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun guardar(organizacion: Organizacion): Long {
        val request = OrganizacionRequest(
            nombre = organizacion.nombre,
            rut = organizacion.rut,
            industria = organizacion.industria,
            direccion = organizacion.direccion,
            telefono = organizacion.telefono
        )
        val response = api.crearOrganizacion(request)
        if (response.isSuccessful) {
            _refreshTrigger.value += 1
            return response.body()?.id ?: -1L
        } else if (response.code() == 409) {
            throw IllegalStateException("Ya existe una organización con ese RUT")
        } else {
            throw Exception("Error al guardar organización: HTTP ${response.code()}")
        }
    }

    suspend fun actualizar(organizacion: Organizacion) {
        val request = OrganizacionRequest(
            nombre = organizacion.nombre,
            rut = organizacion.rut,
            industria = organizacion.industria,
            direccion = organizacion.direccion,
            telefono = organizacion.telefono
        )
        val response = api.actualizarOrganizacion(organizacion.id.toLong(), request)
        if (!response.isSuccessful) {
            _refreshTrigger.value += 1
            throw Exception("Error al actualizar organización: HTTP ${response.code()}")
        }
    }
}