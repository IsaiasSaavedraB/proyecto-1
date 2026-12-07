package com.example.agencia.network

import com.example.agencia.model.EstadosOportunidad
import com.example.agencia.model.Oportunidad
import com.example.agencia.model.Prioridades
import com.google.gson.annotations.SerializedName

data class OportunidadRequest(
    @SerializedName("titulo") val titulo: String,
    @SerializedName("organizacionId") val organizacionId: Long,
    @SerializedName("contactoId") val contactoId: Long?,
    @SerializedName("ejecutivoId") val ejecutivoId: Long?,
    @SerializedName("montoEstimado") val montoEstimado: Double,
    @SerializedName("fechaEvento") val fechaEvento: String,
    @SerializedName("ubicacion") val ubicacion: String,
    @SerializedName("tipoEvento") val tipoEvento: String,
    @SerializedName("publicoEsperado") val publicoEsperado: Int,
    @SerializedName("prioridad") val prioridad: String,
    @SerializedName("estado") val estado: String,
    @SerializedName("fotoPath") val fotoPath: String?,
    @SerializedName("fechaCreacion") val fechaCreacion: String
)

data class OportunidadResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("titulo") val titulo: String,
    @SerializedName("organizacionId") val organizacionId: Long,
    @SerializedName("contactoId") val contactoId: Long?,
    @SerializedName("ejecutivoId") val ejecutivoId: Long?,
    @SerializedName("montoEstimado") val montoEstimado: Double,
    @SerializedName("fechaEvento") val fechaEvento: String?,
    @SerializedName("ubicacion") val ubicacion: String?,
    @SerializedName("tipoEvento") val tipoEvento: String?,
    @SerializedName("publicoEsperado") val publicoEsperado: Int?,
    @SerializedName("prioridad") val prioridad: String?,
    @SerializedName("estado") val estado: String?,
    @SerializedName("fotoPath") val fotoPath: String?,
    @SerializedName("fechaCreacion") val fechaCreacion: String?
) {
    fun toModel(): Oportunidad = Oportunidad(
        id = id.toInt(),
        titulo = titulo,
        organizacionId = organizacionId.toInt(),
        contactoId = contactoId?.toInt() ?: 0,
        ejecutivoId = ejecutivoId?.toInt(),
        montoEstimado = montoEstimado,
        fechaEvento = fechaEvento ?: "",
        ubicacion = ubicacion ?: "",
        tipoEvento = tipoEvento ?: "",
        publicoEsperado = publicoEsperado ?: 0,
        prioridad = prioridad ?: Prioridades.MEDIA,
        estado = estado ?: EstadosOportunidad.NUEVA,
        fotoPath = fotoPath,
        fechaCreacion = fechaCreacion ?: ""
    )
}

data class ReasignarRequest(
    @SerializedName("ejecutivoId") val ejecutivoId: Long?
)

data class EstadoRequest(
    @SerializedName("estado") val estado: String
)