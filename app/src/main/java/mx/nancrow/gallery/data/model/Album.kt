package mx.nancrow.gallery.data.model

data class Album(
    val id: Long,
    val name: String,
    val isSystem: Boolean = false  // ej. "Eliminado recientemente"
)
