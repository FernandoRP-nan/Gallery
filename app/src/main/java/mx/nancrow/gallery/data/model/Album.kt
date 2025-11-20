// mx/nancrow/gallery/data/model/Album.kt
package mx.nancrow.gallery.data.model

data class Album(
    val id: Long,                // aquí guardaremos el BUCKET_ID
    val name: String,            // BUCKET_DISPLAY_NAME
    val coverUri: String? = null,
    val isSystem: Boolean = false
)
