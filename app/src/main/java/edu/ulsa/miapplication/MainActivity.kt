package edu.ulsa.miapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.URL
import androidx.navigation.navArgument


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "lista") {
                    composable("lista") {
                        ListaLibrosScreen(navController)
                    }
                    composable(
                        route = "detalle/{id}/{titulo}/{autor}/{imagen}/{descripcion}",
                        arguments = listOf(
                            navArgument("id") { type = NavType.IntType },
                            navArgument("titulo") { type = NavType.StringType },
                            navArgument("autor") { type = NavType.StringType },
                            navArgument("imagen") { type = NavType.StringType },
                            navArgument("descripcion") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getInt("id") ?: 0
                        val titulo = backStackEntry.arguments?.getString("titulo") ?: ""
                        val autor = backStackEntry.arguments?.getString("autor") ?: ""
                        val imagen = backStackEntry.arguments?.getString("imagen") ?: ""
                        val descripcion = backStackEntry.arguments?.getString("descripcion") ?: ""

                        DetalleLibroScreen(navController, id, titulo, autor, imagen, descripcion)
                    }
                }
            }
        }
    }
}


data class Libro(
    val id: Int,
    val titulo: String,
    val autor: String,
    val descripcion: String,
    val imagen: String
)


suspend fun obtenerLibros(): List<Libro> = withContext(Dispatchers.IO) {
    val url = URL("https://gutendex.com/books/?page=1")
    val data = url.readText()
    val json = JSONObject(data)
    val results = json.getJSONArray("results")

    val lista = mutableListOf<Libro>()
    for (i in 0 until results.length()) {
        val item = results.getJSONObject(i)
        val id = item.getInt("id")
        val titulo = item.getString("title")
        val autor = if (item.getJSONArray("authors").length() > 0)
            item.getJSONArray("authors").getJSONObject(0).getString("name")
        else "Autor desconocido"

        val descripcion = if (item.has("summaries") && item.getJSONArray("summaries").length() > 0)
            item.getJSONArray("summaries").getString(0)
        else "Sin descripción disponible."

        val imagen = item.getJSONObject("formats").optString("image/jpeg", "")

        lista.add(Libro(id, titulo, autor, descripcion, imagen))
    }
    lista
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaLibrosScreen(navController: NavHostController) {
    // Guarda la lista global para no volver a pedirla
    var libros by rememberSaveable { mutableStateOf<List<Libro>>(emptyList()) }
    var cargando by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (libros.isEmpty()) { // solo carga una vez
            cargando = true
            libros = obtenerLibros()
            cargando = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Biblioteca Gutendex") })
        }
    ) { padding ->
        if (cargando) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(contentPadding = padding) {
                items(libros) { libro ->
                    LibroCard(libro, navController)
                }
            }
        }
    }
}

@Composable
fun LibroCard(libro: Libro, navController: NavHostController) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable {
                val tituloSafe = java.net.URLEncoder.encode(libro.titulo, "UTF-8")
                val autorSafe = java.net.URLEncoder.encode(libro.autor, "UTF-8")
                val imagenSafe = java.net.URLEncoder.encode(libro.imagen, "UTF-8")
                val descripcionSafe = java.net.URLEncoder.encode(libro.descripcion, "UTF-8")

                navController.navigate(
                    "detalle/${libro.id}/$tituloSafe/$autorSafe/$imagenSafe/$descripcionSafe"
                )
            }
    ) {
        Row(Modifier.padding(8.dp)) {
            Image(
                painter = rememberAsyncImagePainter(libro.imagen),
                contentDescription = libro.titulo,
                modifier = Modifier
                    .size(80.dp)
                    .padding(end = 8.dp),
                contentScale = ContentScale.Crop
            )
            Column {
                Text(libro.titulo, fontWeight = FontWeight.Bold)
                Text(libro.autor, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

