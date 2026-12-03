package com.example.carcare

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.carcare.data.settings.THEME_DARK
import com.example.carcare.data.settings.THEME_SYSTEM
import com.example.carcare.presentation.lock.LockScreen
import com.example.carcare.presentation.settings.SettingsContent
import com.example.carcare.presentation.theme.CarCareTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    // shows the settings screen with test values
    private fun showSettings(
        canUseAppLock: Boolean = true,
        onThemeChange: (String) -> Unit = {}
    ) {
        composeRule.setContent {
            CarCareTheme {
                SettingsContent(
                    theme = THEME_SYSTEM,
                    notificationsEnabled = true,
                    appLockEnabled = false,
                    canUseAppLock = canUseAppLock,
                    demoDataLoaded = false,
                    onBack = {},
                    onThemeChange = onThemeChange,
                    onNotificationsChange = {},
                    onAppLockChange = {},
                    onLoadDemoData = {}
                )
            }
        }
    }

    @Test
    fun theme_currentOptionIsSelected() {
        showSettings()

        composeRule.onNodeWithText("Jak w telefonie").assertIsSelected()
    }

    @Test
    fun theme_clickingDarkChangesTheTheme() {
        var chosenTheme = ""
        showSettings(onThemeChange = { chosenTheme = it })

        composeRule.onNodeWithText("Ciemny").performClick()
        assertEquals(THEME_DARK, chosenTheme)
    }

    @Test
    fun appLock_isDisabledWhenThePhoneHasNoScreenLock() {
        showSettings(canUseAppLock = false)

        composeRule.onNodeWithText("Najpierw ustaw blokadę ekranu", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Blokada aplikacji").assertIsNotEnabled()
    }

    @Test
    fun lockScreen_unlockButtonAsksForFingerprint() {
        var unlockAsked = false
        composeRule.setContent {
            CarCareTheme {
                LockScreen(onUnlock = { unlockAsked = true })
            }
        }

        composeRule.onNodeWithText("CarCare jest zablokowany").assertIsDisplayed()
        composeRule.onNodeWithText("Odblokuj").performClick()
        assertTrue(unlockAsked)
    }
}
