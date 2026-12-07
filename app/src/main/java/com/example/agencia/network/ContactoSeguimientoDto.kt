package com.example.agencia.network

import com.example.agencia.model.Contacto
import com.example.agencia.model.Seguimiento
import com.google.gson.annotations.SerializedName

// --- DTOs CONTACTO ---
data class ContactoRequest(
    @SerializedName("organizacionId") val organizacionId: Long,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("cargo") val cargo: String,
    @SerializedName("correo") val correo: String,
    @SerializedName("telefono") val telefono: String
)

data class ContactoResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("organizacionId") val organizacionId: Long,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("cargo") val cargo: String?,
    @SerializedName("correo") val correo: String?,
    @SerializedName("telefono") val telefono: String?
) {
    fun toModel(): Contacto = Contacto(
        id = id.toInt(),
        organizacionId = organizacionId.toInt(),
        nombre = nombre,
        cargo = cargo ?: "",
        correo = correo ?: "",
        telefono = telefono ?: ""
    )
}

// --- DTOs SEGUIMIENTO ---
data class SeguimientoRequest(
    @SerializedName("oportunidadId") val oportunidadId: Long,
    @SerializedName("usuarioId") val usuarioId: Long,
    @SerializedName("fechaHora") val fechaHora: String,
    @SerializedName("tipoGestion") val tipoGestion: String,
    @SerializedName("descripcion") val descripcion: String
)

data class SeguimientoResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("oportunidadId") val oportunidadId: Long,
    @SerializedName("usuarioId") val usuarioId: Long,
    @SerializedName("fechaHora") val fechaHora: String,
    @SerializedName("tipoGestion") val tipoGestion: String,
    @SerializedName("descripcion") val descripcion: String
) {
    fun toModel(): Seguimiento = Seguimiento(
        id = id.toInt(),
        oportunidadId = oportunidadId.toInt(),
        usuarioId = usuarioId.toInt(),
        fechaHora = fechaHora,
        tipoGestion = tipoGestion,
        descripcion = descripcion
    )
}