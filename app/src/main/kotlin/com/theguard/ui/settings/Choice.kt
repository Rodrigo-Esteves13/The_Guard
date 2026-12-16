package com.theguard.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.ui.common.ButtonMinHeight
import com.theguard.ui.common.ItemSpacing

private val OptionPadding = 16.dp
private val OptionBorder = 2.dp
private val ChosenBorder = 4.dp
private val MarkSize = 32.dp

/** As opções de uma mesma escolha: o TalkBack diz quantas são e qual é esta ("1 de 2"). */
@Composable
internal fun Choices(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        content = content,
    )
}

/**
 * Uma opção de uma lista: parece escolhida, não um botão de ação. A escolhida tem um visto, fundo
 * em tom de destaque e contorno grosso; as outras têm um círculo vazio. O TalkBack diz
 * "selecionado".
 */
@Composable
internal fun Choice(@StringRes text: Int, chosen: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = if (chosen) colors.primaryContainer else colors.surface,
        contentColor = if (chosen) colors.onPrimaryContainer else colors.onSurface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            if (chosen) ChosenBorder else OptionBorder,
            if (chosen) colors.primary else colors.outline,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ButtonMinHeight)
            .clip(MaterialTheme.shapes.medium)
            .selectable(selected = chosen, role = Role.RadioButton, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(OptionPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(OptionPadding),
        ) {
            Box(
                modifier = Modifier
                    .size(MarkSize)
                    .border(OptionBorder, if (chosen) colors.primary else colors.outline, CircleShape)
                    .background(if (chosen) colors.primary else Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (chosen) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = colors.onPrimary,
                    )
                }
            }
            Text(
                text = stringResource(text),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal,
            )
        }
    }
}
