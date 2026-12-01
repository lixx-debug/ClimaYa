package com.example.a31consumodatosmedianteapis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a31consumodatosmedianteapis.data.RetrofitClient
import com.example.a31consumodatosmedianteapis.ui.ClimaUiState
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class ClimaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<ClimaUiState>(ClimaUiState.Idle)
    val uiState: StateFlow<ClimaUiState> = _uiState.asStateFlow()

    private val _ciudad = MutableStateFlow(DEFAULT_CITY)
    val ciudad: StateFlow<String> = _ciudad.asStateFlow()

    init {
        buscar(DEFAULT_CITY)
    }

    fun onCiudadChange(value: String) {
        _ciudad.value = value
    }

    fun buscar(ciudad: String = _ciudad.value) {
        val query = ciudad.trim()

        if (query.isEmpty()) {
            _uiState.value = ClimaUiState.Error("Ingresa el nombre de una ciudad.")
            return
        }

        _ciudad.value = query
        _uiState.value = ClimaUiState.Loading

        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getCurrentWeather(
                    city = query,
                    apiKey = BuildConfig.OWM_API_KEY
                )
                _uiState.value = ClimaUiState.Success(response)
            } catch (e: HttpException) {
                _uiState.value = ClimaUiState.Error(
                    when (e.code()) {
                        401 -> "API key inválida o inactiva (401)."
                        404 -> "Ciudad no encontrada (404)."
                        else -> "Error del servidor (${e.code()})."
                    }
                )
            } catch (e: IOException) {
                _uiState.value = ClimaUiState.Error(
                    "Sin conexión a internet. Revisa tu red e inténtalo de nuevo."
                )
            } catch (e: Exception) {
                _uiState.value = ClimaUiState.Error(
                    "Ocurrió un error inesperado: ${e.localizedMessage ?: "desconocido"}"
                )
            }
        }
    }

    companion object {
        const val DEFAULT_CITY = "Tuxtla Gutiérrez"
    }
}
