package com.example.lexigo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.lexigo.navigation.AppNavigation
import com.example.lexigo.ui.theme.LexiGoTheme
import com.example.lexigo.util.TextToSpeechHelper

class MainActivity : ComponentActivity() {
    private lateinit var ttsHelper: TextToSpeechHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ttsHelper = TextToSpeechHelper(this)
        setContent {
            LexiGoTheme {
                AppNavigation()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsHelper.shutdown()
    }
}
