package edu.ulsa.miapplication

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import java.net.URLDecoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleLibroScreen(
    navController: NavHostController,
    id: Int,
    titulo: String,
    autor: String,
    imagen: String,
    descripcion: String
) {
    // Decodificar los textos codificados
    val tituloDecod = URLDecoder.decode(titulo, "UTF-8")
    val autorDecod = URLDecoder.decode(autor, "UTF-8")
    val imagenDecod = URLDecoder.decode(imagen, "UTF-8")
    val descripcionDecod = URLDecoder.decode(descripcion, "UTF-8")

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(tituloDecod) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Image(
                painter = rememberAsyncImagePainter(imagenDecod),
                contentDescription = tituloDecod,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(16.dp))
            Text(tituloDecod, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Autor: $autorDecod", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Text(descripcionDecod, style = MaterialTheme.typography.bodySmall)
        }
    }
}
