package mx.nancrow.gallery.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import mx.nancrow.gallery.data.local.dao.PhotoStateDao
import mx.nancrow.gallery.data.local.entity.PhotoStateEntity

@Database(
    entities = [
        PhotoStateEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class GalleryDatabase : RoomDatabase() {
    abstract fun photoStateDao(): PhotoStateDao
}
