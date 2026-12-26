package com.theguard.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.theguard.appearance.AppAppearance
import com.theguard.appearance.TextSize
import com.theguard.appearance.fontScaleFor

// A app é para quem vê pior: o texto parte bem maior do que o normal e continua a crescer com a
// definição do telemóvel. Tamanho da letra e altura da linha, do mais pequeno ao maior.
private val Note = 18.sp to 24.sp
private val Body = 20.sp to 28.sp
private val ButtonLabel = 22.sp to 28.sp
private val Section = 24.sp to 30.sp
private val Title = 28.sp to 34.sp
private val ScreenTitle = 32.sp to 38.sp

// Cantos arredondados, iguais nos campos, cartões e botões grandes.
private val SmallCorner = RoundedCornerShape(12.dp)
private val MediumCorner = RoundedCornerShape(16.dp)
private val LargeCorner = RoundedCornerShape(24.dp)

private val LocalDark = staticCompositionLocalOf { false }

/**
 * Cores, letras e formas da app. É clara por omissão, mesmo com o telemóvel em modo escuro: letra
 * escura em fundo claro lê-se melhor (decisão 0029).
 *
 * @param textSize o tamanho da letra escolhido na app, que se soma ao do telemóvel.
 */
@Composable
fun GuardTheme(
    appearance: AppAppearance = AppAppearance.LIGHT,
    textSize: TextSize = TextSize.NORMAL,
    content: @Composable () -> Unit,
) {
    val dark = appearance == AppAppearance.DARK
    val colors = if (dark) DarkColors else LightColors
    val typography = guardTypography()
    val shapes = Shapes(
        extraSmall = SmallCorner,
        small = SmallCorner,
        medium = MediumCorner,
        large = LargeCorner,
    )
    val phone = LocalDensity.current
    val density = Density(phone.density, fontScaleFor(phone.fontScale, textSize))
    CompositionLocalProvider(LocalDark provides dark, LocalDensity provides density) {
        MaterialTheme(colorScheme = colors, typography = typography, shapes = shapes, content = content)
    }
}

/** Os tamanhos de letra da app. */
internal fun guardTypography(): Typography {
    val base = Typography()
    return base.copy(
        // A etiqueta do campo da mensagem, quando há texto: sem isto ficava a 12 sp.
        bodySmall = base.bodySmall.sized(Note),
        bodyMedium = base.bodyMedium.sized(Note),
        bodyLarge = base.bodyLarge.sized(Body),
        titleMedium = base.titleMedium.sized(ButtonLabel, FontWeight.SemiBold),
        titleLarge = base.titleLarge.sized(Section, FontWeight.SemiBold),
        headlineSmall = base.headlineSmall.sized(Title, FontWeight.Bold),
        headlineMedium = base.headlineMedium.sized(ScreenTitle, FontWeight.Bold),
    )
}

/** As cores do cartão de alerta, do modo claro ou escuro, como o resto do tema. */
@Composable
internal fun alertColors(): AlertColors =
    if (LocalDark.current) DarkAlertColors else LightAlertColors

private fun TextStyle.sized(size: Pair<TextUnit, TextUnit>, weight: FontWeight? = fontWeight) =
    copy(fontSize = size.first, lineHeight = size.second, fontWeight = weight)
