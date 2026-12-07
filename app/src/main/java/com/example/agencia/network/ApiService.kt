package com.example.agencia.network

import com.example.agencia.model.LoginRequest
import com.example.agencia.model.RegistroRequest
import com.example.agencia.model.UsuarioResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("api/usuarios/registro")
    suspend fun registrarUsuario(@Body request: RegistroRequest): Response<UsuarioResponse>

    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<UsuarioResponse>

    @GET("api/usuarios")
    suspend fun obtenerTodos(): Response<List<UsuarioResponse>>

    @GET("api/usuarios/rol/{rol}")
    suspend fun obtenerPorRol(@Path("rol") rol: String): Response<List<UsuarioResponse>>

    // --- ORGANIZACIONES ---
    @GET("api/organizaciones")
    suspend fun obtenerOrganizaciones(): Response<List<OrganizacionResponse>>

    @GET("api/organizaciones/{id}")
    suspend fun obtenerOrganizacionPorId(@Path("id") id: Long): Response<OrganizacionResponse>

    @POST("api/organizaciones")
    suspend fun crearOrganizacion(@Body request: OrganizacionRequest): Response<OrganizacionResponse>

    @PUT("api/organizaciones/{id}")
    suspend fun actualizarOrganizacion(
        @Path("id") id: Long,
        @Body request: OrganizacionRequest
    ): Response<OrganizacionResponse>
    // --- OPORTUNIDADES ---
    @GET("api/oportunidades")
    suspend fun obtenerOportunidades(): Response<List<OportunidadResponse>>

    @GET("api/oportunidades/{id}")
    suspend fun obtenerOportunidadPorId(@Path("id") id: Long): Response<OportunidadResponse>

    @GET("api/oportunidades/ejecutivo/{ejecutivoId}")
    suspend fun obtenerOportunidadesPorEjecutivo(
        @Path("ejecutivoId") ejecutivoId: Long
    ): Response<List<OportunidadResponse>>

    @POST("api/oportunidades")
    suspend fun crearOportunidad(@Body request: OportunidadRequest): Response<OportunidadResponse>

    @PUT("api/oportunidades/{id}")
    suspend fun actualizarOportunidad(
        @Path("id") id: Long,
        @Body request: OportunidadRequest
    ): Response<OportunidadResponse>

    @PATCH("api/oportunidades/{id}/reasignar")
    suspend fun reasignarEjecutivo(
        @Path("id") id: Long,
        @Body request: ReasignarRequest
    ): Response<OportunidadResponse>

    @PATCH("api/oportunidades/{id}/estado")
    suspend fun actualizarEstadoOportunidad(
        @Path("id") id: Long,
        @Body request: EstadoRequest
    ): Response<OportunidadResponse>

    // --- CONTACTOS ---
    @GET("api/contactos")
    suspend fun obtenerContactos(): Response<List<ContactoResponse>>

    @GET("api/contactos/{id}")
    suspend fun obtenerContactoPorId(@Path("id") id: Long): Response<ContactoResponse>

    @GET("api/contactos/organizacion/{organizacionId}")
    suspend fun obtenerContactosPorOrganizacion(
        @Path("organizacionId") organizacionId: Long
    ): Response<List<ContactoResponse>>

    @POST("api/contactos")
    suspend fun crearContacto(@Body request: ContactoRequest): Response<ContactoResponse>

    @PUT("api/contactos/{id}")
    suspend fun actualizarContacto(
        @Path("id") id: Long,
        @Body request: ContactoRequest
    ): Response<ContactoResponse>

    // --- SEGUIMIENTOS ---
    @GET("api/seguimientos")
    suspend fun obtenerSeguimientos(): Response<List<SeguimientoResponse>>

    @GET("api/seguimientos/oportunidad/{oportunidadId}")
    suspend fun obtenerSeguimientosPorOportunidad(
        @Path("oportunidadId") oportunidadId: Long
    ): Response<List<SeguimientoResponse>>

    @POST("api/seguimientos")
    suspend fun crearSeguimiento(@Body request: SeguimientoRequest): Response<SeguimientoResponse>

}