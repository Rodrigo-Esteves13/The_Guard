package com.theguard.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Texto um pouco maior do que o normal. Continua a crescer com a definição do telemóvel.
private val BodySize = 18.sp
private val BodyLineHeight = 26.sp
private val ButtonSize = 20.sp

// Cantos arredondados, iguais nos campos, cartões e botões grandes.
private val SmallCorner = RoundedCornerShape(12.dp)
private val MediumCorner = RoundedCornerShape(16.dp)
private val LargeCorner = RoundedCornerShape(24.dp)

/** Cores, letras e formas da app: segue o modo claro ou escuro do telemóvel. */
@Composable
fun GuardTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    val base = Typography()
    val typography = base.copy(
        headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = base.bodyLarge.copy(fontSize = BodySize, lineHeight = BodyLineHeight),
        titleMedium = base.titleMedium.copy(fontSize = ButtonSize, fontWeight = FontWeight.SemiBold),
    )
    val shapes = Shapes(
        extraSmall = SmallCorner,
        small = SmallCorner,
        medium = MediumCorner,
        large = LargeCorner,
    )
    MaterialTheme(colorScheme = colors, typography = typography, shapes = shapes, content = content)
}
