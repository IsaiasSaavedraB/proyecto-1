package com.example.agencia.repository

import com.example.agencia.model.Seguimiento
import com.example.agencia.network.RetrofitClient
import com.example.agencia.network.SeguimientoRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class SeguimientoRepository {

    private val api = RetrofitClient.api
    private val _refreshTrigger = MutableStateFlow(0)

    fun obtenerPorOportunidad(oportunidadId: Int): Flow<List<Seguimiento>> = _refreshTrigger.map {
        try {
            val response = api.obtenerSeguimientosPorOportunidad(oportunidadId.toLong())
            if (response.isSuccessful) response.body()?.map { it.toModel() } ?: emptyList()
            else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    fun obtenerTodos(): Flow<List<Seguimiento>> = _refreshTrigger.map {
        try {
            val response = api.obtenerSeguimientos()
            if (response.isSuccessful) response.body()?.map { it.toModel() } ?: emptyList()
            else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun guardar(seguimiento: Seguimiento): Long {
        val request = SeguimientoRequest(
            oportunidadId = seguimiento.oportunidadId.toLong(),
            usuarioId = seguimiento.usuarioId.toLong(),
            fechaHora = seguimiento.fechaHora,
            tipoGestion = seguimiento.tipoGestion,
            descripcion = seguimiento.descripcion
        )
        val response = api.crearSeguimiento(request)
        if (response.isSuccessful) {
            _refreshTrigger.value += 1
            return response.body()?.id ?: -1L
        } else {
            throw Exception("Error al registrar seguimiento: HTTP ${response.code()}")
        }
    }
}