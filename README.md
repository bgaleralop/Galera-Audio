# Galera Audio

**Galera Audio** (`es.bgaleralop.galera`) es un reproductor de música local para Android, **sin
anuncios** y con enfoque **offline-first**, diseñado para reproducir de forma limpia y rápida los
archivos de audio almacenados en el dispositivo.

---

## Características principales (v1.0.0)

La etiqueta **`v1.0.0`** marca el primer MVP funcional y estable del proyecto:

- **Biblioteca local unificada:** Escaneo automático de la carpeta pública `Music/` (vía
  `MediaStore`) y del directorio privado de la aplicación
  (`getExternalFilesDir(Environment.DIRECTORY_MUSIC)`).
- **Filtros por origen:** Vista rápida para alternar entre `Todas`, `Music` y `App Local`.
- **Reproducción en segundo plano:** Integración completa con **Media3** (`ExoPlayer` +
  `MediaSessionService`) con controles de sistema/notificación.
- **Reproductor completo y mini-player:** Barra inferior persistente y hoja expandible
  (`FullPlayerSheet`) con barra de progreso interactiva.
- **Controles de salto de ±30 segundos:** Pensado tanto para música como para sesiones largas o
  pódcasts locales.
- **Persistencia de sesión:** Guardado periódico de la última pista, URI y posición exacta mediante
  **DataStore Preferences** (restaura el estado listo para reanudar sin forzar auto-reproducción).
- **Temas claro, oscuro y sistema:** Interfaz en **Material 3** con soporte de color dinámico
  (Android 12+).
- **Icono adaptativo:** Recurso adaptado a los *launchers* modernos de Android.
- **Extraccion y caché de carátulas en segundo plano:** Visualización de portadas con **Coil** en la
  lista de canciones, `MiniPlayer` y `FullPlayerSheet`.

---

## En desarrollo (camino a v2.0)

Actualmente se está trabajando en las siguientes mejoras antes de cerrar la próxima versión mayor:

- **Listas de reproducción personalizadas (planificado):**
    - Persistencia relacional local con **Room** (`playlists` y `playlist_tracks` con orden de
      reproducción).
    - Creación, renombrado, borrado y gestión de pistas desde la biblioteca.
    - Filtrado de la UI por lista de reproducción y cola activa sincronizada con
      `PlaybackController`.

---

## Arquitectura y Stack Tecnológico

El proyecto sigue **Clean Architecture** separada en capas (`domain`, `data`, `playback`, `ui`):

- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material 3 + Coil (para carátulas)
- **Inyección de dependencias:** Hilt (Dagger)
- **Audio:** AndroidX Media3 (`media3-exoplayer`, `media3-session`, `media3-common`)
- **Persistencia:** DataStore Preferences (y Room planificado para v2.0)
- **Asincronía:** Kotlin Coroutines & Flow

```text
es.bgaleralop.galera/
├── data/          # Fuentes locales (MediaStore, AppLocal, ArtworkCache), repositorios y módulos Hilt
├── di/            # Módulos de inyección para reproducción y datos
├── domain/        # Modelos (AudioTrack, PlaybackSession, ThemeMode), repositorios y casos de uso
├── playback/      # PlaybackService (Media3) y PlaybackController
└── ui/            # Tema Material 3, PlayerViewModel y componentes Compose
```

---

## Versionado en Git

- **`v1.0.0`:** MVP offline con biblioteca local, sesión persistente, controles `±30''`, temas
  claro/oscuro e icono adaptativo.
- Para consultar o compilar exactamente ese punto:
  ```bash
  git checkout --detach v1.0.0
  ```

---

## Compilación y requisitos

- **Android Studio** moderno con soporte para Kotlin, KSP y Android Gradle Plugin (AGP).
- **Permisos en tiempo de ejecución:**
    - Android 13+ (API 33+): `READ_MEDIA_AUDIO` y `POST_NOTIFICATIONS`.
    - Versiones anteriores: `READ_EXTERNAL_STORAGE`.

---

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