// mx/nancrow/gallery/data/local/dao/AlbumDao.kt
package mx.nancrow.gallery.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import mx.nancrow.gallery.data.local.entity.CustomAlbumEntity
import mx.nancrow.gallery.data.local.entity.PhotoAlbumCrossRef

@Dao
interface AlbumDao {

    @Insert
    suspend fun insertAlbum(album: CustomAlbumEntity): Long

    @Query("SELECT * FROM custom_album")
    suspend fun getAllAlbums(): List<CustomAlbumEntity>

    @Query("SELECT * FROM custom_album WHERE id = :id")
    suspend fun getAlbumById(id: Long): CustomAlbumEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPhotoAlbumCrossRef(crossRef: PhotoAlbumCrossRef)

    @Query("SELECT photoId FROM photo_album_cross_ref WHERE albumId = :albumId")
    suspend fun getPhotoIdsForAlbum(albumId: Long): List<Long>
}
