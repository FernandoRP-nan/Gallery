package mx.nancrow.gallery.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SelectionBottomBar(
    selectedCount: Int,
    onClearSelection: () -> Unit,
    onMoveToAlbum: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("$selectedCount seleccionada(s)")
            Row {
                TextButton(onClick = onMoveToAlbum) {
                    Text("Mover")
                }
                TextButton(onClick = onDelete) {
                    Text("Eliminar")
                }
                TextButton(onClick = onClearSelection) {
                    Text("Cancelar")
                }
            }
        }
    }
}
