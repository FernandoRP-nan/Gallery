// app/src/main/java/mx/nancrow/gallery/ui/navigation/Screen.kt
package mx.nancrow.gallery.ui.navigation

sealed class Screen(val route: String, val label: String) {

    object Photos : Screen("photos", "Fotos")
    object Collections : Screen("collections", "Colecciones")
    object Organize : Screen("organize", "Ordenar")

    // Detail recibe photoId y un flag fromOrganize
    object Detail : Screen("detail/{photoId}/{fromOrganize}", "Detalle") {
        fun createRoute(photoId: Long, fromOrganize: Boolean): String =
            "detail/$photoId/$fromOrganize"
    }

    object Album : Screen("album/{albumId}", "Álbum") {
        fun createRoute(albumId: Long): String = "album/$albumId"
    }
}
