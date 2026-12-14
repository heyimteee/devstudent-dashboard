package com.devstudent.feature.weatherconditions.viewmodel

import com.devstudent.feature.weatherconditions.model.WeatherSlot

enum class RideSafety { SAFE, CAUTION, DANGEROUS }

data class CommuteAdvice(
    val safety: RideSafety,
    val title: String,
    val tips: List<String>,
)

/** Ubah data cuaca 12 jam ke depan jadi saran berangkat. */
fun buildAdvice(slots: List<WeatherSlot>): CommuteAdvice {
    val maxRain = slots.maxOfOrNull { it.rainChancePercent } ?: 0
    val maxWind = slots.maxOfOrNull { it.windKmh } ?: 0
    val thunder = slots.any { it.isThunderstorm }

    val safety = when {
        thunder || maxWind >= 40 -> RideSafety.DANGEROUS
        maxRain >= 60 || maxWind >= 25 -> RideSafety.CAUTION
        else -> RideSafety.SAFE
    }

    val tips = buildList {
        if (thunder) add("Ada potensi petir, hindari naik motor.")
        if (maxWind >= 40) add("Angin sangat kencang ($maxWind km/jam), berbahaya untuk motor.")
        else if (maxWind >= 25) add("Angin cukup kencang ($maxWind km/jam), kurangi kecepatan.")
        if (maxRain >= 60) add("Hujan kemungkinan besar ($maxRain%), bawa jas hujan dan lindungi laptop.")
        else if (maxRain >= 30) add("Bisa hujan ($maxRain%), bawa jas hujan lipat.")
        if (isEmpty()) add("Cuaca bagus, tidak perlu perlengkapan khusus.")
    }

    val title = when (safety) {
        RideSafety.SAFE -> "Aman naik motor"
        RideSafety.CAUTION -> "Hati-hati di jalan"
        RideSafety.DANGEROUS -> "Tidak disarankan naik motor"
    }
    return CommuteAdvice(safety, title, tips)
}