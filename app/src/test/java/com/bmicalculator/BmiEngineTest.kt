package com.bmicalculator

import com.bmicalculator.domain.model.ActivityLevel
import com.bmicalculator.domain.model.BmiCategory
import com.bmicalculator.domain.model.Gender
import com.bmicalculator.engine.BmiEngine
import org.junit.Assert.*
import org.junit.Test

class BmiEngineTest {
    private val engine = BmiEngine()

    @Test
    fun bmi_normal_range() {
        val bmi = engine.calculateBmi(70.0, 170.0)
        assertEquals(BmiCategory.NORMAL, engine.category(bmi))
    }

    @Test
    fun bmr_male_positive() {
        assertTrue(engine.bmr(70.0, 170.0, 30, Gender.MALE) > 0)
    }

    @Test
    fun daily_calories_sedentary() {
        val bmr = engine.bmr(70.0, 170.0, 30, Gender.FEMALE)
        assertTrue(engine.dailyCalories(bmr, ActivityLevel.SEDENTARY) > bmr.toInt())
    }
}
