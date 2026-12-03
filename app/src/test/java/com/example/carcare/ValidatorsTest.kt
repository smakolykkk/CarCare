package com.example.carcare

import com.example.carcare.utils.isMileageLower
import com.example.carcare.utils.parseDecimal
import com.example.carcare.utils.validateMileage
import com.example.carcare.utils.validateNonNegativeNumber
import com.example.carcare.utils.validateNotFutureDate
import com.example.carcare.utils.validateOptionalMileage
import com.example.carcare.utils.validatePositiveNumber
import com.example.carcare.utils.validateRequired
import com.example.carcare.utils.validateVin
import com.example.carcare.utils.validateYear
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {

    @Test
    fun requiredField_rejectsEmptyAndBlankText() {
        assertNotNull(validateRequired(""))
        assertNotNull(validateRequired("   "))
        assertNull(validateRequired("Toyota"))
    }

    @Test
    fun mileage_mustBeNonNegativeInteger() {
        assertNull(validateMileage("0"))
        assertNull(validateMileage("125000"))
        assertNotNull(validateMileage(""))
        assertNotNull(validateMileage("-5"))
        assertNotNull(validateMileage("12.5"))
        assertNotNull(validateMileage("abc"))
    }

    @Test
    fun optionalMileage_acceptsEmptyText() {
        assertNull(validateOptionalMileage(""))
        assertNull(validateOptionalMileage("150000"))
        assertNotNull(validateOptionalMileage("-1"))
    }

    @Test
    fun fuelQuantity_mustBeGreaterThanZero() {
        assertNull(validatePositiveNumber("42,5"))
        assertNull(validatePositiveNumber("42.5"))
        assertNotNull(validatePositiveNumber("0"))
        assertNotNull(validatePositiveNumber("-3"))
        assertNotNull(validatePositiveNumber(""))
        assertNotNull(validatePositiveNumber("dużo"))
    }

    @Test
    fun price_cannotBeNegative() {
        assertNull(validateNonNegativeNumber("0"))
        assertNull(validateNonNegativeNumber("199,99"))
        assertNotNull(validateNonNegativeNumber("-0,01"))
        assertNotNull(validateNonNegativeNumber(""))
    }

    @Test
    fun year_mustBeInReasonableRange() {
        assertNull(validateYear("2015", currentYear = 2025))
        assertNull(validateYear("2026", currentYear = 2025))
        assertNotNull(validateYear("1850", currentYear = 2025))
        assertNotNull(validateYear("2030", currentYear = 2025))
        assertNotNull(validateYear("", currentYear = 2025))
    }

    @Test
    fun vin_isOptionalButMustHave17Characters() {
        assertNull(validateVin(""))
        assertNull(validateVin("WVWZZZ1JZXW000001"))
        assertNotNull(validateVin("WVW123"))
    }

    @Test
    fun date_cannotBeInTheFuture() {
        assertNull(validateNotFutureDate(epochDay = 100, today = 100))
        assertNull(validateNotFutureDate(epochDay = 99, today = 100))
        assertNotNull(validateNotFutureDate(epochDay = 101, today = 100))
    }

    @Test
    fun parseDecimal_acceptsCommaAndDot() {
        assertEquals(6.49, parseDecimal("6,49")!!, 0.001)
        assertEquals(6.49, parseDecimal(" 6.49 ")!!, 0.001)
        assertNull(parseDecimal("6,4,9"))
    }

    @Test
    fun mileage_lowerThanPreviousIsReported() {
        assertTrue(isMileageLower(newMileage = 99_000, previousMileage = 100_000))
        assertFalse(isMileageLower(newMileage = 100_000, previousMileage = 100_000))
        assertFalse(isMileageLower(newMileage = 100_500, previousMileage = 100_000))
        // nothing saved before
        assertFalse(isMileageLower(newMileage = 5_000, previousMileage = null))
    }
}
