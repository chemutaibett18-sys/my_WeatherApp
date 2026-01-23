package com.example.weatherapp

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request

class MainActivity : AppCompatActivity() {

    private lateinit var cityTextView: TextView
    private lateinit var temperatureTextView: TextView
    private lateinit var conditionTextView: TextView

    private val client = OkHttpClient()
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cityTextView = findViewById(R.id.cityTextView)
        temperatureTextView = findViewById(R.id.temperatureTextView)
        conditionTextView = findViewById(R.id.conditionTextView)

        fetchWeatherData()
    }

    private fun fetchWeatherData() {
        lifecycleScope.launch(Dispatchers.IO) {
            val apiKey = "d445328585af4debafe025864a99a021"
            val city = "London"
            val url = "https://api.openweathermap.org/data/2.5/weather?q=$city&appid=$apiKey&units=metric"

            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                val responseData = response.body.string()
                val weatherData = gson.fromJson(responseData, WeatherData::class.java)

                launch(Dispatchers.Main) {
                    cityTextView.text = weatherData.name
                    temperatureTextView.text = "${weatherData.main.temp}°C"
                    conditionTextView.text = weatherData.weather.firstOrNull()?.main ?: ""
                }
            }
        }
    }
}

data class WeatherData(
    val name: String,
    val main: Main,
    val weather: List<Weather>
)

data class Main(
    val temp: Double
)

data class Weather(
    val main: String
)
