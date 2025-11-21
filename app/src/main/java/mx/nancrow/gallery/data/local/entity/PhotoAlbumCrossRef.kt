// mx/nancrow/gallery/data/local/entity/PhotoAlbumCrossRef.kt
package mx.nancrow.gallery.data.local.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "photo_album_cross_ref",
    primaryKeys = ["albumId", "mediaId"],
    indices = [Index("mediaId")]
)
data class PhotoAlbumCrossRef(
    val albumId: Long,
    val mediaId: Long
)
