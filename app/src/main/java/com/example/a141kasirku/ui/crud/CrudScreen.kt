package com.example.a141kasirku.ui.crud

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.a141kasirku.ui.common.OptionPicker

/** Definisi satu field di form tambah/ubah. options != null -> tampil sebagai dropdown. */
data class FieldDef(
    val key: String,
    val label: String,
    val keyboard: KeyboardType = KeyboardType.Text,
    val required: Boolean = true,
    val password: Boolean = false,
    val options: List<Pair<String, String>>? = null,
    val default: String = ""
)

/**
 * Layar CRUDS yang bisa dipakai ulang: daftar + pencarian + tambah/ubah/hapus.
 * Hak akses UI diatur lewat canCreate / canEdit / canDelete (berdasarkan role).
 */
@Composable
fun CrudScreen(
    title: String,
    fields: List<FieldDef>,
    state: CrudUiState,
    onLoad: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSave: (Int?, Map<String, String>) -> Unit,
    onDelete: (Int) -> Unit,
    onErrorShown: () -> Unit,
    canCreate: Boolean = true,
    canEdit: Boolean = true,
    canDelete: Boolean = true,
    rowAction: (@Composable (CrudRow) -> Unit)? = null
) {
    val snackbar = remember { SnackbarHostState() }
    var creating by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CrudRow?>(null) }
    var deleting by remember { mutableStateOf<CrudRow?>(null) }

    LaunchedEffect(Unit) { onLoad() }
    LaunchedEffect(state.error) {
        state.error?.let {
            snackbar.showSnackbar(it)
            onErrorShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (canCreate) {
                FloatingActionButton(onClick = { creating = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah $title")
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                label = { Text("Cari $title") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 4.dp))
            if (state.rows.isEmpty() && !state.loading) {
                Text("Belum ada data", modifier = Modifier.padding(top = 24.dp))
            }
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp)
            ) {
                items(state.rows, key = { it.id }) { row ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(row.title, style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold)
                                Text(row.subtitle, style = MaterialTheme.typography.bodySmall)
                            }
                            rowAction?.invoke(row)
                            if (canEdit) IconButton(onClick = { editing = row }) {
                                Icon(Icons.Default.Edit, contentDescription = "Ubah")
                            }
                            if (canDelete) IconButton(onClick = { deleting = row }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus",
                                    tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (creating) {
        FormDialog("Tambah $title", fields, emptyMap(), onDismiss = { creating = false }) {
            onSave(null, it)
            creating = false
        }
    }
    editing?.let { row ->
        FormDialog("Ubah $title", fields, row.values, onDismiss = { editing = null }) {
            onSave(row.id, it)
            editing = null
        }
    }
    deleting?.let { row ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Hapus data?") },
            text = { Text("\"${row.title}\" akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = { onDelete(row.id); deleting = null }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Batal") } }
        )
    }
}


@Composable
private fun FormDialog(
    title: String,
    fields: List<FieldDef>,
    initial: Map<String, String>,
    onDismiss: () -> Unit,
    onSubmit: (Map<String, String>) -> Unit
) {
    val values = remember {
        mutableStateMapOf<String, String>().apply {
            fields.forEach { put(it.key, initial[it.key] ?: it.default) }
        }
    }
    var error by remember { mutableStateOf<String?>(null) }


    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                fields.forEach { f ->
                    if (f.options != null) {
                        OptionPicker(f.label, f.options, values[f.key].orEmpty()) { values[f.key] = it }
                    } else {
                        OutlinedTextField(
                            value = values[f.key].orEmpty(),
                            onValueChange = { values[f.key] = it },
                            label = { Text(f.label) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = f.keyboard),
                            visualTransformation = if (f.password) PasswordVisualTransformation() else VisualTransformation.None,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // Validasi form: field wajib tidak boleh kosong
                val missing = fields.firstOrNull { it.required && it.options == null && values[it.key].isNullOrBlank() }
                if (missing != null) error = "${missing.label} wajib diisi" else onSubmit(values.toMap())
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
