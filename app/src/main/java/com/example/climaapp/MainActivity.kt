package com.example.climaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.climaapp.ui.theme.ClimaAppTheme
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ClimaAppTheme {
                ClimaApp()
            }
        }
    }
}

@Composable
fun ClimaApp() {

    var ciudad by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("Sin datos") }
    var climaActual by remember { mutableStateOf("") }
    var forecastList by remember { mutableStateOf(listOf<ForecastItem>()) }

    // Fondos
    val fondo = when {
        climaActual.contains("clear") -> R.drawable.fondo_soleado
        climaActual.contains("cloud") || climaActual.contains("mist") -> R.drawable.fondo_nublado
        climaActual.contains("rain") || climaActual.contains("drizzle") -> R.drawable.fondo_lloviendo
        else -> R.drawable.fondo_clima_app
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = fondo),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(60.dp))


            Text(
                text = ciudad.ifEmpty { "Ciudad" },
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(5.dp))


            Text(
                text = climaActual,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(10.dp))


            Text(
                text = resultado.substringBefore("\n"),
                style = MaterialTheme.typography.displayLarge,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Info extra
            Text(
                text = "Sensación térmica ${resultado.substringBefore("\n")}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(30.dp))


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                forecastList.forEach { item ->

                    val temp = item.main.temp.toInt()
                    val clima = item.weather[0].description.lowercase()
                    val hora = item.dt_txt.substring(11, 16)

                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = hora, color = Color.White)

                        Text(
                            text = when {
                                clima.contains("rain") -> "🌧️"
                                clima.contains("cloud") -> "☁️"
                                else -> "☀️"
                            }
                        )

                        Text(text = "$temp°", color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))


            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                ) {

                    Text(
                        text = "🔍",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    TextField(
                        value = ciudad,
                        onValueChange = { ciudad = it },
                        placeholder = {
                            Text("Buscar ciudad...", color = Color.Gray)
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            cursorColor = Color.Black,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            // 🔘 BOTÓN
            Button(onClick = {


                RetrofitInstance.api.getWeather(
                    ciudad,
                    "b44b21c73a160394388ccf9d2f620482"
                ).enqueue(object : Callback<WeatherResponse> {

                    override fun onResponse(
                        call: Call<WeatherResponse>,
                        response: Response<WeatherResponse>
                    ) {
                        if (response.isSuccessful) {
                            val data = response.body()

                            val clima = data?.weather?.get(0)?.description?.lowercase() ?: ""
                            climaActual = clima

                            resultado = "${data?.main?.temp}°C\n$clima"
                        }
                    }

                    override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                        resultado = "Error"
                    }
                })


                RetrofitInstance.api.getForecast(
                    ciudad,
                    "b44b21c73a160394388ccf9d2f620482"
                ).enqueue(object : Callback<ForecastResponse> {

                    override fun onResponse(
                        call: Call<ForecastResponse>,
                        response: Response<ForecastResponse>
                    ) {
                        if (response.isSuccessful) {
                            forecastList = response.body()?.list?.take(8) ?: emptyList()
                        }
                    }

                    override fun onFailure(call: Call<ForecastResponse>, t: Throwable) {}
                })

            }) {
                Text("Consultar clima")
            }
        }
    }
}