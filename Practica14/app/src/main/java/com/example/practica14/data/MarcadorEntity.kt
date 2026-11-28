package com.example.practica14.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Reto Fase 2.1: Entidad que representa la tabla de marcadores
@Entity(tableName = "marcadores")
data class MarcadorEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val latitud: Double,
    val longitud: Double,
    val titulo: String
)
