package com.example.quanlydanhbacanhan.ui.theme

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val ColorWhite = Color.White

private val DarkColorScheme =
    darkColorScheme(
        primary = SoftBlueDark,
        onPrimary = SurfaceDark,
        primaryContainer = SoftBlueContainerDark,
        onPrimaryContainer = InkDark,
        secondary = SoftTealDark,
        onSecondary = SurfaceDark,
        secondaryContainer = SoftTealContainerDark,
        onSecondaryContainer = InkDark,
        tertiary = AccentAmberDark,
        onTertiary = SurfaceDark,
        tertiaryContainer = AccentAmberContainerDark,
        onTertiaryContainer = InkDark,
        error = Danger,
        errorContainer = DangerContainer,
        onError = ColorWhite,
        onErrorContainer = SurfaceDark,
        background = SurfaceDark,
        onBackground = InkDark,
        surface = SurfaceDark,
        onSurface = InkDark,
        surfaceVariant = SurfaceVariantDark,
        onSurfaceVariant = InkMutedDark,
        outline = OutlineDark
    )

private val LightColorScheme =
    lightColorScheme(
        primary = SoftBlue,
        onPrimary = ColorWhite,
        primaryContainer = SoftBlueContainer,
        onPrimaryContainer = Ink,
        secondary = SoftTeal,
        onSecondary = ColorWhite,
        secondaryContainer = SoftTealContainer,
        onSecondaryContainer = Ink,
        tertiary = AccentAmber,
        onTertiary = Ink,
        tertiaryContainer = AccentAmberContainer,
        onTertiaryContainer = Ink,
        error = Danger,
        errorContainer = DangerContainer,
        onError = ColorWhite,
        onErrorContainer = Ink,
        background = Cloud,
        onBackground = Ink,
        surface = Snow,
        onSurface = Ink,
        surfaceVariant = Mist,
        onSurfaceVariant = InkMuted,
        outline = Stroke
    )

@Composable
fun QuanLyDanhBaCaNhanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect

            // SỬA Ở ĐÂY: Đặt màu trong suốt cho cả Status Bar và Navigation Bar
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT

            // Giữ nguyên logic đổi màu icon (pin, sóng wifi) sáng/tối theo theme
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}