package com.theguard.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.theguard.R

private val DrawingWidth = 64.dp
private val DrawingHeight = 56.dp
private val FingerSize = 40.dp
private val FingerOutline = 44.dp
private val FingerLeft = 22.dp
private val FingerTop = 16.dp
private val ShieldSize = 40.dp
private val SquaresSize = 24.dp
private val LineWidth = 2.5.dp
private val TextLineWidth = 3.dp
private val Corner = 9.dp
private val StepSpacing = 12.dp

// O balão da mensagem por baixo do dedo, em frações do desenho.
private const val BUBBLE_WIDTH = 0.84f
private const val BUBBLE_HEIGHT = 0.52f

// A barra do WhatsApp: baixa e a toda a largura, com os três pontos num círculo à direita.
private const val BAR_HEIGHT = 0.64f
private const val DOTS_ACROSS = 0.8f
private const val DOTS_CIRCLE = 0.2f
private const val DOT_RADIUS = 0.04f
private const val DOT_STEP = 0.11f
private const val FADED = 0.5f

// O telemóvel com a app aberta.
private const val PHONE_WIDTH = 0.46f

/** Os gestos de copiar uma mensagem noutra app. */
internal enum class HowToDrawing { HOLD, DOTS, COPY, BACK }

/**
 * Um passo de como se copia: o desenho e a frase. O TalkBack lê só a frase. Com a letra muito grande
 * sai o desenho, que lhe tirava espaço, e fica o número.
 *
 * @param note uma ajuda por baixo, em letra mais pequena. Aparece com qualquer tamanho de letra.
 */
@Composable
internal fun HowToStep(
    number: Int,
    drawing: HowToDrawing,
    @StringRes text: Int,
    @StringRes note: Int? = null,
) {
    val showDrawing = hasRoomForDecoration()
    Row(
        verticalAlignment = if (showDrawing) Alignment.CenterVertically else Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(StepSpacing),
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
    ) {
        if (showDrawing) {
            Drawing(drawing)
        } else {
            Text(text = "$number.", style = MaterialTheme.typography.titleLarge)
        }
        Column {
            Text(text = stringResource(text), style = MaterialTheme.typography.titleLarge)
            note?.let { Text(text = stringResource(it), style = MaterialTheme.typography.bodyLarge) }
        }
    }
}

/** Nas cores do tema, para se ver no claro e no escuro. */
@Composable
private fun Drawing(drawing: HowToDrawing) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(DrawingWidth, DrawingHeight).clearAndSetSemantics {},
    ) {
        when (drawing) {
            HowToDrawing.HOLD -> HoldDrawing()
            HowToDrawing.DOTS -> DotsDrawing()
            HowToDrawing.COPY -> CopyDrawing()
            HowToDrawing.BACK -> BackDrawing()
        }
    }
}

/** Um dedo em cima de uma mensagem. */
@Composable
private fun HoldDrawing() {
    val colors = MaterialTheme.colorScheme
    Box(modifier = Modifier.size(DrawingWidth, DrawingHeight)) {
        Canvas(modifier = Modifier.size(DrawingWidth, DrawingHeight)) {
            val bubble = Size(size.width * BUBBLE_WIDTH, size.height * BUBBLE_HEIGHT)
            box(colors.primaryContainer, colors.primary, Offset(LineWidth.toPx(), LineWidth.toPx()), bubble)
            listOf(0.8f, 0.5f).forEachIndexed { row, length ->
                val y = bubble.height * (row + 1) / 3 + LineWidth.toPx()
                drawLine(
                    color = colors.primary,
                    start = Offset(Corner.toPx(), y),
                    end = Offset(Corner.toPx() + bubble.width * length - Corner.toPx(), y),
                    strokeWidth = TextLineWidth.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        // Duas vezes: a de trás, maior e da cor do fundo, separa a mão do balão.
        val outline = (FingerOutline - FingerSize) / 2
        Icon(
            painter = painterResource(R.drawable.ic_finger),
            contentDescription = null,
            tint = colors.surfaceContainer,
            modifier = Modifier.offset(FingerLeft - outline, FingerTop - outline).size(FingerOutline),
        )
        Icon(
            painter = painterResource(R.drawable.ic_finger),
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.offset(FingerLeft, FingerTop).size(FingerSize),
        )
    }
}

/** A barra que o WhatsApp mostra em cima, com os três pontos em destaque. */
@Composable
private fun DotsDrawing() {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier = Modifier.size(DrawingWidth, DrawingHeight)) {
        val bar = Size(size.width, size.height * BAR_HEIGHT)
        val top = (size.height - bar.height) / 2
        drawRoundRect(colors.primary, Offset(0f, top), bar, CornerRadius(Corner.toPx()))
        // Os outros desenhos da barra, apagados: não é neles que se toca.
        val icon = size.width * DOTS_CIRCLE / 2
        listOf(0.17f, 0.43f).forEach { across ->
            drawCircle(
                color = colors.onPrimary.copy(alpha = FADED),
                radius = icon * 0.8f,
                center = Offset(size.width * across, center.y),
                style = Stroke(LineWidth.toPx()),
            )
        }
        val middle = Offset(size.width * DOTS_ACROSS, center.y)
        drawCircle(colors.onPrimary, size.width * DOTS_CIRCLE * 0.85f, middle)
        for (dot in -1..1) {
            drawCircle(
                color = colors.primary,
                radius = size.width * DOT_RADIUS,
                center = middle.copy(y = middle.y + dot * size.width * DOT_STEP),
            )
        }
    }
}

/** "Copiar" como o telemóvel o mostra: umas apps escrevem-no, outras só têm os dois quadrados. */
@Composable
private fun CopyDrawing() {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(LineWidth, MaterialTheme.colorScheme.primary),
        modifier = Modifier.size(DrawingWidth, DrawingHeight),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_copy),
                contentDescription = null,
                modifier = Modifier.size(SquaresSize),
            )
            Text(
                text = stringResource(R.string.tutorial_copy),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
        }
    }
}

/** O telemóvel com o escudo da app. */
@Composable
private fun BackDrawing() {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier = Modifier.size(DrawingWidth, DrawingHeight)) {
        val phone = Size(size.width * PHONE_WIDTH, size.height - LineWidth.toPx())
        box(colors.surface, colors.primary, Offset((size.width - phone.width) / 2, LineWidth.toPx() / 2), phone)
    }
    Icon(
        painter = painterResource(R.drawable.ic_launcher_monochrome),
        contentDescription = null,
        tint = colors.primary,
        modifier = Modifier.size(ShieldSize),
    )
}

/** Um retângulo de cantos redondos, com fundo e contorno. */
private fun DrawScope.box(fill: Color, line: Color, topLeft: Offset, size: Size) {
    val corner = CornerRadius(Corner.toPx())
    drawRoundRect(fill, topLeft, size, corner)
    drawRoundRect(line, topLeft, size, corner, Stroke(LineWidth.toPx()))
}
