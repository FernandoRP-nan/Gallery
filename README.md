# Gallery — Android

Galería de fotos nativa en **Kotlin + Jetpack Compose**: álbumes, organización, colecciones y detalle con paginación sobre MediaStore.

> Versión **escritorio** (Python + Svelte): [Gallery-AYN](https://github.com/FernandoRP-nan/Gallery-AYN)

## Requisitos

- Android Studio Ladybug+
- JDK 17
- Android 11+ (API 30+)

## Compilar

```bash
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Stack

- Kotlin · Jetpack Compose · Navigation · Hilt
- Room · Paging 3 · Coil · MediaStore

## Arquitectura

```
app/src/main/java/mx/nancrow/gallery/
├── data/       Repository, Room, MediaStore
├── di/         Hilt modules
└── ui/         Screens, ViewModels, components
```

**Patrones:** MVVM · Repository · Clean layers

## Decisiones técnicas

- **MediaStore es la fuente de verdad del contenido.** Fotos y videos no se copian ni se indexan en una base propia: `MediaStoreDataSource` consulta `MediaStore.Images` y `MediaStore.Video` con una proyección explícita (id, fecha, bucket, MIME, dimensiones, ruta relativa…) ordenada por `DATE_TAKEN` descendente, y trabaja con los `Uri` de contenido del sistema. Así la galería refleja siempre lo que hay en el dispositivo, sin duplicar archivos ni metadatos que puedan quedar desactualizados.
- **Room solo guarda estado de la app.** Lo que MediaStore no sabe —estado de cada foto, álbumes personalizados y la relación foto↔álbum— vive en Room (`PhotoStateEntity`, `CustomAlbumEntity`, `PhotoAlbumCrossRef`). El repositorio fusiona ambas fuentes al construir los modelos que consume la UI.
- **Dos tipos de álbum, una sola lista.** Los álbumes del sistema se derivan de los *buckets* de MediaStore y los personalizados de las relaciones guardadas en Room; `DefaultGalleryRepository` los unifica para que la UI no tenga que distinguir su origen. Mover una foto a una carpeta se hace creando el nuevo registro en MediaStore con su `RELATIVE_PATH` de destino (marcado `IS_PENDING` mientras se copia), respetando el modelo de almacenamiento acotado de Android.
- **Paginación sobre la lista cacheada.** La pantalla principal usa Paging 3 con un `PhotosPagingSource` por offset, pero las páginas se sirven desde la lista de MediaStore cacheada en memoria (`getPage(offset, limit)`), no con `LIMIT/OFFSET` en la consulta al proveedor. Es una implementación simple y suficiente para el alcance actual; el coste es mantener en memoria los metadatos de la biblioteca completa.
- **Permisos según versión de Android.** Se solicita `READ_MEDIA_IMAGES` en versiones recientes y `READ_EXTERNAL_STORAGE` en las anteriores, y las operaciones destructivas como borrar pasan por el flujo de consentimiento del sistema (`ActivityResultLauncher`) en lugar de asumir acceso directo a los archivos.
- **Miniaturas con Coil.** Las celdas de la cuadrícula cargan el `Uri` de contenido con `AsyncImage` de Coil Compose, delegando decodificación y caché de imágenes a la librería.

## Relacionados

| Proyecto | Plataforma |
|----------|------------|
| [Gallery-AYN](https://github.com/FernandoRP-nan/Gallery-AYN) | Escritorio Python + Svelte |
| [ayn-android](https://github.com/FernandoRP-nan/ayn-android) | Ecosistema AYN (notas) |
