package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.superkent.familydrugcabinet.ui.cabinet.AddScheduleViewModel
import com.superkent.familydrugcabinet.ui.cabinet.AddScheduleStep
import com.superkent.familydrugcabinet.ui.components.BlurredGlassCard
import com.superkent.familydrugcabinet.ui.components.GlassScaffold
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R

/**
 * Add Schedule Screen - 3-step wizard to create medication schedule
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScheduleScreen(
    onBackClick: () -> Unit,
    onSuccess: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: AddScheduleViewModel = viewModel(
        factory = AddScheduleViewModel.provideFactory(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme = isSystemInDarkTheme()

    // Handle success
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            onSuccess()
        }
    }

    GlassScaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (uiState.currentStep) {
                            AddScheduleStep.SELECT_MEDICINE -> stringResource(R.string.add_schedule_step_medicine)
                            AddScheduleStep.DOSAGE_FREQUENCY -> stringResource(R.string.add_schedule_step_dosage)
                            AddScheduleStep.DURATION -> stringResource(R.string.add_schedule_step_duration)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (uiState.currentStep == AddScheduleStep.SELECT_MEDICINE) {
                                onBackClick()
                            } else {
                                viewModel.goToPreviousStep()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.add_schedule_back),
                            tint = if (isDarkTheme) Color.White else Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                ),
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = paddingValues.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 16.dp,
                    top = paddingValues.calculateTopPadding(),
                    end = paddingValues.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 16.dp,
                    bottom = 80.dp  // Space for banner ads
                )
        ) {
            // Progress indicator
            LinearProgressIndicator(
                progress = { uiState.stepProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = if (isDarkTheme) Color.White.copy(alpha = 0.1f)
                            else Color.Black.copy(alpha = 0.05f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Step indicator text
            Text(
                text = stringResource(R.string.add_schedule_step_indicator, uiState.currentStep.ordinal + 1),
                style = MaterialTheme.typography.bodySmall,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                       else Color.Black.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Step content
            Box(modifier = Modifier.weight(1f)) {
                when (uiState.currentStep) {
                    AddScheduleStep.SELECT_MEDICINE -> Step1SelectMedicine(
                        medicines = uiState.medicines,
                        selectedMedicineId = uiState.selectedMedicineId,
                        onMedicineSelect = { viewModel.selectMedicine(it) },
                        isDarkTheme = isDarkTheme
                    )
                    AddScheduleStep.DOSAGE_FREQUENCY -> Step2DosageFrequency(
                        viewModel = viewModel,
                        uiState = uiState,
                        isDarkTheme = isDarkTheme
                    )
                    AddScheduleStep.DURATION -> Step3Duration(
                        viewModel = viewModel,
                        uiState = uiState,
                        isDarkTheme = isDarkTheme
                    )
                }
            }

            // Error message
            uiState.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFEF4444)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Next/Save button
            Button(
                onClick = {
                    if (uiState.currentStep == AddScheduleStep.DURATION) {
                        viewModel.saveSchedule()
                    } else {
                        viewModel.goToNextStep()
                    }
                },
                enabled = uiState.canGoNext && !uiState.isSaving,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (uiState.currentStep == AddScheduleStep.DURATION)
                            stringResource(R.string.add_schedule_create) else stringResource(R.string.add_schedule_continue),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (uiState.currentStep == AddScheduleStep.DURATION)
                            Icons.Rounded.Check else Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Step1SelectMedicine(
    medicines: List<com.superkent.familydrugcabinet.data.local.dao.InventoryWithMedicine>,
    selectedMedicineId: Long?,
    onMedicineSelect: (Long) -> Unit,
    isDarkTheme: Boolean
) {
    if (medicines.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Medication,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = if (isDarkTheme) Color.White.copy(alpha = 0.3f)
                          else Color.Black.copy(alpha = 0.2f)
                )
                Text(
                    text = stringResource(R.string.add_schedule_no_medicine),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                           else Color.Black.copy(alpha = 0.5f)
                )
                Text(
                    text = stringResource(R.string.add_schedule_add_first),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDarkTheme) Color.White.copy(alpha = 0.4f)
                           else Color.Black.copy(alpha = 0.3f)
                )
            }
        }
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(medicines) { med ->
            val isSelected = selectedMedicineId == med.inventory.medicineId

            BlurredGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                onClick = { onMedicineSelect(med.inventory.medicineId) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = med.medicineName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = if (isDarkTheme) Color.White else Color.Black
                        )
                        Text(
                            text = stringResource(R.string.add_schedule_remaining, med.form, med.inventory.quantity.toInt(), med.inventory.unit),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                                   else Color.Black.copy(alpha = 0.5f)
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Step2DosageFrequency(
    viewModel: AddScheduleViewModel,
    uiState: com.superkent.familydrugcabinet.ui.cabinet.AddScheduleUiState,
    isDarkTheme: Boolean
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dosage
        Text(
            text = stringResource(R.string.add_schedule_dosage_label),
            style = MaterialTheme.typography.labelLarge,
            color = if (isDarkTheme) Color.White else Color.Black
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.dosage,
                onValueChange = { viewModel.updateDosage(it) },
                label = { Text(stringResource(R.string.add_schedule_quantity)) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            var unitExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = unitExpanded,
                onExpandedChange = { unitExpanded = it },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = uiState.dosageUnit,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.add_schedule_unit)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = unitExpanded,
                    onDismissRequest = { unitExpanded = false }
                ) {
                    listOf("viên", "gói", "ml", "ống", "giọt").forEach { unit ->
                        DropdownMenuItem(
                            text = { Text(unit) },
                            onClick = {
                                viewModel.updateDosageUnit(unit)
                                unitExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Frequency
        Text(
            text = stringResource(R.string.add_schedule_times_day),
            style = MaterialTheme.typography.labelLarge,
            color = if (isDarkTheme) Color.White else Color.Black
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(1, 2, 3, 4).forEach { times ->
                FilterChip(
                    selected = uiState.timesPerDay == times,
                    onClick = { viewModel.updateTimesPerDay(times) },
                    label = { Text("${times}x") }
                )
            }
        }

        // Reminder times
        Text(
            text = stringResource(R.string.add_schedule_reminder_times),
            style = MaterialTheme.typography.labelLarge,
            color = if (isDarkTheme) Color.White else Color.Black
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            uiState.reminderTimes.forEachIndexed { index, time ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.add_schedule_time_n, index + 1),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.7f)
                               else Color.Black.copy(alpha = 0.6f)
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { viewModel.updateReminderTime(index, it) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text("07:00") },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        // Member selection
        if (uiState.members.isNotEmpty()) {
            Text(
                text = stringResource(R.string.add_schedule_member),
                style = MaterialTheme.typography.labelLarge,
                color = if (isDarkTheme) Color.White else Color.Black
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedMemberId == null,
                    onClick = { viewModel.selectMember(null) },
                    label = { Text(stringResource(R.string.add_schedule_family)) }
                )
                uiState.members.forEach { member ->
                    FilterChip(
                        selected = uiState.selectedMemberId == member.id,
                        onClick = { viewModel.selectMember(member.id) },
                        label = { Text(member.name) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Step3Duration(
    viewModel: AddScheduleViewModel,
    uiState: com.superkent.familydrugcabinet.ui.cabinet.AddScheduleUiState,
    isDarkTheme: Boolean
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Duration type
        Text(
            text = stringResource(R.string.add_schedule_duration_label),
            style = MaterialTheme.typography.labelLarge,
            color = if (isDarkTheme) Color.White else Color.Black
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = uiState.isOngoing,
                onClick = { viewModel.setOngoing(true) },
                label = { Text(stringResource(R.string.add_schedule_ongoing)) }
            )
            FilterChip(
                selected = !uiState.isOngoing,
                onClick = { viewModel.setOngoing(false) },
                label = { Text(stringResource(R.string.add_schedule_limited)) }
            )
        }

        if (!uiState.isOngoing) {
            // Duration in days
            Text(
                text = stringResource(R.string.add_schedule_days_count),
                style = MaterialTheme.typography.labelLarge,
                color = if (isDarkTheme) Color.White else Color.Black
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(3, 5, 7, 14, 30).forEach { days ->
                    FilterChip(
                        selected = uiState.durationDays == days,
                        onClick = { viewModel.updateDurationDays(days) },
                        label = { Text(stringResource(R.string.add_schedule_n_days, days)) }
                    )
                }
            }

            OutlinedTextField(
                value = if (uiState.durationDays > 0) uiState.durationDays.toString() else "",
                onValueChange = { viewModel.updateDurationDays(it.toIntOrNull() ?: 0) },
                label = { Text(stringResource(R.string.add_schedule_days_input)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Auto subtract from inventory
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.toggleSubtractInventory() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = uiState.subtractFromInventory,
                onCheckedChange = { viewModel.toggleSubtractInventory() }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = stringResource(R.string.add_schedule_subtract_title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isDarkTheme) Color.White else Color.Black
                )
                Text(
                    text = stringResource(R.string.add_schedule_subtract_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                           else Color.Black.copy(alpha = 0.5f)
                )
            }
        }

        // Notes
        OutlinedTextField(
            value = uiState.notes,
            onValueChange = { viewModel.updateNotes(it) },
            label = { Text(stringResource(R.string.add_schedule_notes)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            shape = RoundedCornerShape(12.dp)
        )
    }
}
