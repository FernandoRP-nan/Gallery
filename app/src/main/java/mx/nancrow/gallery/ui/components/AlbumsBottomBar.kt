// mx/nancrow/gallery/ui/components/AlbumsBottomBar.kt
package mx.nancrow.gallery.ui.components

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextOverflow
import mx.nancrow.gallery.data.model.Album

@Composable
fun AlbumsBottomBar(
    albums: List<Album>,
    visible: Boolean = true,
    onAlbumClick: (Long) -> Unit
) {
    if (visible){
        NavigationBar {
            albums.forEach { album ->
                NavigationBarItem(
                    selected = false, // podrías marcar si la foto ya está ahí
                    onClick = { onAlbumClick(album.id) },
                    icon = { /* podrías poner un ícono de folder */ },
                    label = {
                        Text(
                            album.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }
    }
}
