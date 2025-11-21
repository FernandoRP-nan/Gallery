// mx/nancrow/gallery/data/model/Album.kt
package mx.nancrow.gallery.data.model

data class Album(
    val id: Long,
    val name: String,
    val coverUri: String? = null,
    val isSystem: Boolean = false,   // true = bucket de MediaStore, false = álbum propio
    val parentId: Long? = null,      // para subcarpetas (null = raíz)
    val isCustom: Boolean = false    // true = álbum creado en la app
)
