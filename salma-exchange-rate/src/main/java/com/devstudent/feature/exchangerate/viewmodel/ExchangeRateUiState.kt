
package com.devstudent.feature.exchangerate.viewmodel

// Data untuk setiap layanan langganan developer
data class DeveloperSubscription(
    val name: String,
    val monthlyPriceUsd: Double,
    val monthlyPriceIdr: Double? = null
)

// State yang digunakan oleh tampilan aplikasi
data class ExchangeRateUiState(

    // Menandakan apakah aplikasi sedang mengambil data API
    val isLoading: Boolean = false,

    // Menyimpan pesan apabila terjadi kesalahan
    val errorMessage: String? = null,

    // Nilai tukar 1 USD ke IDR
    val usdToIdrRate: Double? = null,

    // Waktu terakhir data kurs diperbarui
    val lastUpdatedUtc: String? = null,

    // Daftar langganan developer
    // Harga USD berikut merupakan nilai contoh awal untuk demo.
    val subscriptions: List<DeveloperSubscription> = listOf(
        DeveloperSubscription(
            name = "GitHub Copilot",
            monthlyPriceUsd = 10.0
        ),
        DeveloperSubscription(
            name = "ChatGPT Plus",
            monthlyPriceUsd = 20.0
        )
    )

) {

    // Menghitung total biaya langganan dalam USD
    val monthlyBurnRateUsd: Double
        get() = subscriptions.sumOf {
            it.monthlyPriceUsd
        }

    // Menghitung total biaya langganan dalam Rupiah
    val monthlyBurnRateIdr: Double?
        get() = if (usdToIdrRate == null) {
            null
        } else {
            subscriptions.sumOf {
                it.monthlyPriceIdr ?: 0.0
            }
        }
}
