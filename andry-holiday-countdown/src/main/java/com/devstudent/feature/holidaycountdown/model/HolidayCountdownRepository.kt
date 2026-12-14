package com.devstudent.feature.holidaycountdown.model

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeParseException

class HolidayCountdownRepository(
    private val apiService: HolidayApiService = HolidayRetrofitClient.createApiService()
) {
    suspend fun getHolidays(
        year: Int,
        countryCode: String,
        today: LocalDate = LocalDate.now()
    ): Result<List<HolidayItem>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getPublicHolidays(year = year, countryCode = countryCode)
            val mapped = response
                .mapNotNull { dto ->
                    val parsedDate = try {
                        LocalDate.parse(dto.date)
                    } catch (_: DateTimeParseException) {
                        return@mapNotNull null
                    }
                    HolidayItem.fromDto(dto = dto, parsedDate = parsedDate, today = today)
                }
                .distinctBy { it.id }
                .sortedBy { it.date }

            Result.success(mapped)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHolidayBoardData(
        year: Int,
        countryCode: String,
        today: LocalDate = LocalDate.now()
    ): Result<HolidayBoardData> {
        val currentYearResult = getHolidays(year = year, countryCode = countryCode, today = today)
        val currentHolidays = currentYearResult.getOrElse { return Result.failure(it) }

        val closestInYear = currentHolidays
            .filter { !it.isPast }
            .minByOrNull { it.daysRemaining }

        val resolvedClosest = closestInYear ?: run {
            val nextYearHolidays = getHolidays(
                year = year + 1,
                countryCode = countryCode,
                today = today
            ).getOrNull().orEmpty()

            nextYearHolidays
                .filter { !it.isPast }
                .minByOrNull { it.daysRemaining }
        }

        return Result.success(
            HolidayBoardData(
                holidays = currentHolidays,
                closestHoliday = resolvedClosest
            )
        )
    }
}