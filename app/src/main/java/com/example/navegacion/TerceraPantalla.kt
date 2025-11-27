package com.example.navegacion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun HackAndSlashScreen() {
    // Mantenemos tu fondo naranja claro usando un Box
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFD8B1))
    ) {
        // Llamamos a la pantalla genérica conectada a la Base de Datos.
        // "hack_and_slash" es la clave con la que se guardarán estos juegos.
        GenreScreen(genre = "hack_and_slash")
    }
}
