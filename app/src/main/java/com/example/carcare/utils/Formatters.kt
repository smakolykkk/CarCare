package com.example.carcare.utils

import java.util.Locale

private val polish: Locale = Locale.forLanguageTag("pl-PL")

fun formatMoney(amount: Double): String = String.format(polish, "%.2f zł", amount)

fun formatDecimal(value: Double, decimals: Int = 1): String =
    String.format(polish, "%.${decimals}f", value)

fun formatMileage(mileage: Int): String = String.format(polish, "%,d km", mileage)

fun formatConsumption(consumption: Double?): String =
    if (consumption == null) "Brak danych" else "${formatDecimal(consumption)} l/100 km"

// accepts 6,5 and 6.5
fun parseDecimal(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()

// value shown in the field when editing
fun decimalToText(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else value.toString().replace('.', ',')
