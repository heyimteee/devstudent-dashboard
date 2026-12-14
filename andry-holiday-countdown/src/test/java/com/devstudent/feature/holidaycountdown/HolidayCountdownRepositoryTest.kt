package com.devstudent.feature.holidaycountdown

import com.devstudent.feature.holidaycountdown.model.HolidayApiService
import com.devstudent.feature.holidaycountdown.model.HolidayCountdownRepository
import com.devstudent.feature.holidaycountdown.model.HolidayDto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HolidayCountdownRepositoryTest {

    private fun sampleDto(
        date: String,
        name: String,
        localName: String = name,
        countryCode: String = "ID"
    ) = HolidayDto(
        date = date,
        localName = localName,
        name = name,
        countryCode = countryCode,
        fixed = true,
        global = true,
        counties = null,
        launchYear = null,
        types = listOf("Public")
    )

    @Test
    fun `getHolidayBoardData calculates exact countdown and identifies closest upcoming holiday`() = runBlocking {
        val fakeApi = object : HolidayApiService {
            override suspend fun getPublicHolidays(year: Int, countryCode: String): List<HolidayDto> =
                listOf(
                    sampleDto("2026-08-17", "Independence Day", "Hari Kemerdekaan", countryCode),
                    sampleDto("2026-12-25", "Christmas Day", "Hari Raya Natal", countryCode)
                )
        }

        val repository = HolidayCountdownRepository(fakeApi)
        val today = LocalDate.of(2026, 12, 14)

        val result = repository.getHolidayBoardData(year = 2026, countryCode = "ID", today = today)

        assertTrue(result.isSuccess)
        val boardData = result.getOrThrow()
        assertEquals(2, boardData.holidays.size)
        assertTrue(boardData.holidays[0].isPast)
        assertFalse(boardData.holidays[1].isPast)

        val closest = boardData.closestHoliday
        assertNotNull(closest)
        assertEquals("Christmas Day", closest?.name)
        assertEquals(11L, closest?.daysRemaining)
        assertEquals("1 week 4 days", closest?.countdownBreakdown)
        assertTrue(closest?.isLongWeekend == true)
    }

    @Test
    fun `getHolidayBoardData fetches next year first holiday when selected year has no upcoming holidays`() = runBlocking {
        val fakeApi = object : HolidayApiService {
            override suspend fun getPublicHolidays(year: Int, countryCode: String): List<HolidayDto> =
                when (year) {
                    2026 -> listOf(
                        sampleDto("2026-12-25", "Christmas Day", "Hari Raya Natal", countryCode)
                    )
                    2027 -> listOf(
                        sampleDto("2027-01-01", "New Year's Day", "Tahun Baru Masehi", countryCode),
                        sampleDto("2027-05-01", "Labour Day", "Hari Buruh", countryCode)
                    )
                    else -> emptyList()
                }
        }

        val repository = HolidayCountdownRepository(fakeApi)
        val afterChristmas = LocalDate.of(2026, 12, 27)

        val result = repository.getHolidayBoardData(year = 2026, countryCode = "ID", today = afterChristmas)

        assertTrue(result.isSuccess)
        val boardData = result.getOrThrow()
        assertEquals(1, boardData.holidays.size)
        assertNotNull(boardData.closestHoliday)
        assertEquals("New Year's Day", boardData.closestHoliday?.name)
        assertEquals(LocalDate.of(2027, 1, 1), boardData.closestHoliday?.date)
        assertEquals(5L, boardData.closestHoliday?.daysRemaining)
    }

    @Test
    fun `getHolidayBoardData selects holiday occurring today with zero days remaining`() = runBlocking {
        val fakeApi = object : HolidayApiService {
            override suspend fun getPublicHolidays(year: Int, countryCode: String): List<HolidayDto> =
                listOf(
                    sampleDto("2026-12-25", "Christmas Day", "Hari Raya Natal", countryCode)
                )
        }

        val repository = HolidayCountdownRepository(fakeApi)
        val today = LocalDate.of(2026, 12, 25)

        val result = repository.getHolidayBoardData(year = 2026, countryCode = "ID", today = today)

        assertTrue(result.isSuccess)
        val closest = result.getOrThrow().closestHoliday
        assertNotNull(closest)
        assertEquals(0L, closest?.daysRemaining)
        assertTrue(closest?.isToday == true)
        assertEquals("Today", closest?.pillLabel)
    }

    @Test
    fun `getHolidayBoardData handles empty API response cleanly`() = runBlocking {
        val fakeApi = object : HolidayApiService {
            override suspend fun getPublicHolidays(year: Int, countryCode: String): List<HolidayDto> =
                emptyList()
        }

        val repository = HolidayCountdownRepository(fakeApi)
        val result = repository.getHolidayBoardData(
            year = 2026,
            countryCode = "ID",
            today = LocalDate.of(2026, 12, 14)
        )

        assertTrue(result.isSuccess)
        val boardData = result.getOrThrow()
        assertTrue(boardData.holidays.isEmpty())
        assertNull(boardData.closestHoliday)
    }

    @Test
    fun `getHolidayBoardData skips invalid date strings without crashing`() = runBlocking {
        val fakeApi = object : HolidayApiService {
            override suspend fun getPublicHolidays(year: Int, countryCode: String): List<HolidayDto> =
                listOf(
                    sampleDto("not-a-valid-date", "Broken Holiday", "Broken", countryCode),
                    sampleDto("2026-12-25", "Christmas Day", "Hari Raya Natal", countryCode)
                )
        }

        val repository = HolidayCountdownRepository(fakeApi)
        val result = repository.getHolidayBoardData(
            year = 2026,
            countryCode = "ID",
            today = LocalDate.of(2026, 12, 14)
        )

        assertTrue(result.isSuccess)
        val boardData = result.getOrThrow()
        assertEquals(1, boardData.holidays.size)
        assertEquals("Christmas Day", boardData.closestHoliday?.name)
    }
}