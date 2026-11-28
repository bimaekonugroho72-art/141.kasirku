package com.example.a141kasirku.ui.crud

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.a141kasirku.data.model.TransactionUpdateRequest
import com.example.a141kasirku.data.repository.KasirRepository
import com.example.a141kasirku.ui.common.appViewModel
import com.example.a141kasirku.ui.common.rupiah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistoryViewModel(private val repo: KasirRepository) : CrudViewModel() {

    private val _customerOptions = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val customerOptions: StateFlow<List<Pair<String, String>>> = _customerOptions.asStateFlow()

    // Isi struk (dibaca dari file lokal) yang sedang ditampilkan
    private val _receipt = MutableStateFlow<String?>(null)
    val receipt: StateFlow<String?> = _receipt.asStateFlow()

    fun loadCustomers() {
        viewModelScope.launch {
            repo.customers(null).onSuccess { list ->
                _customerOptions.value = listOf("" to "Umum") + list.map { it.id.toString() to it.name }
            }
        }
    }

    /** Ambil detail transaksi -> simpan ke file lokal -> baca kembali dari file -> tampilkan. */
    fun showReceipt(id: Int) {
        viewModelScope.launch {
            repo.transaction(id)
                .onSuccess { trx ->
                    repo.saveReceipt(trx)
                    _receipt.value = repo.readReceipt(id)
                }
                .onFailure { e -> postError(e.message) }
        }
    }

    fun closeReceipt() {
        _receipt.value = null
    }

    override suspend fun fetch(query: String): Result<List<CrudRow>> =
        repo.transactions(query).map { list ->
            list.map {
                CrudRow(
                    id = it.id,
                    title = "#${it.id} • ${it.total.rupiah()}",
                    subtitle = "${it.createdAt.take(16)} • ${it.cashierName ?: "-"} • " +
                        "${it.customerName ?: "Umum"} • ${it.paymentMethod}",
                    values = mapOf(
                        "customerId" to (it.customerId?.toString() ?: ""),
                        "paymentMethod" to it.paymentMethod,
                        "note" to it.note.orEmpty()
                    )
                )
            }
        }

    override suspend fun persist(id: Int?, values: Map<String, String>): Result<Unit> {
        if (id == null) return Result.failure(Exception("Transaksi dibuat dari halaman Kasir"))
        val req = TransactionUpdateRequest(
            customerId = values["customerId"]?.toIntOrNull(),
            paymentMethod = values["paymentMethod"].orEmpty().ifBlank { "tunai" },
            note = values["note"]?.trim()
        )
        return repo.updateTransaction(id, req).map { }
    }

    override suspend fun destroy(id: Int): Result<Unit> = repo.deleteTransaction(id).map { }
}

@Composable
fun HistoryScreen(role: String) {
    val vm = appViewModel { HistoryViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()
    val customers by vm.customerOptions.collectAsStateWithLifecycle()
    val receipt by vm.receipt.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.loadCustomers() }

    val fields = remember(customers) {
        listOf(
            FieldDef("customerId", "Pelanggan", options = customers.ifEmpty { listOf("" to "Umum") }),
            FieldDef(
                "paymentMethod", "Metode bayar", default = "tunai",
                options = listOf("tunai" to "Tunai", "qris" to "QRIS", "transfer" to "Transfer")
            ),
            FieldDef("note", "Catatan", required = false)
        )
    }
    val isAdmin = role == "admin" // kasir hanya melihat riwayat miliknya
    CrudScreen(
        title = "Transaksi",
        fields = fields,
        state = state,
        onLoad = vm::load,
        onQueryChange = vm::onQueryChange,
        onSave = vm::save,
        onDelete = vm::delete,
        onErrorShown = vm::clearError,
        canCreate = false,
        canEdit = isAdmin,
        canDelete = isAdmin,
        rowAction = { row ->
            IconButton(onClick = { vm.showReceipt(row.id) }) {
                Icon(Icons.Default.Description, contentDescription = "Lihat struk")
            }
        }
    )

    receipt?.let { text ->
        AlertDialog(
            onDismissRequest = vm::closeReceipt,
            title = { Text("Struk") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(text, fontFamily = FontFamily.Monospace)
                }
            },
            confirmButton = { TextButton(onClick = vm::closeReceipt) { Text("Tutup") } }
        )
    }
}
