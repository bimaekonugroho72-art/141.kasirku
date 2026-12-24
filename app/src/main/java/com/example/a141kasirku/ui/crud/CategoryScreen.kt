package com.example.a141kasirku.ui.crud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.a141kasirku.data.model.CategoryRequest
import com.example.a141kasirku.data.repository.KasirRepository
import com.example.a141kasirku.ui.common.appViewModel

class CategoryViewModel(private val repo: KasirRepository) : CrudViewModel() {

    override suspend fun fetch(query: String): Result<List<CrudRow>> =
        repo.categories(query).map { list ->
            list.map {
                CrudRow(
                    id = it.id,
                    title = it.name,
                    subtitle = it.description?.takeIf { d -> d.isNotBlank() } ?: "Tanpa deskripsi",
                    values = mapOf("name" to it.name, "description" to it.description.orEmpty())
                )
            }
        }

    override suspend fun persist(id: Int?, values: Map<String, String>): Result<Unit> {
        val req = CategoryRequest(values["name"].orEmpty().trim(), values["description"]?.trim())
        return (if (id == null) repo.addCategory(req) else repo.updateCategory(id, req)).map { }
    }

    override suspend fun destroy(id: Int): Result<Unit> = repo.deleteCategory(id).map { }
}


@Composable
fun CategoryScreen() {
    val vm = appViewModel { CategoryViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()
    CrudScreen(
        title = "Kategori",
        fields = listOf(
            FieldDef("name", "Nama kategori"),
            FieldDef("description", "Deskripsi", required = false)
        ),
        state = state,
        onLoad = vm::load,
        onQueryChange = vm::onQueryChange,
        onSave = vm::save,
        onDelete = vm::delete,
        onErrorShown = vm::clearError
    )
}
