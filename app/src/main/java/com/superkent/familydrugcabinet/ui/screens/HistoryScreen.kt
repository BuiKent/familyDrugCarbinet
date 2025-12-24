package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.data.local.dao.TopUsedRow
import com.superkent.familydrugcabinet.ui.cabinet.*
import com.superkent.familydrugcabinet.ui.components.*
import com.superkent.familydrugcabinet.ui.theme.LocalBottomBarPadding

/**
 * History Screen - Usage analytics and timeline
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onMedicineClick: (Long) -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: HistoryViewModel = viewModel(
        factory = HistoryViewModel.provideFactory(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme = isSystemInDarkTheme()
    
    val bottomPadding = LocalBottomBarPadding.current
    
    GlassScaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = stringResource(R.string.history_title),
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
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@GlassScaffold
        }
        
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = paddingValues.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 16.dp,
                    top = paddingValues.calculateTopPadding() + 8.dp,
                    end = paddingValues.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 16.dp,
                    bottom = bottomPadding.total + 8.dp
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Date range filter
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateRangeFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = uiState.dateRangeFilter == filter,
                            onClick = { viewModel.onDateRangeFilterChange(filter) },
                            label = { Text(stringResource(filter.labelResId)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
            
            // Expiring Soon Section
            if (uiState.expiringSoonMedicines.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = stringResource(R.string.history_expiring_soon),
                        icon = Icons.Rounded.Warning,
                        iconColor = Color(0xFFF59E0B),
                        isDarkTheme = isDarkTheme
                    )
                }
                
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.expiringSoonMedicines) { medicine ->
                            ExpiringMedicineCard(
                                medicine = medicine,
                                onClick = { onMedicineClick(medicine.id) },
                                isDarkTheme = isDarkTheme
                            )
                        }
                    }
                }
            }
            
            // Top Used Section
            if (uiState.topUsedMedicines.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = stringResource(R.string.history_top_used),
                        icon = Icons.AutoMirrored.Rounded.TrendingUp,
                        iconColor = Color(0xFF22C55E),
                        isDarkTheme = isDarkTheme
                    )
                }
                
                items(uiState.topUsedMedicines) { topUsed ->
                    TopUsedMedicineRow(
                        topUsed = topUsed,
                        onClick = { onMedicineClick(topUsed.medicineId) },
                        isDarkTheme = isDarkTheme
                    )
                }
            }
            
            // Recent Actions Section
            if (uiState.recentActions.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader(
                        title = stringResource(R.string.history_recent_actions),
                        icon = Icons.Rounded.History,
                        iconColor = MaterialTheme.colorScheme.primary,
                        isDarkTheme = isDarkTheme
                    )
                }
                
                items(uiState.recentActions) { action ->
                    ActionTimelineItem(
                        action = action,
                        isDarkTheme = isDarkTheme
                    )
                }
            }
            
            // Empty state
            if (uiState.expiringSoonMedicines.isEmpty() && 
                uiState.topUsedMedicines.isEmpty() && 
                uiState.recentActions.isEmpty()) {
                item {
                    EmptyHistoryState(isDarkTheme = isDarkTheme)
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    isDarkTheme: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isDarkTheme) Color.White else Color.Black
        )
    }
}

@Composable
private fun ExpiringMedicineCard(
    medicine: ExpiringMedicineUi,
    onClick: () -> Unit,
    isDarkTheme: Boolean
) {
    BlurredGlassCard(
        modifier = Modifier.width(160.dp),
        shape = RoundedCornerShape(16.dp),
        borderColor = getExpiryColor(medicine.expiryStatus).copy(alpha = 0.3f),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusDot(medicine.expiryStatus)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        medicine.daysLeft <= 0 -> stringResource(R.string.history_expired)
                        medicine.daysLeft == 1 -> stringResource(R.string.history_days_left_1)
                        else -> stringResource(R.string.history_days_left, medicine.daysLeft)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = getExpiryColor(medicine.expiryStatus)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = medicine.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = if (isDarkTheme) Color.White else Color.Black,
                maxLines = 2
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = stringResource(R.string.history_expiry_date, medicine.expiryDisplay),
                style = MaterialTheme.typography.bodySmall,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                       else Color.Black.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun TopUsedMedicineRow(
    topUsed: TopUsedRow,
    onClick: () -> Unit,
    isDarkTheme: Boolean
) {
    BlurredGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Medication,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = topUsed.medicineName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = if (isDarkTheme) Color.White else Color.Black
                )
                Text(
                    text = stringResource(R.string.history_used_times, topUsed.usageCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                           else Color.Black.copy(alpha = 0.5f)
                )
            }
            
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF22C55E).copy(alpha = 0.15f)
            ) {
                Text(
                    text = "${topUsed.usageCount}x",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF22C55E),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ActionTimelineItem(
    action: UsageLogUi,
    isDarkTheme: Boolean
) {
    val iconVector = when (action.actionIcon) {
        "add" -> Icons.Rounded.Add
        "remove" -> Icons.Rounded.Remove
        "delete" -> Icons.Rounded.Delete
        else -> Icons.Rounded.Edit
    }
    val iconColor = when (action.actionIcon) {
        "add" -> Color(0xFF22C55E)
        "remove" -> Color(0xFF3B82F6)
        "delete" -> Color(0xFFEF4444)
        else -> Color(0xFFF59E0B)
    }
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Timeline dot
        Surface(
            shape = RoundedCornerShape(50),
            color = iconColor.copy(alpha = 0.15f),
            modifier = Modifier.size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(action.actionLabelResId),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = if (isDarkTheme) Color.White else Color.Black
            )
            action.amount?.let { amount ->
                Text(
                    text = amount,
                    style = MaterialTheme.typography.bodySmall,
                    color = iconColor
                )
            }
            action.note?.let { note ->
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                           else Color.Black.copy(alpha = 0.5f)
                )
            }
        }
        
        Text(
            text = action.timestamp,
            style = MaterialTheme.typography.labelSmall,
            color = if (isDarkTheme) Color.White.copy(alpha = 0.4f)
                   else Color.Black.copy(alpha = 0.3f)
        )
    }
}

@Composable
private fun EmptyHistoryState(isDarkTheme: Boolean) {
    BlurredGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Analytics,
                contentDescription = null,
                tint = if (isDarkTheme) Color.White.copy(alpha = 0.4f)
                      else Color.Black.copy(alpha = 0.3f),
                modifier = Modifier.size(64.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = stringResource(R.string.history_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.7f)
                       else Color.Black.copy(alpha = 0.6f)
            )
            
            Text(
                text = stringResource(R.string.history_empty_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.5f)
                       else Color.Black.copy(alpha = 0.4f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
