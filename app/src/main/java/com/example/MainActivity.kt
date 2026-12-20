package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.audio.VoiceAudioManager
import com.example.data.HatekhoriDatabase
import com.example.data.LearningRepository
import com.example.ui.HatekhoriScreen
import com.example.ui.HatekhoriViewModel
import com.example.ui.theme.HatekhoriTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = HatekhoriDatabase.getInstance(applicationContext)
        val repository = LearningRepository(applicationContext, database.hatekhoriDao())
        val audioManager = VoiceAudioManager(applicationContext)
        val viewModel = ViewModelProvider(
            this,
            HatekhoriViewModel.Factory(repository, audioManager)
        )[HatekhoriViewModel::class.java]

        setContent {
            HatekhoriTheme {
                HatekhoriScreen(viewModel = viewModel)
            }
        }
    }
}
