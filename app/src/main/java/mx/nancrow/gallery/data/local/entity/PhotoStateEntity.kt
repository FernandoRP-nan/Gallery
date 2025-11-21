// mx/nancrow/gallery/data/local/entity/PhotoStateEntity.kt
package mx.nancrow.gallery.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "photo_state")
data class PhotoStateEntity(
    @PrimaryKey val id: Long,
    val isPinned: Boolean = false,
    val isDeleted: Boolean = false
    // más adelante podremos agregar:
    // val tagsRaw: String? = null  // para guardar tags como CSV o JSON
)
