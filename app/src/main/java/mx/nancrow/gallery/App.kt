package mx.nancrow.gallery

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import mx.nancrow.gallery.ui.navigation.GalleryNavHost

// ------------- COMPOSABLE PRINCIPAL -------------

@Composable
fun GalleryApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = context as? Activity

    // estado que refleja si YA tenemos acceso suficiente
    var hasFullAccess by remember { mutableStateOf(hasStorageAccess()) }

    // launcher para pedir READ_EXTERNAL_STORAGE / READ_MEDIA_IMAGES (APIs viejas)
    val readPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            hasFullAccess = hasStorageAccess()
        }
    }

    // observador de ciclo de vida para re-checar al volver de Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasFullAccess = hasStorageAccess()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Si NO tenemos acceso todavía, mostramos una pantalla de permisos
    if (!hasFullAccess) {
        MaterialTheme {
            Surface {
                PermissionScreen(
                    onRequestAccess = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            // Android 11+ → abrir pantalla de "Gestionar todos los archivos"
                            try {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                activity?.startActivity(intent)
                            } catch (e: Exception) {
                                // Fallback genérico
                                val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                                activity?.startActivity(intent)
                            }
                        } else {
                            // Android 10 o menos → pedir permiso clásico de lectura
                            val permission =
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    Manifest.permission.READ_MEDIA_IMAGES
                                } else {
                                    Manifest.permission.READ_EXTERNAL_STORAGE
                                }
                            readPermissionLauncher.launch(permission)
                        }
                    }
                )
            }
        }
        return
    }

    // ✅ Ya tenemos permisos suficientes → mostramos la app real
    MaterialTheme {
        Surface {
            GalleryNavHost()
        }
    }
}

// ------------- PANTALLA DE PERMISOS -------------

@Composable
private fun PermissionScreen(
    onRequestAccess: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Para funcionar como galería completa, esta app necesita acceso a todos tus archivos multimedia.",
                modifier = Modifier.padding(16.dp)
            )
            Text(
                text = "Android te mostrará una pantalla del sistema para otorgar este permiso.",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Button(
                onClick = onRequestAccess,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Text("Conceder acceso a todos los archivos")
            }
        }
    }
}

// ------------- FUNCIÓN AUXILIAR -------------

/**
 * Devuelve true si la app ya tiene acceso suficiente a los archivos:
 * - En Android 11+ → MANAGE_EXTERNAL_STORAGE (isExternalStorageManager)
 * - En versiones anteriores → READ_MEDIA_IMAGES / READ_EXTERNAL_STORAGE concedido
 */
private fun hasStorageAccess(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
    } else {
        // Para APIS viejas usamos los permisos normales de lectura
        val context = GalleryApplication.instance.applicationContext
        val permission =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_IMAGES
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }

        ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PermissionChecker.PERMISSION_GRANTED
    }
}
