package com.timenw.coffeetracker.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// 咖啡色系主题
val CoffeeBrown = Color(0xFF6F4E37)
val CoffeeDark = Color(0xFF3E2723)
val CoffeeLight = Color(0xFFD7CCC8)
val CoffeeAccent = Color(0xFF8D6E63)
val CoffeeGold = Color(0xFFBCAAA4)
val CaffeineSafe = Color(0xFF4CAF50)
val CaffeineWarning = Color(0xFFFF9800)
val CaffeineDanger = Color(0xFFF44336)
val CoffeeCream = Color(0xFFEFEBE9)
val CoffeeRoast = Color(0xFF5D4037)

private val DarkColorScheme = darkColorScheme(
    primary = CoffeeGold,
    onPrimary = CoffeeDark,
    primaryContainer = CoffeeBrown,
    onPrimaryContainer = CoffeeCream,
    secondary = CoffeeAccent,
    onSecondary = CoffeeCream,
    secondaryContainer = CoffeeRoast,
    onSecondaryContainer = CoffeeLight,
    tertiary = Color(0xFF795548),
    background = Color(0xFF1A120B),
    onBackground = CoffeeCream,
    surface = Color(0xFF2C1810),
    onSurface = CoffeeCream,
    surfaceVariant = Color(0xFF3E2723),
    onSurfaceVariant = CoffeeLight,
    error = CaffeineDanger,
    outline = CoffeeAccent
)

@Composable
fun CoffeeTrackerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}
