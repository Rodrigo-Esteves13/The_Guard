package com.theguard.ui.screens

import android.app.Application
import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.theguard.collect.CollectionStore
import com.theguard.collect.Consent
import com.theguard.collect.SentSample
import com.theguard.family.HelperPromptStore
import com.theguard.family.RelativeStore
import com.theguard.family.SavedRelative
import com.theguard.guide.ProgressStore
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement
import org.robolectric.Shadows.shadowOf

/** Português de Portugal, num ecrã estreito (320 dp) como os telemóveis mais pequenos. */
internal const val NARROW_PORTUGUESE = "pt-rPT-w320dp-h640dp-xhdpi"

/**
 * Um telemóvel comum: 360 por 800 dp, menos o que o Android ocupa em cima (24) e em baixo, com a barra
 * de três botões (48). O telemóvel falso não tem essas barras.
 */
internal const val PHONE_PORTUGUESE = "pt-rPT-w360dp-h728dp-xhdpi"

/**
 * Regra para abrir ecrãs da app na JVM. A atividade vazia do Compose vem de uma biblioteca só de
 * depuração (`ui-test-manifest`) que não se quer na app; em vez dela, regista-se aqui a atividade
 * da biblioteca `androidx.activity`, que já está na app, no falso gestor de pacotes do Robolectric.
 */
class ScreenRule : TestRule {
    val compose: ComposeContentTestRule = createComposeRule()

    private val registerActivity = TestRule { base, _ ->
        object : Statement() {
            override fun evaluate() {
                val app = ApplicationProvider.getApplicationContext<Application>()
                shadowOf(app.packageManager)
                    .addActivityIfNotPresent(ComponentName(app, ComponentActivity::class.java))
                base.evaluate()
            }
        }
    }

    override fun apply(base: Statement, description: Description): Statement =
        RuleChain.outerRule(registerActivity).around(compose).apply(base, description)
}

/** Um texto da app, na língua do teste. */
internal fun string(id: Int, vararg args: Any): String =
    ApplicationProvider.getApplicationContext<Application>().getString(id, *args)

/**
 * Carrega no botão com este texto: desloca até ele se está no conteúdo, ou carrega logo se está
 * preso em baixo, fora do que desloca.
 */
internal fun ComposeContentTestRule.tap(text: String) {
    val button = onNodeWithText(text)
    val scrolls = generateSequence(button.fetchSemanticsNode().parent) { it.parent }
        .any { SemanticsActions.ScrollBy in it.config }
    if (scrolls) button.performScrollTo()
    button.performClick()
    waitForIdle()
}

/** Armazéns em memória: os ecrãs abrem sem ler nem escrever nada no telemóvel. */
internal class MemoryProgress : ProgressStore {
    private var saved: String? = null

    override fun load(): String? = saved

    override fun save(step: String?) {
        saved = step
    }
}

internal class MemoryRelatives : RelativeStore {
    private var saved: SavedRelative? = null
    private var second: SavedRelative? = null

    override fun load(): SavedRelative? = saved

    override fun save(relative: SavedRelative) {
        saved = relative
    }

    override fun forget() {
        saved = null
        second = null
    }

    override fun loadSecond(): SavedRelative? = if (saved == null) null else second

    override fun saveSecond(relative: SavedRelative) {
        second = relative
    }

    override fun forgetSecond() {
        second = null
    }
}

/** "Quem o ajuda?" já respondido, para o início não pedir nada. */
internal class AnsweredPrompt : HelperPromptStore {
    override fun isAnswered(): Boolean = true

    override fun markAnswered() = Unit
}

internal class MemoryCollection : CollectionStore {
    private var consent: Consent? = null
    private var samples: List<SentSample> = emptyList()
    private var used = false
    private var answeredAt: Long? = null
    private var checked = false

    override fun consent(): Consent? = consent

    override fun saveConsent(consent: Consent) {
        this.consent = consent
    }

    override fun samples(): List<SentSample> = samples

    override fun saveSamples(samples: List<SentSample>) {
        this.samples = samples
    }

    override fun usedDatabase(): Boolean = used

    override fun markDatabaseUsed() {
        used = true
    }

    override fun answeredAtMillis(): Long? = answeredAt

    override fun saveAnsweredAtMillis(millis: Long) {
        answeredAt = millis
    }

    override fun checkedMessage(): Boolean = checked

    override fun markMessageChecked() {
        checked = true
    }
}
