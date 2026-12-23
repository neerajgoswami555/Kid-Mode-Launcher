package com.soft.kidmodelauncher.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinHasherTest {
    @Test
    fun acceptsOnlyTheSamePin() {
        val stored = PinHasher.hash("4821")
        assertTrue(PinHasher.verify("4821", stored))
        assertFalse(PinHasher.verify("4822", stored))
        assertFalse(PinHasher.verify("", stored))
    }

    @Test
    fun storedValueHidesThePinAndIsDifferentEachTime() {
        val stored = PinHasher.hash("4821")
        assertFalse(stored.contains("4821"))
        assertNotEquals(stored, PinHasher.hash("4821"))
    }

    @Test
    fun pinMustBeFourDigits() {
        assertTrue(PinHasher.isValidPin("0000"))
        assertFalse(PinHasher.isValidPin("123"))
        assertFalse(PinHasher.isValidPin("12345"))
        assertFalse(PinHasher.isValidPin("12a4"))
    }

    @Test
    fun damagedStoredValueIsRejected() {
        assertFalse(PinHasher.verify("4821", "broken"))
    }
}
