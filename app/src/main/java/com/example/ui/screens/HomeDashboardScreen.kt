package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.agronomy.MangoAgronomyEngine
import com.example.data.model.AppLanguage
import com.example.data.model.FarmerProfile
import com.example.localization.AppStrings
import com.example.ui.components.LanguagePillSelector
import com.example.ui.components.MangoBadge
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.viewmodel.WeatherUiState
import java.util.Calendar

@Composable
fun HomeDashboardScreen(
    profile: FarmerProfile?,
    language: AppLanguage,
    strings: AppStrings,
    isOnline: Boolean,
    pendingSyncCount: Int,
    weatherState: WeatherUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSyncNow: () -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenDisease: () -> Unit,
    onOpenFertilizer: () -> Unit,
    onOpenPesticide: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> strings.greetingMorning
        hour < 17 -> strings.greetingAfternoon
        else -> strings.greetingEvening
    }
    val farmerName = profile?.farmerName?.ifBlank { "Farmer" } ?: "Farmer"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            // Hero Header Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_orchard_hero),
                    contentDescription = strings.appName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xBB0F3B15),
                                    Color(0xE6185420)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MangoBadge(
                            text = strings.regionBadge,
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = Color(0xFF2B1B00)
                        )
                        LanguagePillSelector(
                            selectedLanguage = language,
                            onSelect = onSelectLanguage
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "$greeting, $farmerName",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (profile != null) {
                            "${profile.village}, ${profile.district} • ${profile.mangoVariety} (${profile.orchardAreaAcres} ac)"
                        } else {
                            strings.tagline
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        item {
            OfflineStatusBanner(
                isOnline = isOnline,
                pendingSyncCount = pendingSyncCount,
                strings = strings,
                onSyncNow = onSyncNow
            )
        }

        item {
            // Live Weather Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clickable { onOpenWeather() }
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    .testTag("dashboard_weather_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WbSunny,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.currentWeatherTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = onRefreshWeather,
                            modifier = Modifier.testTag("dashboard_refresh_weather")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = strings.refreshWeatherBtn)
                        }
                    }

                    when (weatherState) {
                        WeatherUiState.Loading -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            }
                        }

                        is WeatherUiState.Error -> {
                            Text(
                                text = weatherState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        is WeatherUiState.Success -> {
                            val w = weatherState.data
                            Text(
                                text = "${w.talukaName}, Nashik" + if (w.isFromCache) " (Cached)" else "",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                WeatherMiniMetric(Icons.Default.Thermostat, strings.tempLabel, "${w.currentTempC}°C")
                                WeatherMiniMetric(Icons.Default.WaterDrop, strings.humidityLabel, "${w.humidityPercent}%")
                                WeatherMiniMetric(Icons.Default.Umbrella, strings.rainProbLabel, "${w.rainProbabilityPercent}%")
                                WeatherMiniMetric(Icons.Default.Air, strings.windLabel, "${w.windSpeedKmh} km/h")
                            }

                            Spacer(Modifier.height(12.dp))
                            val alerts = MangoAgronomyEngine.evaluateMangoWeatherAlerts(w, language)
                            val topAlert = alerts.first()
                            Surface(
                                color = if (topAlert.isHighRisk) WarningAmberContainer else SuccessGreenContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WarningAmber,
                                        contentDescription = null,
                                        tint = if (topAlert.isHighRisk) WarningAmber else SuccessGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = topAlert.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (topAlert.isHighRisk) Color(0xFF5D2900) else Color(0xFF0A360D)
                                        )
                                        Text(
                                            text = topAlert.detail,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = strings.featuresTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }

        item {
            // 7 Feature Cards
            val cards = listOf(
                DashboardFeatureItem(
                    title = strings.cardDiseaseTitle,
                    desc = strings.cardDiseaseDesc,
                    icon = Icons.Default.CameraAlt,
                    accent = AlertRed,
                    accentContainer = AlertRedContainer,
                    badge = strings.requiresInternetLabel,
                    tag = "card_disease_detection",
                    onClick = onOpenDisease
                ),
                DashboardFeatureItem(
                    title = strings.cardFertilizerTitle,
                    desc = strings.cardFertilizerDesc,
                    icon = Icons.Default.Biotech,
                    accent = SuccessGreen,
                    accentContainer = SuccessGreenContainer,
                    badge = strings.availableOfflineLabel,
                    tag = "card_fertilizer",
                    onClick = onOpenFertilizer
                ),
                DashboardFeatureItem(
                    title = strings.cardPesticideTitle,
                    desc = strings.cardPesticideDesc,
                    icon = Icons.Default.Calculate,
                    accent = WarningAmber,
                    accentContainer = WarningAmberContainer,
                    badge = strings.availableOfflineLabel,
                    tag = "card_pesticide",
                    onClick = onOpenPesticide
                ),
                DashboardFeatureItem(
                    title = strings.cardWeatherTitle,
                    desc = strings.cardWeatherDesc,
                    icon = Icons.Default.WbSunny,
                    accent = Color(0xFF9A6700),
                    accentContainer = MaterialTheme.colorScheme.secondaryContainer,
                    badge = strings.requiresInternetLabel,
                    tag = "card_weather",
                    onClick = onOpenWeather
                ),
                DashboardFeatureItem(
                    title = strings.cardAssistantTitle,
                    desc = strings.cardAssistantDesc,
                    icon = Icons.Default.SmartToy,
                    accent = MaterialTheme.colorScheme.primary,
                    accentContainer = MaterialTheme.colorScheme.primaryContainer,
                    badge = strings.requiresInternetLabel,
                    tag = "card_ai_assistant",
                    onClick = onOpenAssistant
                ),
                DashboardFeatureItem(
                    title = strings.cardGuideTitle,
                    desc = strings.cardGuideDesc,
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    accent = Color(0xFF5D4037),
                    accentContainer = MaterialTheme.colorScheme.tertiaryContainer,
                    badge = strings.availableOfflineLabel,
                    tag = "card_mango_guide",
                    onClick = onOpenGuide
                ),
                DashboardFeatureItem(
                    title = strings.cardHistoryTitle,
                    desc = strings.cardHistoryDesc,
                    icon = Icons.Default.History,
                    accent = MaterialTheme.colorScheme.primary,
                    accentContainer = MaterialTheme.colorScheme.primaryContainer,
                    badge = strings.availableOfflineLabel,
                    tag = "card_farming_history",
                    onClick = onOpenHistory
                )
            )

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                cards.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            DashboardFeatureCard(
                                item = item,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

private data class DashboardFeatureItem(
    val title: String,
    val desc: String,
    val icon: ImageVector,
    val accent: Color,
    val accentContainer: Color,
    val badge: String,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
private fun DashboardFeatureCard(
    item: DashboardFeatureItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { item.onClick() }
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .testTag(item.tag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(item.accentContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = item.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.desc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            MangoBadge(
                text = item.badge,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WeatherMiniMetric(
    icon: ImageVector,
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
