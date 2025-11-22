// app/src/main/java/mx/nancrow/gallery/ui/navigation/GalleryNavHost.kt
package mx.nancrow.gallery.ui.navigation

import android.graphics.drawable.VectorDrawable
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import mx.nancrow.gallery.R
import mx.nancrow.gallery.ui.screen.album.AlbumScreen
import mx.nancrow.gallery.ui.screen.collections.CollectionsScreen
import mx.nancrow.gallery.ui.screen.detail.PhotoDetailScreen
import mx.nancrow.gallery.ui.screen.organize.OrganizeScreen
import mx.nancrow.gallery.ui.screen.photos.PhotosScreen
import mx.nancrow.gallery.ui.screen.photos.PhotosViewModel
import androidx.compose.ui.res.painterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryNavHost() {
    val navController = rememberNavController()

    val bottomItems = listOf(
        Screen.Photos,
        Screen.Collections,
        Screen.Organize
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        topBar = {
            when (currentRoute) {
                Screen.Photos.route -> {
                    // TopBar especial para Fotos con selección
                    if (navBackStackEntry != null) {
                        val photosViewModel: PhotosViewModel =
                            hiltViewModel(navBackStackEntry!!)
                        val uiState by photosViewModel.uiState.collectAsState()
                        val hasSelection = uiState.selectedPhotoIds.isNotEmpty()

                        PhotosTopBarGlobal(
                            hasSelection = hasSelection,
                            selectedCount = uiState.selectedPhotoIds.size,
                            onClearSelection = { photosViewModel.clearSelection() },
                            onDeleteSelected = {
                                photosViewModel.deleteSelected()
                                // El Paging se refresca en PhotosScreen cuando borres de verdad en el repo
                            },
                            onMoveSelected = {
                                // TODO: más adelante abrir diálogo de álbum
                                photosViewModel.moveSelectedToAlbum(1L)
                            }
                        )
                    }
                }

                Screen.Collections.route -> {
                    SimpleTopBar(title = "Colecciones")
                }

                Screen.Organize.route -> {
                    SimpleTopBar(title = "Organizar")
                }

                Screen.Album.route -> {
                    SimpleTopBar(title = "Álbum")
                }

                Screen.Detail.route -> {
                    // El detalle ya tiene su propio TopAppBar interno
                }

                else -> {
                    SimpleTopBar(title = "Galería")
                }
            }
        },
        bottomBar = {
            NavigationBar {
                val currentRouteBottom = navController
                    .currentBackStackEntryAsState()
                    .value
                    ?.destination
                    ?.route

                bottomItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { /* TODO: Icono bonito */ },
                        label = { Text(screen.label) },
                        selected = currentRouteBottom == screen.route,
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
            // 🟦 Fotos
            composable(Screen.Photos.route) {
                PhotosScreen(
                    onPhotoClick = { id ->
                        navController.navigate(
                            Screen.Detail.createRoute(
                                photoId = id,
                                fromOrganize = false
                            )
                        )
                    }
                )
            }

            // 🟦 Colecciones
            composable(Screen.Collections.route) {
                CollectionsScreen(
                    onPhotoClick = { id ->
                        navController.navigate(
                            Screen.Detail.createRoute(
                                photoId = id,
                                fromOrganize = false
                            )
                        )
                    },
                    onAlbumClick = { albumId ->
                        navController.navigate(
                            Screen.Album.createRoute(albumId)
                        )
                    }
                )
            }

            // 🟦 Organizar
            composable(Screen.Organize.route) {
                OrganizeScreen(
                    onPhotoClick = { id ->
                        navController.navigate(
                            Screen.Detail.createRoute(
                                photoId = id,
                                fromOrganize = true // 👈 aquí sí mostramos barra de mover en detalle
                            )
                        )
                    }
                )
            }

            // 🟦 Detalle de foto
            composable(
                route = Screen.Detail.route,
                arguments = listOf(
                    navArgument("photoId") { type = NavType.LongType },
                    navArgument("fromOrganize") { type = NavType.BoolType }
                )
            ) { backStackEntry ->
                val photoId = backStackEntry.arguments?.getLong("photoId")!!
                val fromOrganize =
                    backStackEntry.arguments?.getBoolean("fromOrganize") ?: false

                PhotoDetailScreen(
                    photoId = photoId,
                    fromOrganize = fromOrganize
                )
            }

            // 🟦 Álbum específico
            composable(
                route = Screen.Album.route,
                arguments = listOf(
                    navArgument("albumId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val albumId = backStackEntry.arguments?.getLong("albumId")!!

                AlbumScreen(
                    albumId = albumId,
                    onPhotoClick = { id ->
                        navController.navigate(
                            Screen.Detail.createRoute(
                                photoId = id,
                                fromOrganize = false
                            )
                        )
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleTopBar(title: String) {
    TopAppBar(
        title = { Text(title) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhotosTopBarGlobal(
    hasSelection: Boolean,
    selectedCount: Int,
    onClearSelection: () -> Unit,
    onDeleteSelected: () -> Unit,
    onMoveSelected: () -> Unit
) {
    if (hasSelection) {
        TopAppBar(
            title = { Text("$selectedCount seleccionada(s)") },
            navigationIcon = {
                IconButton(onClick = onClearSelection) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Cancelar selección"
                    )
                }
            },
            actions = {
                IconButton(onClick = onMoveSelected) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_folder_24),
                        contentDescription = "Mover a álbum"
                    )
                }
                IconButton(onClick = onDeleteSelected) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Eliminar"
                    )
                }
            }
        )
    } else {
        TopAppBar(
            title = { Text("Fotos") },
            actions = {
                // Aquí luego metemos ordenar / filtrar
                IconButton(onClick = { /* TODO: filtro / ordenado */ }) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_filter_alt_24),
                        contentDescription = "Filtrar / Ordenar"
                    )
                }
            }
        )
    }
}
