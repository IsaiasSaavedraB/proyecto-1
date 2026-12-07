package com.example.agencia.network

import com.example.agencia.model.Organizacion
import com.google.gson.annotations.SerializedName

data class OrganizacionRequest(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("rut") val rut: String,
    @SerializedName("industria") val industria: String,
    @SerializedName("direccion") val direccion: String,
    @SerializedName("telefono") val telefono: String
)

data class OrganizacionResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("rut") val rut: String,
    @SerializedName("industria") val industria: String?,
    @SerializedName("direccion") val direccion: String?,
    @SerializedName("telefono") val telefono: String?
) {
    fun toModel(): Organizacion = Organizacion(
        id = id.toInt(),
        nombre = nombre,
        rut = rut,
        industria = industria ?: "",
        direccion = direccion ?: "",
        telefono = telefono ?: ""
    )
}