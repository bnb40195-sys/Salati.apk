package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.SubScreen
import com.example.data.models.AppManagers
import com.example.data.models.CityLocation
import com.example.data.models.DayPrayerTimes
import com.example.data.models.HijriDate
import com.example.data.services.WeatherInfo

@Composable
fun SubScreenDispatcher(
    currentSubScreen: SubScreen,
    managers: AppManagers,
    selectedCity: CityLocation,
    prayerTimes: DayPrayerTimes?,
    hijriDate: HijriDate,
    weatherInfo: WeatherInfo,
    isDarkTheme: Boolean,
    isGpsDetecting: Boolean,
    onDetectGpsLocation: () -> Unit,
    triggerCenterNotification: () -> Unit,
    initialAthkarCat: String,
    onUpdateInitialAthkarCat: (String) -> Unit,
    initialStoriesTab: Int = 0,
    initialPillarsTab: Int = 0,
    initialAlertsTab: Int = 0,
    onNavigateSubScreen: (SubScreen?) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenCitySelector: () -> Unit,
    onTestAdhanWindowMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    when (currentSubScreen) {
        SubScreen.ADVANCED_SETTINGS -> {
            DispatchAdvancedSettingsScreen(
                managers = managers,
                selectedCity = selectedCity,
                weatherInfo = weatherInfo,
                isDarkTheme = isDarkTheme,
                isGpsDetecting = isGpsDetecting,
                onDetectGpsLocation = onDetectGpsLocation,
                triggerCenterNotification = triggerCenterNotification,
                onUpdateInitialAthkarCat = onUpdateInitialAthkarCat,
                onNavigateSubScreen = onNavigateSubScreen,
                onOpenCitySelector = onOpenCitySelector,
                onTestAdhanWindowMode = onTestAdhanWindowMode,
                modifier = modifier
            )
        }

        SubScreen.CREATOR_STUDIO -> {
            DispatchCreatorStudioScreen(
                managers = managers,
                onNavigateSubScreen = onNavigateSubScreen,
                modifier = modifier
            )
        }

        SubScreen.UNIFIED_ADHAN_REMINDER -> {
            DispatchUnifiedAdhanReminderScreen(
                managers = managers,
                prayerTimes = prayerTimes,
                triggerCenterNotification = triggerCenterNotification,
                onNavigateSubScreen = onNavigateSubScreen,
                onOpenDrawer = onOpenDrawer,
                onTestAdhanWindowMode = onTestAdhanWindowMode,
                modifier = modifier
            )
        }

        SubScreen.UNIFIED_QURAN_SUNNAH -> {
            DispatchUnifiedQuranSunnahScreen(
                managers = managers,
                onNavigateSubScreen = onNavigateSubScreen,
                onOpenDrawer = onOpenDrawer,
                modifier = modifier
            )
        }

        SubScreen.ALERTS_AND_REMINDERS, SubScreen.DAILY_INSPIRATION -> {
            DispatchAlertsAndRemindersScreen(
                currentSubScreen = currentSubScreen,
                managers = managers,
                triggerCenterNotification = triggerCenterNotification,
                initialAlertsTab = initialAlertsTab,
                onNavigateSubScreen = onNavigateSubScreen,
                onOpenDrawer = onOpenDrawer,
                modifier = modifier
            )
        }

        else -> {
            DispatchContentAndToolsSubScreen(
                currentSubScreen = currentSubScreen,
                managers = managers,
                selectedCity = selectedCity,
                prayerTimes = prayerTimes,
                hijriDate = hijriDate,
                weatherInfo = weatherInfo,
                initialAthkarCat = initialAthkarCat,
                onUpdateInitialAthkarCat = onUpdateInitialAthkarCat,
                initialStoriesTab = initialStoriesTab,
                initialPillarsTab = initialPillarsTab,
                onNavigateSubScreen = onNavigateSubScreen,
                onOpenDrawer = onOpenDrawer,
                modifier = modifier
            )
        }
    }
}
