package com.bmicalculator.engine

import com.bmicalculator.domain.model.ActivityLevel
import com.bmicalculator.domain.model.BmiCategory
import com.bmicalculator.domain.model.BmiResult
import com.bmicalculator.domain.model.Gender
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow

@Singleton
class BmiEngine @Inject constructor() {

    fun calculateBmi(weightKg: Double, heightCm: Double): Double {
        if (heightCm <= 0) return 0.0
        val heightM = heightCm / 100.0
        return weightKg / heightM.pow(2)
    }

    fun category(bmi: Double): BmiCategory = when {
        bmi < 18.5 -> BmiCategory.UNDERWEIGHT
        bmi < 25.0 -> BmiCategory.NORMAL
        bmi < 30.0 -> BmiCategory.OVERWEIGHT
        else -> BmiCategory.OBESE
    }

    /** Mifflin-St Jeor BMR */
    fun bmr(weightKg: Double, heightCm: Double, age: Int, gender: Gender): Double {
        val base = 10 * weightKg + 6.25 * heightCm - 5 * age
        return when (gender) {
            Gender.MALE -> base + 5
            Gender.FEMALE -> base - 161
        }
    }

    fun dailyCalories(bmr: Double, level: ActivityLevel): Int =
        (bmr * level.multiplier).toInt()

    /** Ideal weight range (BMI 18.5–24.9) for height */
    fun idealWeightRange(heightCm: Double): Pair<Double, Double> {
        val h = heightCm / 100.0
        return 18.5 * h.pow(2) to 24.9 * h.pow(2)
    }

    fun compute(weightKg: Double, heightCm: Double, age: Int, gender: Gender, activity: ActivityLevel): BmiResult {
        val bmi = calculateBmi(weightKg, heightCm)
        val bmrVal = bmr(weightKg, heightCm, age, gender)
        val (minW, maxW) = idealWeightRange(heightCm)
        return BmiResult(
            bmi = bmi,
            category = category(bmi),
            bmr = bmrVal,
            dailyCalories = dailyCalories(bmrVal, activity),
            idealWeightMinKg = minW,
            idealWeightMaxKg = maxW
        )
    }
}
