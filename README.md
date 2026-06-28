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

## Relacionados

| Proyecto | Plataforma |
|----------|------------|
| [Gallery-AYN](https://github.com/FernandoRP-nan/Gallery-AYN) | Escritorio Python + Svelte |
| [ayn-android](https://github.com/FernandoRP-nan/ayn-android) | Ecosistema AYN (notas) |
