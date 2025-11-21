// app/src/main/java/mx/nancrow/gallery/ui/navigation/GalleryNavHost.kt
package mx.nancrow.gallery.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import mx.nancrow.gallery.ui.screen.album.AlbumScreen
import mx.nancrow.gallery.ui.screen.collections.CollectionsScreen
import mx.nancrow.gallery.ui.screen.detail.PhotoDetailScreen
import mx.nancrow.gallery.ui.screen.organize.OrganizeScreen
import mx.nancrow.gallery.ui.screen.photos.PhotosScreen

@Composable
fun GalleryNavHost() {
    val navController = rememberNavController()

    val bottomItems = listOf(
        Screen.Photos,
        Screen.Collections,
        Screen.Organize
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val currentRoute = navController
                    .currentBackStackEntryAsState()
                    .value
                    ?.destination
                    ?.route

                bottomItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { /* TODO: Icono */ },
                        label = { Text(screen.label) },
                        selected = currentRoute == screen.route,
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
                                fromOrganize = true // 👈 solo aquí mostramos barra de organización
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
