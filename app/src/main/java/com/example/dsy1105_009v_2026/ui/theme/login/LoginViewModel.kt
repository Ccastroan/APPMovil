package com.example.dsy1105_009v_2026.ui.theme.login

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_009v_2026.data.SolicitudDatabase
import com.example.dsy1105_009v_2026.model.UsuarioEntity
import com.example.dsy1105_009v_2026.repository.AuthRepository
import kotlinx.coroutines.launch

class LoginViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AuthRepository(SolicitudDatabase.getDatabase(app).usuarioDao())

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onUsernameChange(value: String) {
        uiState = uiState.copy(username = value, error = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, error = null)
    }

    fun submit(onSuccess: (UsuarioEntity) -> Unit) {
        if (uiState.username.isBlank() || uiState.password.isBlank()) {
            uiState = uiState.copy(error = "Ingresa usuario y contraseña")
            return
        }
        uiState = uiState.copy(isLoading = true, error = null)
        viewModelScope.launch {
            val usuario = repo.login(uiState.username.trim(), uiState.password)
            uiState = uiState.copy(isLoading = false)
            if (usuario != null) onSuccess(usuario)
            else uiState = uiState.copy(error = "Credenciales inválidas")
        }
    }
}
