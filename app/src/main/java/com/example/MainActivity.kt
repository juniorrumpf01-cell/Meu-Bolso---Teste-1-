package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.screens.MainScreen
import com.example.ui.theme.MeuBolsoTheme
import com.example.ui.viewmodel.MeuBolsoViewModel
import com.example.ui.viewmodel.MeuBolsoViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: MeuBolsoViewModel by viewModels {
        MeuBolsoViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MeuBolsoTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}

