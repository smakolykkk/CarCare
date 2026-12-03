package com.example.carcare

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.carcare.presentation.components.AppTextField
import com.example.carcare.presentation.components.ErrorDialog
import com.example.carcare.presentation.components.MileageWarningDialog
import com.example.carcare.presentation.theme.CarCareTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// UI tests for the shared components (they need an emulator or a phone)
@RunWith(AndroidJUnit4::class)
class ComponentsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun textField_showsErrorMessageUnderTheField() {
        composeRule.setContent {
            CarCareTheme {
                AppTextField(value = "", onValueChange = {}, label = "Marka *", error = "To pole jest wymagane")
            }
        }

        composeRule.onNodeWithText("To pole jest wymagane").assertIsDisplayed()
    }

    @Test
    fun mileageWarning_fixButtonClosesTheDialog() {
        var dismissed = false
        composeRule.setContent {
            CarCareTheme {
                MileageWarningDialog(
                    newMileage = 99_000,
                    previousMileage = 100_000,
                    onConfirm = {},
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeRule.onNodeWithText("Mniejszy przebieg").assertIsDisplayed()
        composeRule.onNodeWithText("Popraw").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun mileageWarning_saveAnywayButtonConfirms() {
        var confirmed = false
        composeRule.setContent {
            CarCareTheme {
                MileageWarningDialog(
                    newMileage = 99_000,
                    previousMileage = 100_000,
                    onConfirm = { confirmed = true },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithText("Zapisz mimo to").performClick()
        assertTrue(confirmed)
    }

    @Test
    fun errorDialog_showsTheMessage() {
        var dismissed = false
        composeRule.setContent {
            CarCareTheme {
                ErrorDialog(message = "Nie udało się zapisać zmian", onDismiss = { dismissed = true })
            }
        }

        composeRule.onNodeWithText("Wystąpił problem").assertIsDisplayed()
        composeRule.onNodeWithText("Nie udało się zapisać zmian").assertIsDisplayed()
        composeRule.onNodeWithText("OK").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun errorDialog_isHiddenWhenThereIsNoError() {
        composeRule.setContent {
            CarCareTheme {
                ErrorDialog(message = null, onDismiss = {})
            }
        }

        composeRule.onNodeWithText("Wystąpił problem").assertDoesNotExist()
    }
}
