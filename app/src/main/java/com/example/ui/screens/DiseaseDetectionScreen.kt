package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.localization.AppStrings
import com.example.ui.components.MangoBadge
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.viewmodel.DiseaseUiState
import com.example.util.ImageUtils

@Composable
fun DiseaseDetectionScreen(
    strings: AppStrings,
    isOnline: Boolean,
    pendingSyncCount: Int,
    diseaseState: DiseaseUiState,
    reportSaved: Boolean,
    onSyncNow: () -> Unit,
    onAnalyze: (Bitmap, String, String?) -> Unit,
    onSaveReport: (String) -> Unit,
    onReset: () -> Unit
) {
    val context = LocalContext.current
    val plantParts = listOf("Leaf", "Fruit", "Flower", "Branch")
    var selectedPart by remember { mutableStateOf("Leaf") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var persistedUriString by remember { mutableStateOf<String?>(null) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var permissionMessage by remember { mutableStateOf<String?>(null) }

    fun handleImageUri(uri: Uri) {
        selectedUri = uri
        selectedBitmap = ImageUtils.decodeScaledBitmap(context, uri, maxDim = 1024)
        persistedUriString = ImageUtils.persistUriToInternalFile(context, uri)
        permissionMessage = null
        onReset()
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraUri != null) {
            handleImageUri(cameraUri!!)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = ImageUtils.createTempCaptureUri(context)
            cameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            permissionMessage = strings.cameraPermissionDenied
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            handleImageUri(uri)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.diseaseScreenTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            MangoBadge(
                text = strings.requiresInternetLabel,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        item {
            OfflineStatusBanner(
                isOnline = isOnline,
                pendingSyncCount = pendingSyncCount,
                strings = strings,
                onSyncNow = onSyncNow
            )
        }

        if (!isOnline) {
            item {
                Surface(
                    color = WarningAmberContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.offlineAiBlockedMsg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF5D2900),
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        item {
            // Image Capture / Preview Box
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedUri != null) {
                            Image(
                                painter = rememberAsyncImagePainter(selectedUri),
                                contentDescription = "Selected mango sample",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_disease_banner),
                                contentDescription = strings.diseaseScreenTitle,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = strings.plantPartLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        plantParts.forEach { part ->
                            FilterChip(
                                selected = selectedPart == part,
                                onClick = { selectedPart = part },
                                label = { Text(part) },
                                modifier = Modifier.testTag("part_chip_$part")
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                val hasCam = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasCam) {
                                    val uri = ImageUtils.createTempCaptureUri(context)
                                    cameraUri = uri
                                    takePictureLauncher.launch(uri)
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("camera_capture_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.capturePhotoBtn)
                        }

                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("gallery_pick_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.uploadGalleryBtn)
                        }
                    }

                    if (permissionMessage != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = permissionMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AlertRed
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val bmp = selectedBitmap
                            if (bmp != null) {
                                onAnalyze(bmp, selectedPart, persistedUriString)
                            }
                        },
                        enabled = selectedBitmap != null && isOnline && diseaseState !is DiseaseUiState.Analyzing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("analyze_disease_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Science, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.analyzeImageBtn, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }

        when (diseaseState) {
            DiseaseUiState.Idle -> Unit
            DiseaseUiState.Analyzing -> {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = strings.analyzingMsg,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            is DiseaseUiState.Error -> {
                item {
                    Surface(
                        color = AlertRedContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = diseaseState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = AlertRed,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            is DiseaseUiState.Result -> {
                val res = diseaseState.result
                val isUncertain = !res.isMangoRelated ||
                    res.confidenceLevel.equals("LOW", ignoreCase = true) ||
                    res.confidencePercent < 60

                if (isUncertain) {
                    item {
                        Surface(
                            color = WarningAmberContainer,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, WarningAmber, RoundedCornerShape(18.dp))
                        ) {
                            Row(modifier = Modifier.padding(16.dp)) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = WarningAmber
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = strings.uncertainWarningTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF5D2900)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = strings.uncertainWarningBody,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF5D2900)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = res.detectedCondition,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                MangoBadge(
                                    text = "${strings.confidenceLabel}: ${res.confidencePercent}% (${res.confidenceLevel})",
                                    containerColor = if (isUncertain) WarningAmberContainer else SuccessGreenContainer,
                                    contentColor = if (isUncertain) WarningAmber else SuccessGreen
                                )
                            }

                            if (res.description.isNotBlank()) {
                                ReportBulletSection(strings.descriptionLabel, listOf(res.description))
                            }
                            if (res.symptoms.isNotEmpty()) {
                                ReportBulletSection(strings.symptomsLabel, res.symptoms)
                            }
                            if (res.possibleCauses.isNotEmpty()) {
                                ReportBulletSection(strings.causesLabel, res.possibleCauses)
                            }
                            if (res.preventionMethods.isNotEmpty()) {
                                ReportBulletSection(strings.preventionLabel, res.preventionMethods)
                            }
                            if (res.recommendedTreatments.isNotEmpty()) {
                                ReportBulletSection(strings.treatmentLabel, res.recommendedTreatments)
                            }
                            if (res.farmingPrecautions.isNotEmpty()) {
                                ReportBulletSection(strings.precautionsLabel, res.farmingPrecautions)
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(12.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = strings.expertDisclaimer,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Button(
                                onClick = { onSaveReport(selectedPart) },
                                enabled = !reportSaved,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("save_disease_report_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (reportSaved) SuccessGreen else MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(
                                    imageVector = if (reportSaved) Icons.Default.CheckCircle else Icons.Default.BookmarkAdded,
                                    contentDescription = null
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (reportSaved) strings.reportSavedMsg else strings.saveReportBtn)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportBulletSection(title: String, items: List<String>) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        items.forEach { bullet ->
            Text(
                text = if (items.size == 1) bullet else "• $bullet",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
}
