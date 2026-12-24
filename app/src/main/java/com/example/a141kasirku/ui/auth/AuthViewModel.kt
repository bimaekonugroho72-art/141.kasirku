package com.example.a141kasirku.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a141kasirku.data.model.User
import com.example.a141kasirku.data.repository.KasirRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface Session {
    data object Loading : Session
    data object LoggedOut : Session
    data class In(val user: User) : Session
}


data class AuthUiState(val loading: Boolean = false, val error: String? = null)

class AuthViewModel(private val repo: KasirRepository) : ViewModel() {

    /** Sesi diturunkan dari DataStore: token dihapus (logout / refresh gagal) -> LoggedOut. */
    val session: StateFlow<Session> = repo.session
        .map { user -> if (user == null) Session.LoggedOut else Session.In(user) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Session.Loading)

    private val _ui = MutableStateFlow(AuthUiState())
    val ui: StateFlow<AuthUiState> = _ui.asStateFlow()

    fun clearError() = _ui.update { it.copy(error = null) }

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _ui.value = AuthUiState(error = "Username dan password wajib diisi")
            return
        }
        launchAuth { repo.login(username, password) }
    }

    fun register(name: String, username: String, password: String, confirm: String) {
        val error = when {
            name.isBlank() -> "Nama wajib diisi"
            username.trim().length < 3 -> "Username minimal 3 karakter"
            password.length < 6 -> "Password minimal 6 karakter"
            password != confirm -> "Konfirmasi password tidak sama"
            else -> null
        }
        if (error != null) {
            _ui.value = AuthUiState(error = error)
            return
        }
        launchAuth { repo.register(name, username, password) }
    }

    fun logout() {
        viewModelScope.launch { repo.logout() }
    }

    private fun launchAuth(block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _ui.value = AuthUiState(loading = true)
            block()
                .onSuccess { _ui.value = AuthUiState() }
                .onFailure { e -> _ui.value = AuthUiState(error = e.message) }
        }
    }
}
