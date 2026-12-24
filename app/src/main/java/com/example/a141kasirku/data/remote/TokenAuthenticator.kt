package com.example.a141kasirku.data.remote

import com.example.a141kasirku.data.local.TokenStore
import com.example.a141kasirku.data.model.RefreshRequest
import com.example.a141kasirku.data.remote.RefreshApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * Dipanggil OkHttp otomatis saat server membalas 401 (access token kedaluwarsa).
 * Alur: minta token baru dengan refresh token -> simpan -> ulangi request awal.
 * Jika refresh gagal, sesi dihapus sehingga UI kembali ke halaman login.
 */
class TokenAuthenticator(
    private val store: TokenStore,
    private val refreshApi: RefreshApi
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Request tanpa Authorization (login/register) tidak perlu di-refresh
        if (response.request.header("Authorization") == null) return null
        if (responseCount(response) >= 2) return null
        return refreshAndRetry(response)
    }

    @Synchronized
    private fun refreshAndRetry(response: Response): Request? {
        val sentToken = response.request.header("Authorization")?.removePrefix("Bearer ")
        val currentToken = runBlocking { store.accessToken.first() }
        // Thread lain sudah memperbarui token -> langsung pakai token terbaru
        if (currentToken != null && currentToken != sentToken) {
            return response.request.newBuilder().header("Authorization", "Bearer $currentToken").build()
        }
        val refreshToken = runBlocking { store.refreshToken.first() } ?: return null
        val result = try {
            refreshApi.refresh(RefreshRequest(refreshToken)).execute()
        } catch (e: Exception) {
            return null
        }
        val body = result.body()
        if (result.isSuccessful && body != null) {
            runBlocking { store.saveTokens(body.accessToken, body.refreshToken) }
            return response.request.newBuilder()
                .header("Authorization", "Bearer ${body.accessToken}")
                .build()
        }
        runBlocking { store.clear() } // refresh token ditolak -> logout paksa
        return null
    }


    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
