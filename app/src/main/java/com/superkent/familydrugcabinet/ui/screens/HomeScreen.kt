package com.superkent.familydrugcabinet.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.superkent.familydrugcabinet.ads.AdManager
import com.superkent.familydrugcabinet.ui.cabinet.CabinetViewModel
import com.superkent.familydrugcabinet.presentation.cabinet.GroupFilter
import com.superkent.familydrugcabinet.presentation.cabinet.CabinetSummary
import com.superkent.familydrugcabinet.presentation.cabinet.MedicineGroupUi
import com.superkent.familydrugcabinet.presentation.cabinet.SearchResult
import com.superkent.familydrugcabinet.domain.model.CabinetEntity
import com.superkent.familydrugcabinet.ui.components.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R

/**
 * Home Screen - Family Drug Cabinet with Glass UI
 * Main landing page showing medicine groups in a glass cabinet layout
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onGroupClick: (String) -> Unit = {},
    onSearchClick: () -> Unit = {},
    onAlertClick: () -> Unit = {},
    onAddMedicineClick: () -> Unit = {},
    onCabinetScanClick: () -> Unit = {},
    onHealthTwinClick: () -> Unit = {},
    onMedicineClick: (Long) -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: CabinetViewModel = viewModel(
        factory = CabinetViewModel.provideFactory(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme = isSystemInDarkTheme()
    
    // Search dialog state
    var showSearchDialog by remember { mutableStateOf(false) }
    val searchResults by viewModel.searchResults.collectAsState()
    
    // Trigger App Open Ad when HomeScreen is first displayed
    LaunchedEffect(Unit) {
        val activity = context as? Activity
        if (activity != null) {
            AdManager.showAppOpenAdIfAvailable(activity)
        }
    }
    
    // Search Dialog
    if (showSearchDialog) {
        SearchDialog(
            onDismiss = { 
                showSearchDialog = false
                viewModel.onSearchQueryChange("")
            },
            onSearch = { query -> viewModel.onSearchQueryChange(query) },
            searchResults = searchResults,
            onResultClick = { inventoryId ->
                showSearchDialog = false
                viewModel.onSearchQueryChange("")
                onMedicineClick(inventoryId)
            },
            isSearching = false
        )
    }
    
    GlassScaffold(
        topBar = {
            CabinetTopAppBar(
                hasAlerts = uiState.hasExpiredMedicines || uiState.hasExpiringSoonMedicines,
                onSearchClick = { showSearchDialog = true },
                onAlertClick = onAlertClick,
                isDarkTheme = isDarkTheme
            )
        },
        floatingActionButton = {
            var expanded by remember { mutableStateOf(false) }
            
            Column(
                modifier = Modifier.padding(bottom = 140.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Expandable options
                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 }
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        /* Hiding medical feature for rebranding
                        // Health Twin (Smart Check)
                        SmallFloatingActionButton(
                            onClick = {
                                expanded = false
                                onHealthTwinClick()
                            },
                            containerColor = MaterialTheme.colorScheme.tertiary
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = stringResource(R.string.home_fab_health_twin))
                        }
                        */

                        // Scan cabinet option
                        SmallFloatingActionButton(
                            onClick = { 
                                expanded = false
                                onCabinetScanClick()
                            },
                            containerColor = MaterialTheme.colorScheme.secondary
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = stringResource(R.string.home_fab_scan_cabinet))
                        }
                        
                        // Add medicine option
                        SmallFloatingActionButton(
                            onClick = { 
                                expanded = false
                                onAddMedicineClick()
                            },
                            containerColor = MaterialTheme.colorScheme.primary
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.home_fab_add_manual))
                        }
                    }
                }
                
                // Main FAB
                FloatingActionButton(
                    onClick = { expanded = !expanded },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.Close else Icons.Rounded.Add,
                        contentDescription = if (expanded) stringResource(R.string.home_fab_close) else stringResource(R.string.home_fab_add_medicine)
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = paddingValues.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 16.dp,
                    top = paddingValues.calculateTopPadding() + 8.dp,
                    end = paddingValues.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 16.dp,
                    bottom = 130.dp  // Extra padding for Banner Ad + Bottom Bar
                )
        ) {
            // Loading state
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
                return@GlassScaffold
            }
            
            // Summary Card
            SummaryCard(
                summary = uiState.summary,
                onDetailClick = onAlertClick
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Cabinet Selector Row
            if (uiState.cabinets.isNotEmpty()) {
                CabinetSelectorRow(
                    cabinets = uiState.cabinets,
                    selectedCabinetId = uiState.selectedCabinetId,
                    onCabinetChange = { viewModel.onCabinetChange(it) },
                    isDarkTheme = isDarkTheme
                )
                
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Filter Chips
            FilterChipsRow(
                selectedFilter = uiState.selectedFilter,
                onFilterChange = { viewModel.onFilterChange(it) },
                isDarkTheme = isDarkTheme
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Glass Cabinet with Groups
            if (uiState.filteredGroups.isEmpty()) {
                // Empty state
                EmptyStateCard(
                    message = if (uiState.groups.isEmpty()) {
                        stringResource(R.string.home_empty_cabinet)
                    } else {
                        stringResource(R.string.home_empty_filter)
                    },
                    onAddClick = onAddMedicineClick
                )
            } else {
                GlassCabinet(
                    groups = uiState.filteredGroups,
                    onGroupClick = onGroupClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Top App Bar for Cabinet Screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CabinetTopAppBar(
    hasAlerts: Boolean,
    onSearchClick: () -> Unit,
    onAlertClick: () -> Unit,
    isDarkTheme: Boolean
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color.White else Color.Black
            )
        },
        actions = {
            // Search Button
            IconButton(onClick = onSearchClick) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.home_search),
                    tint = if (isDarkTheme) Color.White else Color.Black
                )
            }
            
            // Alert Button with Badge
            BadgedBox(
                badge = {
                    if (hasAlerts) {
                        Badge(
                            containerColor = Color(0xFFEF4444),
                            contentColor = Color.White
                        )
                    }
                }
            ) {
                IconButton(onClick = onAlertClick) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = stringResource(R.string.home_alerts),
                        tint = if (isDarkTheme) Color.White else Color.Black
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
}

/**
 * Filter Chips Row
 */
@Composable
private fun FilterChipsRow(
    selectedFilter: GroupFilter,
    onFilterChange: (GroupFilter) -> Unit,
    isDarkTheme: Boolean
) {
    val scrollState = rememberScrollState()
    
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.horizontalScroll(scrollState)
    ) {
        FilterChip(
            selected = selectedFilter == GroupFilter.ALL,
            onClick = { onFilterChange(GroupFilter.ALL) },
            label = { Text(stringResource(R.string.home_filter_all)) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                selectedLabelColor = MaterialTheme.colorScheme.primary
            )
        )
        
        FilterChip(
            selected = selectedFilter == GroupFilter.EXPIRING_SOON,
            onClick = { onFilterChange(GroupFilter.EXPIRING_SOON) },
            label = { Text(stringResource(R.string.home_filter_expiring_soon)) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.2f),
                selectedLabelColor = MaterialTheme.colorScheme.error
            )
        )
        
        FilterChip(
            selected = selectedFilter == GroupFilter.ADULTS,
            onClick = { onFilterChange(GroupFilter.ADULTS) },
            label = { Text(stringResource(R.string.home_filter_adults)) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                selectedLabelColor = MaterialTheme.colorScheme.primary
            )
        )
        
        FilterChip(
            selected = selectedFilter == GroupFilter.CHILDREN,
            onClick = { onFilterChange(GroupFilter.CHILDREN) },
            label = { Text(stringResource(R.string.home_filter_children)) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                selectedLabelColor = MaterialTheme.colorScheme.primary
            )
        )
        
        FilterChip(
            selected = selectedFilter == GroupFilter.OTC,
            onClick = { onFilterChange(GroupFilter.OTC) },
            label = { Text("OTC") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                selectedLabelColor = MaterialTheme.colorScheme.secondary
            )
        )
        
        FilterChip(
            selected = selectedFilter == GroupFilter.PRESCRIPTION,
            onClick = { onFilterChange(GroupFilter.PRESCRIPTION) },
            label = { Text(stringResource(R.string.home_filter_prescription)) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f),
                selectedLabelColor = MaterialTheme.colorScheme.tertiary
            )
        )
    }
}

/**
 * Cabinet Selector Row
 */
@Composable
private fun CabinetSelectorRow(
    cabinets: List<CabinetEntity>,
    selectedCabinetId: Long?,
    onCabinetChange: (Long?) -> Unit,
    isDarkTheme: Boolean
) {
    val scrollState = rememberScrollState()
    
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.horizontalScroll(scrollState)
    ) {
        // "All cabinets" chip
        FilterChip(
            selected = selectedCabinetId == null,
            onClick = { onCabinetChange(null) },
            label = { Text(stringResource(R.string.home_cabinet_all)) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
        
        cabinets.forEach { cabinet ->
            FilterChip(
                selected = selectedCabinetId == cabinet.id,
                onClick = { onCabinetChange(cabinet.id) },
                label = { Text(cabinetLabel(cabinet.name)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

/**
 * Empty State Card
 */
@Composable
private fun EmptyStateCard(
    message: String,
    onAddClick: () -> Unit
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    BlurredGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.MedicalServices,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                modifier = Modifier.size(64.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.7f) 
                       else Color.Black.copy(alpha = 0.6f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            GlassButton(
                onClick = onAddClick,
                text = stringResource(R.string.home_add_first_medicine),
                icon = Icons.Rounded.Add
            )
        }
    }
}
