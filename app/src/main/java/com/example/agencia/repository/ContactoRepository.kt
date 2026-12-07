package com.example.agencia.repository

import com.example.agencia.model.Contacto
import com.example.agencia.model.Organizacion
import com.example.agencia.model.relations.ContactoConOrganizacion
import com.example.agencia.network.ContactoRequest
import com.example.agencia.network.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class ContactoRepository {

    private val api = RetrofitClient.api
    private val _refreshTrigger = MutableStateFlow(0)

    private fun notificarCambio() {
        _refreshTrigger.value += 1
    }
    fun obtenerTodosConOrganizacion(): Flow<List<ContactoConOrganizacion>> = _refreshTrigger.map {
        try {
            val contactosRes = api.obtenerContactos()
            if (!contactosRes.isSuccessful) return@map emptyList()

            val contactos = contactosRes.body()?.map { it.toModel() } ?: emptyList()
            val orgsMap = api.obtenerOrganizaciones().body()
                ?.associate { it.id.toInt() to it.toModel() } ?: emptyMap()

            contactos.map { contacto ->
                val org = orgsMap[contacto.organizacionId] ?: Organizacion(
                    id = contacto.organizacionId,
                    nombre = "Organización #${contacto.organizacionId}",
                    rut = "",
                    industria = "",
                    direccion = "",
                    telefono = ""
                )
                ContactoConOrganizacion(
                    contacto = contacto,
                    organizacion = org
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun obtenerTodos(): Flow<List<Contacto>> = _refreshTrigger.map {
        try {
            val response = api.obtenerContactos()
            if (response.isSuccessful) response.body()?.map { it.toModel() } ?: emptyList()
            else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun obtenerPorOrganizacion(organizacionId: Int): Flow<List<Contacto>> = _refreshTrigger.map {
        try {
            val response = api.obtenerContactosPorOrganizacion(organizacionId.toLong())
            if (response.isSuccessful) response.body()?.map { it.toModel() } ?: emptyList()
            else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun buscarPorId(id: Int): Contacto? {
        return try {
            val response = api.obtenerContactoPorId(id.toLong())
            if (response.isSuccessful) response.body()?.toModel() else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun guardar(contacto: Contacto): Long {
        val request = ContactoRequest(
            organizacionId = contacto.organizacionId.toLong(),
            nombre = contacto.nombre,
            cargo = contacto.cargo,
            correo = contacto.correo,
            telefono = contacto.telefono
        )
        val response = api.crearContacto(request)
        if (response.isSuccessful) {
            notificarCambio()
            return response.body()?.id ?: -1L
        } else {
            throw Exception("Error al crear contacto: HTTP ${response.code()}")
        }
    }

    suspend fun actualizar(contacto: Contacto) {
        val request = ContactoRequest(
            organizacionId = contacto.organizacionId.toLong(),
            nombre = contacto.nombre,
            cargo = contacto.cargo,
            correo = contacto.correo,
            telefono = contacto.telefono
        )
        val response = api.actualizarContacto(contacto.id.toLong(), request)
        if (response.isSuccessful) {
            notificarCambio()
        } else {
            throw Exception("Error al actualizar contacto: HTTP ${response.code()}")
        }
    }

}