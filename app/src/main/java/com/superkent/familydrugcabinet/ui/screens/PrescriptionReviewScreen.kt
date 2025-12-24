package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.ui.components.GlassScaffold
import com.superkent.familydrugcabinet.ui.theme.LocalBottomBarPadding
import com.superkent.familydrugcabinet.ocr.PrescriptionParser.ParsedPrescription
import com.superkent.familydrugcabinet.ocr.PrescriptionParser.ParsedMedication

/**
 * Prescription Review Screen
 * Shows parsed prescription data and allows user to edit/confirm before saving
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrescriptionReviewScreen(
    prescription: ParsedPrescription,
    onBackClick: () -> Unit,
    onRetakeClick: () -> Unit,
    onSaveAll: (List<ParsedMedication>) -> Unit,
    onAddMedicine: () -> Unit
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    // Mutable list for editing
    var medications by remember { mutableStateOf(prescription.medications) }
    var showDeleteDialog by remember { mutableStateOf<Int?>(null) }
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    
    // Calculate overall confidence
    val averageConfidence = if (medications.isNotEmpty()) {
        (medications.map { it.confidence }.average() * 100).toInt()
    } else 0
    
    val bottomPadding = LocalBottomBarPadding.current
    
    GlassScaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        stringResource(R.string.review_title),
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.scanner_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // Confidence Banner
            item {
                ConfidenceBanner(
                    confidence = averageConfidence,
                    isDarkTheme = isDarkTheme
                )
            }
            
            // Prescription Info Card
            item {
                PrescriptionInfoCard(
                    prescription = prescription,
                    isDarkTheme = isDarkTheme
                )
            }
            
            // Medications Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.review_medications, medications.size),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                    TextButton(onClick = onAddMedicine) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.review_add_medicine))
                    }
                }
            }
            
            // Medication Cards
            itemsIndexed(medications) { index, med ->
                MedicationCard(
                    medication = med,
                    index = index + 1,
                    isDarkTheme = isDarkTheme,
                    onEdit = { editingIndex = index },
                    onDelete = { showDeleteDialog = index }
                )
            }
            
            // Empty state
            if (medications.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Yellow.copy(alpha = 0.2f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = Color(0xFFFF9800))
                            Text(stringResource(R.string.scanner_no_text))
                        }
                    }
                }
            }
        }
        
        // Bottom Action Buttons
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (isDarkTheme) Color.Black.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.95f),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp,
                            top = 16.dp,
                            end = 16.dp,
                            bottom = bottomPadding.adHeight + 16.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onRetakeClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.review_retake))
                    }
                    Button(
                        onClick = { onSaveAll(medications) },
                        modifier = Modifier.weight(1f),
                        enabled = medications.isNotEmpty()
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.review_save_all))
                    }
                }
            }
        }
    }
    
    // Delete Confirmation Dialog
    showDeleteDialog?.let { index ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text(stringResource(R.string.review_delete)) },
            text = { Text("Delete ${medications.getOrNull(index)?.name}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        medications = medications.toMutableList().apply { removeAt(index) }
                        showDeleteDialog = null
                    }
                ) {
                    Text(stringResource(R.string.dialog_confirm), color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            }
        )
    }
}

@Composable
private fun ConfidenceBanner(
    confidence: Int,
    isDarkTheme: Boolean
) {
    val (bgColor, textColor, icon, text) = when {
        confidence >= 80 -> listOf(
            Color(0xFF4CAF50).copy(alpha = 0.2f),
            Color(0xFF2E7D32),
            Icons.Rounded.CheckCircle,
            R.string.review_confidence_high
        )
        confidence >= 50 -> listOf(
            Color(0xFFFF9800).copy(alpha = 0.2f),
            Color(0xFFE65100),
            Icons.Rounded.Warning,
            R.string.review_confidence_medium
        )
        else -> listOf(
            Color(0xFFF44336).copy(alpha = 0.2f),
            Color(0xFFC62828),
            Icons.Rounded.Error,
            R.string.review_confidence_low
        )
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bgColor as Color)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon as androidx.compose.ui.graphics.vector.ImageVector,
                contentDescription = null,
                tint = textColor as Color
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.review_confidence, confidence),
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Text(
                    text = stringResource(text as Int),
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun PrescriptionInfoCard(
    prescription: ParsedPrescription,
    isDarkTheme: Boolean
) {
    val hasInfo = listOfNotNull(
        prescription.doctorName,
        prescription.clinicName,
        prescription.prescriptionDate,
        prescription.patientName,
        prescription.diagnosis
    ).isNotEmpty()
    
    if (!hasInfo) return
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkTheme) Color.White.copy(alpha = 0.1f) else Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.review_prescription_info),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color.White else Color.Black
            )
            
            prescription.doctorName?.let {
                Text(stringResource(R.string.review_doctor, it), color = if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color.DarkGray)
            }
            prescription.clinicName?.let {
                Text(stringResource(R.string.review_clinic, it), color = if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color.DarkGray)
            }
            prescription.prescriptionDate?.let {
                Text(stringResource(R.string.review_date, it), color = if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color.DarkGray)
            }
            prescription.patientName?.let {
                Text(stringResource(R.string.review_patient, it), color = if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color.DarkGray)
            }
            prescription.diagnosis?.let {
                Text(stringResource(R.string.review_diagnosis, it), color = if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color.DarkGray)
            }
        }
    }
}

@Composable
private fun MedicationCard(
    medication: ParsedMedication,
    index: Int,
    isDarkTheme: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val confidenceColor = when {
        medication.confidence >= 0.8f -> Color(0xFF4CAF50)
        medication.confidence >= 0.5f -> Color(0xFFFF9800)
        else -> Color(0xFFF44336)
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (medication.confidence < 0.5f) 2.dp else 0.dp,
                color = if (medication.confidence < 0.5f) Color(0xFFF44336).copy(alpha = 0.5f) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkTheme) Color.White.copy(alpha = 0.1f) else Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Index badge
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$index",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Column {
                        Text(
                            text = medication.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color.White else Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        medication.strength?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                
                // Action buttons
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.review_edit),
                            modifier = Modifier.size(20.dp),
                            tint = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else Color.Gray
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.review_delete),
                            modifier = Modifier.size(20.dp),
                            tint = Color(0xFFF44336)
                        )
                    }
                }
            }
            
            // Dosage info
            if (medication.dosage != null || medication.frequency != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color.Gray
                    )
                    Text(
                        text = listOfNotNull(medication.dosage, medication.frequency).joinToString(" • "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color.DarkGray
                    )
                }
            }
            
            // Duration
            medication.duration?.let { duration ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color.Gray
                    )
                    Text(
                        text = stringResource(R.string.review_duration, duration),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color.DarkGray
                    )
                }
            }
            
            // Instructions
            medication.instructions?.let { instructions ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.Info,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color.Gray
                    )
                    Text(
                        text = stringResource(R.string.review_instructions, instructions),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else Color.Gray
                    )
                }
            }
            
            // Confidence indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(confidenceColor)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${(medication.confidence * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = confidenceColor
                )
            }
        }
    }
}
