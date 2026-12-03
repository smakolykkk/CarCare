package com.example.carcare.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.carcare.CarCareApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// base class for all ViewModels
// catches database errors so the app shows a dialog instead of crashing
open class BaseViewModel(application: Application) : AndroidViewModel(application) {

    protected val repository = (application as CarCareApp).repository

    // null = no error
    val errorMessage = MutableStateFlow<String?>(null)

    fun showError(message: String) {
        errorMessage.value = message
    }

    fun clearError() {
        errorMessage.value = null
    }

    // for saving and deleting
    protected fun runSafely(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: Exception) {
                showError("Nie udało się zapisać zmian w bazie danych. Spróbuj ponownie.")
            }
        }
    }

    // for loading one record (edit forms), null if it fails
    protected suspend fun <T> loadSafely(action: suspend () -> T?): T? {
        return try {
            action()
        } catch (e: Exception) {
            showError("Nie udało się wczytać danych z bazy danych.")
            null
        }
    }

    // Flow from the database -> StateFlow for the screen
    // 5000 ms so it doesn't reload on screen rotation
    protected fun <T> Flow<T>.toState(initialValue: T): StateFlow<T> {
        return this
            .catch { showError("Nie udało się wczytać danych z bazy danych.") }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initialValue)
    }
}
