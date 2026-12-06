package com.theguard.remote

/** Uma aplicação que deixa outra pessoa ver e usar o telemóvel à distância. */
data class RemoteApp(val packageName: String, val name: String)

/**
 * Pergunta se uma aplicação está instalada. Fica separado do Android para a decisão se poder
 * testar sem telemóvel.
 */
fun interface InstalledApps {
    fun isInstalled(packageName: String): Boolean
}

/**
 * Aplicações de controlo remoto que servem para burlas de falso apoio técnico. A lista é fixa
 * e curta: a app não vê as outras aplicações do telemóvel.
 *
 * Cada pacote desta lista tem de estar também em `<queries>` no manifesto, ou o Android
 * esconde-o à app (há um teste para isto).
 */
object RemoteControlApps {
    val known = listOf(
        RemoteApp("com.anydesk.anydeskandroid", "AnyDesk"),
        RemoteApp("com.teamviewer.quicksupport.market", "TeamViewer QuickSupport"),
        RemoteApp("com.teamviewer.host.market", "TeamViewer Host"),
        RemoteApp("com.sand.airdroid", "AirDroid"),
        RemoteApp("com.sand.airsos", "AirDroid Remote Support"),
        RemoteApp("com.sand.airdroidbiz", "AirDroid Business"),
        RemoteApp("com.splashtop.sos", "Splashtop SOS"),
        RemoteApp("com.zoho.assist.agent", "Zoho Assist"),
        RemoteApp("com.carriez.flutter_hbb", "RustDesk"),
    )

    /** Os nomes das que estão instaladas, pela ordem da lista. */
    fun installed(apps: InstalledApps): List<String> =
        known.filter { apps.isInstalled(it.packageName) }.map { it.name }
}
