// mx/nancrow/gallery/data/model/Photo.kt
package mx.nancrow.gallery.data.model

data class Photo(
    val id: Long,
    val uri: String,
    val dateTaken: Long,

    // Info de carpeta/álbum del sistema (MediaStore)
    val bucketId: Long? = null,
    val bucketName: String? = null,

    // Info técnica (para futuro: ordenar por tamaño, tipo, duración, etc.)
    val sizeBytes: Long? = null,
    val mimeType: String? = null,
    val durationMillis: Long? = null,

    // Álbumes personalizados de la app (futuro)
    val albums: List<Long> = emptyList(),

    // Estado persistente (Room)
    val isPinned: Boolean = false,
    val isDeleted: Boolean = false,

    // Tags (para futuro, aún no persistidos)
    val tags: List<String> = emptyList()
)
