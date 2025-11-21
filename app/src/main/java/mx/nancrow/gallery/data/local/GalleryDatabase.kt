// mx/nancrow/gallery/data/local/GalleryDatabase.kt
package mx.nancrow.gallery.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import mx.nancrow.gallery.data.local.dao.PhotoStateDao
import mx.nancrow.gallery.data.local.dao.AlbumDao
import mx.nancrow.gallery.data.local.entity.PhotoStateEntity
import mx.nancrow.gallery.data.local.entity.CustomAlbumEntity
import mx.nancrow.gallery.data.local.entity.PhotoAlbumCrossRef

@Database(
    entities = [
        PhotoStateEntity::class,
        CustomAlbumEntity::class,
        PhotoAlbumCrossRef::class
    ],
    version = 6,              // ⚠️ súbelo +1 respecto a lo que tengas ahora
    exportSchema = false
)
abstract class GalleryDatabase : RoomDatabase() {
    abstract fun photoStateDao(): PhotoStateDao
    abstract fun albumDao(): AlbumDao
}
