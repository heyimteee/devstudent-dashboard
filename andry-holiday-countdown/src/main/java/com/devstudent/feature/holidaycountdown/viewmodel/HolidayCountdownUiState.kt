package com.devstudent.feature.holidaycountdown.viewmodel

import com.devstudent.feature.holidaycountdown.model.CountryOption
import com.devstudent.feature.holidaycountdown.model.HolidayItem
import com.devstudent.feature.holidaycountdown.model.HolidayRoute
import com.devstudent.feature.holidaycountdown.model.SupportedCountries
import java.time.LocalDate

data class HolidayCountdownUiState(
    val selectedCountry: CountryOption = SupportedCountries.list.first(),
    val selectedYear: Int = LocalDate.now().year,
    val availableYears: List<Int> = listOf(
        LocalDate.now().year - 1,
        LocalDate.now().year,
        LocalDate.now().year + 1
    ),
    val searchQuery: String = "",
    val showPastHolidays: Boolean = false,
    val holidays: List<HolidayItem> = emptyList(),
    val closestHoliday: HolidayItem? = null,
    val pinnedHolidayId: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val shakeFeedbackMessage: String? = null,
    val isSensorAvailable: Boolean = true,
    val route: HolidayRoute = HolidayRoute.Overview
) {
    private val allKnownHolidays: List<HolidayItem>
        get() = (holidays + listOfNotNull(closestHoliday)).distinctBy { it.id }

    val activeHeroHoliday: HolidayItem?
        get() = pinnedHolidayId?.let { pinnedId ->
            allKnownHolidays.find { it.id == pinnedId }
        } ?: closestHoliday

    val isHeroPinned: Boolean
        get() = pinnedHolidayId != null && activeHeroHoliday?.id == pinnedHolidayId

    val isHeroFromNextYear: Boolean
        get() = activeHeroHoliday != null && activeHeroHoliday?.date?.year != selectedYear

    val selectedDetailHoliday: HolidayItem?
        get() = (route as? HolidayRoute.Detail)?.let { detail ->
            allKnownHolidays.find { it.id == detail.holidayId }
        }

    val filteredHolidays: List<HolidayItem>
        get() {
            val query = searchQuery.trim()
            return holidays.filter { item ->
                val matchesPast = showPastHolidays || !item.isPast
                val matchesQuery = query.isEmpty() ||
                        item.name.contains(query, ignoreCase = true) ||
                        item.localName.contains(query, ignoreCase = true) ||
                        item.dateString.contains(query, ignoreCase = true)
                matchesPast && matchesQuery
            }
        }
}