package com.example.agencia.ui.usuarios

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencia.model.Roles
import com.example.agencia.model.Usuario
import com.example.agencia.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsuariosViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = UsuarioRepository()

    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val usuarios: StateFlow<List<Usuario>> = _usuarios.asStateFlow()

    init {
        cargarUsuarios()
    }

    fun cargarUsuarios() {
        viewModelScope.launch {
            repository.obtenerUsuarios().onSuccess { listaRemota ->
                _usuarios.value = listaRemota.map { res ->
                    val rolApp = when (res.rol.uppercase()) {
                        "ADMIN", "SUPERVISOR" -> Roles.SUPERVISOR
                        else -> Roles.EJECUTIVO
                    }
                    Usuario(
                        id = res.id.toInt(),
                        nombre = res.nombre,
                        apellido = "",
                        correo = res.email,
                        password = "",
                        rol = rolApp
                    )
                }
            }
        }
    }
}
