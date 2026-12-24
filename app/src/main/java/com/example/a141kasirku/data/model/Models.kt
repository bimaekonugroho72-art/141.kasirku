package com.example.a141kasirku.data.model

// ---------- Auth ----------
data class User(val id: Int, val name: String, val username: String, val role: String)
data class LoginRequest(val username: String, val password: String)
data class RegisterRequest(val name: String, val username: String, val password: String)
data class RefreshRequest(val refreshToken: String)
data class AuthResponse(val accessToken: String, val refreshToken: String, val user: User)
data class TokenResponse(val accessToken: String, val refreshToken: String)
data class MessageResponse(val message: String?)

// ---------- Entitas 1: Kategori ----------
data class Category(val id: Int, val name: String, val description: String?)
data class CategoryRequest(val name: String, val description: String?)

// ---------- Entitas 2: Produk (relasi ke Kategori) ----------
data class Product(
    val id: Int,
    val name: String,
    val price: Int,
    val stock: Int,
    val categoryId: Int?,
    val categoryName: String?
)


data class ProductRequest(val name: String, val price: Int, val stock: Int, val categoryId: Int?)

// ---------- Entitas 3: Pelanggan ----------
data class Customer(val id: Int, val name: String, val phone: String?, val address: String?)
data class CustomerRequest(val name: String, val phone: String?, val address: String?)

// ---------- Entitas 4: Pengguna (kasir/admin) ----------
data class UserRequest(val name: String, val username: String, val password: String?, val role: String)

// ---------- Entitas 5: Transaksi (relasi ke User, Pelanggan, Produk) ----------
data class TransactionItem(
    val productId: Int?,
    val productName: String,
    val price: Int,
    val qty: Int,
    val subtotal: Int
)

data class Transaction(
    val id: Int,
    val total: Int,
    val paymentMethod: String,
    val note: String?,
    val createdAt: String,
    val cashierName: String?,
    val customerId: Int?,
    val customerName: String?,
    val items: List<TransactionItem>?
)

data class CartItem(val productId: Int, val qty: Int)

data class TransactionRequest(
    val customerId: Int?,
    val paymentMethod: String,
    val note: String?,
    val items: List<CartItem>
)

data class TransactionUpdateRequest(val customerId: Int?, val paymentMethod: String, val note: String?)
data class CreateTransactionResponse(val id: Int, val total: Int)

