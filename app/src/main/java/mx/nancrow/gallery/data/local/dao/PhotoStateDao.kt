// mx/nancrow/gallery/data/local/dao/PhotoStateDao.kt
package mx.nancrow.gallery.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import mx.nancrow.gallery.data.local.entity.PhotoStateEntity

@Dao
interface PhotoStateDao {

    @Query("SELECT * FROM photo_state")
    suspend fun getAll(): List<PhotoStateEntity>

    @Query("SELECT * FROM photo_state WHERE id = :id")
    suspend fun getById(id: Long): PhotoStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PhotoStateEntity)
}
