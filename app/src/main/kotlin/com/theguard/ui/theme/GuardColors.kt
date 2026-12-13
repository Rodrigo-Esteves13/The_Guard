package com.theguard.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Azul escuro do ícone da app. Contraste alto em todo o texto (há um teste). Não há verde: nada
// na app é uma aprovação de uma mensagem.

internal val LightColors = lightColorScheme(
    primary = Color(0xFF1F3A5F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = Color(0xFF0A1D36),
    secondary = Color(0xFF3F5775),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE6F5),
    onSecondaryContainer = Color(0xFF0F2440),
    background = Color(0xFFFAF9FD),
    onBackground = Color(0xFF16191F),
    surface = Color(0xFFFAF9FD),
    onSurface = Color(0xFF16191F),
    surfaceVariant = Color(0xFFE6E8EF),
    onSurfaceVariant = Color(0xFF23272F),
    surfaceTint = Color(0xFF1F3A5F),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F4F9),
    surfaceContainer = Color(0xFFEEEFF4),
    surfaceContainerHigh = Color(0xFFE8E9EF),
    surfaceContainerHighest = Color(0xFFE2E4EA),
    outline = Color(0xFF5F6675),
    error = Color(0xFFA1121A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFFAAC7FF),
    onPrimary = Color(0xFF05294F),
    primaryContainer = Color(0xFF23446E),
    onPrimaryContainer = Color(0xFFDDE8FF),
    secondary = Color(0xFFBBC7DB),
    onSecondary = Color(0xFF16243A),
    secondaryContainer = Color(0xFF2C3B52),
    onSecondaryContainer = Color(0xFFDCE6F5),
    background = Color(0xFF111318),
    onBackground = Color(0xFFE4E6EE),
    surface = Color(0xFF111318),
    onSurface = Color(0xFFE4E6EE),
    surfaceVariant = Color(0xFF2A2E37),
    onSurfaceVariant = Color(0xFFE0E3EC),
    surfaceTint = Color(0xFFAAC7FF),
    surfaceContainerLowest = Color(0xFF0C0E12),
    surfaceContainerLow = Color(0xFF191C21),
    surfaceContainer = Color(0xFF1D2026),
    surfaceContainerHigh = Color(0xFF272A31),
    surfaceContainerHighest = Color(0xFF32353C),
    outline = Color(0xFF9AA0AE),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF8C0009),
    onErrorContainer = Color(0xFFFFE9E6),
)

/**
 * As cores do cartão de alerta. Têm nome próprio para o alerta ter o mesmo desenho no modo claro e
 * no escuro: faixa do título vermelha forte com letra branca, corpo vermelho (claro ou escuro) e
 * a caixa do link mais clara do que o corpo, com contorno vermelho.
 *
 * @property band fundo da faixa do título; [onBand] é o texto e o desenho dela.
 * @property body fundo do resto do cartão; [onBody] é o texto.
 * @property linkBox fundo da caixa do link; [onLinkBox] é o texto dela.
 * @property linkAccent o título e o contorno da caixa do link.
 */
internal data class AlertColors(
    val band: Color,
    val onBand: Color,
    val body: Color,
    val onBody: Color,
    val linkBox: Color,
    val onLinkBox: Color,
    val linkAccent: Color,
)

internal val LightAlertColors = AlertColors(
    band = LightColors.error,
    onBand = Color.White,
    body = LightColors.errorContainer,
    onBody = LightColors.onErrorContainer,
    linkBox = LightColors.surface,
    onLinkBox = LightColors.onSurface,
    linkAccent = LightColors.error,
)

// No escuro, o vermelho claro do esquema (error) só serve para texto: na faixa ficava rosa.
internal val DarkAlertColors = AlertColors(
    band = Color(0xFF93000A),
    onBand = Color.White,
    body = Color(0xFF3B0907),
    onBody = Color(0xFFFFE9E6),
    linkBox = Color(0xFF52201C),
    onLinkBox = Color(0xFFFFE9E6),
    linkAccent = DarkColors.error,
)
