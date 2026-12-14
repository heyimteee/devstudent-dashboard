package com.devstudent.feature.weatherconditions.model

import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// ---- DTO (bentuk JSON dari OpenWeather) ----
data class ForecastResponse(val list: List<ForecastItemDto>)

data class ForecastItemDto(
    @SerializedName("dt_txt") val dtTxt: String,
    val main: MainDto,
    val weather: List<WeatherDto>,
    val wind: WindDto,
    val pop: Double = 0.0,           // peluang hujan 0.0 - 1.0
)

data class MainDto(val temp: Double)
data class WeatherDto(val id: Int, val description: String)
data class WindDto(val speed: Double) // meter/detik

// ---- Model bersih untuk ViewModel ----
data class WeatherSlot(
    val time: String,
    val tempC: Int,
    val description: String,
    val rainChancePercent: Int,
    val windKmh: Int,
    val isThunderstorm: Boolean,
)

interface WeatherApi {
    @GET("data/2.5/forecast")
    suspend fun getForecast(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("cnt") count: Int = 4,   // 4 x 3 jam = 12 jam ke depan
    ): ForecastResponse
}

/** Single source of data for the Commute & Rain Advisor feature. */
class WeatherConditionsRepository {

    private val api: WeatherApi = Retrofit.Builder()
        .baseUrl("https://api.openweathermap.org/")
        .client(
            OkHttpClient.Builder()
                .addInterceptor(
                    HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
                )
                .build()
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WeatherApi::class.java)

    suspend fun getSlots(city: String, apiKey: String): List<WeatherSlot> =
        withContext(Dispatchers.IO) {
            api.getForecast(city, apiKey).list.map { it.toSlot() }
        }

    private fun ForecastItemDto.toSlot() = WeatherSlot(
        time = dtTxt.substring(11, 16),                       // "15:00"
        tempC = main.temp.toInt(),
        description = weather.firstOrNull()?.description.orEmpty()
            .replaceFirstChar { it.uppercase() },
        rainChancePercent = (pop * 100).toInt(),
        windKmh = (wind.speed * 3.6).toInt(),                 // m/s -> km/jam
        isThunderstorm = weather.any { it.id in 200..232 },
    )
}