package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.superkent.familydrugcabinet.data.local.entity.ScheduleStatus
import com.superkent.familydrugcabinet.ui.cabinet.ScheduleViewModel
import com.superkent.familydrugcabinet.ui.components.BlurredGlassCard
import com.superkent.familydrugcabinet.ui.components.GlassScaffold
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.ui.theme.LocalBottomBarPadding
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Schedule Screen - List of medication schedules
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    onAddScheduleClick: () -> Unit,
    onScheduleClick: (Long) -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: ScheduleViewModel = viewModel(
        factory = ScheduleViewModel.provideFactory(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme = isSystemInDarkTheme()
    
    val bottomPadding = LocalBottomBarPadding.current
    
    GlassScaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.schedule_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                ),
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddScheduleClick,
                modifier = Modifier.padding(bottom = bottomPadding.total + 16.dp),
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.schedule_add))
            }
        }
    ) { paddingValues ->
        if (uiState.schedules.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = if (isDarkTheme) Color.White.copy(alpha = 0.3f) 
                              else Color.Black.copy(alpha = 0.2f)
                    )
                    Text(
                        text = stringResource(R.string.schedule_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                               else Color.Black.copy(alpha = 0.5f)
                    )
                    Text(
                        text = stringResource(R.string.schedule_empty_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.4f)
                               else Color.Black.copy(alpha = 0.3f)
                    )
                    OutlinedButton(onClick = onAddScheduleClick) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.schedule_create_first))
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = paddingValues.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 16.dp,
                        top = paddingValues.calculateTopPadding(),
                        end = paddingValues.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 16.dp,
                        bottom = bottomPadding.total + 8.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Active schedules section
                val activeSchedules = uiState.schedules.filter { it.schedule.status == ScheduleStatus.ACTIVE }
                if (activeSchedules.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.schedule_active, activeSchedules.size),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color.White else Color.Black
                        )
                    }
                    
                    items(activeSchedules) { scheduleItem ->
                        ScheduleCard(
                            medicineName = scheduleItem.medicineName,
                            memberName = scheduleItem.memberName,
                            dosageDisplay = "${scheduleItem.schedule.dosage.toInt()} ${scheduleItem.schedule.dosageUnit}",
                            timesPerDay = scheduleItem.schedule.timesPerDay,
                            reminderTimes = scheduleItem.schedule.reminderTimes,
                            startDate = scheduleItem.schedule.startDate,
                            endDate = scheduleItem.schedule.endDate,
                            status = scheduleItem.schedule.status,
                            isDarkTheme = isDarkTheme,
                            onClick = { onScheduleClick(scheduleItem.schedule.id) },
                            onMarkTaken = { viewModel.markDoseTaken(scheduleItem.schedule) }
                        )
                    }
                }
                
                // Completed/Paused schedules
                val otherSchedules = uiState.schedules.filter { it.schedule.status != ScheduleStatus.ACTIVE }
                if (otherSchedules.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.schedule_completed, otherSchedules.size),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                                   else Color.Black.copy(alpha = 0.5f)
                        )
                    }
                    
                    items(otherSchedules) { scheduleItem ->
                        ScheduleCard(
                            medicineName = scheduleItem.medicineName,
                            memberName = scheduleItem.memberName,
                            dosageDisplay = "${scheduleItem.schedule.dosage.toInt()} ${scheduleItem.schedule.dosageUnit}",
                            timesPerDay = scheduleItem.schedule.timesPerDay,
                            reminderTimes = scheduleItem.schedule.reminderTimes,
                            startDate = scheduleItem.schedule.startDate,
                            endDate = scheduleItem.schedule.endDate,
                            status = scheduleItem.schedule.status,
                            isDarkTheme = isDarkTheme,
                            onClick = { onScheduleClick(scheduleItem.schedule.id) },
                            onMarkTaken = null
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleCard(
    medicineName: String,
    memberName: String?,
    dosageDisplay: String,
    timesPerDay: Int,
    reminderTimes: String,
    startDate: LocalDate,
    endDate: LocalDate?,
    status: ScheduleStatus,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
    onMarkTaken: (() -> Unit)?
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM") }
    val today = LocalDate.now()
    
    // Calculate progress
    val totalDays = endDate?.let { ChronoUnit.DAYS.between(startDate, it).toInt() } ?: 0
    val daysPassed = ChronoUnit.DAYS.between(startDate, today).toInt().coerceIn(0, totalDays)
    val progress = if (totalDays > 0) daysPassed.toFloat() / totalDays else 0f
    
    // Parse reminder times (stored as JSON like ["07:00", "19:00"])
    val timesDisplay = reminderTimes
        .removeSurrounding("[", "]")
        .replace("\"", "")
        .split(",")
        .joinToString(" • ")
    
    BlurredGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header: Medicine name + status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = medicineName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                    if (memberName != null) {
                        Text(
                            text = stringResource(R.string.schedule_for, memberName),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                                   else Color.Black.copy(alpha = 0.5f)
                        )
                    }
                }
                
                // Status chip
                val (statusColor, statusText) = when (status) {
                    ScheduleStatus.ACTIVE -> Pair(Color(0xFF22C55E), stringResource(R.string.schedule_status_active))
                    ScheduleStatus.PAUSED -> Pair(Color(0xFFF59E0B), stringResource(R.string.schedule_status_paused))
                    ScheduleStatus.COMPLETED -> Pair(Color(0xFF3B82F6), stringResource(R.string.schedule_status_completed))
                    ScheduleStatus.CANCELLED -> Pair(Color(0xFFEF4444), stringResource(R.string.schedule_status_cancelled))
                }
                AssistChip(
                    onClick = {},
                    label = { Text(statusText, style = MaterialTheme.typography.labelSmall) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = statusColor.copy(alpha = 0.2f),
                        labelColor = statusColor
                    )
                )
            }
            
            // Dosage info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Medication,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = dosageDisplay,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Repeat,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.schedule_times_day, timesPerDay),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                }
            }
            
            // Times
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = if (isDarkTheme) Color.White.copy(alpha = 0.5f) 
                          else Color.Black.copy(alpha = 0.4f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = timesDisplay,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                           else Color.Black.copy(alpha = 0.5f)
                )
            }
            
            // Progress (if has end date)
            if (endDate != null && status == ScheduleStatus.ACTIVE) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.schedule_day_progress, daysPassed + 1, totalDays),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDarkTheme) Color.White.copy(alpha = 0.5f)
                                   else Color.Black.copy(alpha = 0.4f)
                        )
                        Text(
                            text = "${startDate.format(dateFormatter)} - ${endDate.format(dateFormatter)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDarkTheme) Color.White.copy(alpha = 0.5f)
                                   else Color.Black.copy(alpha = 0.4f)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = if (isDarkTheme) Color.White.copy(alpha = 0.1f)
                                    else Color.Black.copy(alpha = 0.05f)
                    )
                }
            }
            
            // Mark as taken button
            if (onMarkTaken != null && status == ScheduleStatus.ACTIVE) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onMarkTaken,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.schedule_mark_taken))
                }
            }
        }
    }
}
