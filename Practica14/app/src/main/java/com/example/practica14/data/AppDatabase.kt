package com.example.practica14.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Reto Fase 2.3: Base de datos con patrón Singleton
@Database(entities = [MarcadorEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun marcadorDao(): MarcadorDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mapa_base_datos"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
