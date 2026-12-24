package com.example.a141kasirku.ui.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a141kasirku.KasirApp
import com.example.a141kasirku.data.repository.KasirRepository
import java.text.NumberFormat
import java.util.Locale

/** 15000 -> "Rp 15.000" */
fun Int.rupiah(): String = "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(this)

/** Membuat ViewModel dengan repository dari Application. */
@Composable
inline fun <reified VM : ViewModel> appViewModel(crossinline create: (KasirRepository) -> VM): VM {
    val app = LocalContext.current.applicationContext as KasirApp
    return viewModel(factory = viewModelFactory { initializer { create(app.repository) } })
}


/** Dropdown sederhana. options = daftar (value, label). */
@Composable
fun OptionPicker(
    label: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.first == selected }?.second ?: "Pilih"
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Box {
            OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) {
                Text(current)
                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                options.forEach { (value, text) ->
                    DropdownMenuItem(text = { Text(text) }, onClick = {
                        onSelect(value)
                        open = false
                    })
                }
            }
        }
    }
}
