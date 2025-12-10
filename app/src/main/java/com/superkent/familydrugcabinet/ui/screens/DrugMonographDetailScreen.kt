package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.superkent.familydrugcabinet.ui.cabinet.DrugMonographDetailViewModel
import com.superkent.familydrugcabinet.ui.components.*
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R

/**
 * Drug Monograph Detail Screen - Shows comprehensive drug information
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrugMonographDetailScreen(
    monographId: Long,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: DrugMonographDetailViewModel = viewModel(
        factory = DrugMonographDetailViewModel.provideFactory(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme = isSystemInDarkTheme()
    val scrollState = rememberScrollState()
    
    GlassScaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.monograph?.activeIngredient ?: stringResource(R.string.monograph_default_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.monograph_back),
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
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            uiState.notFound -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.monograph_not_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                               else Color.Black.copy(alpha = 0.5f)
                    )
                }
            }
            
            else -> {
                val monograph = uiState.monograph!!
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = paddingValues.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 16.dp,
                            top = paddingValues.calculateTopPadding() + 8.dp,
                            end = paddingValues.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 16.dp,
                            bottom = 80.dp
                        )
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header Card
                    BlurredGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Text(
                                text = monograph.activeIngredient,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkTheme) Color.White else Color.Black,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = monograph.therapeuticClass,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            
                            // Tags
                            monograph.tags?.let { tags ->
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    tags.split(";").forEach { tag ->
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isDarkTheme) Color.White.copy(alpha = 0.1f)
                                                   else Color.Black.copy(alpha = 0.05f)
                                        ) {
                                            Text(
                                                text = tag.trim(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isDarkTheme) Color.White.copy(alpha = 0.7f)
                                                       else Color.Black.copy(alpha = 0.6f),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    // Indications Section
                    MonographSection(
                        title = stringResource(R.string.monograph_indications),
                        icon = Icons.Rounded.CheckCircle,
                        iconColor = Color(0xFF22C55E),
                        content = monograph.indicationsSummary,
                        isDarkTheme = isDarkTheme
                    )
                    
                    // Safety Summary Section
                    MonographSection(
                        title = stringResource(R.string.monograph_safety),
                        icon = Icons.Rounded.Info,
                        iconColor = Color(0xFF3B82F6),
                        content = monograph.safetySummary,
                        isDarkTheme = isDarkTheme
                    )
                    
                    // Side Effects Section
                    monograph.commonSideEffects?.let { sideEffects ->
                        MonographSection(
                            title = stringResource(R.string.monograph_side_effects),
                            icon = Icons.Rounded.ReportProblem,
                            iconColor = Color(0xFFF59E0B),
                            content = sideEffects,
                            isDarkTheme = isDarkTheme
                        )
                    }
                    
                    // Special Warnings Section
                    monograph.specialWarnings?.let { warnings ->
                        BlurredGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            borderColor = Color(0xFFEF4444).copy(alpha = 0.3f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.monograph_warnings),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFEF4444)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Text(
                                    text = warnings,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.9f)
                                           else Color.Black.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                    
                    // Disclaimer
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDarkTheme) Color.White.copy(alpha = 0.05f)
                                            else Color.Black.copy(alpha = 0.03f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = if (isDarkTheme) Color.White.copy(alpha = 0.4f)
                                      else Color.Black.copy(alpha = 0.3f),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.monograph_disclaimer),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDarkTheme) Color.White.copy(alpha = 0.5f)
                                       else Color.Black.copy(alpha = 0.4f)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun MonographSection(
    title: String,
    icon: ImageVector,
    iconColor: Color,
    content: String,
    isDarkTheme: Boolean
) {
    BlurredGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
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
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.85f)
                       else Color.Black.copy(alpha = 0.75f),
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.3
            )
        }
    }
}
