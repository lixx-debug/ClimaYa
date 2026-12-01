package com.example.a31consumodatosmedianteapis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a31consumodatosmedianteapis.ui.ClimaScreen
import com.example.a31consumodatosmedianteapis.ui.theme.A31ConsumoDatosMedianteAPIsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A31ConsumoDatosMedianteAPIsTheme {
                val viewModel: ClimaViewModel = viewModel()
                ClimaScreen(viewModel = viewModel)
            }
        }
    }
}
