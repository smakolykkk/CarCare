package com.example.carcare.utils

import java.time.LocalDate

// each function returns an error message, or null if ok

fun validateRequired(text: String): String? =
    if (text.isBlank()) "To pole jest wymagane" else null

fun validateMileage(text: String): String? {
    if (text.isBlank()) return "Podaj przebieg"
    val mileage = text.trim().toIntOrNull() ?: return "Przebieg musi być liczbą całkowitą"
    if (mileage < 0) return "Przebieg nie może być ujemny"
    return null
}

fun validateOptionalMileage(text: String): String? =
    if (text.isBlank()) null else validateMileage(text)

fun validatePositiveNumber(text: String): String? {
    if (text.isBlank()) return "To pole jest wymagane"
    val number = parseDecimal(text) ?: return "Podaj poprawną liczbę"
    if (number <= 0) return "Wartość musi być większa od zera"
    return null
}

fun validateNonNegativeNumber(text: String): String? {
    if (text.isBlank()) return "To pole jest wymagane"
    val number = parseDecimal(text) ?: return "Podaj poprawną liczbę"
    if (number < 0) return "Wartość nie może być ujemna"
    return null
}

fun validateYear(text: String, currentYear: Int = LocalDate.now().year): String? {
    if (text.isBlank()) return "Podaj rok produkcji"
    val year = text.trim().toIntOrNull() ?: return "Rok musi być liczbą"
    if (year < 1900 || year > currentYear + 1) return "Podaj rok z zakresu 1900–${currentYear + 1}"
    return null
}

fun validateVin(text: String): String? =
    if (text.isBlank() || text.trim().length == 17) null else "Numer VIN musi mieć 17 znaków"

fun validateOptionalPositiveInt(text: String): String? {
    if (text.isBlank()) return null
    val number = text.trim().toIntOrNull() ?: return "Podaj liczbę całkowitą"
    if (number <= 0) return "Wartość musi być większa od zera"
    return null
}

// refuelings, services and expenses can't be in the future
fun validateNotFutureDate(epochDay: Long, today: Long = today()): String? =
    if (epochDay > today) "Data nie może być z przyszłości" else null

// odometer can't go back, so a lower value is probably a typo
// previousMileage null = nothing to compare
fun isMileageLower(newMileage: Int, previousMileage: Int?): Boolean =
    previousMileage != null && newMileage < previousMileage
