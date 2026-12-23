package com.example.a141kasirku.ui.crud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.a141kasirku.data.model.ProductRequest
import com.example.a141kasirku.data.repository.KasirRepository
import com.example.a141kasirku.ui.common.appViewModel
import com.example.a141kasirku.ui.common.rupiah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductViewModel(private val repo: KasirRepository) : CrudViewModel() {

    // Pilihan kategori untuk dropdown (relasi Produk -> Kategori)
    private val _categoryOptions = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val categoryOptions: StateFlow<List<Pair<String, String>>> = _categoryOptions.asStateFlow()

    fun loadCategories() {
        viewModelScope.launch {
            repo.categories(null).onSuccess { list ->
                _categoryOptions.value = listOf("" to "Tanpa kategori") + list.map { it.id.toString() to it.name }
            }
        }
    }

    override suspend fun fetch(query: String): Result<List<CrudRow>> =
        repo.products(query).map { list ->
            list.map {
                CrudRow(
                    id = it.id,
                    title = it.name,
                    subtitle = "${it.price.rupiah()} • stok ${it.stock} • ${it.categoryName ?: "Tanpa kategori"}",
                    values = mapOf(
                        "name" to it.name,
                        "price" to it.price.toString(),
                        "stock" to it.stock.toString(),
                        "categoryId" to (it.categoryId?.toString() ?: "")
                    )
                )
            }
        }

    override suspend fun persist(id: Int?, values: Map<String, String>): Result<Unit> {
        val price = values["price"]?.trim()?.toIntOrNull()
            ?: return Result.failure(Exception("Harga harus berupa angka"))
        val stock = values["stock"]?.trim()?.toIntOrNull()
            ?: return Result.failure(Exception("Stok harus berupa angka"))
        if (price < 0 || stock < 0) return Result.failure(Exception("Harga dan stok tidak boleh negatif"))
        val req = ProductRequest(values["name"].orEmpty().trim(), price, stock, values["categoryId"]?.toIntOrNull())
        return (if (id == null) repo.addProduct(req) else repo.updateProduct(id, req)).map { }
    }

    override suspend fun destroy(id: Int): Result<Unit> = repo.deleteProduct(id).map { }
}

@Composable
fun ProductScreen(role: String) {
    val vm = appViewModel { ProductViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()
    val categories by vm.categoryOptions.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.loadCategories() }

    val fields = remember(categories) {
        listOf(
            FieldDef("name", "Nama produk"),
            FieldDef("price", "Harga (Rp)", KeyboardType.Number),
            FieldDef("stock", "Stok", KeyboardType.Number),
            FieldDef("categoryId", "Kategori", options = categories.ifEmpty { listOf("" to "Tanpa kategori") })
        )
    }
    val isAdmin = role == "admin" // Authorization: kasir boleh tambah & ubah, hapus hanya admin
    CrudScreen(
        title = "Produk",
        fields = fields,
        state = state,
        onLoad = vm::load,
        onQueryChange = vm::onQueryChange,
        onSave = vm::save,
        onDelete = vm::delete,
        onErrorShown = vm::clearError,
        canCreate = true,
        canEdit = true,
        canDelete = isAdmin
    )
}