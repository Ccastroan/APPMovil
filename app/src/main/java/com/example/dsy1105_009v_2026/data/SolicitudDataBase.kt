package com.example.dsy1105_009v_2026.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.dsy1105_009v_2026.model.HistorialEntity
import com.example.dsy1105_009v_2026.model.SolicitudEntity
import com.example.dsy1105_009v_2026.model.UsuarioEntity

@Database(
    entities = [SolicitudEntity::class, HistorialEntity::class, UsuarioEntity::class],
    version = 2,
    exportSchema = false
)
abstract class SolicitudDatabase : RoomDatabase() {

    abstract fun solicitudDao(): SolicitudDao

    abstract fun historialDao(): HistorialDao

    abstract fun usuarioDao(): UsuarioDao

    companion object {
        @Volatile
        private var instancia: SolicitudDatabase? = null

        fun getDatabase(context: Context): SolicitudDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    SolicitudDatabase::class.java,
                    "solicitud_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instancia = it }
            }
    }
}