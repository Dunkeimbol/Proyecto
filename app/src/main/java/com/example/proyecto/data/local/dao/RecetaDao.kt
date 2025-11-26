package com.example.proyecto.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.proyecto.data.cache.RecetaEntity


@Dao
interface RecetaDao {


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReceta(receta: RecetaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRecetas(recetas: List<RecetaEntity>)

    @Update
    suspend fun updateReceta(receta: RecetaEntity)

    @Delete
    suspend fun deleteReceta(receta: RecetaEntity)

    @Query("DELETE FROM recetas")
    suspend fun deleteAllRecetas()


    @Query("SELECT * FROM recetas ORDER BY fecha_publicacion DESC")
    fun getAllRecetas(): LiveData<List<RecetaEntity>>

    @Query("SELECT * FROM recetas ORDER BY fecha_publicacion DESC LIMIT 10")
    fun getRecetasRecientes(): LiveData<List<RecetaEntity>>

    @Query("SELECT * FROM recetas WHERE id = :recetaId")
    fun getRecetaById(recetaId: Int): LiveData<RecetaEntity?> // Una sola receta puede no existir (ser nula)

    @Query("SELECT * FROM recetas WHERE user_creator_username = :username ORDER BY fecha_publicacion DESC")
    fun getRecetasByUsername(username: String): LiveData<List<RecetaEntity>>

    @Query("SELECT * FROM recetas WHERE categorias LIKE '%' || :categoria || '%'")
    fun getRecetasPorCategoria(categoria: String): LiveData<List<RecetaEntity>>
}
