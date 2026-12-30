package com.example.data.services

import com.example.data.models.CityLocation
import com.example.data.models.DayPrayerTimes
import com.example.data.models.PrayerType
import java.util.Calendar
import java.util.Date

object MonthlyPrayerCalculator {

    fun generateMonthPrayerTimes(
        city: CityLocation,
        year: Int,
        month: Int, // 1 to 12
        method: CalculationMethod,
        juristic: JuristicMethod,
        offsets: Map<PrayerType, Int>
    ): List<DayPrayerTimes> {
        val zoneId = PrayerTimeCalculator.formatGmtZoneId(city.timezoneOffsetHours)
        val tz = java.util.TimeZone.getTimeZone(zoneId)
        val list = mutableListOf<DayPrayerTimes>()
        val cal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        for (day in 1..daysInMonth) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            val dayTimes = PrayerTimeCalculator.calculatePrayerTimes(
                latitude = city.latitude,
                longitude = city.longitude,
                date = cal.time,
                method = method,
                juristic = juristic,
                offsets = offsets,
                cityName = city.nameAr,
                countryName = city.countryAr,
                timeZoneId = zoneId
            )
            list.add(dayTimes)
        }
        return list
    }
}
