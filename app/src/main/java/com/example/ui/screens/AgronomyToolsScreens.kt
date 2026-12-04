package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.agronomy.FertilizerRecommendationOutput
import com.example.data.agronomy.MangoAgronomyEngine
import com.example.data.agronomy.MangoPesticideProduct
import com.example.data.agronomy.PesticideCalculationOutput
import com.example.data.model.AppLanguage
import com.example.data.model.FarmerProfile
import com.example.localization.AppStrings
import com.example.ui.components.MangoBadge
import com.example.ui.components.MangoInfoCard
import com.example.ui.components.MangoSubScreenTopBar
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.viewmodel.WeatherUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FertilizerScreen(
    profile: FarmerProfile?,
    language: AppLanguage,
    strings: AppStrings,
    isOnline: Boolean,
    onBack: () -> Unit,
    onSavePlan: (
        ageYears: Long,
        variety: String,
        soilType: String,
        soilPh: Double?,
        areaAcres: Double,
        growthStage: String,
        soilTestSummary: String?,
        output: FertilizerRecommendationOutput
    ) -> Unit
) {
    BackHandler(onBack = onBack)

    var ageText by remember(profile) { mutableStateOf((profile?.orchardAgeYears ?: 6L).toString()) }
    var areaText by remember(profile) { mutableStateOf((profile?.orchardAreaAcres ?: 2.0).toString()) }
    var variety by remember(profile) { mutableStateOf(profile?.mangoVariety?.ifBlank { "Kesar" } ?: "Kesar") }
    var soilType by remember { mutableStateOf(MangoAgronomyEngine.soilTypes.first()) }
    var phText by remember { mutableStateOf("") }
    var growthStage by remember { mutableStateOf("Post-harvest") }
    var soilTest by remember { mutableStateOf(MangoAgronomyEngine.soilTestOptions.first()) }

    var varietyMenu by remember { mutableStateOf(false) }
    var soilMenu by remember { mutableStateOf(false) }
    var stageMenu by remember { mutableStateOf(false) }
    var testMenu by remember { mutableStateOf(false) }

    var errorText by remember { mutableStateOf<String?>(null) }
    var output by remember { mutableStateOf<FertilizerRecommendationOutput?>(null) }
    var saved by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            MangoSubScreenTopBar(
                title = strings.fertilizerScreenTitle,
                onBack = onBack,
                isOnline = isOnline,
                strings = strings
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                MangoBadge(
                    text = strings.availableOfflineLabel,
                    containerColor = SuccessGreenContainer,
                    contentColor = SuccessGreen
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it },
                        label = { Text(strings.orchardAgeLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fert_age_input")
                    )
                    OutlinedTextField(
                        value = areaText,
                        onValueChange = { areaText = it },
                        label = { Text(strings.orchardAreaLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fert_area_input")
                    )
                }
            }

            item {
                SimpleDropdownField(
                    label = strings.mangoVarietyLabel,
                    selected = variety,
                    options = MangoAgronomyEngine.mangoVarieties,
                    expanded = varietyMenu,
                    onExpandedChange = { varietyMenu = it },
                    onSelect = { variety = it },
                    tag = "fert_variety_dropdown"
                )
            }

            item {
                SimpleDropdownField(
                    label = strings.soilTypeLabel,
                    selected = soilType,
                    options = MangoAgronomyEngine.soilTypes,
                    expanded = soilMenu,
                    onExpandedChange = { soilMenu = it },
                    onSelect = { soilType = it },
                    tag = "fert_soil_dropdown"
                )
            }

            item {
                SimpleDropdownField(
                    label = strings.growthStageLabel,
                    selected = growthStage,
                    options = MangoAgronomyEngine.growthStages,
                    expanded = stageMenu,
                    onExpandedChange = { stageMenu = it },
                    onSelect = { growthStage = it },
                    tag = "fert_stage_dropdown"
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = phText,
                        onValueChange = { phText = it },
                        label = { Text(strings.soilPhLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fert_ph_input")
                    )
                    Column(modifier = Modifier.weight(1.3f)) {
                        SimpleDropdownField(
                            label = strings.soilTestLabel,
                            selected = soilTest,
                            options = MangoAgronomyEngine.soilTestOptions,
                            expanded = testMenu,
                            onExpandedChange = { testMenu = it },
                            onSelect = { soilTest = it },
                            tag = "fert_test_dropdown"
                        )
                    }
                }
            }

            if (errorText != null) {
                item {
                    Surface(
                        color = AlertRedContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(errorText!!, color = AlertRed, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val age = ageText.toLongOrNull()
                        val area = areaText.toDoubleOrNull()
                        val ph = phText.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                        if (age == null || age !in 0L..150L || area == null || area !in 0.1..5000.0) {
                            errorText = strings.validationRequiredField
                        } else if (phText.isNotBlank() && (ph == null || ph !in 3.0..10.5)) {
                            errorText = "Soil pH must be between 3.0 and 10.5."
                        } else {
                            errorText = null
                            saved = false
                            output = MangoAgronomyEngine.calculateFertilizerPlan(
                                orchardAgeYears = age,
                                variety = variety,
                                soilType = soilType,
                                soilPh = ph,
                                orchardAreaAcres = area,
                                growthStage = growthStage,
                                soilTestStatus = soilTest,
                                language = language
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("generate_fertilizer_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Science, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.generatePlanBtn)
                }
            }

            output?.let { plan ->
                item { MangoInfoCard(strings.nutrientsReqLabel, plan.nutrientSummary) }
                item { MangoInfoCard(strings.fertilizerOptionsLabel, plan.fertilizerOptions) }
                item { MangoInfoCard(strings.timingLabel, plan.applicationTiming) }
                item { MangoInfoCard(strings.methodLabel, plan.applicationMethod) }
                item {
                    MangoInfoCard(
                        strings.precautionsLabel,
                        plan.precautions,
                        containerColor = WarningAmberContainer
                    )
                }
                item {
                    Button(
                        onClick = {
                            val age = ageText.toLongOrNull() ?: 5L
                            val area = areaText.toDoubleOrNull() ?: 2.0
                            val ph = phText.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                            onSavePlan(
                                age,
                                variety,
                                soilType,
                                ph,
                                area,
                                growthStage,
                                soilTest.takeIf { it != "Not Tested" },
                                plan
                            )
                            saved = true
                        },
                        enabled = !saved,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_fertilizer_plan_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.BookmarkAdded, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (saved) "Saved!" else strings.savePlanBtn)
                    }
                }
            }
        }
    }
}

@Composable
fun PesticideCalculatorScreen(
    language: AppLanguage,
    strings: AppStrings,
    isOnline: Boolean,
    onBack: () -> Unit,
    onSaveCalculation: (
        product: MangoPesticideProduct,
        dosage: Double,
        isTankMode: Boolean,
        inputQty: Double,
        output: PesticideCalculationOutput
    ) -> Unit
) {
    BackHandler(onBack = onBack)

    val products = MangoAgronomyEngine.verifiedPesticideProducts
    var selectedProduct by remember { mutableStateOf(products.first()) }
    var productExpanded by remember { mutableStateOf(false) }
    var dosageText by remember(selectedProduct) { mutableStateOf(selectedProduct.labelDosage.toString()) }
    var isTankMode by remember { mutableStateOf(true) }
    var quantityText by remember { mutableStateOf("200") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var output by remember { mutableStateOf<PesticideCalculationOutput?>(null) }
    var saved by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            MangoSubScreenTopBar(
                title = strings.pesticideScreenTitle,
                onBack = onBack,
                isOnline = isOnline,
                strings = strings
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                MangoBadge(
                    text = strings.availableOfflineLabel,
                    containerColor = SuccessGreenContainer,
                    contentColor = SuccessGreen
                )
            }

            item {
                SimpleDropdownField(
                    label = strings.productLabel,
                    selected = "${selectedProduct.productName} (${selectedProduct.pestName(language)})",
                    options = products.map { "${it.productName} (${it.pestName(language)})" },
                    expanded = productExpanded,
                    onExpandedChange = { productExpanded = it },
                    onSelect = { chosen ->
                        val match = products.firstOrNull { "${it.productName} (${it.pestName(language)})" == chosen }
                        if (match != null) {
                            selectedProduct = match
                            output = null
                        }
                    },
                    tag = "pest_product_dropdown"
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = dosageText,
                        onValueChange = { dosageText = it },
                        label = { Text("${strings.labelDosageLabel} (${selectedProduct.dosageUnit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pest_dosage_input")
                    )
                    OutlinedTextField(
                        value = selectedProduct.dosageUnit,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.dosageUnitLabel) },
                        modifier = Modifier.weight(0.6f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = isTankMode,
                        onClick = {
                            isTankMode = true
                            quantityText = "200"
                        },
                        label = { Text(strings.inputModeTank) },
                        modifier = Modifier.testTag("mode_tank_chip")
                    )
                    FilterChip(
                        selected = !isTankMode,
                        onClick = {
                            isTankMode = false
                            quantityText = "2.0"
                        },
                        label = { Text(strings.inputModeArea) },
                        modifier = Modifier.testTag("mode_area_chip")
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    label = {
                        Text(if (isTankMode) strings.tankWaterLitersLabel else strings.orchardAcresInputLabel)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pest_quantity_input")
                )
            }

            if (errorText != null) {
                item {
                    Surface(
                        color = AlertRedContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(errorText!!, color = AlertRed, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val dosage = dosageText.toDoubleOrNull()
                        val qty = quantityText.toDoubleOrNull()
                        if (dosage == null || dosage !in 0.01..5000.0 || qty == null || qty !in 0.1..10000.0) {
                            errorText = strings.validationRequiredField
                        } else {
                            errorText = null
                            saved = false
                            output = MangoAgronomyEngine.calculatePesticideDosage(
                                product = selectedProduct,
                                customDosage = dosage,
                                isTankMode = isTankMode,
                                inputQuantity = qty,
                                language = language
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("calculate_pesticide_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.calculateBtn)
                }
            }

            output?.let { calc ->
                if (calc.dosageWarning != null) {
                    item {
                        Surface(
                            color = WarningAmberContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp)) {
                                Icon(Icons.Default.WarningAmber, contentDescription = null, tint = WarningAmber)
                                Spacer(Modifier.width(8.dp))
                                Text(calc.dosageWarning, color = Color(0xFF5D2900))
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = strings.requiredPesticideLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${calc.requiredPesticideAmount} ${calc.requiredPesticideUnit}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = strings.requiredWaterLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${calc.requiredWaterLiters} L",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                item { MangoInfoCard(strings.calculationExpLabel, calc.explanation) }
                item { MangoInfoCard(strings.precautionsLabel, calc.precautions, containerColor = WarningAmberContainer) }
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(strings.ppeLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(calc.ppe, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            val dosage = dosageText.toDoubleOrNull() ?: selectedProduct.labelDosage
                            val qty = quantityText.toDoubleOrNull() ?: 100.0
                            onSaveCalculation(selectedProduct, dosage, isTankMode, qty, calc)
                            saved = true
                        },
                        enabled = !saved,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_pesticide_calc_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.BookmarkAdded, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (saved) "Saved!" else strings.saveCalcBtn)
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherAdvisoryScreen(
    language: AppLanguage,
    strings: AppStrings,
    selectedTaluka: String,
    isOnline: Boolean,
    weatherState: WeatherUiState,
    onSelectTaluka: (String) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var talukaExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            MangoSubScreenTopBar(
                title = strings.weatherScreenTitle,
                onBack = onBack,
                isOnline = isOnline,
                strings = strings
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        SimpleDropdownField(
                            label = strings.selectTalukaLabel,
                            selected = MangoAgronomyEngine.nashikTalukas.firstOrNull { it.nameEn == selectedTaluka }
                                ?.displayName(language) ?: selectedTaluka,
                            options = MangoAgronomyEngine.nashikTalukas.map { it.displayName(language) },
                            expanded = talukaExpanded,
                            onExpandedChange = { talukaExpanded = it },
                            onSelect = { display ->
                                val chosen = MangoAgronomyEngine.nashikTalukas.firstOrNull {
                                    it.displayName(language) == display
                                }
                                if (chosen != null) onSelectTaluka(chosen.nameEn)
                            },
                            tag = "weather_taluka_dropdown"
                        )
                    }
                    OutlinedButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("weather_refresh_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = strings.refreshWeatherBtn)
                    }
                }
            }

            when (weatherState) {
                WeatherUiState.Loading -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is WeatherUiState.Error -> {
                    item {
                        Surface(
                            color = AlertRedContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(weatherState.message, color = AlertRed, modifier = Modifier.padding(16.dp))
                        }
                    }
                }

                is WeatherUiState.Success -> {
                    val w = weatherState.data
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "${w.talukaName}, Nashik" + if (w.isFromCache) " (Offline Cache)" else "",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    WeatherStatCol(Icons.Default.Thermostat, strings.tempLabel, "${w.currentTempC}°C")
                                    WeatherStatCol(Icons.Default.WaterDrop, strings.humidityLabel, "${w.humidityPercent}%")
                                    WeatherStatCol(Icons.Default.Umbrella, strings.rainProbLabel, "${w.rainProbabilityPercent}%")
                                    WeatherStatCol(Icons.Default.Air, strings.windLabel, "${w.windSpeedKmh} km/h")
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = strings.mangoGuidanceTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val alerts = MangoAgronomyEngine.evaluateMangoWeatherAlerts(w, language)
                    items(alerts) { alert ->
                        MangoInfoCard(
                            title = alert.title,
                            body = alert.detail,
                            containerColor = if (alert.isHighRisk) WarningAmberContainer else SuccessGreenContainer
                        )
                    }

                    item {
                        Text(
                            text = strings.fiveDayForecastTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(w.dailyForecast) { day ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(day.dateLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text("${day.tempMinC}° / ${day.tempMaxC}°C", style = MaterialTheme.typography.bodyLarge)
                                Text("Rain ${day.rainProbPercent}%", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.weatherDisclaimer,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherStatCol(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleDropdownField(
    label: String,
    selected: String,
    options: List<String>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (String) -> Unit,
    tag: String
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .testTag(tag)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        onExpandedChange(false)
                    }
                )
            }
        }
    }
}
