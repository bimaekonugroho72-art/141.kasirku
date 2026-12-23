package com.example.a141kasirku.data.local

import android.content.Context
import com.example.a141kasirku.data.model.Transaction
import com.example.a141kasirku.ui.common.rupiah
import java.io.File


/** File storage: struk transaksi disimpan & dibaca dari penyimpanan internal aplikasi. */
class ReceiptStore(private val context: Context) {

    private fun dir(): File = File(context.filesDir, "receipts").also { it.mkdirs() }
    private fun fileOf(id: Int) = File(dir(), "struk_$id.txt")

    fun save(trx: Transaction): File {
        val text = buildString {
            appendLine("=========== KASIRKU ===========")
            appendLine("No      : #${trx.id}")
            appendLine("Tanggal : ${trx.createdAt}")
            appendLine("Kasir   : ${trx.cashierName ?: "-"}")
            appendLine("Pelanggan: ${trx.customerName ?: "Umum"}")
            appendLine("-------------------------------")
            trx.items.orEmpty().forEach {
                appendLine(it.productName)
                appendLine("  ${it.qty} x ${it.price.rupiah()} = ${it.subtotal.rupiah()}")
            }
            appendLine("-------------------------------")
            appendLine("TOTAL   : ${trx.total.rupiah()}")
            appendLine("Bayar   : ${trx.paymentMethod}")
            if (!trx.note.isNullOrBlank()) appendLine("Catatan : ${trx.note}")
            appendLine("====== Terima kasih ======")
        }
        return fileOf(trx.id).also { it.writeText(text) }
    }


    fun read(id: Int): String? = fileOf(id).takeIf { it.exists() }?.readText()
}


