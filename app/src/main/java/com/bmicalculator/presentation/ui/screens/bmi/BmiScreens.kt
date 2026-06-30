package com.bmicalculator.presentation.ui.screens.bmi

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bmicalculator.domain.model.ActivityLevel
import com.bmicalculator.domain.model.BmiLog
import com.bmicalculator.domain.model.Gender
import com.bmicalculator.presentation.viewmodel.BmiViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val tsFmt = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(onShowResults: () -> Unit, viewModel: BmiViewModel = hiltViewModel()) {
    val input by viewModel.input.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar({ Text("BMI Calculator") }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(input.heightCm, { viewModel.updateInput { i -> i.copy(heightCm = it) } },
                label = { Text("Height (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(input.weightKg, { viewModel.updateInput { i -> i.copy(weightKg = it) } },
                label = { Text("Weight (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(input.age, { viewModel.updateInput { i -> i.copy(age = it) } },
                label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth())
            Text("Gender", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Gender.entries.forEach { g ->
                    FilterChip(selected = input.gender == g, onClick = { viewModel.updateInput { i -> i.copy(gender = g) } },
                        label = { Text(g.name.lowercase().replaceFirstChar { c -> c.uppercase() }) })
                }
            }
            Text("Activity Level", style = MaterialTheme.typography.labelLarge)
            ActivityLevel.entries.forEach { level ->
                FilterChip(
                    selected = input.activityLevel == level,
                    onClick = { viewModel.updateInput { i -> i.copy(activityLevel = level) } },
                    label = { Text(level.label) },
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
            Button(onClick = {
                if (viewModel.calculate() != null) onShowResults()
            }, modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(onBack: () -> Unit, viewModel: BmiViewModel = hiltViewModel()) {
    val result by viewModel.result.collectAsStateWithLifecycle()
    if (result == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val r = result!!
    Scaffold(
        topBar = { TopAppBar(title = { Text("Results") }, navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ResultCard("BMI", "%.1f".format(r.bmi))
            ResultCard("Category", r.category.label)
            ResultCard("BMR (Mifflin-St Jeor)", "%.0f kcal/day".format(r.bmr))
            ResultCard("Daily Calories", "${r.dailyCalories} kcal")
            ResultCard("Ideal Weight Range", "%.1f – %.1f kg".format(r.idealWeightMinKg, r.idealWeightMaxKg))
            Button(onClick = { viewModel.saveToHistory(); onBack() }, modifier = Modifier.fillMaxWidth()) {
                Text("Save to History")
            }
        }
    }
}

@Composable
private fun ResultCard(label: String, value: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: BmiViewModel = hiltViewModel()) {
    val logs by viewModel.history.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar({ Text("History") }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(logs, key = { it.id }) { log -> HistoryCard(log) { viewModel.deleteLog(log.id) } }
            if (logs.isEmpty()) item { Text("No calculations saved yet.") }
        }
    }
}

@Composable
private fun HistoryCard(log: BmiLog, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("BMI %.1f · ${log.category.label}".format(log.bmi), fontWeight = FontWeight.Bold)
            Text("${log.weightKg} kg · ${log.heightCm} cm · age ${log.age}")
            Text(tsFmt.format(Date(log.timestamp)), style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onDelete) { Text("Delete") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BmiSettingsScreen(viewModel: BmiViewModel = hiltViewModel()) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar({ Text("Settings") }) }) { padding ->
        Row(Modifier.fillMaxWidth().padding(padding).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Ads", Modifier.weight(1f))
            Switch(checked = prefs.adsEnabled, onCheckedChange = { viewModel.setAds(it) })
        }
    }
}
