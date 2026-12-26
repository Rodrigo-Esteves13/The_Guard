package com.theguard.navigation

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.theguard.share.SharedInput

/** Os ecrãs da app. */
enum class Screen {
    HOME,
    ANALYSIS,
    FAMILY_CHECK,
    SCAM_GUIDE,
    ARENA,
    KNOWN_SCAMS,
    TRAINING,
    TUTORIAL,
    INCIDENTS,
    SETTINGS,
}

/**
 * Que ecrã se está a ver e por que caminho se chegou. A app tem poucos ecrãs e nenhum leva dados
 * de um para o outro, por isso chega uma lista, sem biblioteca de navegação.
 *
 * A lista tem os ecrãs abertos, do mais antigo para o atual. O início não está lá: é o que se vê
 * quando a lista está vazia. Abrir um ecrã acrescenta-o; recuar tira o último. Se se abre um
 * ecrã que já está na lista, a lista volta a ele, por isso nunca tem o mesmo ecrã duas vezes.
 */
class NavigationViewModel : ViewModel() {
    private val opened = mutableStateListOf<Screen>()

    /** O ecrã atual. */
    val screen: Screen get() = opened.lastOrNull() ?: Screen.HOME

    /** Há um ecrã antes do atual que não é o início: "Voltar" tem para onde ir. */
    val canStepBack: Boolean get() = opened.size > 1

    /** Abre um ecrã por cima do atual. Abrir o início esquece o caminho todo. */
    fun open(destination: Screen) {
        if (destination == Screen.HOME) {
            opened.clear()
            return
        }
        val at = opened.indexOf(destination)
        if (at < 0) {
            opened.add(destination)
        } else {
            while (opened.lastIndex > at) opened.removeAt(opened.lastIndex)
        }
    }

    /** Recua um ecrã. No início não faz nada. */
    fun back() {
        if (opened.isNotEmpty()) opened.removeAt(opened.lastIndex)
    }

    /** Uma partilha vai sempre para a análise, esteja a pessoa onde estiver, e esquece o caminho. */
    fun onShared(input: SharedInput) {
        if (input != SharedInput.None) {
            opened.clear()
            opened.add(Screen.ANALYSIS)
        }
    }

    /** O caminho como nomes, para o Android o guardar quando fecha a app. */
    fun savedPath(): ArrayList<String> = ArrayList(opened.map { it.name })

    /**
     * Repõe o caminho depois de o Android ter fechado a app. Nomes que não se conhecem (de outra
     * versão) e repetidos são ignorados; sem nada que sirva, fica-se no início.
     */
    fun restore(savedNames: List<String>?) {
        opened.clear()
        savedNames.orEmpty()
            .mapNotNull { name -> Screen.entries.firstOrNull { it.name == name } }
            .filter { it != Screen.HOME }
            .forEach { open(it) }
    }
}
