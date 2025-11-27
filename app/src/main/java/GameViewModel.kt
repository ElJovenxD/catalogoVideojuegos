package com.example.navegacion

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val database = GameDatabase.getDatabase(application)
    private val dao = database.gameDao()

    // Función para LEER datos
    fun getGames(genre: String): Flow<List<GameEntity>> = dao.getGamesByGenre(genre)

    // Función para AGREGAR
    fun addGame(name: String, description: String, genre: String) {
        viewModelScope.launch {
            val newGame = GameEntity(name = name, description = description, genre = genre)
            dao.insertGame(newGame)
        }
    }

    // Función para MODIFICAR
    fun updateGame(game: GameEntity, newName: String, newDesc: String) {
        viewModelScope.launch {
            val updatedGame = game.copy(name = newName, description = newDesc)
            dao.updateGame(updatedGame)
        }
    }

    // Función para ELIMINAR
    fun deleteGame(game: GameEntity) {
        viewModelScope.launch {
            dao.deleteGame(game)
        }
    }
}
