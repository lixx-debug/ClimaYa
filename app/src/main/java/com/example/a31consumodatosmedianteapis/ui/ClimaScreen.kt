package com.example.a31consumodatosmedianteapis.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.a31consumodatosmedianteapis.ClimaViewModel
import com.example.a31consumodatosmedianteapis.data.Main
import com.example.a31consumodatosmedianteapis.data.Weather
import com.example.a31consumodatosmedianteapis.data.WeatherResponse
import com.example.a31consumodatosmedianteapis.data.Wind
import com.example.a31consumodatosmedianteapis.ui.theme.A31ConsumoDatosMedianteAPIsTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClimaScreen(viewModel: ClimaViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val ciudad by viewModel.ciudad.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = "ClimaYa") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = ciudad,
                onValueChange = viewModel::onCiudadChange,
                label = { Text(text = "Ciudad") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.buscar() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Buscar")
            }
            Spacer(modifier = Modifier.height(24.dp))
            when (val state = uiState) {
                is ClimaUiState.Idle -> Text(
                    text = "Escribe una ciudad y presiona Buscar."
                )

                is ClimaUiState.Loading -> CircularProgressIndicator()

                is ClimaUiState.Error -> Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )

                is ClimaUiState.Success -> WeatherContent(data = state.data)
            }
        }
    }
}

@Composable
private fun WeatherContent(data: WeatherResponse) {
    val clima = data.weather.firstOrNull()

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = data.name,
                style = MaterialTheme.typography.headlineSmall
            )
            AsyncImage(
                model = "https://openweathermap.org/img/wn/${clima?.icon ?: "01d"}@4x.png",
                contentDescription = clima?.description ?: "Ícono del clima",
                modifier = Modifier.size(140.dp)
            )
            Text(
                text = "${"%.1f".format(data.main.temp)} °C",
                style = MaterialTheme.typography.displaySmall
            )
            if (clima != null) {
                Text(
                    text = clima.description.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DatoClima(
                    etiqueta = "Sensación",
                    valor = "${"%.1f".format(data.main.feelsLike)} °C"
                )
                DatoClima(
                    etiqueta = "Humedad",
                    valor = "${data.main.humidity} %"
                )
                DatoClima(
                    etiqueta = "Viento",
                    valor = "${"%.1f".format(data.wind.speed)} m/s"
                )
            }
        }
    }
}

@Composable
private fun DatoClima(etiqueta: String, valor: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WeatherContentPreview() {
    A31ConsumoDatosMedianteAPIsTheme {
        WeatherContent(
            data = WeatherResponse(
                name = "Tuxtla Gutiérrez",
                main = Main(temp = 28.5, feelsLike = 30.2, humidity = 65),
                weather = listOf(Weather(description = "cielo despejado", icon = "01d")),
                wind = Wind(speed = 3.4)
            )
        )
    }
}
