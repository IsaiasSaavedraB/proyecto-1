package com.example.agencia.ui.registro

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencia.repository.UsuarioRepository
import com.example.agencia.util.passwordsCoinciden
import com.example.agencia.util.validarApellido
import com.example.agencia.util.validarCorreo
import com.example.agencia.util.validarNombre
import com.example.agencia.util.validarPassword
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistroViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = UsuarioRepository()

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun cambiarNombre(nuevoNombre: String) {
        _uiState.update { it.copy(nombre = nuevoNombre) }
    }

    fun cambiarApellido(nuevoApellido: String) {
        _uiState.update { it.copy(apellido = nuevoApellido) }
    }

    fun cambiarCorreo(nuevoCorreo: String) {
        _uiState.update { it.copy(correo = nuevoCorreo) }
    }

    fun cambiarPassword(nuevoPassword: String) {
        _uiState.update { it.copy(password = nuevoPassword) }
    }

    fun cambiarRepetirPassword(nuevoRepetirPassword: String) {
        _uiState.update { it.copy(repetirPassword = nuevoRepetirPassword) }
    }

    fun cambiarTerminos(nuevoTerminos: Boolean) {
        _uiState.update { it.copy(aceptaTerminos = nuevoTerminos) }
    }

    fun registrar() {
        val estado = _uiState.value
        val errorNombre = !validarNombre(estado.nombre)
        val errorApellido = !validarApellido(estado.apellido)
        val errorCorreo = !validarCorreo(estado.correo)
        val errorPassword = !validarPassword(estado.password)
        val errorRepetirPassword = !passwordsCoinciden(estado.password, estado.repetirPassword)
        val errorTerminos = !estado.aceptaTerminos

        _uiState.update {
            it.copy(
                errorNombre = errorNombre,
                errorApellido = errorApellido,
                errorCorreo = errorCorreo,
                errorPassword = errorPassword,
                errorRepetirPassword = errorRepetirPassword,
                errorTerminos = errorTerminos,
            )
        }

        val formularioValido = !errorNombre &&
                !errorApellido &&
                !errorCorreo &&
                !errorPassword &&
                !errorRepetirPassword &&
                !errorTerminos

        if (formularioValido) {
            // Unimos nombre y apellido para enviarlos al campo "nombre" del backend
            val nombreCompleto = "${estado.nombre.trim()} ${estado.apellido.trim()}"

            viewModelScope.launch {
                _uiState.update { it.copy(cargando = true, mensajeErrorGeneral = null) }

                // 2. Llamamos a repository.registrar(...) en vez de guardar(usuario)
                val resultado = repository.registrar(
                    nombre = nombreCompleto,
                    correo = estado.correo.trim(),
                    password = estado.password
                )

                resultado.fold(
                    onSuccess = {
                        _uiState.update {
                            it.copy(
                                cargando = false,
                                registroExitoso = true
                            )
                        }
                    },
                    onFailure = { error ->
                        _uiState.update {
                            it.copy(
                                cargando = false,
                                mensajeErrorGeneral = error.message ?: "Error al registrar usuario"
                            )
                        }
                    }
                )
            }
        }
    }
}