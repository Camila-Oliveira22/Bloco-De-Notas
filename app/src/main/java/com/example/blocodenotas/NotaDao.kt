package com.example.blocodenotas

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query

@Dao
interface NotaDao {

    @Insert
    suspend fun inserir(nota: Nota)

    @Update
    suspend fun atualizar(nota: Nota)

    @Delete
    suspend fun excluir(nota: Nota)

    @Query("SELECT * FROM notas ORDER BY id DESC")
    suspend fun listarTodas(): List<Nota>
}

