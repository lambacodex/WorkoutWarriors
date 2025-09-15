package com.roman.firebaseauthdemoapp.pages

import androidx.room.Embedded
import androidx.room.Relation

data class UserWithWeights(
    @Embedded val user: User,  // Datos del usuario
    @Relation(
        parentColumn = "id",    // La clave primaria de User
        entityColumn = "userId" // La clave foránea en WeightEntry
    )
    val weightEntries: List<WeightEntry> // Lista de pesos del usuario
)