package com.theguard.ui.settings

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.theguard.R
import com.theguard.ui.analysis.BodyText
import com.theguard.ui.analysis.SectionTitle
import com.theguard.ui.common.ContentCard
import com.theguard.ui.consent.OwnerContact

/** Quem fez a app, que versão é e, se estiver preenchido, como contactar o autor. */
@Composable
internal fun AboutSettings() {
    val context = LocalContext.current
    val version = remember { installedVersion(context) }
    ContentCard {
        SectionTitle(R.string.settings_about)
        BodyText(R.string.about_text)
        if (version != null) {
            Text(
                text = stringResource(R.string.about_version, version),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        OwnerContact()
    }
}

/** A versão instalada, a que está em `build.gradle.kts`. */
// A forma nova de perguntar só existe no Android 13; esta funciona em todos.
@Suppress("DEPRECATION")
private fun installedVersion(context: Context): String? =
    try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    } catch (e: PackageManager.NameNotFoundException) {
        null
    }
