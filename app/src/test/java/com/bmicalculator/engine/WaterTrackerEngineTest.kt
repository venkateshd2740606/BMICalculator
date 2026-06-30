package com.bmicalculator.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class BMICalculatorEngineTest {
    private val engine = BMICalculatorEngine()

    @Test
    fun progressPercent_capsAtOne() {
        assertEquals(1f, engine.progressPercent(3000, 2000))
    }

    @Test
    fun weekDates_hasSevenDays() {
        assertEquals(7, engine.weekDates().size)
    }
}
