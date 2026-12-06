package com.theguard.remote

import android.content.pm.PackageManager
import android.os.Build

/** Pergunta ao Android. Só vê os pacotes declarados em `<queries>` no manifesto. */
class AndroidInstalledApps(private val packageManager: PackageManager) : InstalledApps {
    override fun isInstalled(packageName: String): Boolean =
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        } catch (e: RuntimeException) {
            // Por exemplo, o sistema a reiniciar: sem resposta, o aviso não aparece.
            false
        }
}
