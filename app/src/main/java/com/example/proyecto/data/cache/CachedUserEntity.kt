package com.example.proyecto.data.cache

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import java.util.Date

@Entity(
    tableName = "cached_user_profile",
    indices = [Index(value = ["username"], unique = true)]
)
@TypeConverters(DateConverter::class)
data class CachedUserEntity(
    @PrimaryKey
    @ColumnInfo(name = "uid")
    var uid: String,

    @ColumnInfo(name = "email")
    var email: String? = null,

    @ColumnInfo(name = "nombre")
    var nombre: String? = null,

    @ColumnInfo(name = "apellido")
    var apellido: String? = null,

    @ColumnInfo(name = "username")
    var username: String? = null,

    @ColumnInfo(name = "imagen_perfil_url")
    var imagenPerfilUrl: String? = null,

    @ColumnInfo(name = "fecha_nacimiento")
    var fecha_nacimiento: Date? = null,

    @ColumnInfo(name = "fecha_registro")
    var fechaRegistro: Date? = null
)
