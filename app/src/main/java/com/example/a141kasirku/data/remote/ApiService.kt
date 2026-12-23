package com.example.a141kasirku.data.remote

import com.example.a141kasirku.data.model.AuthResponse
import com.example.a141kasirku.data.model.CategoryRequest
import com.example.a141kasirku.data.model.CreateTransactionResponse
import com.example.a141kasirku.data.model.Customer
import com.example.a141kasirku.data.model.CustomerRequest
import com.example.a141kasirku.data.model.LoginRequest
import com.example.a141kasirku.data.model.MessageResponse
import com.example.a141kasirku.data.model.Product
import com.example.a141kasirku.data.model.ProductRequest
import com.example.a141kasirku.data.model.RefreshRequest
import com.example.a141kasirku.data.model.RegisterRequest
import com.example.a141kasirku.data.model.TokenResponse
import com.example.a141kasirku.data.model.TransactionRequest
import com.example.a141kasirku.data.model.TransactionUpdateRequest
import com.example.a141kasirku.data.model.User
import com.example.a141kasirku.data.model.UserRequest
import com.example.a141kasirku.data.model.*
import retrofit2.Call
import retrofit2.http.*

/** Endpoint yang butuh access token (header ditambahkan otomatis oleh interceptor). */
interface ApiService {
    // Auth
    @POST("auth/login") suspend fun login(@Body body: LoginRequest): AuthResponse
    @POST("auth/register") suspend fun register(@Body body: RegisterRequest): AuthResponse
    @POST("auth/logout") suspend fun logout(@Body body: RefreshRequest): MessageResponse

    // Kategori
    @GET("categories") suspend fun categories(@Query("q") q: String?): List<Category>
    @POST("categories") suspend fun addCategory(@Body body: CategoryRequest): Category
    @PUT("categories/{id}") suspend fun updateCategory(@Path("id") id: Int, @Body body: CategoryRequest): Category
    @DELETE("categories/{id}") suspend fun deleteCategory(@Path("id") id: Int): MessageResponse

    // Produk
    @GET("products") suspend fun products(@Query("q") q: String?): List<Product>
    @POST("products") suspend fun addProduct(@Body body: ProductRequest): Product
    @PUT("products/{id}") suspend fun updateProduct(@Path("id") id: Int, @Body body: ProductRequest): Product
    @DELETE("products/{id}") suspend fun deleteProduct(@Path("id") id: Int): MessageResponse

    // Pelanggan
    @GET("customers") suspend fun customers(@Query("q") q: String?): List<Customer>
    @POST("customers") suspend fun addCustomer(@Body body: CustomerRequest): Customer
    @PUT("customers/{id}") suspend fun updateCustomer(@Path("id") id: Int, @Body body: CustomerRequest): Customer
    @DELETE("customers/{id}") suspend fun deleteCustomer(@Path("id") id: Int): MessageResponse

    // Pengguna (admin)
    @GET("users") suspend fun users(@Query("q") q: String?): List<User>
    @POST("users") suspend fun addUser(@Body body: UserRequest): User
    @PUT("users/{id}") suspend fun updateUser(@Path("id") id: Int, @Body body: UserRequest): User
    @DELETE("users/{id}") suspend fun deleteUser(@Path("id") id: Int): MessageResponse

    // Transaksi
    @GET("transactions") suspend fun transactions(@Query("q") q: String?): List<Transaction>
    @GET("transactions/{id}") suspend fun transaction(@Path("id") id: Int): Transaction
    @POST("transactions") suspend fun createTransaction(@Body body: TransactionRequest): CreateTransactionResponse
    @PUT("transactions/{id}") suspend fun updateTransaction(@Path("id") id: Int, @Body body: TransactionUpdateRequest): Transaction
    @DELETE("transactions/{id}") suspend fun deleteTransaction(@Path("id") id: Int): MessageResponse
}

/** Dipakai khusus oleh TokenAuthenticator (tanpa interceptor/authenticator agar tidak loop). */
interface RefreshApi {
    @POST("auth/refresh") fun refresh(@Body body: RefreshRequest): Call<TokenResponse>
}


