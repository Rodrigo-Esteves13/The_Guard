package com.theguard.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Altura mínima dos botões da app: um alvo grande é mais fácil de acertar. */
val ButtonMinHeight = 64.dp

/**
 * Cantos dos botões. Com a altura mínima (64 dp) dão a forma de pílula de sempre; com a letra
 * grande, o texto fica em várias linhas e o botão alto, que com a pílula inteira virava um balão.
 */
val ButtonShape = RoundedCornerShape(ButtonMinHeight / 2)

private val ButtonIconSize = 30.dp
private val ButtonPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
private val ButtonIconSpacing = 12.dp
private val SecondaryBorder = 2.dp

/**
 * Botão a toda a largura.
 *
 * @param primary o passo que se espera a seguir fica a cheio; os outros em tom claro, com um
 * contorno bem visível: sem ele, o tom claro quase não se distinguia dos cartões, que não se
 * carregam. É o mesmo botão nos dois casos, para o TalkBack não perder o foco quando a cor muda.
 * @param plain sem cor de fundo, só com o contorno: é a saída, presa em baixo.
 */
@Composable
fun BigButton(
    @StringRes text: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    primary: Boolean = true,
    plain: Boolean = false,
) {
    LabelButton(stringResource(text), onClick, modifier, icon, primary, plain)
}

/**
 * Como [BigTonalButton], para um texto que leva um nome (por exemplo "Enviar SMS a Ana"), que um
 * texto fixo do `strings.xml` não permite.
 */
@Composable
fun BigTonalButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
) {
    LabelButton(label, onClick, modifier, icon, primary = false)
}

@Composable
private fun LabelButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier,
    @DrawableRes icon: Int?,
    primary: Boolean,
    plain: Boolean = false,
) {
    val press = rememberPressFeedback()
    Button(
        onClick = onClick,
        colors = when {
            primary -> ButtonDefaults.buttonColors()
            plain -> ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            )
            else -> ButtonDefaults.filledTonalButtonColors()
        },
        shape = ButtonShape,
        border = if (primary) null else BorderStroke(SecondaryBorder, MaterialTheme.colorScheme.outline),
        interactionSource = press.source,
        contentPadding = ButtonPadding,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ButtonMinHeight)
            .then(press.modifier),
    ) {
        ButtonContent(label, icon)
    }
}

/**
 * Botão secundário, a toda a largura. Preenchido em tom claro porque um botão só com contorno
 * vê-se mal, e com contorno para não parecer um cartão.
 */
@Composable
fun BigTonalButton(
    @StringRes text: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
) {
    BigButton(text, onClick, modifier, icon, primary = false)
}

/** O ícone, só decorativo (o nome do botão diz tudo), e o nome de um botão. */
@Composable
fun ButtonContent(@StringRes text: Int, @DrawableRes icon: Int? = null) {
    ButtonContent(stringResource(text), icon)
}

/** O mesmo, com o texto já escrito (leva um nome). */
@Composable
fun ButtonContent(label: String, @DrawableRes icon: Int? = null) {
    if (icon != null) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(ButtonIconSize),
        )
        Spacer(Modifier.width(ButtonIconSpacing))
    }
    Text(
        text = label,
        style = MaterialTheme.typography.titleMedium,
        // Em duas linhas (letra grande), o texto fica encostado ao desenho.
        textAlign = if (icon == null) TextAlign.Center else TextAlign.Start,
    )
}
