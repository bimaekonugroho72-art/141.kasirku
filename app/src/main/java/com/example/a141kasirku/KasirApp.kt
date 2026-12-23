package com.example.a141kasirku

import android.app.Application
import com.example.a141kasirku.data.local.ReceiptStore
import com.example.a141kasirku.data.local.TokenStore
import com.example.a141kasirku.data.remote.ApiClient
import com.example.a141kasirku.data.repository.KasirRepository

/** Membuat satu instance repository yang dipakai seluruh ViewModel (DI manual sederhana). */
class KasirApp : Application() {
    lateinit var repository: KasirRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val store = TokenStore(this)
        repository = KasirRepository(ApiClient.create(store), store, ReceiptStore(this))
    }
}

