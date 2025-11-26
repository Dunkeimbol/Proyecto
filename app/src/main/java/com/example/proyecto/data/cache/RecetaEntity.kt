package com.example.proyecto.data.cache

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import java.util.Date

@Entity(
    tableName = "recetas",
    foreignKeys = [ForeignKey(
        entity = CachedUserEntity::class,
        parentColumns = ["username"],
        childColumns = ["user_creator_username"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["user_creator_username"])]
)
@TypeConverters(DateConverter::class)
data class RecetaEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Int = 0,

    @ColumnInfo(name = "titulo")
    val titulo: String?,

    @ColumnInfo(name = "fecha_publicacion")
    val fechaPublicacion: Date = Date(),

    @ColumnInfo(name = "imagen_receta_url")
    val imagenRecetaUrl: String?,

    @ColumnInfo(name = "dificultad")
    val dificultad: String?,

    @ColumnInfo(name = "estacion")
    val estacion: String?,

    @ColumnInfo(name = "tiempo_preparacion")
    val tiempoPreparacion: String?,

    @ColumnInfo(name = "costo_aproximado")
    val costoAproximado: String?,

    @ColumnInfo(name = "ingredientes")
    val ingredientes: String?,

    @ColumnInfo(name = "preparacion")
    val preparacion: String?,

    @ColumnInfo(name = "categorias")
    val categorias: String?,

    @ColumnInfo(name = "user_creator_username")
    val userCreatorUsername: String?
)
