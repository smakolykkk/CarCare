package com.example.carcare.presentation.settings

import android.app.Application
import com.example.carcare.CarCareApp
import com.example.carcare.data.insertDemoData
import com.example.carcare.presentation.BaseViewModel
import com.example.carcare.utils.canUseAppLock
import kotlinx.coroutines.flow.MutableStateFlow

class SettingsViewModel(application: Application) : BaseViewModel(application) {

    private val settings = (application as CarCareApp).settings

    val theme = settings.theme
    val notificationsEnabled = settings.notificationsEnabled
    val appLockEnabled = settings.appLockEnabled

    // false if the phone has no screen lock
    val canUseAppLock: Boolean = canUseAppLock(application)

    // to show the "loaded" message
    val demoDataLoaded = MutableStateFlow(false)

    fun setTheme(theme: String) = settings.setTheme(theme)

    fun setNotificationsEnabled(enabled: Boolean) = settings.setNotificationsEnabled(enabled)

    fun setAppLockEnabled(enabled: Boolean) = settings.setAppLockEnabled(enabled)

    // for the presentation - replaces all data with example data
    fun loadDemoData() = runSafely {
        insertDemoData(repository)
        demoDataLoaded.value = true
    }
}
