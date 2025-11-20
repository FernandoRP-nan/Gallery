package mx.nancrow.gallery.ui.navigation

sealed class Screen(val route: String, val label: String) {
    object Photos : Screen("photos", "Fotos")
    object Collections : Screen("collections", "Colecciones")
    object Organize : Screen("organize", "Ordenar")

    object Detail : Screen("detail/{photoId}", "Detalle") {
        fun createRoute(photoId: Long) = "detail/$photoId"
    }
}
