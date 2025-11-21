// mx/nancrow/gallery/data/local/entity/CustomAlbumEntity.kt
package mx.nancrow.gallery.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_album")
data class CustomAlbumEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val parentId: Long? = null,      // subcarpetas
    val coverPhotoId: Long? = null   // id de la foto usada como portada (opcional)
)
