package com.example.baonflow.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val BaonColorScheme = lightColorScheme(
    primary = BaonBlue,
    secondary = BaonBlueDark,
    background = BaonLightBg,
    surface = BaonWhite,
    onPrimary = BaonWhite,
    onBackground = BaonTextPrimary,
    onSurface = BaonTextPrimary
)

@Composable
fun BaonFlowTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BaonColorScheme,
        typography = Typography,
        content = content
    )
}