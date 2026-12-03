package com.example.carcare.utils

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

// fingerprint/face or the phone PIN/pattern
private const val LOCK_METHODS = BIOMETRIC_WEAK or DEVICE_CREDENTIAL

// works only if the phone has a screen lock
fun canUseAppLock(context: Context): Boolean =
    BiometricManager.from(context).canAuthenticate(LOCK_METHODS) == BiometricManager.BIOMETRIC_SUCCESS

// system dialog for fingerprint/PIN
// onSuccess is called after unlocking
fun createUnlockPrompt(activity: FragmentActivity, onSuccess: () -> Unit): BiometricPrompt {
    val callback = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            onSuccess()
        }
    }
    return BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), callback)
}

fun unlockPromptInfo(): BiometricPrompt.PromptInfo =
    BiometricPrompt.PromptInfo.Builder()
        .setTitle("Odblokuj CarCare")
        .setSubtitle("Użyj odcisku palca albo blokady ekranu telefonu")
        .setAllowedAuthenticators(LOCK_METHODS)
        .build()
