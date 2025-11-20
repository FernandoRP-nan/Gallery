// mx/nancrow/gallery/data/model/Photo.kt
package mx.nancrow.gallery.data.model

data class Photo(
    val id: Long,
    val uri: String,
    val dateTaken: Long,
    val albums: List<Long> = emptyList(),
    val isPinned: Boolean = false,
    val isDeleted: Boolean = false,

    // ➕ IMPORTANTE para álbumes del sistema (MediaStore)
    val bucketId: Long? = null,
    val bucketName: String? = null
)
