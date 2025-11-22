// mx/nancrow/gallery/data/repository/DefaultGalleryRepository.kt
package mx.nancrow.gallery.data.repository

import android.app.RecoverableSecurityException
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import mx.nancrow.gallery.data.datasource.MediaStoreDataSource
import mx.nancrow.gallery.data.local.dao.AlbumDao
import mx.nancrow.gallery.data.local.dao.PhotoStateDao
import mx.nancrow.gallery.data.local.entity.CustomAlbumEntity
import mx.nancrow.gallery.data.local.entity.PhotoAlbumCrossRef
import mx.nancrow.gallery.data.mappers.toDomain
import mx.nancrow.gallery.data.model.Album
import mx.nancrow.gallery.data.model.Photo
import javax.inject.Inject
import android.content.IntentSender
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class MoveResult(
    val error: String? = null,
    val newUri: Uri? = null,
    val deleteRequest: IntentSender? = null
)


private const val TAG_MOVE = "MOVE_DEBUG"

class DefaultGalleryRepository @Inject constructor(
    private val mediaStore: MediaStoreDataSource,
    private val photoStateDao: PhotoStateDao,
    private val albumDao: AlbumDao,
    @ApplicationContext private val appContext: Context
) : GalleryRepository {

    companion object {
        private const val TAG = "MOVE_DEBUG"
    }

    // -------- FOTOS --------

    override suspend fun getAllPhotos(): List<Photo> {
        val mediaPhotos = mediaStore.getAllMediaStorePhotos()
        val states = photoStateDao.getAll().associateBy { it.id }
        val relations = albumDao.getAllRelations()

        // mapa: mediaId -> [albumIds...]
        val albumsByPhoto: Map<Long, List<Long>> =
            relations.groupBy { it.mediaId }
                .mapValues { entry -> entry.value.map { it.albumId } }

        return mediaPhotos.map { m ->
            val state = states[m.id]
            val base = m.toDomain(state)
            val albumIds = albumsByPhoto[m.id] ?: emptyList()
            base.copy(albums = albumIds)
        }
    }

    override suspend fun getPhotoById(id: Long): Photo? {
        val mediaPhotos = mediaStore.getAllMediaStorePhotos()
        val states = photoStateDao.getAll().associateBy { it.id }
        val relations = albumDao.getAllRelations()
        val albumsByPhoto: Map<Long, List<Long>> =
            relations.groupBy { it.mediaId }
                .mapValues { entry -> entry.value.map { it.albumId } }

        val media = mediaPhotos.firstOrNull { it.id == id } ?: return null
        val state = states[id]
        val base = media.toDomain(state)
        val albumIds = albumsByPhoto[id] ?: emptyList()
        return base.copy(albums = albumIds)
    }

    // -------- ÁLBUMES --------

    override suspend fun getAlbums(): List<Album> {
        val mediaPhotos = mediaStore.getAllMediaStorePhotos()

        // Álbumes del sistema (buckets de MediaStore)
        val systemAlbums = mediaPhotos
            .filter { it.bucketId != null }
            .groupBy { it.bucketId!! }
            .map { (bucketId, photosInBucket) ->
                val first = photosInBucket.first()
                Album(
                    id = bucketId,
                    name = first.bucketName ?: "Sin nombre",
                    coverUri = first.uri,
                    isSystem = true,
                    parentId = null,
                    isCustom = false
                )
            }

        // Álbumes personalizados (Room)
        val customAlbumEntities = albumDao.getAllAlbums()
        val customAlbums = customAlbumEntities.map { entity ->
            val coverUri = entity.coverPhotoId?.let { coverId ->
                mediaPhotos.firstOrNull { it.id == coverId }?.uri
            }
            Album(
                id = entity.id,
                name = entity.name,
                coverUri = coverUri,
                isSystem = false,
                parentId = entity.parentId,
                isCustom = true
            )
        }

        return (systemAlbums + customAlbums)
            .sortedBy { it.name.lowercase() }
    }

    override suspend fun getPhotosByAlbum(albumId: Long): List<Photo> {
        val mediaPhotos = mediaStore.getAllMediaStorePhotos()
        val states = photoStateDao.getAll().associateBy { it.id }

        val customAlbum = albumDao.getAlbumById(albumId)

        val filteredMedia = if (customAlbum != null) {
            // álbum personalizado: usamos tabla de relaciones
            val ids = albumDao.getPhotoIdsForAlbum(albumId).toSet()
            mediaPhotos.filter { it.id in ids }
        } else {
            // álbum del sistema: bucket
            mediaPhotos.filter { it.bucketId == albumId }
        }

        // reconstruimos también los álbumes lógicos para cada foto
        val relations = albumDao.getAllRelations()
        val albumsByPhoto: Map<Long, List<Long>> =
            relations.groupBy { it.mediaId }
                .mapValues { entry -> entry.value.map { it.albumId } }

        return filteredMedia.map { m ->
            val state = states[m.id]
            val base = m.toDomain(state)
            val albumIds = albumsByPhoto[m.id] ?: emptyList()
            base.copy(albums = albumIds)
        }
    }

    // -------- ESTADO DE FOTO (PINNED / DELETED) --------

    override suspend fun setPinned(photoId: Long, pinned: Boolean) {
        val current = photoStateDao.getById(photoId)
        val newState = (current ?: mx.nancrow.gallery.data.local.entity.PhotoStateEntity(id = photoId))
            .copy(isPinned = pinned)
        photoStateDao.upsert(newState)
    }

    override suspend fun setDeleted(photoId: Long, deleted: Boolean) {
        val current = photoStateDao.getById(photoId)
        val newState = (current ?: mx.nancrow.gallery.data.local.entity.PhotoStateEntity(id = photoId))
            .copy(isDeleted = deleted)
        photoStateDao.upsert(newState)
    }

    // -------- ÁLBUMES PERSONALIZADOS --------

    override suspend fun createCustomAlbum(name: String, parentId: Long?): Long {
        val entity = CustomAlbumEntity(
            name = name,
            parentId = parentId,
            coverPhotoId = null
        )
        return albumDao.insertAlbum(entity)
    }

    override suspend fun addPhotoToAlbum(photoId: Long, albumId: Long) {
        albumDao.insertPhotoAlbumCrossRef(
            PhotoAlbumCrossRef(
                albumId = albumId,
                mediaId = photoId
            )
        )
    }

    override suspend fun removePhotoFromAlbum(photoId: Long, albumId: Long) {
        albumDao.deletePhotoAlbumCrossRef(
            albumId = albumId,
            photoId = photoId
        )
    }

    override suspend fun getAlbumIdsForPhoto(photoId: Long): List<Long> {
        return albumDao.getAlbumIdsForPhoto(photoId)
    }

    override suspend fun togglePhotoInAlbum(photoId: Long, albumId: Long) {
        val current = albumDao.getAlbumIdsForPhoto(photoId).toSet()
        if (albumId in current) {
            albumDao.deletePhotoAlbumCrossRef(albumId, photoId)
        } else {
            albumDao.insertPhotoAlbumCrossRef(
                PhotoAlbumCrossRef(
                    albumId = albumId,
                    mediaId = photoId
                )
            )
        }
    }

    /**
     * Mover físicamente una foto al "álbum" seleccionado.
     *
     * Si albumId corresponde a:
     *  - Álbum personalizado (Room): se guarda en Pictures/MyGallery/<nombre>/
     *  - Álbum del sistema (bucketId MediaStore): se usa el RELATIVE_PATH del bucket
     *
     * Se devuelve:
     *  - newUri: uri del archivo nuevo
     *  - deleteRequest: IntentSender para lanzar diálogo del sistema si faltan permisos al borrar
     */
    override suspend fun moveMediaToAlbumFolder(
        photoId: Long,
        albumId: Long
    ): MoveResult = withContext(Dispatchers.IO) {
        Log.d(TAG, "moveMediaToAlbumFolder(photoId=$photoId, albumId=$albumId)")

        val mediaPhotos = mediaStore.getAllMediaStorePhotos()
        Log.d(TAG, "mediaPhotos cargadas = ${mediaPhotos.size}")

        val media = mediaPhotos.firstOrNull { it.id == photoId }
        if (media == null) {
            Log.e(TAG, "ERROR: Foto con id=$photoId no encontrada en MediaStore")
            return@withContext MoveResult(
                newUri = null,
                deleteRequest = null,
                error = "Foto no encontrada"
            )
        }

        Log.d(TAG, "media encontrado: $media")
        val sourceUri = Uri.parse(media.uri)
        Log.d(TAG, "sourceUri = $sourceUri")

        // 1) ¿Es un álbum personalizado o un bucket del sistema?
        val customAlbum: CustomAlbumEntity? = albumDao.getAlbumById(albumId)
        val targetRelativePath: String
        val targetDisplayName: String = media.displayName ?: "${media.id}.jpg"

        if (customAlbum != null) {
            // Álbum personalizado -> lo metemos en Pictures/MyGallery/<nombre>/
            targetRelativePath = "Pictures/MyGallery/${customAlbum.name}/"
            Log.d(TAG, "Mover a álbum personalizado '${customAlbum.name}', path=$targetRelativePath")
        } else {
            // Álbum del sistema -> usamos un ejemplo del mismo bucketId para sacar el RELATIVE_PATH
            val sampleInBucket = mediaPhotos.firstOrNull { it.bucketId == albumId }
            if (sampleInBucket?.relativePath != null) {
                targetRelativePath = sampleInBucket.relativePath!!
                Log.d(TAG, "Mover a bucket del sistema, usando relativePath=${sampleInBucket.relativePath}")
            } else {
                // Fallback: construimos una ruta genérica basada en el nombre
                val bucketName = sampleInBucket?.bucketName ?: "Moved"
                targetRelativePath = "Pictures/$bucketName/"
                Log.d(TAG, "Mover a bucket del sistema, fallback path=$targetRelativePath")
            }
        }

        try {
            val resolver = mediaStore.context.contentResolver   // si no lo tienes público, expón un getter en MediaStoreDataSource

            // 2) Crear el nuevo registro en MediaStore con el RELATIVE_PATH de destino
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, targetDisplayName)
                put(MediaStore.Images.Media.MIME_TYPE, media.mimeType ?: "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, targetRelativePath)
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }

            val newUri = resolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            )

            if (newUri == null) {
                Log.e(TAG, "ERROR: resolver.insert devolvió null")
                return@withContext MoveResult(
                    newUri = null,
                    deleteRequest = null,
                    error = "No se pudo crear el archivo destino"
                )
            }

            Log.d(TAG, "Nuevo archivo creado en $newUri, copiando bytes…")

            // 3) Copiar el contenido
            resolver.openInputStream(sourceUri).use { input ->
                resolver.openOutputStream(newUri).use { output ->
                    if (input == null || output == null) {
                        Log.e(TAG, "ERROR: input u output stream nulos al copiar")
                        return@withContext MoveResult(
                            newUri = null,
                            deleteRequest = null,
                            error = "Error al copiar datos"
                        )
                    }
                    input.copyTo(output)
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val doneValues = ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }
                resolver.update(newUri, doneValues, null, null)
            }

            // 4) Borrar el archivo original (aquí puede saltar RecoverableSecurityException)
            return@withContext try {
                Log.d(TAG, "Intentando borrar original $sourceUri")
                val rows = resolver.delete(sourceUri, null, null)
                Log.d(TAG, "delete() afectó $rows filas")

                // También podrías actualizar Room/estado aquí si quieres
                MoveResult(
                    newUri = newUri,
                    deleteRequest = null,
                    error = null
                )
            } catch (rse: RecoverableSecurityException) {
                Log.e(TAG, "RecoverableSecurityException al borrar, pidiendo IntentSender…", rse)
                val intentSender = rse.userAction.actionIntent.intentSender
                MoveResult(
                    newUri = newUri,
                    deleteRequest = intentSender,
                    error = null
                )
            } catch (se: SecurityException) {
                Log.e(TAG, "SecurityException al borrar: ${se.message}", se)
                MoveResult(
                    newUri = newUri,
                    deleteRequest = null,
                    error = "No se pudo borrar el archivo original"
                )
            }
        } catch (t: Throwable) {
            Log.e(TAG, "EXCEPCIÓN durante move: $t", t)
            return@withContext MoveResult(
                newUri = null,
                deleteRequest = null,
                error = t.message
            )
        }
    }

    // ========== NUEVO: MÉTODOS PARA PAGING EN FOTOS ==========

    override suspend fun getPhotosPage(offset: Int, limit: Int): List<Photo> {
        val mediaPage = mediaStore.getPage(offset, limit)
        val states = photoStateDao.getAll().associateBy { it.id }

        return mediaPage.mapNotNull { m ->
            val state = states[m.id]
            val photo = m.toDomain(state)
            // En la pantalla de Fotos NO mostramos los eliminados
            if (photo.isDeleted) null else photo
        }
    }

    override suspend fun getPhotosCount(): Int {
        // Cuenta total de fotos NO eliminadas para la pantalla principal
        val media = mediaStore.getAllMediaStorePhotos()
        val states = photoStateDao.getAll().associateBy { it.id }
        return media.count { m ->
            val state = states[m.id]
            val deleted = state?.isDeleted ?: false
            !deleted
        }
    }
}
