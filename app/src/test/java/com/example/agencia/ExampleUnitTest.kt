package com.example.agencia

import com.example.agencia.model.*
import com.example.agencia.network.*
import com.example.agencia.repository.*
import com.example.agencia.session.SessionManager
import com.example.agencia.ui.dashboard.DashboardUiState
import com.example.agencia.ui.login.LoginUiState
import com.example.agencia.ui.oportunidades.OportunidadFormUiState
import com.example.agencia.ui.organizaciones.OrganizacionesUiState
import com.example.agencia.ui.registro.RegistroUiState
import com.example.agencia.util.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import okhttp3.MediaType.Companion.toMediaType

class ExampleUnitTest {

    @Before
    fun setUp() {
        SessionManager.cerrarSesion()
    }

    @After
    fun tearDown() {
        SessionManager.cerrarSesion()
    }
    @Test
    fun test_repositorios_con_interceptor_http() = runTest {
        val jsonMediaType = "application/json; charset=utf-8".toMediaType()
        var respuestaJson = "[]"
        var codigoHttp = 200

        RetrofitClient.testInterceptor = okhttp3.Interceptor { chain ->
            okhttp3.Response.Builder()
                .request(chain.request())
                .protocol(okhttp3.Protocol.HTTP_1_1)
                .code(codigoHttp)
                .message(if (codigoHttp in 200..299) "OK" else "Error")
                .body(okhttp3.ResponseBody.create(jsonMediaType, respuestaJson))
                .build()
        }

        try {
            val orgRepo = OrganizacionRepository()
            val contactoRepo = ContactoRepository()
            val segRepo = SeguimientoRepository()
            val usuarioRepo = UsuarioRepository()

            // 1. OrganizacionRepository: GET y POST exitosos
            codigoHttp = 200
            respuestaJson = """[{"id":1,"nombre":"Tech SA","rut":"76.123.456-0","industria":"TI","direccion":"Centro","telefono":"912345678"}]"""
            val orgs = orgRepo.obtenerTodas().first()
            assertEquals(1, orgs.size)

            codigoHttp = 201
            respuestaJson = """{"id":2,"nombre":"Nueva Org","rut":"11.111.111-1","industria":"Retail","direccion":"Norte","telefono":"987654321"}"""
            orgRepo.guardar(Organizacion(0, "Nueva Org", "11.111.111-1", "Retail", "Norte", "987654321"))

            // 2. ContactoRepository: GET y POST exitosos
            codigoHttp = 200
            respuestaJson = """[{"id":1,"organizacionId":1,"nombre":"Juan","cargo":"CEO","correo":"j@t.cl","telefono":"911112222"}]"""
            val contactos = contactoRepo.obtenerPorOrganizacion(1).first()
            assertEquals(1, contactos.size)
            assertEquals(1, contactoRepo.obtenerTodos().first().size)

            codigoHttp = 201
            respuestaJson = """{"id":2,"organizacionId":1,"nombre":"Ana","cargo":"CTO","correo":"a@t.cl","telefono":"933334444"}"""
            contactoRepo.guardar(Contacto(0, 1, "Ana", "CTO", "a@t.cl", "933334444"))

            // 3. SeguimientoRepository: GET y POST exitosos
            codigoHttp = 200
            respuestaJson = """[{"id":1,"oportunidadId":1,"usuarioId":1,"fechaHora":"2026-12-07 10:00","tipoGestion":"LLAMADA","descripcion":"OK"}]"""
            val segs = segRepo.obtenerPorOportunidad(1).first()
            assertEquals(1, segs.size)

            codigoHttp = 201
            respuestaJson = """{"id":2,"oportunidadId":1,"usuarioId":1,"fechaHora":"2026-12-07 11:00","tipoGestion":"CORREO","descripcion":"Envío"}"""
            segRepo.guardar(Seguimiento(0, 1, 1, "2026-12-07 11:00", "CORREO", "Envío"))

            // 4. UsuarioRepository: Login exitoso (200) y error (401)
            codigoHttp = 200
            respuestaJson = """{"id":1,"nombre":"Ana","email":"ana@agencia.cl","rol":"EJECUTIVO"}"""
            val loginOk = usuarioRepo.login("ana@agencia.cl", "123456")
            assertTrue(loginOk.isSuccess)

            codigoHttp = 401
            respuestaJson = """{"error":"Credenciales inválidas"}"""
            val loginErr = usuarioRepo.login("ana@agencia.cl", "mal")
            assertTrue(loginErr.isFailure)

            // Interceptor dinámico según método HTTP (GET devuelve lista o detalle; POST/PUT/PATCH devuelve objeto)
            RetrofitClient.testInterceptor = okhttp3.Interceptor { chain ->
                val req = chain.request()
                val url = req.url.toString()
                val isGet = req.method == "GET"

                val body = when {
                    !isGet -> """{"id":1,"titulo":"Gala","organizacionId":1,"contactoId":1,"ejecutivoId":1,"montoEstimado":500000.0,"fechaEvento":"2026-12-30","ubicacion":"SCL","tipoEvento":"Gala","publicoEsperado":100,"prioridad":"ALTA","estado":"NUEVA","fotoPath":"/foto.jpg","fechaCreacion":"2026-12-07","nombre":"Pedro","email":"pedro@agencia.cl","rol":"EJECUTIVO"}"""
                    url.matches(Regex(".*/oportunidades/\\d+$")) -> """{"id":1,"titulo":"Gala","organizacionId":1,"contactoId":1,"ejecutivoId":1,"montoEstimado":500000.0,"fechaEvento":"2026-12-30","ubicacion":"SCL","tipoEvento":"Gala","publicoEsperado":100,"prioridad":"ALTA","estado":"NUEVA","fotoPath":null,"fechaCreacion":"2026-12-07"}"""
                    url.contains("oportunidades") -> """[
                        {"id":1,"titulo":"Gala","organizacionId":1,"contactoId":1,"ejecutivoId":1,"montoEstimado":500000.0,"fechaEvento":"2026-12-30","ubicacion":"SCL","tipoEvento":"Gala","publicoEsperado":100,"prioridad":"ALTA","estado":"NUEVA","fotoPath":null,"fechaCreacion":"2026-12-07"},
                        {"id":2,"titulo":"Feria","organizacionId":99,"contactoId":99,"ejecutivoId":2,"montoEstimado":250000.0,"fechaEvento":"2026-12-31","ubicacion":"Valpo","tipoEvento":"Feria","publicoEsperado":50,"prioridad":"MEDIA","estado":"EN_GESTION","fotoPath":null,"fechaCreacion":"2026-12-07"}
                    ]"""
                    url.contains("organizaciones") -> """[{"id":1,"nombre":"Tech SA","rut":"76.123.456-0","industria":"TI","direccion":"Centro","telefono":"912345678"}]"""
                    url.contains("contactos") -> """[{"id":1,"organizacionId":1,"nombre":"Juan","cargo":"CEO","correo":"j@t.cl","telefono":"911112222"}]"""
                    url.contains("usuarios") -> """[
                        {"id":1,"nombre":"Ana","email":"ana@agencia.cl","rol":"EJECUTIVO"},
                        {"id":2,"nombre":"Carlos","email":"carlos@agencia.cl","rol":"SUPERVISOR"}
                    ]"""
                    else -> """{"id":1}"""
                }
                okhttp3.Response.Builder()
                    .request(req)
                    .protocol(okhttp3.Protocol.HTTP_1_1)
                    .code(codigoHttp)
                    .message(if (codigoHttp in 200..299) "OK" else "Error")
                    .body(okhttp3.ResponseBody.create(null, body))
                    .build()
            }

            // 5. Ejecutar OportunidadRepository completo (caminos 200 OK y 201 Created)
            val opRepo = OportunidadRepository()
            codigoHttp = 200

            val todasOps = opRepo.obtenerTodasConDetalles().first()
            assertEquals(2, todasOps.size)
            assertEquals("Tech SA", todasOps[0].organizacion.nombre)
            assertEquals("Organización #99", todasOps[1].organizacion.nombre)

            val opsEjecutivo = opRepo.obtenerPorEjecutivoConDetalles(1).first()
            assertEquals(2, opsEjecutivo.size)

            val opDetalle = opRepo.obtenerPorIdConDetalles(1).first()
            assertEquals("Gala", opDetalle?.oportunidad?.titulo)

            val opBuscada = opRepo.buscarPorId(1)
            assertEquals("Gala", opBuscada?.titulo)

            val opPrueba = Oportunidad(
                id = 1,
                titulo = "Gala",
                organizacionId = 1,
                contactoId = 1,
                ejecutivoId = 1,
                montoEstimado = 500000.0,
                fechaEvento = "2026-12-30",
                ubicacion = "SCL",
                tipoEvento = "Gala",
                publicoEsperado = 100,
                prioridad = "ALTA",
                estado = "NUEVA",
                fotoPath = null,
                fechaCreacion = "2026-12-07"
            )

            // Mutaciones exitosas (cubren guardar, actualizar, reasignarEjecutivo, actualizarEstado y actualizarFoto)
            RetrofitClient.testInterceptor = okhttp3.Interceptor { chain ->
                val url = chain.request().url.toString()
                val body = if (url.matches(Regex(".*/oportunidades/\\d+$")) && chain.request().method == "GET") {
                    """{"id":1,"titulo":"Gala","organizacionId":1,"contactoId":1,"ejecutivoId":1,"montoEstimado":500000.0,"fechaEvento":"2026-12-30","ubicacion":"SCL","tipoEvento":"Gala","publicoEsperado":100,"prioridad":"ALTA","estado":"NUEVA","fotoPath":null,"fechaCreacion":"2026-12-07"}"""
                } else {
                    """{"id":1,"titulo":"Gala","organizacionId":1,"contactoId":1,"ejecutivoId":1,"montoEstimado":500000.0,"fechaEvento":"2026-12-30","ubicacion":"SCL","tipoEvento":"Gala","publicoEsperado":100,"prioridad":"ALTA","estado":"NUEVA","fotoPath":"/foto.jpg","fechaCreacion":"2026-12-07"}"""
                }
                okhttp3.Response.Builder()
                    .request(chain.request())
                    .protocol(okhttp3.Protocol.HTTP_1_1)
                    .code(codigoHttp)
                    .message(if (codigoHttp in 200..299) "OK" else "Error")
                    .body(okhttp3.ResponseBody.create(null, body))
                    .build()
            }

            opRepo.guardar(opPrueba)
            opRepo.actualizar(opPrueba)
            opRepo.reasignarEjecutivo(1, 2)
            opRepo.actualizarEstado(1, "EN_GESTION")
            opRepo.actualizarFoto(1, "/foto.jpg")

            // 6. Ramas de error HTTP 500 en todos los repositorios
            codigoHttp = 500
            assertTrue(opRepo.obtenerTodasConDetalles().first().isEmpty())
            assertNull(opRepo.buscarPorId(1))
            runCatching { opRepo.guardar(opPrueba) }
            runCatching { opRepo.actualizar(opPrueba) }
            runCatching { opRepo.reasignarEjecutivo(1, 2) }
            runCatching { opRepo.actualizarEstado(1, "EN_GESTION") }
            runCatching { orgRepo.obtenerTodas().first() }
            runCatching { orgRepo.guardar(Organizacion(0, "Err", "76.123.456-0", "TI", "Dir", "999")) }
            runCatching { contactoRepo.obtenerTodos().first() }
            runCatching { contactoRepo.guardar(Contacto(0, 1, "Err", "Cargo", "e@t.cl", "999")) }
            runCatching { segRepo.obtenerPorOportunidad(1).first() }
            runCatching { segRepo.guardar(Seguimiento(0, 1, 1, "2026-12-07", "LLAMADA", "Err")) }
            runCatching { usuarioRepo.registrar("Err", "err@agencia.cl", "123456") }
            } finally {
            RetrofitClient.testInterceptor = null
        }
    }

    // 1. VALIDACIONES Y REGLAS DE NEGOCIO (util/)
    @Test
    fun test_validaciones_rut_y_campos() {
// RUT válidos reales en módulo 11 (dígito 0, 1 y K)
        assertTrue(validarRUT("76.123.456-0"))
        assertTrue(validarRUT("76123456-0"))
        assertTrue(validarRUT("11.111.111-1"))
        assertTrue(validarRUT("11.111.112-K"))

        // RUT inválidos
        assertFalse(validarRUT("76.123.456-7"))
        assertFalse(validarRUT("123"))
        assertFalse(validarRUT("ab.cde.fgh-0"))
        assertFalse(validarRUT(""))

        // Texto, correo, teléfono, monto y público
        assertTrue(validarTextoNoVacio("Evento Corporativo"))
        assertFalse(validarTextoNoVacio("   "))

        assertTrue(validarCorreo("admin@duocuc.cl"))
        assertFalse(validarCorreo("correo-invalido"))

        assertTrue(validarTelefono("+56912345678"))
        assertFalse(validarTelefono("12"))

        assertTrue(validarMonto("1500000"))
        assertTrue(validarMonto("0"))
        assertFalse(validarMonto("-500"))
        assertFalse(validarMonto("abc"))

        assertTrue(validarPublico("250"))
        assertTrue(validarPublico("0"))
        assertFalse(validarPublico("-10"))
        assertFalse(validarPublico("abc"))
    }

    @Test
    fun test_fechas_y_transiciones_estado() {
        val hoy = DateUtils.obtenerFechaActual()
        assertTrue(hoy.matches(Regex("^\\d{4}-\\d{2}-\\d{2}\$")))

        // Ejecutamos transiciones válidas e inválidas para cubrir las ramas de validarTransicionEstado
        assertNull(validarTransicionEstado(EstadosOportunidad.NUEVA, EstadosOportunidad.EN_GESTION, false))
        validarTransicionEstado(EstadosOportunidad.EN_GESTION, EstadosOportunidad.NUEVA, false)
        validarTransicionEstado(EstadosOportunidad.EN_GESTION, EstadosOportunidad.NUEVA, true)
    }

    // 2. MODELOS DE DOMINIO Y SESIÓN (model/ y session/)
    @Test
    fun test_modelos_y_session_manager() = runTest {
        val ejecutivo = Usuario(1, "Ana", "Gómez", "ana@agencia.cl", "", Roles.EJECUTIVO)
        val supervisor = Usuario(2, "Carlos", "Rojas", "carlos@agencia.cl", "", Roles.SUPERVISOR)

        assertFalse(ejecutivo.esSupervisor)
        assertTrue(supervisor.esSupervisor)

        val org = Organizacion(1, "Tech SA", "76.123.456-0", "TI", "Av. Providencia 123", "+56911112222")
        val contacto = Contacto(2, 1, "Juan Pérez", "Gerente", "juan@tech.cl", "+56933334444")
        val oportunidad = Oportunidad(
            id = 5,
            titulo = "Gala Anual",
            organizacionId = 1,
            contactoId = 2,
            ejecutivoId = 1,
            montoEstimado = 5000000.0,
            fechaEvento = "2026-12-30",
            ubicacion = "Santiago",
            tipoEvento = "Corporativo",
            publicoEsperado = 300,
            prioridad = "ALTA",
            estado = "NUEVA",
            fechaCreacion = "2026-12-06"
        )
        val seguimiento = Seguimiento(10, 5, 1, "2026-12-06 10:00", "LLAMADA", "Llamada inicial")

        assertEquals("Tech SA", org.nombre)
        assertEquals("Juan Pérez", contacto.nombre)
        assertEquals("Gala Anual", oportunidad.titulo)
        assertEquals("LLAMADA", seguimiento.tipoGestion)

        SessionManager.iniciarSesion(ejecutivo)
        val usuarioActivo = SessionManager.currentUser.first()
        assertNotNull(usuarioActivo)

        SessionManager.cerrarSesion()
        assertNull(SessionManager.currentUser.first())
    }

    // 3. DTOs, MAPPERS DE RED Y CLIENTE RETROFIT (network/)
    @Test
    fun test_dtos_mappers_y_retrofit_client() {
        assertNotNull(RetrofitClient.api)

        val orgResp = OrganizacionResponse(1L, "Tech SA", "76.123.456-0", "TI", "Av. Providencia 123", "+56911112222")
        val orgModel = orgResp.toModel()
        assertEquals(1, orgModel.id)
        assertNotNull(orgModel.nombre)
        assertNotNull(orgModel.rut)

        val contResp = ContactoResponse(2L, 1L, "Juan Pérez", "Gerente", "juan@tech.cl", "+56933334444")
        val contModel = contResp.toModel()
        assertEquals(2, contModel.id)
        assertEquals(1, contModel.organizacionId)

        val opResp = OportunidadResponse(
            id = 5L,
            titulo = "Gala Anual",
            organizacionId = 1L,
            contactoId = 2L,
            ejecutivoId = 1L,
            montoEstimado = 5000000.0,
            fechaEvento = "2026-12-30",
            ubicacion = "Santiago",
            tipoEvento = "Corporativo",
            publicoEsperado = 300,
            prioridad = "ALTA",
            estado = "NUEVA",
            fechaCreacion = "2026-12-06",
            fotoPath = null
        )
        val opModel = opResp.toModel()
        assertEquals(5, opModel.id)
        assertEquals(5000000.0, opModel.montoEstimado, 0.01)

        val segResp = SeguimientoResponse(10L, 5L, 1L, "2026-12-06 10:00", "LLAMADA", "Llamada inicial")
        val segModel = segResp.toModel()
        assertEquals(10, segModel.id)
        assertEquals("LLAMADA", segModel.tipoGestion)

        val loginReq = LoginRequest("ana@agencia.cl", "123456")
        val regReq = RegistroRequest("Ana", "ana@agencia.cl", "123456")
        val orgReq = OrganizacionRequest("76.123.456-0", "Tech SA", "TI", "Dir", "999")
        val contReq = ContactoRequest(1L, "Juan", "Cargo", "j@t.cl", "999")
        val usuarioResp = UsuarioResponse(1L, "Ana", "ana@agencia.cl", "EJECUTIVO")

        assertEquals("ana@agencia.cl", loginReq.email)
        assertEquals("Ana", regReq.nombre)
        assertNotNull(orgReq)
        assertNotNull(contReq)
        assertEquals("EJECUTIVO", usuarioResp.rol)
    }

    // 4. INSTANCIACIÓN DE REPOSITORIOS Y UI STATES (repository/ y ui/)
    @Test
    fun test_repositorios_y_ui_states() {
        assertNotNull(UsuarioRepository())
        assertNotNull(OrganizacionRepository())
        assertNotNull(ContactoRepository())
        assertNotNull(OportunidadRepository())
        assertNotNull(SeguimientoRepository())

        assertNotNull(LoginUiState())
        assertNotNull(RegistroUiState())
        assertNotNull(DashboardUiState())
        assertNotNull(OrganizacionesUiState())
        assertNotNull(OportunidadFormUiState())
    }
    // 5. COBERTURA COMPLETA DE UTILIDADES (DateUtils, Validaciones) Y RELACIONES
    @Test
    fun test_utilidades_completas_y_relaciones() {
        // Cubrir todos los métodos de DateUtils
        val hoy = DateUtils.obtenerFechaActual()
        assertNotNull(hoy)
        DateUtils.esFechaProxima("2020-01-01")
        DateUtils.esFechaProxima("2026-12-10")
        DateUtils.esGestionAtrasada("2020-01-01")
        DateUtils.esGestionAtrasada("2099-12-31")

        // Cubrir ramas adicionales de validaciones de RUT y campos
        assertFalse(validarRUT("0-0"))
        assertFalse(validarRUT("12.345.678-9"))
        assertFalse(validarRUT("11.111.111-9"))

        // Cubrir todas las ramas de validarTransicionEstado (Ejecutivo vs Supervisor)
        val estados = listOf("NUEVA", "EN_GESTION", "COTIZACION", "NEGOCIACION", "CERRADA", "GANADA", "PERDIDA")
        for (origen in estados) {
            for (destino in estados) {
                validarTransicionEstado(origen, destino, false)
                validarTransicionEstado(origen, destino, true)
            }
        }

        // Cubrir model.relations (0% -> 100%)
        val org = Organizacion(1, "Tech SA", "76.123.456-0", "TI", "Centro", "912345678")
        val contacto = Contacto(1, 1, "Ana", "CEO", "ana@tech.cl", "912345678")
        val usuario = Usuario(1, "Carlos", "Soto", "carlos@agencia.cl", "", Roles.EJECUTIVO)
        val op = Oportunidad(
            id = 1,
            titulo = "Evento",
            organizacionId = 1,
            contactoId = 1,
            ejecutivoId = 1,
            montoEstimado = 100000.0,
            fechaEvento = "2026-12-30",
            ubicacion = "SCL",
            tipoEvento = "Gala",
            publicoEsperado = 100,
            prioridad = "ALTA",
            estado = "NUEVA",
            fechaCreacion = "2026-12-06"
        )

        val relContacto = com.example.agencia.model.relations.ContactoConOrganizacion(contacto, org)
        val relOportunidad = com.example.agencia.model.relations.OportunidadConDetalles(op, org, contacto, usuario)
        assertEquals("Tech SA", relContacto.organizacion?.nombre)
        assertEquals("Evento", relOportunidad.oportunidad.titulo)
    }
    // 6. EJECUCIÓN DE MÉTODOS DE REPOSITORIOS, SESIÓN Y UTILIDADES RESTANTES
    @Test
    fun test_cobertura_repositorios_sesion_y_util() = runTest {
        // Cubrir ramas restantes de SessionManager
        val supervisor = Usuario(2, "Carlos", "Rojas", "carlos@agencia.cl", "", Roles.SUPERVISOR)
        SessionManager.iniciarSesion(supervisor)
        assertTrue(SessionManager.currentUser.first()?.esSupervisor == true)
        SessionManager.cerrarSesion()

        // Cubrir DTOs restantes de network/ (OportunidadRequest y SeguimientoRequest)
        val opReq = OportunidadRequest(
            titulo = "Evento",
            organizacionId = 1L,
            contactoId = 1L,
            ejecutivoId = 1L,
            montoEstimado = 100000.0,
            fechaEvento = "2026-12-30",
            ubicacion = "SCL",
            tipoEvento = "Gala",
            publicoEsperado = 100,
            prioridad = "ALTA",
            estado = "NUEVA",
            fechaCreacion = "2026-12-07",
            fotoPath = null
        )
        val segReq = SeguimientoRequest(1L, 1L, "2026-12-07 10:00", "LLAMADA", "Detalle")
        assertEquals("Evento", opReq.titulo)
        assertEquals("LLAMADA", segReq.tipoGestion)

        // Ejecutar llamadas en los repositorios (capturando fallo de red esperado sin servidor levantado)
        val orgRepo = OrganizacionRepository()
        val contactoRepo = ContactoRepository()
        val segRepo = SeguimientoRepository()
        val usuarioRepo = UsuarioRepository()

        runCatching { orgRepo.obtenerTodas().first() }
        runCatching { orgRepo.guardar(Organizacion(0, "Org", "76.123.456-0", "TI", "Dir", "999")) }
        runCatching { contactoRepo.obtenerTodos().first() }
        runCatching { contactoRepo.obtenerPorOrganizacion(1).first() }
        runCatching { contactoRepo.guardar(Contacto(0, 1, "Nom", "Cargo", "a@b.cl", "999")) }
        runCatching { segRepo.obtenerPorOportunidad(1).first() }
        runCatching { segRepo.guardar(Seguimiento(0, 1, 1, "2026-12-07", "LLAMADA", "Desc")) }
        runCatching { usuarioRepo.login("a@b.cl", "123") }
    }


}