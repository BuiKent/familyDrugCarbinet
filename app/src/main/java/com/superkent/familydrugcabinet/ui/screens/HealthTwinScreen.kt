package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.ui.components.BlurredGlassCard
import com.superkent.familydrugcabinet.ui.components.GlassScaffold
import com.superkent.familydrugcabinet.util.HealthTwinHelper
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * Health Twin Screen - Smart medicine recommendations based on family profiles
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthTwinScreen(
    onBackClick: () -> Unit,
    onAddMedicineClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: HealthTwinViewModel = viewModel(
        factory = HealthTwinViewModel.provideFactory(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme = isSystemInDarkTheme()

    GlassScaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        stringResource(R.string.health_twin_title),
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.health_twin_back),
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // Summary Card
            item {
                HealthScoreCard(
                    score = uiState.analysis?.overallScore ?: 0,
                    fulfilledCount = uiState.analysis?.fulfilledCount ?: 0,
                    partialCount = uiState.analysis?.partialCount ?: 0,
                    missingCount = uiState.analysis?.missingCount ?: 0,
                    isDarkTheme = isDarkTheme
                )
            }

            // Critical Missing Section
            val criticalMissing = uiState.analysis?.criticalMissing ?: emptyList()
            if (criticalMissing.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.health_twin_urgent),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEF4444),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                
                items(criticalMissing) { recommendation ->
                    RecommendationCard(
                        recommendation = recommendation,
                        isDarkTheme = isDarkTheme,
                        onAddClick = onAddMedicineClick
                    )
                }
            }

            // Other Recommendations
            val otherRecommendations = uiState.analysis?.recommendations
                ?.filter { it !in criticalMissing } ?: emptyList()
            
            if (otherRecommendations.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.health_twin_other),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color.Black,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                
                items(otherRecommendations) { recommendation ->
                    RecommendationCard(
                        recommendation = recommendation,
                        isDarkTheme = isDarkTheme,
                        onAddClick = onAddMedicineClick
                    )
                }
            }

            // Empty state
            if ((uiState.analysis?.recommendations?.isEmpty()) == true) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.FamilyRestroom,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = if (isDarkTheme) Color.White.copy(alpha = 0.5f) 
                                      else Color.Black.copy(alpha = 0.3f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = stringResource(R.string.health_twin_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) 
                                       else Color.Black.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthScoreCard(
    score: Int,
    fulfilledCount: Int,
    partialCount: Int,
    missingCount: Int,
    isDarkTheme: Boolean
) {
    val scoreColor = when {
        score >= 80 -> Color(0xFF10B981) // Green
        score >= 50 -> Color(0xFFF59E0B) // Amber
        else -> Color(0xFFEF4444) // Red
    }

    BlurredGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.health_twin_score_title),
                style = MaterialTheme.typography.titleMedium,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.7f) 
                       else Color.Black.copy(alpha = 0.6f)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "$score",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = scoreColor
            )
            
            Text(
                text = "/ 100",
                style = MaterialTheme.typography.titleMedium,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.5f) 
                       else Color.Black.copy(alpha = 0.4f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    icon = Icons.Rounded.CheckCircle,
                    count = fulfilledCount,
                    label = stringResource(R.string.health_twin_fulfilled),
                    color = Color(0xFF10B981),
                    isDarkTheme = isDarkTheme
                )
                StatItem(
                    icon = Icons.Rounded.Warning,
                    count = partialCount,
                    label = stringResource(R.string.health_twin_partial),
                    color = Color(0xFFF59E0B),
                    isDarkTheme = isDarkTheme
                )
                StatItem(
                    icon = Icons.Rounded.Error,
                    count = missingCount,
                    label = stringResource(R.string.health_twin_missing),
                    color = Color(0xFFEF4444),
                    isDarkTheme = isDarkTheme
                )
            }
        }
    }
}

@Composable
private fun StatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    label: String,
    color: Color,
    isDarkTheme: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (isDarkTheme) Color.White else Color.Black
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) 
                   else Color.Black.copy(alpha = 0.5f)
        )
    }
}

@Composable
private fun RecommendationCard(
    recommendation: HealthTwinHelper.MedicineRecommendation,
    isDarkTheme: Boolean,
    onAddClick: () -> Unit
) {
    val statusColor = when (recommendation.status) {
        HealthTwinHelper.RecommendationStatus.FULFILLED -> Color(0xFF10B981)
        HealthTwinHelper.RecommendationStatus.PARTIAL -> Color(0xFFF59E0B)
        HealthTwinHelper.RecommendationStatus.MISSING -> Color(0xFFEF4444)
    }
    
    val priorityBadge = when (recommendation.priority) {
        HealthTwinHelper.Priority.HIGH -> stringResource(R.string.health_twin_priority_high)
        HealthTwinHelper.Priority.MEDIUM -> stringResource(R.string.health_twin_priority_medium)
        HealthTwinHelper.Priority.LOW -> stringResource(R.string.health_twin_priority_low)
    }

    BlurredGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        borderColor = statusColor.copy(alpha = 0.3f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = priorityBadge,
                    style = MaterialTheme.typography.labelSmall
                )
                
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = when (recommendation.status) {
                            HealthTwinHelper.RecommendationStatus.FULFILLED -> stringResource(R.string.health_twin_status_fulfilled)
                            HealthTwinHelper.RecommendationStatus.PARTIAL -> stringResource(R.string.health_twin_status_partial)
                            HealthTwinHelper.RecommendationStatus.MISSING -> stringResource(R.string.health_twin_status_missing)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Recommended medicines
            Text(
                text = recommendation.recommendedIngredients.joinToString(", "),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkTheme) Color.White else Color.Black
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Reason
            Text(
                text = recommendation.reason,
                style = MaterialTheme.typography.bodySmall,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.7f) 
                       else Color.Black.copy(alpha = 0.6f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Matched members
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = if (isDarkTheme) Color.White.copy(alpha = 0.5f) 
                          else Color.Black.copy(alpha = 0.4f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = recommendation.matchedMemberNames.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDarkTheme) Color.White.copy(alpha = 0.5f) 
                           else Color.Black.copy(alpha = 0.4f)
                )
            }
            
            // Missing medicines list
            if (recommendation.missingMedicines.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.health_twin_need_buy),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFEF4444)
                        )
                        Text(
                            text = recommendation.missingMedicines.joinToString(", "),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = if (isDarkTheme) Color.White else Color.Black
                        )
                    }
                    
                    IconButton(
                        onClick = onAddClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.add_medicine),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            // Existing medicines
            if (recommendation.existingMedicines.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.already_have, recommendation.existingMedicines.joinToString(", ")),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF10B981)
                )
            }
        }
    }
}

// ViewModel
class HealthTwinViewModel(
    private val database: AppDatabase
) : ViewModel() {

    data class UiState(
        val isLoading: Boolean = true,
        val analysis: HealthTwinHelper.HealthTwinAnalysis? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                database.memberDao().getAllMembers(),
                database.inventoryDao().getAllInventoryWithMedicine(),
                database.essentialMedicineRuleDao().getAllRules()
            ) { members, inventory, rules ->
                val analysis = HealthTwinHelper.analyzeFamily(members, inventory, rules)
                _uiState.update { it.copy(isLoading = false, analysis = analysis) }
            }.collect()
        }
    }

    companion object {
        fun provideFactory(context: android.content.Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val database = AppDatabase.getInstance(context)
                    return HealthTwinViewModel(database) as T
                }
            }
        }
    }
}
