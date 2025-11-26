package com.example.proyecto.data.cache

import androidx.room.Entity


@Entity(tableName = "favoritos", primaryKeys = ["username", "recetaId"])
data class FavoritoEntity(
    val username: String,
    val recetaId: Int
)
