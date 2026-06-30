package com.bmicalculator.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bmicalculator.domain.model.ActivityLevel
import com.bmicalculator.domain.model.BmiLog
import com.bmicalculator.domain.model.BmiResult
import com.bmicalculator.domain.model.Gender
import com.bmicalculator.domain.model.UserPreferences
import com.bmicalculator.domain.repository.BmiLogRepository
import com.bmicalculator.domain.repository.PreferencesRepository
import com.bmicalculator.engine.BmiEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CalculatorInput(
    val heightCm: String = "170",
    val weightKg: String = "70",
    val age: String = "30",
    val gender: Gender = Gender.MALE,
    val activityLevel: ActivityLevel = ActivityLevel.SEDENTARY
)

@HiltViewModel
class BmiViewModel @Inject constructor(
    private val bmiLogRepository: BmiLogRepository,
    private val preferencesRepository: PreferencesRepository,
    private val engine: BmiEngine
) : ViewModel() {

    val prefs = preferencesRepository.getUserPreferences()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val history = bmiLogRepository.observeLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _input = MutableStateFlow(CalculatorInput())
    val input: StateFlow<CalculatorInput> = _input

    private val _result = MutableStateFlow<BmiResult?>(null)
    val result: StateFlow<BmiResult?> = _result

    fun updateInput(transform: (CalculatorInput) -> CalculatorInput) {
        _input.value = transform(_input.value)
    }

    fun calculate(): BmiResult? {
        val i = _input.value
        val h = i.heightCm.toDoubleOrNull() ?: return null
        val w = i.weightKg.toDoubleOrNull() ?: return null
        val a = i.age.toIntOrNull() ?: return null
        if (h <= 0 || w <= 0 || a <= 0) return null
        val res = engine.compute(w, h, a, i.gender, i.activityLevel)
        _result.value = res
        return res
    }

    fun saveToHistory() {
        val i = _input.value
        val r = _result.value ?: return
        val h = i.heightCm.toDoubleOrNull() ?: return
        val w = i.weightKg.toDoubleOrNull() ?: return
        val a = i.age.toIntOrNull() ?: return
        viewModelScope.launch {
            bmiLogRepository.saveLog(BmiLog(
                heightCm = h, weightKg = w, age = a, gender = i.gender,
                activityLevel = i.activityLevel, bmi = r.bmi, category = r.category
            ))
        }
    }

    fun deleteLog(id: Long) = viewModelScope.launch { bmiLogRepository.deleteLog(id) }

    fun setAds(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.updatePreferences { it.copy(adsEnabled = enabled) }
    }
}
