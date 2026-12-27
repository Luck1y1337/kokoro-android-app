package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.KokoroAppContainer
import com.example.ui.KokoroApp
import com.example.ui.KokoroViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = KokoroAppContainer(applicationContext)
        val viewModel = ViewModelProvider(
            this,
            KokoroViewModel.Factory(container.repository, container.audioPlayer)
        )[KokoroViewModel::class.java]

        setContent {
            KokoroApp(viewModel = viewModel)
        }
    }
}
