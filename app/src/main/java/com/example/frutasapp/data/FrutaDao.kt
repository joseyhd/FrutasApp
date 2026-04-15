package com.example.frutasapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FrutaDao {

    @Query("SELECT * FROM frutas ORDER BY nombre ASC")
    fun getAllFrutas(): Flow<List<Fruta>>

    @Query("""
        SELECT * FROM frutas
        WHERE (:query = '' OR nombre LIKE '%' || :query || '%' OR descripcion LIKE '%' || :query || '%')
        ORDER BY
            CASE WHEN :sortAsc = 1 THEN nombre END ASC,
            CASE WHEN :sortAsc = 0 THEN nombre END DESC
    """)
    fun searchFrutas(query: String, sortAsc: Boolean = true): Flow<List<Fruta>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFruta(fruta: Fruta)

    @Update
    suspend fun updateFruta(fruta: Fruta)

    @Delete
    suspend fun deleteFruta(fruta: Fruta)

    @Query("SELECT * FROM frutas WHERE id = :id")
    suspend fun getFrutaById(id: Int): Fruta?
}
