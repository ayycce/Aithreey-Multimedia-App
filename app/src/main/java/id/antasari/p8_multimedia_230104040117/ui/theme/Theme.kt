package id.antasari.p8_multimedia_230104040117.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Kita fokus ke Light Theme aja biar aesthetic-nya konsisten
private val LightColorScheme = lightColorScheme(
    primary = SoftPinkPrimary,
    onPrimary = SurfaceWhite,
    secondary = SageGreenAccent,
    background = CreamBackground,
    surface = SurfaceWhite,
    onBackground = TextBlack,
    onSurface = TextBlack
)

@Composable
fun P8MultimediaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Kita set FALSE biar warna kita ga ditimpa sistem
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme // Paksa pakai Light Theme aesthetic kita

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Status bar warna Pink lembut
            window.statusBarColor = SoftPinkPrimary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}