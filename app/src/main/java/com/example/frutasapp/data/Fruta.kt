package com.example.frutasapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "frutas")
data class Fruta(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val imageUrl: String
)
