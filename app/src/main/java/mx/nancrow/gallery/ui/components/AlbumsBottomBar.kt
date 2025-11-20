package mx.nancrow.gallery.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.nancrow.gallery.data.model.Album


@Composable
fun AlbumsBottomBar(
    albums: List<Album>,
    onAlbumClick: (Long) -> Unit
) {
    Surface(tonalElevation = 8.dp) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(albums.size) { index ->
                val album = albums[index]
                AssistChip(
                    onClick = { onAlbumClick(album.id) },
                    label = { Text(album.name) }
                )
            }
        }
    }
}
