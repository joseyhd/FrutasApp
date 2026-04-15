package com.example.frutasapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.frutasapp.data.Fruta
import com.example.frutasapp.data.FrutaDatabase
import com.example.frutasapp.repository.FrutaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FrutaUiState(
    val frutas: List<Fruta> = emptyList(),
    val searchQuery: String = "",
    val sortAsc: Boolean = true,
    val isLoading: Boolean = false,
    val snackbarMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class FrutaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FrutaRepository

    private val _searchQuery = MutableStateFlow("")
    private val _sortAsc = MutableStateFlow(true)
    private val _snackbarMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FrutaUiState>

    init {
        val dao = FrutaDatabase.getDatabase(application).frutaDao()
        repository = FrutaRepository(dao)

        uiState = combine(_searchQuery, _sortAsc, _snackbarMessage) { query, sortAsc, message ->
            Triple(query, sortAsc, message)
        }.flatMapLatest { (query, sortAsc, message) ->
            repository.searchFrutas(query, sortAsc).map { frutas ->
                FrutaUiState(
                    frutas = frutas,
                    searchQuery = query,
                    sortAsc = sortAsc,
                    snackbarMessage = message
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FrutaUiState(isLoading = true)
        )
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun toggleSort() {
        _sortAsc.value = !_sortAsc.value
    }

    fun insertFruta(fruta: Fruta) = viewModelScope.launch {
        repository.insertFruta(fruta)
        _snackbarMessage.value = "\"${fruta.nombre}\" agregada correctamente"
    }

    fun updateFruta(fruta: Fruta) = viewModelScope.launch {
        repository.updateFruta(fruta)
        _snackbarMessage.value = "\"${fruta.nombre}\" actualizada correctamente"
    }

    fun deleteFruta(fruta: Fruta) = viewModelScope.launch {
        repository.deleteFruta(fruta)
        _snackbarMessage.value = "\"${fruta.nombre}\" eliminada"
    }

    suspend fun getFrutaById(id: Int): Fruta? = repository.getFrutaById(id)

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }
}
