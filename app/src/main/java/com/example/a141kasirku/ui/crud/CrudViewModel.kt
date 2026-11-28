package com.example.a141kasirku.ui.crud

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Satu baris data di daftar. values = nilai awal form saat edit. */
data class CrudRow(
    val id: Int,
    val title: String,
    val subtitle: String,
    val values: Map<String, String> = emptyMap()
)

data class CrudUiState(
    val rows: List<CrudRow> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val query: String = ""
)

/**
 * Basis ViewModel untuk layar CRUDS. Subclass hanya perlu menjelaskan
 * cara mengambil (Read/Search), menyimpan (Create/Update), dan menghapus (Delete).
 */
abstract class CrudViewModel : ViewModel() {
    private val _state = MutableStateFlow(CrudUiState())
    val state: StateFlow<CrudUiState> = _state.asStateFlow()
    private var searchJob: Job? = null

    protected abstract suspend fun fetch(query: String): Result<List<CrudRow>>
    protected abstract suspend fun persist(id: Int?, values: Map<String, String>): Result<Unit>
    protected abstract suspend fun destroy(id: Int): Result<Unit>

    protected fun postError(message: String?) = _state.update { it.copy(error = message) }

    fun load() {
        viewModelScope.launch { reload() }
    }

    private suspend fun reload() {
        _state.update { it.copy(loading = true) }
        fetch(_state.value.query)
            .onSuccess { rows -> _state.update { it.copy(rows = rows, loading = false) } }
            .onFailure { e -> _state.update { it.copy(loading = false, error = e.message) } }
    }

    /** Search dengan debounce 300 ms agar tidak memanggil API di setiap ketikan. */
    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            reload()
        }
    }

    fun save(id: Int?, values: Map<String, String>) {
        viewModelScope.launch {
            persist(id, values)
                .onSuccess { reload() }
                .onFailure { e -> postError(e.message) }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            destroy(id)
                .onSuccess { reload() }
                .onFailure { e -> postError(e.message) }
        }
    }

    fun clearError() = postError(null)
}
