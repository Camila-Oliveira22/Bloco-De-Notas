package com.example.blocodenotas

import  androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Nota::class],
    version = 1,
    exportSchema = false
)
abstract class NotaDatabase : RoomDatabase() {
    abstract fun notaDao(): NotaDao
}