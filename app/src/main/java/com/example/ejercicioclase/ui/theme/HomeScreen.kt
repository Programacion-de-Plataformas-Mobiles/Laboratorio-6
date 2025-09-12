package com.example.ejercicioclase.ui.theme

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ejercicioclase.models.PexelsPhoto
import com.example.ejercicioclase.models.PexelsResponse
import com.example.ejercicioclase.models.PexelsService
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

const val DEBOUNCE_TIMEOUT_MS = 500L
const val PHOTOS_PER_PAGE = 20

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun HomeScreen(
    onNavigateToDetailsObject: (PexelsPhoto) -> Unit,
    onNavigateToProfile: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var photos by remember { mutableStateOf<List<PexelsPhoto>>(emptyList()) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var currentPage by rememberSaveable { mutableStateOf(1) }
    var canLoadMore by rememberSaveable { mutableStateOf(true) }

    var currentCall by remember { mutableStateOf<Call<PexelsResponse>?>(null) }

    val lazyGridState = rememberLazyGridState()

    LaunchedEffect(searchQuery) {
        snapshotFlow { searchQuery }
            .debounce(DEBOUNCE_TIMEOUT_MS)
            .distinctUntilChanged()
            .filter { it.isNotBlank() }
            .collect { query ->
                currentPage = 1
                photos = emptyList()
                canLoadMore = true
                fetchPhotos(query, currentPage,
                    onSuccess = { newPhotos, hasNext ->
                        photos = newPhotos
                        canLoadMore = hasNext
                    },
                    onLoading = { isLoading = it },
                    onError = { error = it },
                    updateCall = { currentCall = it }
                )
            }
    }

    LaunchedEffect(lazyGridState, canLoadMore, isLoading, photos) {
        snapshotFlow { lazyGridState.layoutInfo.visibleItemsInfo }
            .collect { visibleItems ->
                val lastVisibleItemIndex = visibleItems.lastOrNull()?.index ?: -1
                val totalItems = photos.size
                if (lastVisibleItemIndex >= totalItems - 5 && totalItems > 0 && !isLoading && canLoadMore && searchQuery.isNotBlank()) {
                    fetchPhotos(searchQuery, currentPage + 1,
                        onSuccess = { newPhotos, hasNext ->
                            photos = photos + newPhotos
                            currentPage++
                            canLoadMore = hasNext
                        },
                        onLoading = { isLoading = it },
                        onError = { error = it },
                        updateCall = { currentCall = it }
                    )
                }
            }
    }

    DisposableEffect(Unit) {
        onDispose {
            currentCall?.cancel()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fotos") },
                actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Filled.AccountCircle, contentDescription = "Perfil")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Buscar fotos...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Buscar") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                singleLine = true
            )

            when {
                isLoading && photos.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                error != null && photos.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Error: $error",
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                searchQuery.isBlank() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Ingresa un término de búsqueda para ver fotos.")
                    }
                }
                photos.isEmpty() && !isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No se encontraron fotos para \"$searchQuery\".")
                    }
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 128.dp),
                        state = lazyGridState,
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        itemsIndexed(photos, key = { _, itemPhoto -> itemPhoto.id }) { _, itemPhoto ->
                            PhotoCard(
                                title = itemPhoto.alt ?: itemPhoto.photographer,
                                url = itemPhoto.src.medium ?: itemPhoto.src.large ?: itemPhoto.src.original,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clickable {
                                        onNavigateToDetailsObject(itemPhoto) // Pasa el objeto completo
                                    }
                            )
                        }
                        if (isLoading && photos.isNotEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    }
                }
            }
            if (error != null && photos.isNotEmpty()) {
                Text(
                    text = "Error al cargar más: $error",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

fun fetchPhotos(
    query: String,
    page: Int,
    onSuccess: (List<PexelsPhoto>, Boolean) -> Unit,
    onLoading: (Boolean) -> Unit,
    onError: (String?) -> Unit,
    updateCall: (Call<PexelsResponse>?) -> Unit
) {
    onLoading(true)
    onError(null)

    val call = PexelsService.api.searchPhotos(
        query = query,
        page = page,
        perPage = PHOTOS_PER_PAGE
    )
    updateCall(call)

    call.enqueue(object : Callback<PexelsResponse> {
        override fun onResponse(
            call: Call<PexelsResponse>,
            response: Response<PexelsResponse>
        ) {
            onLoading(false)
            if (response.isSuccessful) {
                val responseBody = response.body()
                val newPhotos = responseBody?.photos.orEmpty()
                val totalResults = responseBody?.total_results ?: 0
                val hasNextPage = (page * PHOTOS_PER_PAGE) < totalResults && newPhotos.isNotEmpty()
                onSuccess(newPhotos, hasNextPage)
            } else {
                var errorBodyString = "No se pudo leer el cuerpo del error."
                try {
                    val errorBody = response.errorBody()
                    if (errorBody != null) {
                        errorBodyString = errorBody.string()
                        Log.e("API_ERROR_BODY", "Cuerpo del error: $errorBodyString")
                    } else {
                        Log.e("API_ERROR_BODY", "ErrorBody es nulo.")
                    }
                } catch (e: Exception) {
                    Log.e("API_ERROR_BODY", "Excepción al leer cuerpo del error: ${e.message}", e)
                }
                onError("Error API: ${response.code()} \nDetalles: $errorBodyString")
            }
            updateCall(null)
        }

        override fun onFailure(call: Call<PexelsResponse>, t: Throwable) {
            if (call.isCanceled) {
                Log.d("API_CALL", "Llamada cancelada: ${call.request().url}")
                return
            }
            onLoading(false)
            Log.e("API_FAILURE", "Fallo en la llamada API: ${t.message}", t)
            onError(t.message ?: "Error de red desconocido")
            updateCall(null)
        }
    })
}