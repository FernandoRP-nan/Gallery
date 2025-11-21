package mx.nancrow.gallery.data.mappers

import mx.nancrow.gallery.data.local.entity.PhotoStateEntity
import mx.nancrow.gallery.data.model.MediaStorePhoto
import mx.nancrow.gallery.data.model.Photo

// Convierte un MediaStorePhoto + estado en Room → modelo de dominio Photo
fun MediaStorePhoto.toDomain(
    state: PhotoStateEntity?
): Photo = Photo(
    id = id,
    uri = uri,
    dateTaken = dateTaken,

    bucketId = bucketId,
    bucketName = bucketName,

    mimeType = mimeType,
    sizeBytes = sizeBytes,
    durationMillis = durationMillis,

    // Por ahora NO persistimos álbumes personalizados ni tags en Room
    albums = emptyList(),
    tags = emptyList(),

    // Estado persistente que sí está en Room
    isPinned = state?.isPinned ?: false,
    isDeleted = state?.isDeleted ?: false
)

// Convierte un Photo → estado para Room (solo cosas que Room realmente guarda)
fun Photo.toStateEntity(): PhotoStateEntity =
    PhotoStateEntity(
        id = id,
        isPinned = isPinned,
        isDeleted = isDeleted
    )
