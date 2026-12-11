
package com.devstudent.feature.exchangerate.model

import com.devstudent.feature.exchangerate.BuildConfig
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.io.IOException

// Data hasil pengambilan kurs USD ke IDR
data class ExchangeRateData(
    val usdToIdr: Double,
    val lastUpdatedUtc: String
)

// Model untuk membaca respons JSON dari API
private data class ExchangeRateResponse(
    val result: String? = null,

    @SerializedName("base_code")
    val baseCode: String? = null,

    @SerializedName("conversion_rates")
    val conversionRates: Map<String, Double>? = null,

    @SerializedName("time_last_update_utc")
    val lastUpdateUtc: String? = null,

    @SerializedName("error-type")
    val errorType: String? = null
)

// Mendefinisikan endpoint API
private interface ExchangeRateApi {

    @GET("{apiKey}/latest/USD")
    suspend fun getLatestRates(
        @Path("apiKey") apiKey: String
    ): ExchangeRateResponse
}

// Membuat koneksi Retrofit
private object RetrofitClient {

    val api: ExchangeRateApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://v6.exchangerate-api.com/v6/")
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(ExchangeRateApi::class.java)
    }
}

// Repository sebagai penghubung aplikasi dengan API
class ExchangeRateRepository {

    suspend fun getUsdToIdr(): ExchangeRateData =
        withContext(Dispatchers.IO) {

            val apiKey = BuildConfig.EXCHANGE_RATE_API_KEY

            if (apiKey.isBlank()) {
                throw IOException("API key belum dikonfigurasi.")
            }

            val response = RetrofitClient.api.getLatestRates(apiKey)

            if (response.result != "success") {
                throw IOException(
                    "API error: ${response.errorType ?: "Unknown error"}"
                )
            }

            val rate = response.conversionRates?.get("IDR")
                ?: throw IOException("Kurs IDR tidak ditemukan.")

            ExchangeRateData(
                usdToIdr = rate,
                lastUpdatedUtc = response.lastUpdateUtc.orEmpty()
            )
        }
}
