package com.roman.firebaseauthdemoapp.pages

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "weight_entries",
    foreignKeys = [ForeignKey(
        entity = User::class,
        parentColumns = ["id"],
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class WeightEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,  // Referencia a la tabla de usuario
    val date: Long,   // Timestamp de la fecha
    val weight: Float, // Peso en kg
    val bodyFatWeight: Float = 0.0f,  // Peso de grasa corporal
    val muscleMassWeight: Float = 0.0f // Peso de masa muscular
)

