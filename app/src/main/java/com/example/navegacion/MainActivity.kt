package com.example.navegacion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainScreen()
        }
    }
}

// Estructura de datos para los items del menú inferior
// CAMBIO: 'icon' ahora es Int para aceptar R.drawable.tu_imagen
sealed class Screen(val route: String, val title: String, val icon: Int) {

    // Asegúrate de que estos nombres (roguelike, shooter, hack_and_slash)
    // coincidan exactamente con tus archivos en la carpeta 'drawable'
    object Roguelike : Screen("roguelike", "Roguelike", R.drawable.ic_roguelike)
    object Shooter : Screen("shooter", "Shooter", R.drawable.ic_shooter)
    object HackAndSlash : Screen("hack_and_slash", "Hack and Slash", R.drawable.ic_hack_and_slash)
}

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    // Lista de pantallas para el menú
    val items = listOf(
        Screen.Roguelike,
        Screen.Shooter,
        Screen.HackAndSlash
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { screen ->
                    NavigationBarItem(
                        // CAMBIO: Usamos painterResource para cargar desde drawable
                        icon = {
                            Icon(
                                painter = painterResource(id = screen.icon),
                                contentDescription = screen.title,
                                modifier = Modifier.size(24.dp) // Tamaño ajustado para iconos png/jpg
                            )
                        },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Roguelike.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Roguelike.route) {
                GenreScreen(genre = "roguelike")
            }
            composable(Screen.Shooter.route) {
                ShooterScreen()
            }
            composable(Screen.HackAndSlash.route) {
                HackAndSlashScreen()
            }
        }
    }
}

// --- PANTALLA GENÉRICA CON BASE DE DATOS ---

@Composable
fun GenreScreen(
    genre: String,
    viewModel: GameViewModel = viewModel()
) {
    val gamesList by viewModel.getGames(genre).collectAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }
    var gameToEdit by remember { mutableStateOf<GameEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {

            Text(
                text = "Juegos: ${genre.uppercase().replace("_", " ")}",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(16.dp)
            )

            if (gamesList.isEmpty()) {
                Text(
                    text = "No hay juegos guardados. ¡Agrega uno!",
                    modifier = Modifier.padding(16.dp),
                    color = Color.Gray
                )
            }

            LazyColumn(contentPadding = PaddingValues(16.dp)) {
                items(gamesList) { game ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = game.name, style = MaterialTheme.typography.titleLarge)
                            Text(text = game.description)

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                IconButton(onClick = { gameToEdit = game }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                                }
                                IconButton(onClick = { viewModel.deleteGame(game) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Borrar", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showDialog || gameToEdit != null) {
            GameDialog(
                game = gameToEdit,
                onDismiss = {
                    showDialog = false
                    gameToEdit = null
                },
                onConfirm = { name, desc ->
                    if (gameToEdit == null) {
                        viewModel.addGame(name, desc, genre)
                    } else {
                        viewModel.updateGame(gameToEdit!!, name, desc)
                    }
                    showDialog = false
                    gameToEdit = null
                }
            )
        }
    }
}

@Composable
fun GameDialog(
    game: GameEntity?,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(game?.name ?: "") }
    var desc by remember { mutableStateOf(game?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (game == null) "Nuevo Juego" else "Editar Juego") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Descripción") }
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, desc) }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
