package com.example.a141kasirku.ui.crud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.a141kasirku.data.model.CustomerRequest
import com.example.a141kasirku.data.repository.KasirRepository
import com.example.a141kasirku.ui.common.appViewModel

class CustomerViewModel(private val repo: KasirRepository) : CrudViewModel() {

    override suspend fun fetch(query: String): Result<List<CrudRow>> =
        repo.customers(query).map { list ->
            list.map {
                CrudRow(
                    id = it.id,
                    title = it.name,
                    subtitle = listOfNotNull(it.phone, it.address).filter { s -> s.isNotBlank() }
                        .joinToString(" • ").ifBlank { "Tanpa kontak" },
                    values = mapOf(
                        "name" to it.name,
                        "phone" to it.phone.orEmpty(),
                        "address" to it.address.orEmpty()
                    )
                )
            }
        }

    override suspend fun persist(id: Int?, values: Map<String, String>): Result<Unit> {
        val req = CustomerRequest(
            values["name"].orEmpty().trim(),
            values["phone"]?.trim(),
            values["address"]?.trim()
        )
        return (if (id == null) repo.addCustomer(req) else repo.updateCustomer(id, req)).map { }
    }

    override suspend fun destroy(id: Int): Result<Unit> = repo.deleteCustomer(id).map { }
}

@Composable
fun CustomerScreen(role: String) {
    val vm = appViewModel { CustomerViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()
    CrudScreen(
        title = "Pelanggan",
        fields = listOf(
            FieldDef("name", "Nama pelanggan"),
            FieldDef("phone", "No. HP", KeyboardType.Phone, required = false),
            FieldDef("address", "Alamat", required = false)
        ),
        state = state,
        onLoad = vm::load,
        onQueryChange = vm::onQueryChange,
        onSave = vm::save,
        onDelete = vm::delete,
        onErrorShown = vm::clearError,
        canDelete = role == "admin" // kasir boleh tambah/ubah, hapus hanya admin
    )
}
