package com.example.agencia.repository

import com.example.agencia.model.Contacto
import com.example.agencia.model.Oportunidad
import com.example.agencia.model.Organizacion
import com.example.agencia.model.Roles
import com.example.agencia.model.Usuario
import com.example.agencia.model.relations.OportunidadConDetalles
import com.example.agencia.network.EstadoRequest
import com.example.agencia.network.OportunidadRequest
import com.example.agencia.network.ReasignarRequest
import com.example.agencia.network.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class OportunidadRepository {

    private val api = RetrofitClient.api
    private val _refreshTrigger = MutableStateFlow(0)

    private fun notificarCambio() {
        _refreshTrigger.value += 1
    }

    fun obtenerTodasConDetalles(): Flow<List<OportunidadConDetalles>> =
        _refreshTrigger.map { construirListaConDetalles(null) }

    fun obtenerPorEjecutivoConDetalles(ejecutivoId: Int): Flow<List<OportunidadConDetalles>> =
        _refreshTrigger.map { construirListaConDetalles(ejecutivoId) }

    fun obtenerPorIdConDetalles(id: Int): Flow<OportunidadConDetalles?> =
        _refreshTrigger.map {
            construirListaConDetalles(null).find { it.oportunidad.id == id }
        }

    suspend fun buscarPorId(id: Int): Oportunidad? {
        return try {
            val response = api.obtenerOportunidadPorId(id.toLong())
            if (response.isSuccessful) response.body()?.toModel() else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun guardar(oportunidad: Oportunidad): Long {
        val response = api.crearOportunidad(oportunidad.toRequest())
        if (response.isSuccessful) {
            notificarCambio()
            return response.body()?.id ?: -1L
        } else {
            throw Exception("Error al crear oportunidad: HTTP ${response.code()}")
        }
    }

    suspend fun actualizar(oportunidad: Oportunidad) {
        val response = api.actualizarOportunidad(oportunidad.id.toLong(), oportunidad.toRequest())
        if (response.isSuccessful) {
            notificarCambio()
        } else {
            throw Exception("Error al actualizar oportunidad: HTTP ${response.code()}")
        }
    }

    suspend fun reasignarEjecutivo(oportunidadId: Int, nuevoEjecutivoId: Int?) {
        val response = api.reasignarEjecutivo(
            oportunidadId.toLong(),
            ReasignarRequest(nuevoEjecutivoId?.toLong())
        )
        if (response.isSuccessful) {
            notificarCambio()
        }
    }

    suspend fun actualizarEstado(oportunidadId: Int, nuevoEstado: String) {
        val response = api.actualizarEstadoOportunidad(
            oportunidadId.toLong(),
            EstadoRequest(nuevoEstado)
        )
        if (response.isSuccessful) {
            notificarCambio()
        }
    }

    suspend fun actualizarFoto(oportunidadId: Int, fotoPath: String?) {
        val actual = buscarPorId(oportunidadId) ?: return
        actualizar(actual.copy(fotoPath = fotoPath))
    }

    private suspend fun construirListaConDetalles(filtroEjecutivoId: Int?): List<OportunidadConDetalles> {
        return try {
            val opsRes = if (filtroEjecutivoId != null) {
                api.obtenerOportunidadesPorEjecutivo(filtroEjecutivoId.toLong())
            } else {
                api.obtenerOportunidades()
            }
            if (!opsRes.isSuccessful) return emptyList()

            val oportunidades = opsRes.body()?.map { it.toModel() } ?: emptyList()

            val orgsMap: Map<Int, Organizacion> = api.obtenerOrganizaciones().body()
                ?.associate { it.id.toInt() to it.toModel() } ?: emptyMap()

            // 1. NUEVO: Traemos los contactos reales desde MySQL
            val contactosMap: Map<Int, Contacto> = api.obtenerContactos().body()
                ?.associate { it.id.toInt() to it.toModel() } ?: emptyMap()

            val listaUsuariosRes = UsuarioRepository().obtenerUsuarios().getOrDefault(emptyList())
            val usuariosMap: Map<Int, Usuario> = listaUsuariosRes.associate { res ->
                val rolApp = when (res.rol.uppercase()) {
                    "ADMIN", "SUPERVISOR" -> Roles.SUPERVISOR
                    else -> Roles.EJECUTIVO
                }
                res.id.toInt() to Usuario(
                    id = res.id.toInt(),
                    nombre = res.nombre,
                    apellido = "",
                    correo = res.email,
                    password = "",
                    rol = rolApp
                )
            }

            oportunidades.map { op ->
                val org = orgsMap[op.organizacionId] ?: Organizacion(
                    id = op.organizacionId,
                    nombre = "Organización #${op.organizacionId}",
                    rut = "",
                    industria = "",
                    direccion = "",
                    telefono = ""
                )

                // 2. NUEVO: Buscamos el contacto real por op.contactoId (si no existe, usa el placeholder)
                val contactoReal = contactosMap[op.contactoId] ?: Contacto(
                    id = op.contactoId,
                    organizacionId = op.organizacionId,
                    nombre = "Contacto #${op.contactoId}",
                    cargo = "",
                    correo = "",
                    telefono = ""
                )

                val ejecutivo: Usuario? = op.ejecutivoId?.let { usuariosMap[it] }

                OportunidadConDetalles(
                    oportunidad = op,
                    organizacion = org,
                    contacto = contactoReal,
                    ejecutivo = ejecutivo
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun Oportunidad.toRequest(): OportunidadRequest = OportunidadRequest(
        titulo = titulo,
        organizacionId = organizacionId.toLong(),
        contactoId = if (contactoId > 0) contactoId.toLong() else null,
        ejecutivoId = ejecutivoId?.toLong(),
        montoEstimado = montoEstimado,
        fechaEvento = fechaEvento,
        ubicacion = ubicacion,
        tipoEvento = tipoEvento,
        publicoEsperado = publicoEsperado,
        prioridad = prioridad,
        estado = estado,
        fotoPath = fotoPath,
        fechaCreacion = fechaCreacion
    )
}