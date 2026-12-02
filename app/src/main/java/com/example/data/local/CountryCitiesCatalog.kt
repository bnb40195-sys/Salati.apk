package com.example.data.local

import com.example.data.models.CityLocation
import com.example.data.services.CalculationMethod

data class AccountCountryOption(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val isIslamic: Boolean,
    val continent: WorldContinent,
    val utcOffsetHours: Double,
    val calcMethod: CalculationMethod,
    val cities: List<CityLocation>
)

object CountryCitiesCatalog {

    val allCountries: List<AccountCountryOption> by lazy {
        WorldCountriesDataset.countries.map { wc ->
            val isIslamic = wc.id in Islamic54CitiesData.islamicCountryIds
            val coordList = if (isIslamic) {
                Islamic54CitiesData.citiesByCountryId[wc.id].orEmpty()
            } else {
                ForeignCountriesCitiesData.citiesByCountryId[wc.id].orEmpty().take(5)
            }
            val cityLocations = coordList.map { c ->
                CityLocation(
                    nameAr = c.nameAr,
                    nameEn = c.nameEn,
                    countryAr = wc.nameAr,
                    countryEn = wc.nameEn,
                    latitude = c.lat,
                    longitude = c.lng,
                    timezoneOffsetHours = wc.utcOffsetHours
                )
            }
            AccountCountryOption(
                id = wc.id,
                nameAr = wc.nameAr,
                nameEn = wc.nameEn,
                isIslamic = isIslamic,
                continent = wc.continent,
                utcOffsetHours = wc.utcOffsetHours,
                calcMethod = wc.calcMethod,
                cities = cityLocations
            )
        }
    }

    val islamicCountries: List<AccountCountryOption> by lazy {
        allCountries.filter { it.isIslamic }
    }

    val foreignCountries: List<AccountCountryOption> by lazy {
        allCountries.filter { !it.isIslamic }
    }

    fun getCountryById(countryId: String): AccountCountryOption? =
        allCountries.find { it.id.equals(countryId, ignoreCase = true) }

    fun getCitiesForCountry(countryId: String): List<CityLocation> {
        val country = getCountryById(countryId) ?: return emptyList()
        return if (country.isIslamic) country.cities else country.cities.take(5)
    }

    fun filterCountries(query: String, onlyIslamic: Boolean?): List<AccountCountryOption> {
        val base = when (onlyIslamic) {
            true -> islamicCountries
            false -> foreignCountries
            null -> allCountries
        }
        val clean = query.trim()
        if (clean.isEmpty()) return base
        return base.filter {
            it.nameAr.contains(clean, ignoreCase = true) ||
                it.nameEn.contains(clean, ignoreCase = true) ||
                it.cities.any { city ->
                    city.nameAr.contains(clean, ignoreCase = true) ||
                        city.nameEn.contains(clean, ignoreCase = true)
                }
        }
    }
}
