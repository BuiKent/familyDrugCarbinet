package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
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
import com.superkent.familydrugcabinet.ui.cabinet.GroupCabinetViewModel
import com.superkent.familydrugcabinet.ui.cabinet.MedicineSortOption
import com.superkent.familydrugcabinet.presentation.cabinet.ExpiryStatus
import com.superkent.familydrugcabinet.ui.components.*
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R

/**
 * Group Cabinet Screen - Shows medicines in a specific group
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupCabinetScreen(
    groupId: String,
    onBackClick: () -> Unit,
    onMedicineClick: (Long) -> Unit,
    onAddMedicineClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: GroupCabinetViewModel = viewModel(
        factory = GroupCabinetViewModel.provideFactory(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme = isSystemInDarkTheme()
    
    var showSortMenu by remember { mutableStateOf(false) }
    
    val groupColor = getGroupColor(uiState.groupColorKey)
    
    GlassScaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.groupLabel.isEmpty()) stringResource(R.string.group_title_default) else medicineGroupLabel(groupId, uiState.groupLabel),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.group_back),
                            tint = if (isDarkTheme) Color.White else Color.Black
                        )
                    }
                },
                actions = {
                    // Sort Button
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Sort,
                                contentDescription = stringResource(R.string.group_sort),
                                tint = if (isDarkTheme) Color.White else Color.Black
                            )
                        }
                        
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            SortMenuItem(
                                label = stringResource(R.string.group_sort_expiry_asc),
                                isSelected = uiState.sortOption == MedicineSortOption.EXPIRY_ASC,
                                onClick = {
                                    viewModel.onSortOptionChange(MedicineSortOption.EXPIRY_ASC)
                                    showSortMenu = false
                                }
                            )
                            SortMenuItem(
                                label = stringResource(R.string.group_sort_expiry_desc),
                                isSelected = uiState.sortOption == MedicineSortOption.EXPIRY_DESC,
                                onClick = {
                                    viewModel.onSortOptionChange(MedicineSortOption.EXPIRY_DESC)
                                    showSortMenu = false
                                }
                            )
                            HorizontalDivider()
                            SortMenuItem(
                                label = stringResource(R.string.group_sort_name_asc),
                                isSelected = uiState.sortOption == MedicineSortOption.NAME_ASC,
                                onClick = {
                                    viewModel.onSortOptionChange(MedicineSortOption.NAME_ASC)
                                    showSortMenu = false
                                }
                            )
                            SortMenuItem(
                                label = stringResource(R.string.group_sort_name_desc),
                                isSelected = uiState.sortOption == MedicineSortOption.NAME_DESC,
                                onClick = {
                                    viewModel.onSortOptionChange(MedicineSortOption.NAME_DESC)
                                    showSortMenu = false
                                }
                            )
                            HorizontalDivider()
                            SortMenuItem(
                                label = stringResource(R.string.group_sort_qty_asc),
                                isSelected = uiState.sortOption == MedicineSortOption.QUANTITY_ASC,
                                onClick = {
                                    viewModel.onSortOptionChange(MedicineSortOption.QUANTITY_ASC)
                                    showSortMenu = false
                                }
                            )
                            SortMenuItem(
                                label = stringResource(R.string.group_sort_qty_desc),
                                isSelected = uiState.sortOption == MedicineSortOption.QUANTITY_DESC,
                                onClick = {
                                    viewModel.onSortOptionChange(MedicineSortOption.QUANTITY_DESC)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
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
                onClick = onAddMedicineClick,
                containerColor = groupColor,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = 80.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.group_add)
                )
            }
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = groupColor)
                }
            }
            
            uiState.isEmpty -> {
                EmptyGroupState(
                    groupId = groupId,
                    groupLabel = uiState.groupLabel,
                    groupColor = groupColor,
                    onAddClick = onAddMedicineClick,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                )
            }
            
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = paddingValues.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 16.dp,
                            top = paddingValues.calculateTopPadding() + 8.dp,
                            end = paddingValues.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 16.dp,
                            bottom = 130.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Stats header
                    item {
                        GroupStatsCard(
                            total = uiState.medicines.size,
                            expiredCount = uiState.medicines.count { it.expiryStatus == ExpiryStatus.EXPIRED },
                            expiringSoonCount = uiState.medicines.count { it.expiryStatus == ExpiryStatus.SOON },
                            groupColor = groupColor
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    // Medicine list
                    items(uiState.medicines) { medicine ->
                        MedicineRowCard(
                            medicine = medicine,
                            onClick = { onMedicineClick(medicine.id) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Sort menu item
 */
@Composable
private fun SortMenuItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label)
                if (isSelected) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        onClick = onClick
    )
}

/**
 * Empty state for group
 */
@Composable
private fun EmptyGroupState(
    groupId: String,
    groupLabel: String,
    groupColor: Color,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    val translatedLabel = medicineGroupLabel(groupId, groupLabel)
    
    BlurredGlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Inventory2,
                contentDescription = null,
                tint = groupColor.copy(alpha = 0.6f),
                modifier = Modifier.size(80.dp)
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Text(
                text = stringResource(R.string.group_empty_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = if (isDarkTheme) Color.White else Color.Black
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = stringResource(R.string.group_empty_desc, translatedLabel),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) 
                       else Color.Black.copy(alpha = 0.5f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = groupColor
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.group_add_first))
            }
        }
    }
}

/**
 * Group stats card
 */
@Composable
private fun GroupStatsCard(
    total: Int,
    expiredCount: Int,
    expiringSoonCount: Int,
    groupColor: Color
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    BlurredGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        borderColor = groupColor.copy(alpha = 0.3f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                value = total.toString(),
                label = stringResource(R.string.group_stats_total),
                color = groupColor
            )
            
            StatItem(
                value = expiringSoonCount.toString(),
                label = stringResource(R.string.group_stats_expiring),
                color = Color(0xFFF59E0B)
            )
            
            StatItem(
                value = expiredCount.toString(),
                label = stringResource(R.string.group_stats_expired),
                color = Color(0xFFEF4444)
            )
        }
    }
}

@Composable
private fun StatItem(
    value: String,
    label: String,
    color: Color
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) 
                   else Color.Black.copy(alpha = 0.5f)
        )
    }
}
