package mx.nancrow.gallery.data.model

data class  Photo(
    val id: Long,
    val uri: String,          // o Uri
    val dateTaken: Long,      // timestamp
    val albums: List<Long>,   // ids de álbum donde está
    val isPinned: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null
)
