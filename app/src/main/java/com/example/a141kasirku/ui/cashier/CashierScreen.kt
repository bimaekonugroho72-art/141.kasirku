package com.example.a141kasirku.ui.cashier

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.a141kasirku.ui.common.OptionPicker
import com.example.a141kasirku.ui.common.appViewModel
import com.example.a141kasirku.ui.common.rupiah

@Composable
fun CashierScreen() {
    val vm = appViewModel { CashierViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.load() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            vm.messageShown()
        }

    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::onQueryChange,
                label = { Text("Cari produk") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 4.dp))

            // Daftar produk (mengisi sisa ruang)
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp)
            ) {
                items(state.products, key = { it.id }) { p ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(start = 16.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(p.name, fontWeight = FontWeight.SemiBold)
                                Text("${p.price.rupiah()} • stok ${p.stock}", style = MaterialTheme.typography.bodySmall)
                            }
                            val qty = state.cart[p.id] ?: 0
                            if (qty > 0) {
                                IconButton(onClick = { vm.remove(p.id) }) {
                                    Icon(Icons.Default.Remove, contentDescription = "Kurangi")
                                }
                                Text("$qty", fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { vm.add(p) }, enabled = p.stock > 0) {
                                Icon(Icons.Default.Add, contentDescription = "Tambah ke keranjang")
                            }
                        }
                    }
                }
            }

            // Panel keranjang & pembayaran
            Card(
                Modifier.fillMaxWidth().padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Keranjang (${state.itemCount} item)", fontWeight = FontWeight.Bold)
                    Column(Modifier.heightIn(max = 90.dp).verticalScroll(rememberScrollState())) {
                        if (state.cart.isEmpty()) Text("Belum ada barang", style = MaterialTheme.typography.bodySmall)
                        state.cart.forEach { (id, qty) ->
                            val p = state.known[id]
                            Text(
                                "${p?.name ?: "Produk #$id"}  x$qty  = ${((p?.price ?: 0) * qty).rupiah()}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    OptionPicker(
                        label = "Pelanggan",
                        options = listOf("" to "Umum") + state.customers.map { it.id.toString() to it.name },
                        selected = state.customerId?.toString() ?: ""
                    ) { vm.selectCustomer(it.toIntOrNull()) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("tunai" to "Tunai", "qris" to "QRIS", "transfer" to "Transfer").forEach { (key, label) ->
                            FilterChip(
                                selected = state.payment == key,
                                onClick = { vm.selectPayment(key) },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = state.note,
                        onValueChange = vm::changeNote,
                        label = { Text("Catatan (opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = vm::checkout,
                        enabled = !state.loading && state.cart.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Bayar  ${state.total.rupiah()}") }
                }
            }
        }
    }
}
