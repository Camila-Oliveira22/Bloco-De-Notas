package com.example.blocodenotas

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notas")
data class Nota(
    @PrimaryKey(autoGenerate = true )
    val id: Int = 0,
    val titulo: String,
    val conteudo: String,
    val concluida: Boolean = false
)