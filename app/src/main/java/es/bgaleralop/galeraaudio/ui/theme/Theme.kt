package es.bgaleralop.galeraaudio.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import es.bgaleralop.galeraaudio.domain.model.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8CD1E6),
    onPrimary = Color(0xFF003543),
    primaryContainer = Color(0xFF004E60),
    onPrimaryContainer = Color(0xFFCDE7F0),
    secondary = Color(0xFFB3CAD2),
    background = Color(0xFF0E1416),
    surface = Color(0xFF0E1416),
    surfaceVariant = Color(0xFF232D31)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1B4D5C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCDE7F0),
    onPrimaryContainer = Color(0xFF001F28),
    secondary = Color(0xFF4A626A),
    background = Color(0xFFF8FAFA),
    surface = Color(0xFFF8FAFA),
    surfaceVariant = Color(0xFFE0E8EB)
)

@Composable
fun GaleraAudioTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}