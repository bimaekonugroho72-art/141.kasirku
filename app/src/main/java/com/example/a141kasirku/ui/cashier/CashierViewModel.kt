package com.example.a141kasirku.ui.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a141kasirku.data.model.CartItem
import com.example.a141kasirku.data.model.Customer
import com.example.a141kasirku.data.model.Product
import com.example.a141kasirku.data.model.TransactionRequest
import com.example.a141kasirku.data.repository.KasirRepository
import com.example.a141kasirku.ui.common.rupiah
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CashierUiState(
    val products: List<Product> = emptyList(),
    val known: Map<Int, Product> = emptyMap(), // cache produk agar total tetap benar saat hasil search berubah
    val customers: List<Customer> = emptyList(),
    val query: String = "",
    val cart: Map<Int, Int> = emptyMap(), // productId -> qty
    val customerId: Int? = null,
    val payment: String = "tunai",
    val note: String = "",
    val loading: Boolean = false,
    val message: String? = null
) {
    val total: Int get() = cart.entries.sumOf { (id, qty) -> (known[id]?.price ?: 0) * qty }
    val itemCount: Int get() = cart.values.sum()
}


class CashierViewModel(private val repo: KasirRepository) : ViewModel() {
    private val _state = MutableStateFlow(CashierUiState())
    val state: StateFlow<CashierUiState> = _state.asStateFlow()
    private var searchJob: Job? = null

    fun load() {
        viewModelScope.launch {
            loadProducts()
            repo.customers(null).onSuccess { list -> _state.update { it.copy(customers = list) } }
        }
    }


    private suspend fun loadProducts() {
        _state.update { it.copy(loading = true) }
        repo.products(_state.value.query)
            .onSuccess { list ->
                _state.update { s ->
                    s.copy(products = list, known = s.known + list.associateBy { it.id }, loading = false)
                }
            }
            .onFailure { e -> _state.update { it.copy(loading = false, message = e.message) } }
    }

    fun onQueryChange(q: String) {
        _state.update { it.copy(query = q) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadProducts()
        }
    }

    fun add(product: Product) = _state.update { s ->
        val current = s.cart[product.id] ?: 0
        if (current >= product.stock) s.copy(message = "Stok ${product.name} hanya ${product.stock}")
        else s.copy(cart = s.cart + (product.id to current + 1))
    }

    fun remove(productId: Int) = _state.update { s ->
        val current = s.cart[productId] ?: return@update s
        s.copy(cart = if (current <= 1) s.cart - productId else s.cart + (productId to current - 1))
    }

    fun selectCustomer(id: Int?) = _state.update { it.copy(customerId = id) }
    fun selectPayment(method: String) = _state.update { it.copy(payment = method) }
    fun changeNote(note: String) = _state.update { it.copy(note = note) }
    fun messageShown() = _state.update { it.copy(message = null) }

    fun checkout() {
        val s = _state.value
        if (s.cart.isEmpty()) {
            _state.update { it.copy(message = "Keranjang masih kosong") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true) }
            val request = TransactionRequest(
                customerId = s.customerId,
                paymentMethod = s.payment,
                note = s.note.trim().ifBlank { null },
                items = s.cart.map { (id, qty) -> CartItem(id, qty) }
            )
            repo.createTransaction(request)
                .onSuccess { res ->
                    _state.update {
                        it.copy(
                            cart = emptyMap(), note = "", customerId = null, loading = false,
                            message = "Transaksi #${res.id} berhasil • ${res.total.rupiah()}"
                        )
                    }
                    loadProducts() // stok berubah
                }
                .onFailure { e -> _state.update { it.copy(loading = false, message = e.message) } }
        }
    }
}
