package mx.nancrow.gallery

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import mx.nancrow.gallery.ui.navigation.Screen
import mx.nancrow.gallery.ui.screen.collections.CollectionsScreen
import mx.nancrow.gallery.ui.screen.detail.PhotoDetailScreen
import mx.nancrow.gallery.ui.screen.organize.OrganizeScreen
import mx.nancrow.gallery.ui.screen.photos.PhotosScreen
import kotlin.collections.*
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.Manifest.permission.READ_EXTERNAL_STORAGE
import mx.nancrow.gallery.ui.screen.album.AlbumScreen

@Composable
fun GalleryApp() {
    val navController = rememberNavController()

    val bottomItems = listOf(
        Screen.Photos,
        Screen.Collections,
        Screen.Organize
    )

    val context = LocalContext.current

    // Elegimos el permiso correcto según la versión
    val requiredPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        READ_MEDIA_IMAGES
    } else {
        READ_EXTERNAL_STORAGE
    }

    // ¿Ya está concedido?
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                requiredPermission
            ) == PermissionChecker.PERMISSION_GRANTED
        )
    }

    // Lanzador para pedir el permiso
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    // Pedir permiso la primera vez que se compone
    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(requiredPermission)
        }
    }

    // Si NO hay permiso, mostramos un mensaje sencillo
    if (!hasPermission) {
        Text("Necesitas dar permiso para leer tus fotos 🙂")
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val currentDestination = navController
                    .currentBackStackEntryAsState().value?.destination?.route

                bottomItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { /* TODO: Icono */ },
                        label = { Text(screen.label) },
                        selected = currentDestination == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                launchSingleTop = true
                                restoreState = true
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Photos.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Photos.route) {
                PhotosScreen(
                    onPhotoClick = { id ->
                        navController.navigate(Screen.Detail.createRoute(id))
                    }
                )
            }
            composable(Screen.Collections.route) {
                CollectionsScreen(
                    onPhotoClick = { id ->
                        navController.navigate(Screen.Detail.createRoute(id))
                    },
                    onAlbumClick = { albumId ->
                        navController.navigate("album/$albumId")
                    }
                )
            }

            composable(Screen.Organize.route) {
                OrganizeScreen(
                    onPhotoClick = { id ->
                        navController.navigate(Screen.Detail.createRoute(id))
                    }
                )
            }
            composable(
                Screen.Detail.route,
                arguments = listOf(navArgument("photoId") { type = NavType.LongType })
            ) { backStackEntry ->
                val photoId = backStackEntry.arguments?.getLong("photoId")!!
                PhotoDetailScreen(photoId = photoId)
            }
            composable(
                route = "album/{albumId}",
                arguments = listOf(navArgument("albumId") { type = NavType.LongType })
            ) { backStackEntry ->
                val albumId = backStackEntry.arguments?.getLong("albumId")!!
                AlbumScreen(
                    albumId = albumId,
                    onPhotoClick = { id ->
                        navController.navigate(Screen.Detail.createRoute(id))
                    }
                )
            }
        }
    }
}
