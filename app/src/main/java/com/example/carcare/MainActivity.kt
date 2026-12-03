package com.example.carcare

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import com.example.carcare.data.settings.THEME_DARK
import com.example.carcare.data.settings.THEME_LIGHT
import com.example.carcare.presentation.lock.LockScreen
import com.example.carcare.presentation.navigation.CarCareNavigation
import com.example.carcare.presentation.theme.CarCareTheme
import com.example.carcare.utils.canUseAppLock
import com.example.carcare.utils.createUnlockPrompt
import com.example.carcare.utils.unlockPromptInfo

// FragmentActivity because BiometricPrompt needs it
class MainActivity : FragmentActivity() {

    // false until the user unlocks the app
    private var isUnlocked by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settings = (application as CarCareApp).settings

        // locked at start if the app lock is on
        // after rotation we take the saved value, so it doesn't ask again
        val lockAtStart = settings.appLockEnabled.value && canUseAppLock(this)
        isUnlocked = savedInstanceState?.getBoolean(KEY_UNLOCKED) ?: !lockAtStart

        val unlockPrompt = createUnlockPrompt(this, onSuccess = { isUnlocked = true })

        setContent {
            val theme by settings.theme.collectAsState()
            val darkTheme = when (theme) {
                THEME_LIGHT -> false
                THEME_DARK -> true
                else -> isSystemInDarkTheme()
            }

            // status bar icons light/dark depending on the theme
            LaunchedEffect(darkTheme) {
                val bars = if (darkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }

            // app lock on -> lock screen first, otherwise straight to the app
            CarCareTheme(darkTheme = darkTheme) {
                if (isUnlocked) {
                    CarCareNavigation()
                } else {
                    // ask for fingerprint/PIN right away
                    LaunchedEffect(Unit) { unlockPrompt.authenticate(unlockPromptInfo()) }
                    LockScreen(onUnlock = { unlockPrompt.authenticate(unlockPromptInfo()) })
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_UNLOCKED, isUnlocked)
    }

    private companion object {
        const val KEY_UNLOCKED = "unlocked"
    }
}
