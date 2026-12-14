package org.example.warehouse.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Blue600,
    onPrimary = White,
    primaryContainer = Blue50,
    onPrimaryContainer = Blue700,
    secondary = Gray200,
    onSecondary = Gray800,
    secondaryContainer = Gray100,
    onSecondaryContainer = Gray800,
    error = Red600,
    onError = White,
    errorContainer = Red100,
    onErrorContainer = Red700,
    background = Gray50,
    onBackground = Gray800,
    surface = White,
    onSurface = Gray800,
    surfaceVariant = Gray100,
    onSurfaceVariant = Gray600,
    outline = Gray300,
    outlineVariant = Gray200,
)

@Composable
fun WarehouseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = WarehouseTypography,
        content = content,
    )
}
