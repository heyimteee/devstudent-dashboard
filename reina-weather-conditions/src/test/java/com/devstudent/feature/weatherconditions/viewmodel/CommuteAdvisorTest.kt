package com.devstudent.feature.weatherconditions.viewmodel

import com.devstudent.feature.weatherconditions.model.WeatherSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommuteAdvisorTest {

    private fun slot(
        rain: Int = 0,
        wind: Int = 0,
        thunder: Boolean = false,
    ) = WeatherSlot(
        time = "12:00",
        tempC = 28,
        description = "Test",
        rainChancePercent = rain,
        windKmh = wind,
        isThunderstorm = thunder,
    )

    @Test
    fun thunderstorm_isDangerous() {
        val advice = buildAdvice(listOf(slot(thunder = true)))
        assertEquals(RideSafety.DANGEROUS, advice.safety)
        assertTrue(advice.tips.any { it.contains("petir") })
    }

    @Test
    fun wind40_isDangerous() {
        assertEquals(RideSafety.DANGEROUS, buildAdvice(listOf(slot(wind = 40))).safety)
    }

    @Test
    fun wind39_isCaution() {
        assertEquals(RideSafety.CAUTION, buildAdvice(listOf(slot(wind = 39))).safety)
    }

    @Test
    fun wind25_isCaution() {
        val advice = buildAdvice(listOf(slot(wind = 25)))
        assertEquals(RideSafety.CAUTION, advice.safety)
        assertTrue(advice.tips.any { it.contains("kurangi kecepatan") })
    }

    @Test
    fun wind24_isSafe() {
        assertEquals(RideSafety.SAFE, buildAdvice(listOf(slot(wind = 24))).safety)
    }

    @Test
    fun rain60_isCaution() {
        val advice = buildAdvice(listOf(slot(rain = 60)))
        assertEquals(RideSafety.CAUTION, advice.safety)
        assertTrue(advice.tips.any { it.contains("lindungi laptop") })
    }

    @Test
    fun rain30to59_isSafeButSuggestsRaincoat() {
        val advice = buildAdvice(listOf(slot(rain = 59)))
        assertEquals(RideSafety.SAFE, advice.safety)
        assertTrue(advice.tips.any { it.contains("lipat") })
    }

    @Test
    fun rain29_noRainTip() {
        val advice = buildAdvice(listOf(slot(rain = 29)))
        assertEquals(RideSafety.SAFE, advice.safety)
        assertTrue(advice.tips.any { it.contains("Cuaca bagus") })
    }

    @Test
    fun emptyList_isSafe() {
        val advice = buildAdvice(emptyList())
        assertEquals(RideSafety.SAFE, advice.safety)
        assertTrue(advice.tips.any { it.contains("Cuaca bagus") })
    }

    @Test
    fun usesWorstSlotAcrossForecast() {
        val advice = buildAdvice(listOf(slot(rain = 10), slot(rain = 80), slot(rain = 20)))
        assertEquals(RideSafety.CAUTION, advice.safety)
    }
}
