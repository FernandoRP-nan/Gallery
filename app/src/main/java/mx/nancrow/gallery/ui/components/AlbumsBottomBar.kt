// mx/nancrow/gallery/ui/components/AlbumsBottomBar.kt
package mx.nancrow.gallery.ui.components

import android.util.Log
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mx.nancrow.gallery.data.model.Album

private const val TAG_MOVE = "MOVE_DEBUG"

@Composable
fun AlbumsBottomBar(
    albums: List<Album>,
    selectedAlbumIds: Set<Long>,
    visible: Boolean = true,
    onAlbumClick: (Long) -> Unit
) {
    if (!visible || albums.isEmpty()) {
        Log.d(TAG_MOVE, "AlbumsBottomBar: invisible o sin álbumes (visible=$visible, size=${albums.size})")
        return
    }

    Log.d(TAG_MOVE, "AlbumsBottomBar: mostrando ${albums.size} álbumes")

    Surface(
        tonalElevation = 3.dp,
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            albums.forEach { album ->
                val selected = album.id in selectedAlbumIds

                AssistChip(
                    onClick = {
                        Log.d(
                            TAG_MOVE,
                            "→ CLICK UI sobre álbum id=${album.id}, name=${album.name}, selected=$selected"
                        )
                        onAlbumClick(album.id)
                    },
                    label = {
                        Text(
                            text = album.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    leadingIcon = if (selected) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null
                            )
                        }
                    } else null,
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (selected)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = if (selected)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
    }
}
