package mx.nancrow.gallery.data.repository

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import mx.nancrow.gallery.data.model.Album
import mx.nancrow.gallery.data.model.Photo
import javax.inject.Inject

class MediaStoreGalleryRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : GalleryRepository {

    override suspend fun getAllPhotos(): List<Photo> {
        val photos = mutableListOf<Photo>()

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DATE_TAKEN
        )

        val sortOrder = "${MediaStore.Images.Media.DATE_TAKEN} DESC"

        val query = context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )

        query?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val date = cursor.getLong(dateColumn)

                val uri = Uri.withAppendedPath(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    id.toString()
                )

                photos.add(
                    Photo(
                        id = id,
                        uri = uri.toString(),
                        dateTaken = date,
                        albums = emptyList(),
                        isPinned = false
                    )
                )
            }
        }

        return photos
    }

    override suspend fun getPhotoById(id: Long): Photo? {
        return getAllPhotos().find { it.id == id }
    }

    override suspend fun getAlbums(): List<Album> {
        // Luego vas a poblar esto con álbumes reales
        return listOf(
            Album(1, "Favoritos"),
            Album(2, "Personas"),
            Album(3, "Viajes")
        )
    }
}
