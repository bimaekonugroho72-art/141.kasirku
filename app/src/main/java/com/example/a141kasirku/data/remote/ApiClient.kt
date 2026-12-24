package com.example.a141kasirku.data.remote

import com.example.a141kasirku.data.local.TokenStore
import com.example.a141kasirku.data.remote.ApiService
import com.example.a141kasirku.data.remote.RefreshApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    // Emulator Android -> 10.0.2.2 adalah localhost komputer.
    // HP asli: ganti dengan IP LAN komputer, mis. "http://192.168.1.10:3000/api/"
    const val BASE_URL = "http://10.0.2.2:3000/api/"

    fun create(store: TokenStore): ApiService {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }

        // Retrofit polos khusus untuk refresh token
        val refreshApi = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(OkHttpClient.Builder().addInterceptor(logging).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RefreshApi::class.java)

        val authInterceptor = Interceptor { chain ->
            val token = runBlocking { store.accessToken.first() }
            val request = if (token != null) {
                chain.request().newBuilder().header("Authorization", "Bearer $token").build()
            } else {
                chain.request()
            }
            chain.proceed(request)
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .authenticator(TokenAuthenticator(store, refreshApi))
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}


