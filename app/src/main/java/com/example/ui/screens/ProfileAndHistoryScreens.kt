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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.DiseaseReport
import com.example.data.model.FarmerProfile
import com.example.data.model.FarmingNote
import com.example.data.model.FertilizerPlan
import com.example.data.model.PesticideCalc
import com.example.localization.AppStrings
import com.example.ui.components.LanguagePillSelector
import com.example.ui.components.MangoBadge
import com.example.ui.components.MangoSubScreenTopBar
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.theme.AlertRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    profile: FarmerProfile?,
    username: String,
    language: AppLanguage,
    strings: AppStrings,
    isOnline: Boolean,
    reportsCount: Int,
    plansCount: Int,
    calcsCount: Int,
    notesCount: Int,
    onSelectLanguage: (AppLanguage) -> Unit,
    onEditProfile: () -> Unit,
    onOpenHistory: () -> Unit,
    onSignOut: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.profileScreenTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            OfflineStatusBanner(
                isOnline = isOnline,
                pendingSyncCount = 0,
                strings = strings,
                onSyncNow = {}
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = profile?.farmerName?.ifBlank { "Mango Farmer" } ?: "Mango Farmer",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                val handle = username.ifBlank { profile?.username.orEmpty() }
                                if (handle.isNotBlank()) {
                                    Text(
                                        text = "@$handle",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onEditProfile,
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = strings.editProfileBtn)
                        }
                    }

                    if (profile != null) {
                        ProfileRow(strings.villageLabel, "${profile.village}, ${profile.district}")
                        if (profile.mobileNumber.isNotBlank()) {
                            ProfileRow(strings.mobileLabel, profile.mobileNumber)
                        }
                        ProfileRow(strings.mangoVarietyLabel, profile.mangoVariety)
                        ProfileRow(strings.orchardAreaLabel, "${profile.orchardAreaAcres} acres")
                        ProfileRow(strings.orchardAgeLabel, "${profile.orchardAgeYears} yrs")
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.preferredLanguageLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LanguagePillSelector(
                        selectedLanguage = language,
                        onSelect = onSelectLanguage
                    )
                }
            }
        }

        item {
            Button(
                onClick = onOpenHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("open_history_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.History, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("${strings.historyTitle} (${reportsCount + plansCount + calcsCount + notesCount})")
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.signOutBtn)
            }
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label.replace("*", "").trim(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun HistoryScreen(
    strings: AppStrings,
    isOnline: Boolean,
    reports: List<DiseaseReport>,
    plans: List<FertilizerPlan>,
    calcs: List<PesticideCalc>,
    notes: List<FarmingNote>,
    onDeleteReport: (String) -> Unit,
    onDeletePlan: (String) -> Unit,
    onDeleteCalc: (String) -> Unit,
    onSaveNote: (String, String, String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var showNoteDialog by remember { mutableStateOf(false) }

    val tabs = listOf(
        strings.tabDiseaseHistory,
        strings.tabFertilizerHistory,
        strings.tabPesticideHistory,
        strings.tabNotesHistory
    )

    Scaffold(
        topBar = {
            MangoSubScreenTopBar(
                title = strings.historyTitle,
                onBack = onBack,
                isOnline = isOnline,
                strings = strings
            )
        },
        floatingActionButton = {
            if (selectedTab == 3) {
                FloatingActionButton(
                    onClick = { showNoteDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("add_note_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = strings.addNoteBtn, tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, maxLines = 1) },
                        modifier = Modifier.testTag("history_tab_$idx")
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        if (reports.isEmpty()) {
                            item { EmptyHistoryCard(strings.emptyHistoryMsg) }
                        } else {
                            items(reports, key = { it.id }) { report ->
                                HistoryItemCard(
                                    title = report.detectedDisease,
                                    subtitle = "${report.plantPart} • ${(report.confidence * 100).toInt()}% • ${formatDate(report.createdAtMillis)}",
                                    body = report.description,
                                    badgeText = if (report.uncertain) "Uncertain" else "Saved",
                                    isWarning = report.uncertain,
                                    onDelete = { onDeleteReport(report.id) }
                                )
                            }
                        }
                    }

                    1 -> {
                        if (plans.isEmpty()) {
                            item { EmptyHistoryCard(strings.emptyHistoryMsg) }
                        } else {
                            items(plans, key = { it.id }) { plan ->
                                HistoryItemCard(
                                    title = "${plan.variety} (${plan.growthStage})",
                                    subtitle = "${plan.orchardAgeYears} yrs • ${plan.orchardAreaAcres} ac • ${formatDate(plan.createdAtMillis)}",
                                    body = plan.fertilizerOptions,
                                    badgeText = plan.soilType,
                                    isWarning = false,
                                    onDelete = { onDeletePlan(plan.id) }
                                )
                            }
                        }
                    }

                    2 -> {
                        if (calcs.isEmpty()) {
                            item { EmptyHistoryCard(strings.emptyHistoryMsg) }
                        } else {
                            items(calcs, key = { it.id }) { calc ->
                                HistoryItemCard(
                                    title = calc.productName,
                                    subtitle = "${calc.targetPestOrDisease} • ${formatDate(calc.createdAtMillis)}",
                                    body = calc.explanation,
                                    badgeText = "${calc.requiredPesticideAmount} ${calc.requiredPesticideUnit}",
                                    isWarning = false,
                                    onDelete = { onDeleteCalc(calc.id) }
                                )
                            }
                        }
                    }

                    else -> {
                        item {
                            OutlinedButton(
                                onClick = { showNoteDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_note_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(strings.addNoteBtn)
                            }
                        }
                        if (notes.isEmpty()) {
                            item { EmptyHistoryCard(strings.emptyHistoryMsg) }
                        } else {
                            items(notes, key = { it.id }) { note ->
                                HistoryItemCard(
                                    title = note.title,
                                    subtitle = "${note.category} • ${formatDate(note.createdAtMillis)}",
                                    body = note.content,
                                    badgeText = note.category,
                                    isWarning = false,
                                    onDelete = { onDeleteNote(note.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        AddNoteDialog(
            strings = strings,
            onDismiss = { showNoteDialog = false },
            onSave = { title, content, category ->
                onSaveNote(title, content, category)
                showNoteDialog = false
            }
        )
    }
}

@Composable
private fun EmptyHistoryCard(message: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp)
        )
    }
}

@Composable
private fun HistoryItemCard(
    title: String,
    subtitle: String,
    body: String,
    badgeText: String,
    isWarning: Boolean,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertRed)
                }
            }
            MangoBadge(
                text = badgeText,
                containerColor = if (isWarning) WarningAmberContainer else SuccessGreenContainer,
                contentColor = if (isWarning) WarningAmber else SuccessGreen
            )
            if (body.isNotBlank()) {
                Text(body, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun AddNoteDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Orchard") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addNoteBtn) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.noteTitleLabel) },
                    singleLine = true,
                    modifier = Modifier.testTag("note_title_input")
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(strings.noteCategoryLabel) },
                    singleLine = true,
                    modifier = Modifier.testTag("note_category_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(strings.noteContentLabel) },
                    minLines = 3,
                    modifier = Modifier.testTag("note_content_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && content.isNotBlank()) {
                        onSave(title, content, category.ifBlank { "Orchard" })
                    }
                },
                enabled = title.isNotBlank() && content.isNotBlank(),
                modifier = Modifier.testTag("save_note_dialog_button")
            ) {
                Text(strings.continueBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.closeBtn)
            }
        }
    )
}

private fun formatDate(millis: Long): String {
    if (millis <= 0L) return "Just now"
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
}
