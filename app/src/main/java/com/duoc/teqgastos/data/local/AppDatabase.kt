package com.duoc.teqgastos.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [GastoPendiente::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun gastoPendienteDao(): GastoPendienteDao

    companion object {
        fun crear(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "teqgastos_db")
                // La version 1 tenia otra tabla: al cambiar de version se recrea la BD local.
                .fallbackToDestructiveMigration()
                .build()
    }
}
