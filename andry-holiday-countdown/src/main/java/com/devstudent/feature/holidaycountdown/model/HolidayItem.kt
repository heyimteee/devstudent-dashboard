package com.devstudent.feature.holidaycountdown.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs

data class CountryOption(
    val code: String,
    val name: String
)

object SupportedCountries {
    val list = listOf(
        CountryOption("ID", "Indonesia"),
        CountryOption("JP", "Japan"),
        CountryOption("US", "United States"),
        CountryOption("GB", "United Kingdom"),
        CountryOption("SG", "Singapore"),
        CountryOption("AU", "Australia"),
        CountryOption("DE", "Germany")
    )
}

sealed interface HolidayRoute {
    data object Overview : HolidayRoute
    data class Detail(val holidayId: String) : HolidayRoute
}

data class HolidayBoardData(
    val holidays: List<HolidayItem>,
    val closestHoliday: HolidayItem?
)

data class HolidayItem(
    val id: String,
    val date: LocalDate,
    val dateString: String,
    val name: String,
    val localName: String,
    val countryCode: String,
    val isGlobal: Boolean,
    val isFixed: Boolean,
    val types: List<String>,
    val daysRemaining: Long
) {
    val isPast: Boolean
        get() = daysRemaining < 0L

    val isToday: Boolean
        get() = daysRemaining == 0L

    val isLongWeekend: Boolean
        get() = date.dayOfWeek == DayOfWeek.FRIDAY || date.dayOfWeek == DayOfWeek.MONDAY

    val monthShort: String
        get() = date.format(DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH))
            .uppercase(Locale.ENGLISH)

    val dayOfMonth: String
        get() = date.format(DateTimeFormatter.ofPattern("dd", Locale.ENGLISH))

    val dayOfWeekName: String
        get() = date.format(DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH))

    val formattedFullDate: String
        get() = date.format(DateTimeFormatter.ofPattern("EEEE, MMM dd, yyyy", Locale.ENGLISH))

    val pillLabel: String
        get() = when {
            daysRemaining == 0L -> "Today"
            daysRemaining > 0L -> "${daysRemaining}d"
            else -> "Past"
        }

    val countdownBreakdown: String
        get() = when {
            daysRemaining == 0L -> "Happening today!"
            daysRemaining == 1L -> "Tomorrow (1 day remaining)"
            daysRemaining > 1L -> {
                val weeks = daysRemaining / 7L
                val days = daysRemaining % 7L
                when {
                    weeks > 0L && days > 0L -> {
                        val weekLabel = if (weeks == 1L) "1 week" else "$weeks weeks"
                        val dayLabel = if (days == 1L) "1 day" else "$days days"
                        "$weekLabel $dayLabel"
                    }
                    weeks > 0L -> if (weeks == 1L) "1 week" else "$weeks weeks"
                    else -> "$days days"
                }
            }
            else -> {
                val passedDays = abs(daysRemaining)
                if (passedDays == 1L) "1 day ago" else "$passedDays days ago"
            }
        }

    companion object {
        fun fromDto(dto: HolidayDto, parsedDate: LocalDate, today: LocalDate): HolidayItem {
            val days = ChronoUnit.DAYS.between(today, parsedDate)
            return HolidayItem(
                id = "${dto.date}_${dto.countryCode}_${dto.name}",
                date = parsedDate,
                dateString = dto.date,
                name = dto.name,
                localName = dto.localName,
                countryCode = dto.countryCode,
                isGlobal = dto.global,
                isFixed = dto.fixed,
                types = dto.types.ifEmpty { listOf("Public") },
                daysRemaining = days
            )
        }
    }
}