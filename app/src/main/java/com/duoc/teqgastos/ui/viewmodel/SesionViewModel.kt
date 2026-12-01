package com.duoc.teqgastos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.teqgastos.data.repository.CatalogoRepository
import com.duoc.teqgastos.data.repository.Resultado
import com.duoc.teqgastos.data.repository.SIN_CONEXION
import com.duoc.teqgastos.model.LoginUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Login simulado contra ms-catalogo (RF3.4)
class SesionViewModel(private val repository: CatalogoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado

    fun onUsernameChange(valor: String) {
        _estado.value = _estado.value.copy(username = valor, error = null)
    }

    fun onPasswordChange(valor: String) {
        _estado.value = _estado.value.copy(password = valor, error = null)
    }

    fun iniciarSesion() {
        val username = _estado.value.username
        val password = _estado.value.password
        if (username.isBlank() || password.isBlank()) {
            _estado.value = _estado.value.copy(error = "Ingrese usuario y contraseña")
            return
        }
        _estado.value = _estado.value.copy(cargando = true, error = null)

        viewModelScope.launch {
            val resultado = repository.login(username, password)
            when (resultado) {
                is Resultado.Exito -> {
                    _estado.value = _estado.value.copy(cargando = false, usuario = resultado.datos, password = "")
                }
                is Resultado.Error -> {
                    val mensaje = when (resultado.codigo) {
                        401 -> "Usuario o contraseña incorrectos"
                        SIN_CONEXION -> "No hay conexión con ms-catalogo (puerto 8081)"
                        else -> resultado.mensaje
                    }
                    _estado.value = _estado.value.copy(cargando = false, error = mensaje)
                }
            }
        }
    }

    fun cerrarSesion() {
        _estado.value = LoginUiState()
    }
}
