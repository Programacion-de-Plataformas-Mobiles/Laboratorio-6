package com.example.ejercicioclase.ui.theme

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ejercicioclase.models.PexelsPhoto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    photo: PexelsPhoto,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(photo.alt ?: photo.photographer ?: "Detalles") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack, // Uso corregido
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        sharePhoto(context, photo.url, photo.alt ?: photo.photographer)
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = "Compartir")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AsyncImage(
                    model = photo.src.large2x ?: photo.src.large ?: photo.src.original,
                    contentDescription = photo.alt ?: photo.photographer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(photo.width.toFloat() / photo.height.toFloat().coerceAtLeast(1f))
                        .heightIn(max = 400.dp) // Limitar altura máxima
                        .clipToBounds(),
                    contentScale = ContentScale.Fit
                )
                Text(
                    text = photo.alt ?: "Sin título",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Fotógrafo: ${photo.photographer}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "ID: ${photo.id}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Dimensiones: ${photo.width} x ${photo.height}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (photo.avgColor != null) {
                    Text(
                        text = "Color Promedio: ${photo.avgColor}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = {
                    sharePhoto(context, photo.url, photo.alt ?: photo.photographer)
                }) {
                    Text("Compartir Foto")
                }
            }
        }
    }
}

fun sharePhoto(context: Context, photoPageUrl: String, description: String) {
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, "¡Mira esta increíble foto de Pexels! $description\n$photoPageUrl")
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, null)
    context.startActivity(shareIntent)
}