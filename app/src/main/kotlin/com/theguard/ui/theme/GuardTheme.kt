package com.theguard.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

// Texto um pouco maior do que o normal. Continua a crescer com a definição do telemóvel.
private val BodySize = 18.sp
private val BodyLineHeight = 26.sp
private val ButtonSize = 20.sp

/** Cores e letras da app: segue o modo claro ou escuro do telemóvel. */
@Composable
fun GuardTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    val base = Typography()
    val typography = base.copy(
        bodyLarge = base.bodyLarge.copy(fontSize = BodySize, lineHeight = BodyLineHeight),
        titleMedium = base.titleMedium.copy(fontSize = ButtonSize),
    )
    MaterialTheme(colorScheme = colors, typography = typography, content = content)
}
