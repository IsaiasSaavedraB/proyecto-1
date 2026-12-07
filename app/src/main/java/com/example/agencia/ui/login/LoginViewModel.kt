package com.example.agencia.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencia.model.Roles
import com.example.agencia.model.Usuario
import com.example.agencia.model.UsuarioResponse
import com.example.agencia.repository.UsuarioRepository
import com.example.agencia.session.SessionManager
import com.example.agencia.util.validarCorreo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    // 1. Ya no usa AppDatabase ni usuarioDao()
    private val usuarioRepository = UsuarioRepository()

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // Lista opcional desde el backend si aún muestras usuarios de prueba en la UI
    private val _usuariosRemotos = MutableStateFlow<List<Usuario>>(emptyList())
    val usuariosMock: StateFlow<List<Usuario>> = _usuariosRemotos.asStateFlow()

    init {
        cargarUsuariosDesdeBackend()
    }

    private fun cargarUsuariosDesdeBackend() {
        viewModelScope.launch {
            usuarioRepository.obtenerUsuarios().onSuccess { lista ->
                _usuariosRemotos.value = lista.map { mapearAUsuarioLocal(it) }
            }
        }
    }

    fun cambiarCorreo(nuevoCorreo: String) {
        _uiState.update {
            it.copy(correo = nuevoCorreo, errorCorreo = false, mensajeErrorGeneral = null)
        }
    }

    fun cambiarPassword(nuevaPassword: String) {
        _uiState.update {
            it.copy(password = nuevaPassword, errorPassword = false, mensajeErrorGeneral = null)
        }
    }

    fun iniciarSesionConMock(usuario: Usuario) {
        SessionManager.iniciarSesion(usuario)
        _uiState.update { it.copy(loginExitoso = true) }
    }

    fun iniciarSesion() {
        val estado = _uiState.value
        val correoValido = validarCorreo(estado.correo)
        // Nota: Si en el backend permitiste claves de 6+ caracteres, ajusta >= 6 aquí también
        val passwordValida = estado.password.length >= 6

        if (!correoValido) {
            _uiState.update {
                it.copy(
                    errorCorreo = true,
                    mensajeErrorCorreo = "Formato de correo inválido"
                )
            }
            return
        }

        if (!passwordValida) {
            _uiState.update {
                it.copy(
                    errorPassword = true,
                    mensajeErrorPassword = "La contraseña debe tener al menos 6 caracteres"
                )
            }
            return
        }

        _uiState.update { it.copy(cargando = true, mensajeErrorGeneral = null) }

        viewModelScope.launch {
            // 2. Llamada real al endpoint POST /api/usuarios/login
            val resultado = usuarioRepository.login(
                correo = estado.correo.trim(),
                password = estado.password
            )

            resultado.fold(
                onSuccess = { usuarioResponse ->
                    val usuarioLocal = mapearAUsuarioLocal(usuarioResponse)
                    // 3. Guardamos en tu SessionManager con su rol real (USER, EJECUTIVO o ADMIN)
                    SessionManager.iniciarSesion(usuarioLocal)
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            loginExitoso = true
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeErrorGeneral = error.message ?: "Credenciales incorrectas"
                        )
                    }
                }
            )
        }
    }

    // Convierte el DTO del backend a tu modelo Usuario para mantener compatibilidad con SessionManager
    private fun mapearAUsuarioLocal(res: UsuarioResponse): Usuario {
        val rolApp = when (res.rol.uppercase()) {
            "ADMIN", "SUPERVISOR" -> Roles.SUPERVISOR // "Supervisor Comercial"
            else -> Roles.EJECUTIVO                   // "Ejecutivo Comercial"
        }

        return Usuario(
            id = res.id.toInt(),
            nombre = res.nombre,
            apellido = "",
            correo = res.email,
            password = "",
            rol = rolApp
        )
    }

    fun resetEstado() {
        _uiState.value = LoginUiState()
    }
}