package com.example.practica14.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// Reto Fase 2.2: Interfaz de acceso a datos
@Dao
interface MarcadorDao {
    // Flujo reactivo: el mapa se actualiza solo al agregar un nuevo punto
    @Query("SELECT * FROM marcadores")
    fun obtenerTodos(): Flow<List<MarcadorEntity>>

    @Insert
    suspend fun insertar(marcador: MarcadorEntity)
}
