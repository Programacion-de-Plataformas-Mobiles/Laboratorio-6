package com.example.ejercicioclase

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ejercicioclase.models.PexelsPhoto
import com.example.ejercicioclase.ui.theme.DetailsScreen
import com.example.ejercicioclase.ui.theme.EjercicioClaseTheme
import com.example.ejercicioclase.ui.theme.HomeScreen
import com.example.ejercicioclase.ui.theme.ProfileScreen
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.net.URLDecoder
import java.net.URLEncoder

// Define las rutas de navegación
object AppDestinations {
    const val HOME_ROUTE = "home"
    const val DETAILS_ROUTE = "details"
    const val PROFILE_ROUTE = "profile"
    const val PHOTO_ARG_JSON = "photoJson"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(false) }

            EjercicioClaseTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        isDarkTheme = isDarkTheme,
                        onThemeChange = { isDarkTheme = it }
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigation(
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    val pexelsPhotoAdapter: JsonAdapter<PexelsPhoto> = moshi.adapter(PexelsPhoto::class.java).nonNull()

    NavHost(
        navController = navController,
        startDestination = AppDestinations.HOME_ROUTE
    ) {
        composable(AppDestinations.HOME_ROUTE) {
            HomeScreen(
                onNavigateToDetailsObject = { photo ->
                    try {
                        val photoJson = pexelsPhotoAdapter.toJson(photo)
                        val encodedJson = URLEncoder.encode(photoJson, "UTF-8")
                        navController.navigate("${AppDestinations.DETAILS_ROUTE}/$encodedJson")
                    } catch (e: Exception) {
                        Log.e("NAV_ERROR", "Error serializando PexelsPhoto y navegando: ${e.message}", e)
                    }
                },
                onNavigateToProfile = {
                    navController.navigate(AppDestinations.PROFILE_ROUTE)
                }
            )
        }
        composable(
            route = "${AppDestinations.DETAILS_ROUTE}/{${AppDestinations.PHOTO_ARG_JSON}}",
            arguments = listOf(navArgument(AppDestinations.PHOTO_ARG_JSON) { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedPhotoJson = backStackEntry.arguments?.getString(AppDestinations.PHOTO_ARG_JSON)
            var photoToShow: PexelsPhoto? = null // Variable para almacenar la foto deserializada

            if (encodedPhotoJson != null) {
                try {
                    val photoJson = URLDecoder.decode(encodedPhotoJson, "UTF-8")
                    photoToShow = pexelsPhotoAdapter.fromJson(photoJson)
                    if (photoToShow == null) {
                        Log.e("NAV_ERROR", "Error deserializando PexelsPhoto: el objeto es nulo tras fromJson.")
                    }
                } catch (e: Exception) {
                    Log.e("NAV_ERROR", "Error deserializando PexelsPhoto: ${e.message}", e)
                }
            } else {
                Log.e("NAV_ERROR", "Argumento photoJson es nulo en DetailsScreen.")
            }

            // Solo llama a DetailsScreen si la foto se pudo obtener y deserializar
            if (photoToShow != null) {
                DetailsScreen(
                    photo = photoToShow,
                    onNavigateBack = { navController.popBackStack() }
                )
            } else {
                Log.w("NAV_WARN", "No se pudo mostrar DetailsScreen, volviendo atrás.")
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            }
        }
        composable(AppDestinations.PROFILE_ROUTE) {
            ProfileScreen(
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}