package com.theguard.detect

import com.theguard.arena.MODEL_ASSET
import com.theguard.core.detect.Detector
import java.io.File

/** O texto do modelo que a app traz. Os testes da app correm na pasta `app/`. */
internal val bundledModelText: String by lazy {
    File("src/main/assets/$MODEL_ASSET").readText(Charsets.UTF_8)
}

/**
 * O mesmo detetor que o ecrã "Isto é burla?" usa ([CHOSEN_APPROACH]), com o modelo que a app
 * traz, mas lido do disco em vez dos `assets` do telemóvel.
 */
internal fun appDetector(): Detector = detectorFor(CHOSEN_APPROACH) { bundledModelText }
