package com.example.proyecto.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.proyecto.data.cache.FavoritoEntity
import com.example.proyecto.data.cache.RecetaEntity

@Dao
interface FavoritoDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorito: FavoritoEntity)

    @Delete
    suspend fun delete(favorito: FavoritoEntity)

    /**
     .
     * Devolver un LiveData<Boolean> que luego se automatizara.
     */
    @Query("SELECT EXISTS(SELECT 1 FROM favoritos WHERE username = :username AND recetaId = :recetaId LIMIT 1)")
    fun isFavorite(username: String, recetaId: Int): LiveData<Boolean>

    /**
     Devolver lista de favoritos x cada usuario
     */
    @Query("""
        SELECT r.* FROM recetas r
        INNER JOIN favoritos f ON r.id = f.recetaId
        WHERE f.username = :username
    """)
    fun getFavoriteRecetas(username: String): LiveData<List<RecetaEntity>>
}
