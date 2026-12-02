package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.AccountCountryOption
import com.example.data.local.CountryCitiesCatalog
import com.example.data.models.CityLocation
import com.example.data.services.DigitFormatter
import com.example.ui.theme.EmeraldCardDark
import com.example.ui.theme.EmeraldDeepDark
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
fun AuthCountryCitySelectorSection(
    selectedCountry: AccountCountryOption?,
    selectedCity: CityLocation?,
    digitType: String = "western",
    onSelectCountry: (AccountCountryOption) -> Unit,
    onSelectCity: (CityLocation) -> Unit
) {
    var showCountryDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var countryFilterMode by remember { mutableStateOf<Boolean?>(null) } // null = All, true = Islamic54, false = Foreign

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EmeraldDeepDark.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "اختيار الدولة والمدينة",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent
                )
                Icon(
                    imageVector = Icons.Filled.Public,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Category Filter Pills: All / Islamic 54 / Foreign
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = countryFilterMode == null,
                    onClick = { countryFilterMode = null },
                    label = {
                        Text(
                            DigitFormatter.format("الكل (${CountryCitiesCatalog.allCountries.size})", digitType),
                            fontSize = 10.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auth_filter_all_countries")
                )
                FilterChip(
                    selected = countryFilterMode == true,
                    onClick = { countryFilterMode = true },
                    label = {
                        Text(
                            DigitFormatter.format("الإسلامية (${CountryCitiesCatalog.islamicCountries.size})", digitType),
                            fontSize = 10.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("auth_filter_islamic_countries")
                )
                FilterChip(
                    selected = countryFilterMode == false,
                    onClick = { countryFilterMode = false },
                    label = {
                        Text(
                            DigitFormatter.format("أجنبية (${CountryCitiesCatalog.foreignCountries.size})", digitType),
                            fontSize = 10.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("auth_filter_foreign_countries")
                )
            }

            // Country selector button
            OutlinedButton(
                onClick = { showCountryDialog = true },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("auth_country_selector")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = selectedCountry?.nameAr ?: "اختر الدولة (إسلامية 54 أو أجنبية)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (selectedCountry != null) {
                            val badge = if (selectedCountry.isIslamic) {
                                "دولة إسلامية • كل المدن (${selectedCountry.cities.size})"
                            } else {
                                "دولة أجنبية • ${selectedCountry.cities.size} مدن فقط"
                            }
                            Text(
                                text = DigitFormatter.format(badge, digitType),
                                fontSize = 10.sp,
                                color = if (selectedCountry.isIslamic) EmeraldLight else GoldAccent
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = "فتح قائمة الدول",
                        tint = GoldAccent
                    )
                }
            }

            // City selector button (enabled once a country is picked)
            OutlinedButton(
                onClick = { if (selectedCountry != null) showCityDialog = true },
                enabled = selectedCountry != null,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (selectedCountry != null) EmeraldLight.copy(alpha = 0.55f) else Color.Gray.copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("auth_city_selector")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = selectedCity?.nameAr ?: if (selectedCountry == null) "اختر الدولة أولاً لعرض المدن" else "اختر المدينة",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedCountry != null) Color.White else Color(0xFF9E9E9E)
                        )
                        if (selectedCountry != null) {
                            Text(
                                text = DigitFormatter.format(
                                    if (selectedCountry.isIslamic) {
                                        "يعرض جميع مدن ${selectedCountry.nameAr} (${selectedCountry.cities.size} مدينة)"
                                    } else {
                                        "يعرض ${selectedCountry.cities.size} مدن رئيسية فقط لـ ${selectedCountry.nameAr}"
                                    },
                                    digitType
                                ),
                                fontSize = 10.sp,
                                color = Color(0xFFB7D1C6)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.LocationCity,
                        contentDescription = "فتح قائمة المدن",
                        tint = if (selectedCountry != null) EmeraldLight else Color.Gray
                    )
                }
            }
        }
    }

    if (showCountryDialog) {
        CountryPickerDialog(
            initialFilterIslamic = countryFilterMode,
            selectedCountryId = selectedCountry?.id,
            digitType = digitType,
            onSelectCountry = { country ->
                onSelectCountry(country)
                showCountryDialog = false
                showCityDialog = true
            },
            onDismiss = { showCountryDialog = false }
        )
    }

    if (showCityDialog && selectedCountry != null) {
        CityPickerForCountryDialog(
            country = selectedCountry,
            selectedCity = selectedCity,
            digitType = digitType,
            onSelectCity = { city ->
                onSelectCity(city)
                showCityDialog = false
            },
            onDismiss = { showCityDialog = false }
        )
    }
}

@Composable
private fun CountryPickerDialog(
    initialFilterIslamic: Boolean?,
    selectedCountryId: String?,
    digitType: String,
    onSelectCountry: (AccountCountryOption) -> Unit,
    onDismiss: () -> Unit
) {
    var filterIslamic by remember { mutableStateOf(initialFilterIslamic) }
    var search by remember { mutableStateOf("") }
    val list = remember(filterIslamic, search) {
        CountryCitiesCatalog.filterCountries(search, filterIslamic)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .testTag("auth_country_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = EmeraldCardDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "اختر الدولة",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = filterIslamic == null,
                        onClick = { filterIslamic = null },
                        label = { Text(DigitFormatter.format("الكل (194)", digitType), fontSize = 10.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = filterIslamic == true,
                        onClick = { filterIslamic = true },
                        label = { Text(DigitFormatter.format("الإسلامية (54)", digitType), fontSize = 10.sp) },
                        modifier = Modifier.weight(1.2f)
                    )
                    FilterChip(
                        selected = filterIslamic == false,
                        onClick = { filterIslamic = false },
                        label = { Text(DigitFormatter.format("أجنبية (140)", digitType), fontSize = 10.sp) },
                        modifier = Modifier.weight(1.1f)
                    )
                }

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("ابحث باسم الدولة أو المدينة...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GoldAccent) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_country_search")
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 330.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(list, key = { it.id }) { country ->
                        val isSelected = country.id == selectedCountryId
                        Surface(
                            onClick = { onSelectCountry(country) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) GoldAccent.copy(alpha = 0.2f) else EmeraldDeepDark.copy(alpha = 0.7f),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) GoldAccent else Color.White.copy(alpha = 0.08f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_country_item_${country.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = country.nameAr,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${country.nameEn} • ${country.continent.nameAr}",
                                        fontSize = 11.sp,
                                        color = Color(0xFFB7D1C6)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (country.isIslamic) EmeraldLight.copy(alpha = 0.18f) else Color(0xFF5FA8F5).copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = DigitFormatter.format(
                                            if (country.isIslamic) "إسلامية • ${country.cities.size} مدينة"
                                            else "أجنبية • ${country.cities.size} مدن",
                                            digitType
                                        ),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (country.isIslamic) EmeraldLight else Color(0xFF5FA8F5),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CityPickerForCountryDialog(
    country: AccountCountryOption,
    selectedCity: CityLocation?,
    digitType: String,
    onSelectCity: (CityLocation) -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val cities = remember(country.id, search) {
        val all = CountryCitiesCatalog.getCitiesForCountry(country.id)
        if (search.isBlank()) all
        else all.filter {
            it.nameAr.contains(search, ignoreCase = true) ||
                it.nameEn.contains(search, ignoreCase = true)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .testTag("auth_city_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = EmeraldCardDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مدن ${country.nameAr}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                        Text(
                            text = DigitFormatter.format(
                                if (country.isIslamic) "دولة إسلامية — عرض جميع المدن (${country.cities.size})"
                                else "دولة أجنبية — عرض ${country.cities.size} مدن رئيسية فقط",
                                digitType
                            ),
                            fontSize = 11.sp,
                            color = if (country.isIslamic) EmeraldLight else Color(0xFF5FA8F5),
                            textAlign = TextAlign.Start
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }

                if (country.isIslamic && country.cities.size > 6) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("ابحث عن مدينتك...", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GoldAccent) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_city_search")
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(cities, key = { "${it.countryEn}_${it.nameEn}" }) { city ->
                        val isSelected = selectedCity?.nameEn == city.nameEn && selectedCity.countryEn == city.countryEn
                        Surface(
                            onClick = { onSelectCity(city) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) EmeraldLight.copy(alpha = 0.22f) else EmeraldDeepDark.copy(alpha = 0.7f),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) EmeraldLight else Color.White.copy(alpha = 0.08f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_city_item_${city.nameEn}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = city.nameAr,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = city.nameEn,
                                        fontSize = 11.sp,
                                        color = Color(0xFFB7D1C6)
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "محددة",
                                        tint = EmeraldLight
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
