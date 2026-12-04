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
                    text = "اختيار الدولة",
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

            // Country selector button (Country-only selection before login)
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
                                "دولة إسلامية • ${selectedCountry.continent.nameAr}"
                            } else {
                                "دولة أجنبية • ${selectedCountry.continent.nameAr}"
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
        }
    }

    if (showCountryDialog) {
        CountryPickerDialog(
            initialFilterIslamic = countryFilterMode,
            selectedCountryId = selectedCountry?.id,
            digitType = digitType,
            onSelectCountry = { country ->
                onSelectCountry(country)
                country.cities.firstOrNull()?.let { onSelectCity(it) }
                showCountryDialog = false
            },
            onDismiss = { showCountryDialog = false }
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
                                        text = if (country.isIslamic) "دولة إسلامية" else "دولة أجنبية",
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
