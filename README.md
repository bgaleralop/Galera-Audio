<div align="center">

# Galera Audio

**Reproductor de música local para Android. 100% offline, sin anuncios y de código abierto.**

[![Release](https://img.shields.io/github/v/release/bgaleralop/Galera-Audio?style=flat-square)](https://github.com/bgaleralop/Galera-Audio/releases/latest)
[![Android](https://img.shields.io/badge/Android-9.0%2B%20(API%2028)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Media3](https://img.shields.io/badge/Media3-ExoPlayer-blue?style=flat-square)](https://developer.android.com/media/media3)

[**Descargar APK v1.2.0**](https://github.com/bgaleralop/Galera-Audio/releases/latest) · [**Reportar
un bug**](https://github.com/bgaleralop/Galera-Audio/issues)

</div>

---

## Capturas

|                 Biblioteca                  |            Listas de reproducción            |              Reproductor               |
|:-------------------------------------------:|:--------------------------------------------:|:--------------------------------------:|
| ![Biblioteca](docs/screenshots/library.png) | ![Playlists](docs/screenshots/playlists.png) | ![Player](docs/screenshots/player.png) |

## Por qué Galera Audio

- **Sin anuncios ni rastreadores:** no requiere cuenta ni conexión a internet.
- **Listas locales (Room):** crea, filtra y gestiona tus playlists sin mover ni borrar tus archivos
  de audio.
- **Reproducción en segundo plano real:** basado en Media3 (`MediaSessionService`) con controles en
  notificación y restauración de sesión al reabrir.
- **Ligero y rápido:** APK optimizado con R8 y carga de carátulas en caché con Coil.

## Características principales (v1.2.0)

### Biblioteca y reproducción

- **Biblioteca local unificada:** Escaneo automático de la carpeta pública `Music/` (vía
  `MediaStore`) y del directorio privado de la aplicación
  (`getExternalFilesDir(Environment.DIRECTORY_MUSIC)`).
- **Filtros por origen:** Vista rápida para alternar entre `Todas`, `Music` y `Local`.
- **Reproducción en segundo plano:** Integración completa con **Media3** (`ExoPlayer` +
  `MediaSessionService`) con controles de sistema y notificación.
- **Mini-player y reproductor completo:** Barra inferior persistente (`MiniPlayer`) y hoja
  expandible (`FullPlayerSheet`) con barra de progreso interactiva.
- **Controles de salto de ±30 segundos:** Pensado tanto para música como para sesiones largas o
  pódcasts locales.
- **Extracción y caché de carátulas:** Carga en segundo plano y visualización con **Coil** en la
  lista de canciones, `MiniPlayer` y `FullPlayerSheet`.

### Listas de reproducción personalizadas

- **Persistencia relacional con Room:** Esquema local N:M (`playlists` y `playlist_tracks`) con
  borrado en cascada sobre la lista sin eliminar nunca los archivos de audio del dispositivo.
- **Gestión completa desde biblioteca y reproductor:** Creación, filtrado (`PlaylistFilterRow`),
  borrado con confirmación y hoja reutilizable `AddToPlaylistSheet` para asignar o quitar una pista
  en `0..n` listas (o crear una lista al vuelo) desde cada fila y desde `FullPlayerSheet`.
- **Cola sincronizada con la vista:** Al reproducir dentro de una lista activa, `PlaybackController`
  respeta su orden y se combina con los filtros de origen.
- **Integridad de datos (`PruneTracksUseCase`):** Limpieza desacoplada de referencias huérfanas tras
  escaneos válidos, protegida frente a fallos transitorios de `MediaStore` o falta de permisos de
  lectura.

### Experiencia de usuario

- **Persistencia de sesión:** Guardado periódico de la última pista, URI y posición exacta mediante
  **DataStore Preferences** (restaura el estado listo para reanudar sin forzar auto-reproducción).
- **Temas claro, oscuro y sistema:** Interfaz en **Material 3** con soporte de color dinámico
  (Android 12+).
- **Feedback unificado:** Notificaciones mediante `SnackbarHost` y overlays centralizados
  (`GaleraPlaylistOverlays`).
- **Icono adaptativo:** Recurso adaptado a los *launchers* modernos de Android.

---

## Arquitectura y Stack Tecnológico

El proyecto sigue **Clean Architecture** separada en capas (`data`, `domain`, `playback`, `ui`):

- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material 3 + Coil (carátulas)
- **Inyección de dependencias:** Hilt (Dagger) + KSP
- **Audio:** AndroidX Media3 (`media3-exoplayer`, `media3-session`, `media3-common`)
- **Persistencia:** Room (`playlists`, `playlist_tracks`) + DataStore Preferences (sesión y tema)
- **Asincronía:** Kotlin Coroutines & Flow

```text
es.bgaleralop.galeraaudio/
├── data/          # Fuentes locales (MediaStore, AppLocal, ArtworkCache), Room/DAOs, repositorios y módulos Hilt
├── domain/        # Modelos (AudioTrack, Playlist, PlaybackSession, ThemeMode), repositorios y casos de uso
├── playback/      # PlaybackService (Media3) y PlaybackController
└── ui/            # Tema Material 3, PlayerViewModel, pantallas y componentes Compose         # Tema Material 3, PlayerViewModel y componentes Compose
```

---

## Compilación e instalación.

- Para clonar el repositorio
  ```bash
  git clone https://github.com/bgaleralop/Galera-Audio.git
  cd galera-audio
  ```
- Para compilar e instalar en debug
  ```bash
  #Limpiar y generar código(Hilt + Room/KSP)
  ./gradlew clean :app:kspDebugKotlin :app:compileDebugKotlin
  
  # Generar APK de depuración
  ./gradlew assembleDebug
  
  # Insatalar directamente en un dispositivo/emulador conectado
  ./gradlew installDebug
  ```
- **Generar APK de realease**
  ```bash
  ./gradlew assembleRelease
  ```

---

## Requisitos y permisos.

- **Android Studio** moderno con soporte para Kotlin, KSP y Android Gradle Plugin (AGP).
- **Room + KSP:** El módulo :app requiere `ksp(libs.room.compiler)` para generar
  GaleraDatabase_Impl.
- **JDK 11 o superior** (configurado en `compileOptions`).
- **Version Minima de Android:** Android 9.0 (API 28).
- **Permisos en tiempo de ejecución:**
    - Android 13+ (API 33+): `READ_MEDIA_AUDIO` y `POST_NOTIFICATIONS`.
    - Versiones anteriores: `READ_EXTERNAL_STORAGE`.

---

## Versionado en Git

- `v1.2.0`(actual): Listas de reproducción con Room, gestión desde biblioteca y reproductor,
  limpieza segura de pistas ausentes.
- `v1.1.0`: Extracción y caché de carátulas en segundo plano con Ćoil en la lista de canciones,
  `MiniPlayer` y `FullPlayer`.
- `v1.0.0`: Primer MVP offline con biblioteca local unificada, filtros por origen, Media3, controles
  `±30''`, persistencia de sesión con DataStore Preferences, temas claro/oscuro/sistema

---

## Siguientes Pasos
- Reordenación manual de pistas de una lista de reproducción (drag&drop con persistencia de posición).
- Renombrado de listas existentes y acciones avanzadas de gestión de biblioteca.
- Migraciones explicitas de esquema Room para actualizaciones sin reinstalación completa.

## Licencia

Este proyecto se distribuye bajo la licencia **Apache License, Version 2.0**.

```text
Copyright 2026 Galera Audio

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```