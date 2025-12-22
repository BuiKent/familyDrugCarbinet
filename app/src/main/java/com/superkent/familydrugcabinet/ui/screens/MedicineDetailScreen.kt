package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.ui.cabinet.MedicineDetailViewModel
import com.superkent.familydrugcabinet.presentation.cabinet.ExpiryStatus
import com.superkent.familydrugcabinet.ui.components.*
import com.superkent.familydrugcabinet.ui.model.UiSafetyCheckResult

/**
 * Medicine Detail Screen - Shows comprehensive medicine information
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineDetailScreen(
    inventoryId: Long,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDrugReferenceClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: MedicineDetailViewModel = viewModel(
        factory = MedicineDetailViewModel.provideFactory(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme = isSystemInDarkTheme()
    val scrollState = rememberScrollState()
    
    var showTakeDoseDialog by remember { mutableStateOf(false) }
    var showAddStockDialog by remember { mutableStateOf(false) }
    
    val groupColor = getGroupColor(uiState.groupColorKey)
    
    GlassScaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.detail_back),
                            tint = if (isDarkTheme) Color.White else Color.Black
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onEditClick) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.detail_edit),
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
                        text = stringResource(R.string.detail_not_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                               else Color.Black.copy(alpha = 0.5f)
                    )
                }
            }
            
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = paddingValues.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                            top = paddingValues.calculateTopPadding(),
                            end = paddingValues.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                            bottom = 80.dp
                        )
                        .verticalScroll(scrollState)
                ) {
                    // Header with medicine visual
                    MedicineHeader(
                        name = uiState.name,
                        brandName = uiState.brandName,
                        form = uiState.form,
                        strength = uiState.strength,
                        groupLabel = uiState.groupLabel,
                        groupColor = groupColor,
                        isPrescription = uiState.isPrescription,
                        isForChildren = uiState.isForChildren,
                        isDarkTheme = isDarkTheme
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Inventory Section
                    SectionCard(
                        title = stringResource(R.string.detail_inventory),
                        icon = Icons.Rounded.Inventory,
                        isDarkTheme = isDarkTheme
                    ) {
                        InventoryInfo(
                            quantity = uiState.quantity,
                            unit = uiState.unit,
                            expiryDisplay = uiState.expiryDisplay,
                            expiryStatus = uiState.expiryStatus,
                            locationNote = uiState.locationNote,
                            isDarkTheme = isDarkTheme
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showTakeDoseDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = groupColor
                                ),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Remove,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.detail_take_dose))
                            }
                            
                            OutlinedButton(
                                onClick = { showAddStockDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.detail_add_stock))
                            }
                        }
                    }
                    
                    /* Hiding medical sections for rebranding
                    // Drug Info Section (if monograph available)
                    if (uiState.activeIngredient != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        SectionCard(
                            title = stringResource(R.string.detail_drug_info),
                            icon = Icons.Rounded.Info,
                            isDarkTheme = isDarkTheme
                        ) {
                            DrugInfo(
                                activeIngredient = uiState.activeIngredient,
                                therapeuticClass = uiState.therapeuticClass,
                                indicationsSummary = uiState.indicationsSummary,
                                isDarkTheme = isDarkTheme
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            TextButton(
                                onClick = onDrugReferenceClick,
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text(stringResource(R.string.detail_view_monograph))
                                Icon(
                                    Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    */
                    
                    /* Hiding medical sections for rebranding
                    // Family Member Safety Warnings (Allergy, Pregnancy, etc.)
                    if (uiState.safetyWarnings.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        SectionCard(
                            title = stringResource(R.string.detail_family_warnings),
                            icon = Icons.Filled.Warning,
                            iconColor = if (uiState.hasHighSeverityWarning) Color(0xFFEF4444) else Color(0xFFF59E0B),
                            isDarkTheme = isDarkTheme
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                uiState.safetyWarnings.forEach { warning ->
                                    val warningColor = when (warning.severity) {
                                        com.superkent.familydrugcabinet.core.WarningSeverity.HIGH -> Color(0xFFEF4444)
                                        com.superkent.familydrugcabinet.core.WarningSeverity.MEDIUM -> Color(0xFFF59E0B)
                                        else -> Color(0xFF3B82F6)
                                    }
                                    
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = warningColor.copy(alpha = 0.15f)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = when (warning.type) {
                                                    com.superkent.familydrugcabinet.core.WarningType.ALLERGY -> Icons.Rounded.Warning
                                                    com.superkent.familydrugcabinet.core.WarningType.PREGNANCY -> Icons.Default.ChildCare
                                                    com.superkent.familydrugcabinet.core.WarningType.BREASTFEEDING -> Icons.Default.ChildCare
                                                    else -> Icons.Rounded.Info
                                                },
                                                contentDescription = null,
                                                tint = warningColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = if (warning.messageArgs.isEmpty()) {
                                                    stringResource(warning.messageResId)
                                                } else {
                                                    stringResource(warning.messageResId, *warning.messageArgs.toTypedArray())
                                                },
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isDarkTheme) Color.White else Color.Black
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    */
                    
                    /* Hiding medical sections for rebranding
                    // Drug Interactions Warning
                    if (uiState.drugInteractions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        val hasHigh = com.superkent.familydrugcabinet.ui.model.UiMappers.hasHighSeverityInteraction(uiState.drugInteractions)
                        val headerColor = if (hasHigh) Color(0xFFEF4444) else Color(0xFFF59E0B)
                        
                        SectionCard(
                            title = stringResource(R.string.detail_drug_interactions),
                            icon = Icons.Rounded.Warning,
                            iconColor = headerColor,
                            isDarkTheme = isDarkTheme
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                uiState.drugInteractions.forEach { interaction ->
                                    val severityColor = Color(com.superkent.familydrugcabinet.ui.model.UiMappers.getSeverityColor(interaction.severity))
                                    val severityTextResId = com.superkent.familydrugcabinet.ui.model.UiMappers.getSeverityTextResId(interaction.severity)
                                    val severityText = stringResource(severityTextResId)
                                    val otherDrug = if (interaction.drugA.equals(uiState.activeIngredient, ignoreCase = true)) interaction.drugB else interaction.drugA
                                    
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = severityColor.copy(alpha = 0.1f)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Warning,
                                                    contentDescription = null,
                                                    tint = severityColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = severityText.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = severityColor
                                                )
                                            }
                                            
                                            Spacer(modifier = Modifier.height(4.dp))
                                            
                                            Text(
                                                text = stringResource(R.string.interaction_with, otherDrug),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDarkTheme) Color.White else Color.Black
                                            )
                                            
                                            Spacer(modifier = Modifier.height(2.dp))
                                            
                                            Text(
                                                text = interaction.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isDarkTheme) Color.White.copy(alpha = 0.9f) else Color.Black.copy(alpha = 0.8f)
                                            )
                                            
                                            Spacer(modifier = Modifier.height(6.dp))
                                            
                                            Row(verticalAlignment = Alignment.Top) {
                                                 Icon(
                                                     imageVector = Icons.Rounded.Info,
                                                     contentDescription = null,
                                                     tint = if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.6f),
                                                     modifier = Modifier.size(14.dp)
                                                 )
                                                 Spacer(modifier = Modifier.width(4.dp))
                                                 Text(
                                                    text = interaction.recommendation,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else Color.Black.copy(alpha = 0.6f)
                                                 )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    */

                    /* Hiding medical sections for rebranding
                    // Safety Section
                    if (uiState.safetySummary != null || uiState.specialWarnings != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        SectionCard(
                            title = stringResource(R.string.detail_safety_notes),
                            icon = Icons.Rounded.Warning,
                            iconColor = Color(0xFFF59E0B),
                            isDarkTheme = isDarkTheme
                        ) {
                            SafetyInfo(
                                safetySummary = uiState.safetySummary,
                                commonSideEffects = uiState.commonSideEffects,
                                specialWarnings = uiState.specialWarnings,
                                isDarkTheme = isDarkTheme
                            )
                        }
                    }
                    */
                    
                    // Notes Section
                    if (!uiState.notes.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        SectionCard(
                            title = stringResource(R.string.detail_notes),
                            icon = Icons.AutoMirrored.Rounded.Notes,
                            isDarkTheme = isDarkTheme
                        ) {
                            Text(
                                text = uiState.notes!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isDarkTheme) Color.White.copy(alpha = 0.8f)
                                       else Color.Black.copy(alpha = 0.7f)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
    
    // Take Dose Dialog
    if (showTakeDoseDialog) {
        TakeDoseDialog(
            medicineName = uiState.name,
            currentQuantity = uiState.quantity,
            unit = uiState.unit,
            members = uiState.members,
            checkSafety = viewModel::checkDoseSafety,
            onConfirm = { amount, memberId, notes ->
                viewModel.logUsageDose(amount, memberId, notes)
                showTakeDoseDialog = false
            },
            onDismiss = { showTakeDoseDialog = false }
        )
    }
    
    // Add Stock Dialog
    if (showAddStockDialog) {
        AddStockDialog(
            medicineName = uiState.name,
            currentQuantity = uiState.quantity,
            unit = uiState.unit,
            onConfirm = { amount ->
                viewModel.addStock(amount)
                showAddStockDialog = false
            },
            onDismiss = { showAddStockDialog = false }
        )
    }
}

@Composable
private fun MedicineHeader(
    name: String,
    brandName: String?,
    form: String,
    strength: String?,
    groupLabel: String,
    groupColor: Color,
    isPrescription: Boolean,
    isForChildren: Boolean,
    isDarkTheme: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Medicine visual box
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            groupColor.copy(alpha = 0.3f),
                            groupColor.copy(alpha = 0.15f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Inventory2,
                contentDescription = null,
                tint = groupColor,
                modifier = Modifier.size(56.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Name
        Text(
            text = name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = if (isDarkTheme) Color.White else Color.Black,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        
        // Brand name
        brandName?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                       else Color.Black.copy(alpha = 0.5f)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Tags
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TagChip(text = form, color = groupColor)
            strength?.let { TagChip(text = it, color = groupColor) }
            if (isPrescription) {
                TagChip(text = stringResource(R.string.detail_tag_prescription), color = Color(0xFFEF4444))
            }
            if (isForChildren) {
                TagChip(text = stringResource(R.string.detail_tag_children), color = Color(0xFF06B6D4))
            }
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = groupLabel,
            style = MaterialTheme.typography.bodySmall,
            color = groupColor
        )
    }
}

@Composable
private fun TagChip(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    isDarkTheme: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    BlurredGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp)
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
            
            content()
        }
    }
}

@Composable
private fun InventoryInfo(
    quantity: Float,
    unit: String,
    expiryDisplay: String,
    expiryStatus: ExpiryStatus,
    locationNote: String?,
    isDarkTheme: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = stringResource(R.string.detail_quantity),
                style = MaterialTheme.typography.bodySmall,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                       else Color.Black.copy(alpha = 0.5f)
            )
            Text(
                text = "${quantity.toInt()} $unit",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color.White else Color.Black
            )
        }
        
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stringResource(R.string.detail_expiry_date),
                style = MaterialTheme.typography.bodySmall,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                       else Color.Black.copy(alpha = 0.5f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(expiryStatus, size = 8)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = expiryDisplay,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = getExpiryColor(expiryStatus)
                )
            }
        }
    }
    
    locationNote?.let {
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Place,
                contentDescription = null,
                tint = if (isDarkTheme) Color.White.copy(alpha = 0.4f)
                      else Color.Black.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                       else Color.Black.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun DrugInfo(
    activeIngredient: String?,
    therapeuticClass: String?,
    indicationsSummary: String?,
    isDarkTheme: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        activeIngredient?.let {
            InfoRow(label = stringResource(R.string.detail_active_ingredient), value = it, isDarkTheme = isDarkTheme)
        }
        therapeuticClass?.let {
            InfoRow(label = stringResource(R.string.detail_therapeutic_class), value = it, isDarkTheme = isDarkTheme)
        }
        indicationsSummary?.let {
            InfoRow(label = stringResource(R.string.detail_indications), value = it, isDarkTheme = isDarkTheme)
        }
    }
}

@Composable
private fun SafetyInfo(
    safetySummary: String?,
    commonSideEffects: String?,
    specialWarnings: String?,
    isDarkTheme: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        safetySummary?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.8f)
                       else Color.Black.copy(alpha = 0.7f)
            )
        }
        commonSideEffects?.let {
            InfoRow(label = stringResource(R.string.detail_side_effects), value = it, isDarkTheme = isDarkTheme)
        }
        specialWarnings?.let {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF59E0B).copy(alpha = 0.1f)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.9f)
                               else Color.Black.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, isDarkTheme: Boolean) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isDarkTheme) Color.White.copy(alpha = 0.5f)
                   else Color.Black.copy(alpha = 0.4f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isDarkTheme) Color.White.copy(alpha = 0.9f)
                   else Color.Black.copy(alpha = 0.8f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TakeDoseDialog(
    medicineName: String,
    currentQuantity: Float,
    unit: String,
    members: List<com.superkent.familydrugcabinet.data.local.entity.MemberEntity>,
    checkSafety: suspend (Long?, Float) -> UiSafetyCheckResult,
    onConfirm: (Float, Long?, String?) -> Unit,
    onDismiss: () -> Unit
) {
    var amountStr by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }
    
    // Default to first member if available (should be Owner or Head of household usually)
    var selectedMemberId by remember { mutableStateOf<Long?>(members.firstOrNull()?.id) }
    var memberExpanded by remember { mutableStateOf(false) }
    
    // Safety check
    var safetyResult by remember { mutableStateOf<UiSafetyCheckResult?>(null) }
    var isChecking by remember { mutableStateOf(false) }
    
    LaunchedEffect(amountStr, selectedMemberId) {
        val qty = amountStr.toFloatOrNull() ?: 0f
        if (qty > 0) {
            isChecking = true
            safetyResult = null // Reset while checking? Or keep old? Better clear to avoid confusion.
            kotlinx.coroutines.delay(300) // Debounce
            safetyResult = checkSafety(selectedMemberId, qty)
            isChecking = false
        } else {
            safetyResult = null
        }
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_take_title, medicineName)) },
        text = {
            Column {
                Text(stringResource(R.string.dialog_current_quantity, currentQuantity.toInt(), unit))
                Spacer(modifier = Modifier.height(16.dp))
                
                // Member Selection using ExposedDropdownMenuBox style customized
                if (members.isNotEmpty()) {
                    val selectedMember = members.find { it.id == selectedMemberId }
                    
                    ExposedDropdownMenuBox(
                        expanded = memberExpanded,
                        onExpandedChange = { memberExpanded = !memberExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedMember?.name ?: stringResource(R.string.dialog_guest),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.dialog_user)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = memberExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        
                        ExposedDropdownMenu(
                            expanded = memberExpanded,
                            onDismissRequest = { memberExpanded = false }
                        ) {
                            members.forEach { member ->
                                DropdownMenuItem(
                                    text = { Text(member.name) },
                                    onClick = {
                                        selectedMemberId = member.id
                                        memberExpanded = false
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.dialog_guest)) },
                                onClick = {
                                    selectedMemberId = null
                                    memberExpanded = false
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(stringResource(R.string.dialog_dose_amount, unit)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Safety Warnings
                AnimatedVisibility(visible = safetyResult != null) {
                    safetyResult?.let { result ->
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            // Errors
                            result.errors.forEach { error ->
                                val errorText = if (error.messageArgs.isEmpty()) {
                                    stringResource(error.messageResId)
                                } else {
                                    stringResource(error.messageResId, *error.messageArgs.toTypedArray())
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Cancel, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            // Warnings
                            result.warnings.forEach { warning ->
                                val warningText = if (warning.messageArgs.isEmpty()) {
                                    stringResource(warning.messageResId)
                                } else {
                                    stringResource(warning.messageResId, *warning.messageArgs.toTypedArray())
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Warning, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(warningText, color = Color(0xFFF59E0B), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.dialog_notes_optional)) },
                    placeholder = { Text(stringResource(R.string.dialog_notes_placeholder)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val hasErrors = safetyResult?.errors?.isNotEmpty() == true
            Button(
                onClick = {
                    val qty = amountStr.toFloatOrNull() ?: 0f
                    if (qty > 0 && qty <= currentQuantity) {
                        onConfirm(qty, selectedMemberId, notes.ifBlank { null })
                    }
                },
                enabled = !hasErrors // Block if dangerous
            ) {
                Text(if (hasErrors) stringResource(R.string.dialog_unsafe) else stringResource(R.string.dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        }
    )
}

@Composable
private fun AddStockDialog(
    medicineName: String,
    currentQuantity: Float,
    unit: String,
    onConfirm: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    var amount by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_add_title, medicineName)) },
        text = {
            Column {
                Text(stringResource(R.string.dialog_current_quantity, currentQuantity.toInt(), unit))
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(stringResource(R.string.dialog_add_amount, unit)) },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.dialog_add_placeholder)) }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = amount.toFloatOrNull() ?: 0f
                    if (qty > 0) {
                        onConfirm(qty)
                    }
                }
            ) {
                Text(stringResource(R.string.dialog_add_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        }
    )
}
