package com.theguard.ui.family

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.theguard.R
import com.theguard.family.CallProblem
import com.theguard.family.PickPhoneNumber
import com.theguard.family.PreferencesRelativeStore
import com.theguard.family.SavedRelative
import com.theguard.family.dialContact
import com.theguard.family.openContacts
import com.theguard.family.openDialer
import com.theguard.family.readPhoneNumber
import com.theguard.family.startFamilyCall
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ButtonMinHeight
import com.theguard.ui.common.ButtonShape
import com.theguard.ui.common.announced
import com.theguard.ui.common.hasRoomForDecoration
import com.theguard.ui.common.rememberPressFeedback

private val Spacing = 8.dp
private val RelativeButtonPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
private val RelativeButtonBorder = 2.dp
private val RelativeIconSize = 30.dp
private val RelativeIconSpacing = 12.dp

// Preso no fundo do ecrã, um nome muito comprido não pode tapar o resultado.
private const val COMPACT_NAME_LINES = 2

/** Que parte de [CallFamilyButton] se mostra. */
enum class CallParts {
    /** O botão principal, o de ligar a outra pessoa e as explicações. */
    ALL,

    /**
     * Só o botão principal, para ficar preso no fundo do ecrã. O erro não vai aqui, que não
     * desloca: quem chama mostra-o no conteúdo, com [CallProblemText].
     */
    MAIN,

    /** Tudo menos o botão principal, quando esse está preso no fundo do ecrã. */
    REST,

    /**
     * Só o botão da segunda pessoa, quando há duas guardadas; sem segunda não mostra nada. Para o
     * conteúdo que desliza no alerta, onde o botão da primeira está preso no fundo.
     */
    SECOND,
}

/**
 * Botão para ligar a um familiar.
 *
 * Com um familiar guardado nas Definições, "Ligar a {nome}" abre o marcador com um só toque.
 * Sem ele, a pessoa escolhe na lista de contactos do telemóvel. O contacto escolhido aqui nunca
 * fica guardado. Com uma segunda pessoa guardada, há também "Ligar a {nome}" para ela, no conteúdo
 * que desliza: o botão preso no fundo é sempre o da primeira.
 *
 * @param parts que parte se mostra.
 * @param primary o botão principal a cheio, quando ligar é o passo que se espera.
 * @param problemState o que correu mal ao ligar; vem de fora quando é mostrado noutro sítio.
 */
@Composable
fun CallFamilyButton(
    modifier: Modifier = Modifier,
    parts: CallParts = CallParts.ALL,
    primary: Boolean = false,
    problemState: MutableState<CallProblem?> = rememberSaveable { mutableStateOf(null) },
) {
    val context = LocalContext.current
    val store = remember { PreferencesRelativeStore(context) }
    var relative by remember { mutableStateOf(store.load()) }
    var secondRelative by remember { mutableStateOf(store.loadSecond()) }
    // O familiar pode ter sido trocado ou apagado noutra janela da app.
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        relative = store.load()
        secondRelative = store.loadSecond()
    }
    var problem by problemState
    // O erro de ligar à segunda pessoa fica junto ao botão dela: o estado de fora é o da primeira.
    var secondProblem by rememberSaveable { mutableStateOf<CallProblem?>(null) }
    val picker = rememberLauncherForActivityResult(PickPhoneNumber()) { contact ->
        // Nulo: voltou atrás sem escolher.
        if (contact != null) {
            problem = dialContact(readPhoneNumber(context, contact)) { openDialer(context, it) }
        }
    }

    fun chooseSomeone() {
        problem = startFamilyCall(picker::openContacts) { openDialer(context, it) }
    }

    val saved = relative
    val second = secondRelative
    // Só o botão da segunda pessoa: sem ela não se desenha nada (nem o espaço entre elementos).
    if (parts == CallParts.SECOND) {
        if (second != null) {
            Column(modifier = modifier) {
                SecondButton(second, Int.MAX_VALUE) {
                    secondProblem = dialContact(second.number) { openDialer(context, it) }
                }
                CallProblemText(secondProblem, PaddingValues(top = Spacing))
            }
        }
        return
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing)) {
        if (parts != CallParts.REST) {
            Column {
                if (saved == null) {
                    BigButton(
                        text = R.string.call_family,
                        onClick = ::chooseSomeone,
                        icon = R.drawable.ic_phone,
                        primary = primary,
                    )
                } else {
                    val lines = if (parts == CallParts.MAIN) COMPACT_NAME_LINES else Int.MAX_VALUE
                    RelativeButton(
                        name = saved.name,
                        maxLines = lines,
                        primary = primary,
                        onClick = {
                            problem = dialContact(saved.number) { openDialer(context, it) }
                        },
                    )
                }
                // Junto ao botão: por baixo do aviso podia ficar fora do ecrã.
                if (parts == CallParts.ALL) {
                    CallProblemText(problem, PaddingValues(top = Spacing))
                }
            }
        }
        if (parts != CallParts.MAIN) {
            if (saved != null && second != null) {
                Column {
                    SecondButton(second, Int.MAX_VALUE) {
                        secondProblem = dialContact(second.number) { openDialer(context, it) }
                    }
                    CallProblemText(secondProblem, PaddingValues(top = Spacing))
                }
            }
            if (saved != null) {
                BigTonalButton(text = R.string.call_other, onClick = ::chooseSomeone)
            }
            // Sem o botão principal aqui, o que pode ter falhado é o "Ligar a outra pessoa".
            if (parts == CallParts.REST) {
                CallProblemText(problem)
            }
            Text(
                text = stringResource(R.string.call_family_hint),
                style = MaterialTheme.typography.bodyLarge,
            )
            if (saved == null) {
                Text(
                    text = stringResource(R.string.call_family_setup_hint),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

/**
 * O que correu mal ao ligar, se correu. A zona está sempre no ecrã, para o TalkBack anunciar o
 * erro quando aparece.
 *
 * @param padding o espaço à volta do texto, que só conta quando há erro.
 */
@Composable
internal fun CallProblemText(problem: CallProblem?, padding: PaddingValues = PaddingValues()) {
    Column(modifier = Modifier.announced()) {
        problem?.let { current ->
            val text = when (current) {
                CallProblem.NO_NUMBER -> R.string.call_problem_no_number
                CallProblem.NO_PHONE_APP -> R.string.call_problem_no_phone
                CallProblem.SAME_PERSON -> R.string.second_problem_same
            }
            Text(
                text = stringResource(text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(padding),
            )
        }
    }
}

/** "Ligar a {nome}" para a segunda pessoa: sempre em tom claro, o principal é o da primeira. */
@Composable
private fun SecondButton(relative: SavedRelative, maxLines: Int, onClick: () -> Unit) {
    RelativeButton(name = relative.name, maxLines = maxLines, primary = false, onClick = onClick)
}

/**
 * "Ligar a {nome}". Tem o aspeto de um [BigButton], que não serve aqui porque só aceita um texto
 * fixo e este leva o nome.
 */
@Composable
private fun RelativeButton(name: String, maxLines: Int, primary: Boolean, onClick: () -> Unit) {
    val press = rememberPressFeedback()
    val outline = BorderStroke(RelativeButtonBorder, MaterialTheme.colorScheme.outline)
    Button(
        onClick = onClick,
        colors = if (primary) {
            ButtonDefaults.buttonColors()
        } else {
            ButtonDefaults.filledTonalButtonColors()
        },
        shape = ButtonShape,
        border = if (primary) null else outline,
        interactionSource = press.source,
        contentPadding = RelativeButtonPadding,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ButtonMinHeight)
            .then(press.modifier),
    ) {
        // Com a letra muito grande, o desenho tirava espaço ao nome.
        if (hasRoomForDecoration()) {
            Icon(
                painter = painterResource(R.drawable.ic_phone),
                contentDescription = null,
                modifier = Modifier.size(RelativeIconSize),
            )
            Spacer(Modifier.width(RelativeIconSpacing))
        }
        Text(
            text = stringResource(R.string.call_relative, name),
            style = MaterialTheme.typography.titleMedium,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
