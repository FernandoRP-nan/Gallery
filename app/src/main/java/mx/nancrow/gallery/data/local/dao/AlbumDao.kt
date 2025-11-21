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

    // -------- ÁLBUMES PERSONALIZADOS --------

    @Insert
    suspend fun insertAlbum(album: CustomAlbumEntity): Long

    @Query("SELECT * FROM custom_album")
    suspend fun getAllAlbums(): List<CustomAlbumEntity>

    @Query("SELECT * FROM custom_album WHERE id = :id")
    suspend fun getAlbumById(id: Long): CustomAlbumEntity?

    // -------- RELACIÓN FOTO - ÁLBUM --------

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPhotoAlbumCrossRef(crossRef: PhotoAlbumCrossRef)

    @Query("DELETE FROM photo_album_cross_ref WHERE albumId = :albumId AND mediaId = :photoId")
    suspend fun deletePhotoAlbumCrossRef(albumId: Long, photoId: Long)

    @Query("SELECT mediaId FROM photo_album_cross_ref WHERE albumId = :albumId")
    suspend fun getPhotoIdsForAlbum(albumId: Long): List<Long>

    @Query("SELECT albumId FROM photo_album_cross_ref WHERE mediaId = :photoId")
    suspend fun getAlbumIdsForPhoto(photoId: Long): List<Long>

    @Query("SELECT * FROM photo_album_cross_ref")
    suspend fun getAllRelations(): List<PhotoAlbumCrossRef>
}
