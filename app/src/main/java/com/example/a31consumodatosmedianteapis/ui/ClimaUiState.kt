package com.example.a31consumodatosmedianteapis.ui

import com.example.a31consumodatosmedianteapis.data.WeatherResponse

sealed interface ClimaUiState {
    data object Idle : ClimaUiState
    data object Loading : ClimaUiState
    data class Success(val data: WeatherResponse) : ClimaUiState
    data class Error(val message: String) : ClimaUiState
}
