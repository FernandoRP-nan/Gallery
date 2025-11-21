// mx/nancrow/gallery/ui/screen/detail/PhotoDetailScreen.kt
package mx.nancrow.gallery.ui.screen.detail

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import mx.nancrow.gallery.ui.components.AlbumsBottomBar
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoDetailScreen(
    photoId: Long,
    fromOrganize: Boolean,
    viewModel: PhotoDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // Launcher para el diálogo del sistema (borrado del original)
    val deleteRequestLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // El sistema borró el archivo original correctamente
            // Aquí si quieres puedes recargar lista, cerrar pantalla, etc.
        }
        viewModel.clearPendingDeleteRequest()
    }

    // Si el ViewModel pone un IntentSender, lanzamos el diálogo
    LaunchedEffect(state.pendingDeleteRequest) {
        val sender = state.pendingDeleteRequest ?: return@LaunchedEffect
        val request = IntentSenderRequest.Builder(sender).build()
        deleteRequestLauncher.launch(request)
    }

    LaunchedEffect(photoId) {
        viewModel.loadPhoto(photoId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle") },
                actions = {
                    val isPinned = state.photo?.isPinned == true

                    IconButton(onClick = { viewModel.togglePinned() }) {
                        Icon(
                            imageVector = if (isPinned)
                                Icons.Default.Favorite
                            else
                                Icons.Default.FavoriteBorder,
                            contentDescription = if (isPinned) "Quitar de anclado" else "Anclar"
                        )
                    }

                    IconButton(onClick = { viewModel.deletePhoto() }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar"
                        )
                    }
                }
            )
        },
        bottomBar = {
            AlbumsBottomBar(
                albums = state.targetAlbums,
                selectedAlbumIds = state.albumIdsForPhoto,
                visible = fromOrganize,               // solo desde Organizar se muestra
                onAlbumClick = { albumId ->
                    // aquí hacemos el movimiento físico (copiar + pedir borrado)
                    viewModel.moveToAlbumPhysically(albumId)
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            state.photo?.let { photo ->
                AsyncImage(
                    model = photo.uri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}
