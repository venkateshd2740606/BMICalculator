package com.bmicalculator.domain.model

enum class AppTheme(val displayName: String) {
    SYSTEM("System"), LIGHT("Light"), DARK("Dark")
}

enum class Gender { MALE, FEMALE }

enum class BmiCategory(val label: String) {
    UNDERWEIGHT("Underweight"),
    NORMAL("Normal"),
    OVERWEIGHT("Overweight"),
    OBESE("Obese")
}

enum class ActivityLevel(val label: String, val multiplier: Double) {
    SEDENTARY("Sedentary", 1.2),
    LIGHT("Light", 1.375),
    MODERATE("Moderate", 1.55),
    ACTIVE("Active", 1.725)
}

data class UserPreferences(
    val appTheme: AppTheme = AppTheme.SYSTEM,
    val adsEnabled: Boolean = true,
    val consentGiven: Boolean = true,
    val analyticsEnabled: Boolean = true,
    val personalizedAds: Boolean = false,
    val language: String = "system"
)

data class BmiResult(
    val bmi: Double,
    val category: BmiCategory,
    val bmr: Double,
    val dailyCalories: Int,
    val idealWeightMinKg: Double,
    val idealWeightMaxKg: Double
)

data class BmiLog(
    val id: Long = 0,
    val heightCm: Double,
    val weightKg: Double,
    val age: Int,
    val gender: Gender,
    val activityLevel: ActivityLevel,
    val bmi: Double,
    val category: BmiCategory,
    val timestamp: Long = System.currentTimeMillis()
)
