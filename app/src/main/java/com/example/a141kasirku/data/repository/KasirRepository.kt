package com.example.a141kasirku.data.repository

import com.example.a141kasirku.data.local.ReceiptStore
import com.example.a141kasirku.data.local.TokenStore
import com.example.a141kasirku.data.model.*
import com.example.a141kasirku.data.remote.ApiService
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.io.IOException

/** Satu-satunya pintu data untuk ViewModel: membungkus API + penyimpanan lokal menjadi Result. */
class KasirRepository(
    private val api: ApiService,
    private val store: TokenStore,
    private val receipts: ReceiptStore
) {
    val session: Flow<User?> = store.user

    private suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val raw = try { e.response()?.errorBody()?.string() } catch (_: Exception) { null }
        val msg = try { Gson().fromJson(raw, MessageResponse::class.java)?.message } catch (_: Exception) { null }
        Result.failure(Exception(msg ?: "Terjadi kesalahan (${e.code()})"))
    } catch (e: IOException) {
        Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi & alamat API."))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
    }

    // ---------- Auth ----------
    suspend fun login(username: String, password: String): Result<Unit> = call {
        val res = api.login(LoginRequest(username.trim(), password))
        store.saveSession(res.accessToken, res.refreshToken, res.user)
    }

    suspend fun register(name: String, username: String, password: String): Result<Unit> = call {
        val res = api.register(RegisterRequest(name.trim(), username.trim(), password))
        store.saveSession(res.accessToken, res.refreshToken, res.user)
    }


    suspend fun logout() {
        // Cabut refresh token di server (jika gagal tetap logout lokal)
        try {
            val refresh = store.refreshToken.first()
            if (refresh != null) api.logout(RefreshRequest(refresh))
        } catch (_: Exception) {
        }
        store.clear()
    }

    // ---------- Kategori ----------
    suspend fun categories(q: String?) = call { api.categories(q) }
    suspend fun addCategory(r: CategoryRequest) = call { api.addCategory(r) }
    suspend fun updateCategory(id: Int, r: CategoryRequest) = call { api.updateCategory(id, r) }
    suspend fun deleteCategory(id: Int) = call { api.deleteCategory(id) }

    // ---------- Produk ----------
    suspend fun products(q: String?) = call { api.products(q) }
    suspend fun addProduct(r: ProductRequest) = call { api.addProduct(r) }
    suspend fun updateProduct(id: Int, r: ProductRequest) = call { api.updateProduct(id, r) }
    suspend fun deleteProduct(id: Int) = call { api.deleteProduct(id) }

    // ---------- Pelanggan ----------
    suspend fun customers(q: String?) = call { api.customers(q) }
    suspend fun addCustomer(r: CustomerRequest) = call { api.addCustomer(r) }
    suspend fun updateCustomer(id: Int, r: CustomerRequest) = call { api.updateCustomer(id, r) }
    suspend fun deleteCustomer(id: Int) = call { api.deleteCustomer(id) }

    // ---------- Pengguna ----------
    suspend fun users(q: String?) = call { api.users(q) }
    suspend fun addUser(r: UserRequest) = call { api.addUser(r) }
    suspend fun updateUser(id: Int, r: UserRequest) = call { api.updateUser(id, r) }
    suspend fun deleteUser(id: Int) = call { api.deleteUser(id) }

    // ---------- Transaksi ----------
    suspend fun transactions(q: String?) = call { api.transactions(q) }
    suspend fun transaction(id: Int) = call { api.transaction(id) }
    suspend fun createTransaction(r: TransactionRequest) = call { api.createTransaction(r) }
    suspend fun updateTransaction(id: Int, r: TransactionUpdateRequest) = call { api.updateTransaction(id, r) }
    suspend fun deleteTransaction(id: Int) = call { api.deleteTransaction(id) }

    // ---------- File lokal (struk) ----------
    fun saveReceipt(trx: Transaction) = receipts.save(trx)
    fun readReceipt(id: Int): String? = receipts.read(id)
}
