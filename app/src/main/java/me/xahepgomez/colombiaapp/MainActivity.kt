package me.xahepgomez.colombiaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import me.xahepgomez.colombiaapp.ui.navigation.RutaNavHost
import me.xahepgomez.colombiaapp.ui.theme.ColombiaAPPTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ColombiaAPPTheme {
                RutaNavHost()
            }
        }
    }
}
