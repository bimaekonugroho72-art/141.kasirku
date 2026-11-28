package com.example.a141kasirku.ui.crud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.a141kasirku.data.model.UserRequest
import com.example.a141kasirku.data.repository.KasirRepository
import com.example.a141kasirku.ui.common.appViewModel

class UserViewModel(private val repo: KasirRepository) : CrudViewModel() {

    override suspend fun fetch(query: String): Result<List<CrudRow>> =
        repo.users(query).map { list ->
            list.map {
                CrudRow(
                    id = it.id,
                    title = it.name,
                    subtitle = "@${it.username} • ${it.role}",
                    values = mapOf("name" to it.name, "username" to it.username, "role" to it.role)
                )
            }
        }

    override suspend fun persist(id: Int?, values: Map<String, String>): Result<Unit> {
        val password = values["password"]?.takeIf { it.isNotBlank() }
        if (id == null && password == null) return Result.failure(Exception("Password wajib diisi"))
        val req = UserRequest(
            name = values["name"].orEmpty().trim(),
            username = values["username"].orEmpty().trim(),
            password = password,
            role = values["role"].orEmpty().ifBlank { "kasir" }
        )
        return (if (id == null) repo.addUser(req) else repo.updateUser(id, req)).map { }
    }

    override suspend fun destroy(id: Int): Result<Unit> = repo.deleteUser(id).map { }
}

@Composable
fun UserScreen() {
    val vm = appViewModel { UserViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()
    CrudScreen(
        title = "Pengguna",
        fields = listOf(
            FieldDef("name", "Nama lengkap"),
            FieldDef("username", "Username"),
            FieldDef("password", "Password (kosongkan jika tidak diubah)", required = false, password = true),
            FieldDef("role", "Role", options = listOf("admin" to "Admin", "kasir" to "Kasir"), default = "kasir")
        ),
        state = state,
        onLoad = vm::load,
        onQueryChange = vm::onQueryChange,
        onSave = vm::save,
        onDelete = vm::delete,
        onErrorShown = vm::clearError
    )
}
