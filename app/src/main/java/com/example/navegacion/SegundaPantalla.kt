package com.example.navegacion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun ShooterScreen() {
    // Usamos un Box para mantener tu color de fondo verde original (0xFFD3E0BB)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFD3E0BB))
    ) {
        // Llamamos a la pantalla genérica que se conecta a la Base de Datos.
        // "shooter" es la etiqueta con la que se guardarán estos juegos.
        GenreScreen(genre = "shooter")
    }
}
