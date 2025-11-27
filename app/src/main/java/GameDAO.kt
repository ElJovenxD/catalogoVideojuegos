package com.example.navegacion

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
@Dao
interface GameDao {
    // MOSTRAR: Obtiene los juegos de un género específico en tiempo real
    @Query("SELECT * FROM games_table WHERE genre = :genre")
    fun getGamesByGenre(genre: String): Flow<List<GameEntity>>

    // AGREGAR
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: GameEntity)

    // MODIFICAR
    @Update
    suspend fun updateGame(game: GameEntity)

    // ELIMINAR
    @Delete
    suspend fun deleteGame(game: GameEntity)
}