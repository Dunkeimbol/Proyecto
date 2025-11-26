package com.example.proyecto.data

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Receta(
    val id: String? = null,
    val titulo: String? = null,
    val ingredientes: String? = null,
    val preparacion: String? = null,
    val dificultad: String? = null,
    val estacion: String? = null,
    val tiempoPreparacion: String? = null,
    val costoAproximado: String? = null,
    val categorias: String? = null,
    val imagenRecetaUrl: String? = null,
    val userCreatorUid: String? = null,
    val userCreatorUsername: String? = null,
    val userCreatorFullName: String? = null,
    val fechaPublicacion: Long = System.currentTimeMillis()
) {
    constructor() : this(null, null, null, null, null, null, null, null, null, null, null, null, null, 0)
}
