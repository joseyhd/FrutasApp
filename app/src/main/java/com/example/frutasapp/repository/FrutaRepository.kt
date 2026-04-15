package com.example.frutasapp.repository

import com.example.frutasapp.data.Fruta
import com.example.frutasapp.data.FrutaDao
import kotlinx.coroutines.flow.Flow

class FrutaRepository(private val frutaDao: FrutaDao) {

    fun getAllFrutas(): Flow<List<Fruta>> = frutaDao.getAllFrutas()

    fun searchFrutas(query: String, sortAsc: Boolean): Flow<List<Fruta>> =
        frutaDao.searchFrutas(query, sortAsc)

    suspend fun insertFruta(fruta: Fruta) = frutaDao.insertFruta(fruta)

    suspend fun updateFruta(fruta: Fruta) = frutaDao.updateFruta(fruta)

    suspend fun deleteFruta(fruta: Fruta) = frutaDao.deleteFruta(fruta)

    suspend fun getFrutaById(id: Int): Fruta? = frutaDao.getFrutaById(id)
}
