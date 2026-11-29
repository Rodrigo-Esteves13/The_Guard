package com.theguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.theguard.ui.HomeScreen
import com.theguard.ui.theme.GuardTheme

/** Ponto de entrada da app. Só liga o tema ao primeiro ecrã. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GuardTheme {
                HomeScreen()
            }
        }
    }
}
