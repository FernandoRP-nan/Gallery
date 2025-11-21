// mx/nancrow/gallery/data/model/MediaStorePhoto.kt
package mx.nancrow.gallery.data.model

data class MediaStorePhoto(
    val id: Long,
    val uri: String,
    val dateTaken: Long,
    val bucketId: Long?,
    val bucketName: String?,
    val mimeType: String?,
    val sizeBytes: Long?,
    val width: Int?,
    val height: Int?,
    val isVideo: Boolean,
    val durationMillis: Long?,
    val relativePath: String?,      // <-- IMPORTANTE
    val displayName: String?        // <-- IMPORTANTE
)
