package mx.nancrow.gallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint   // porque estás usando Hilt
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // Si tienes tu propio theme composable, ponlo aquí
            // GalleryTheme { ... }
            MaterialTheme {
                Surface {
                    GalleryApp()   // tu composable principal
                }
            }
        }
    }


}
