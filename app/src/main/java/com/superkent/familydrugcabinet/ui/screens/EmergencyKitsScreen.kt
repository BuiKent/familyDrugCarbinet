package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.superkent.familydrugcabinet.data.local.PresetKitData
import com.superkent.familydrugcabinet.data.local.entity.*
import com.superkent.familydrugcabinet.ui.cabinet.EmergencyKitViewModel
import com.superkent.familydrugcabinet.ui.components.BlurredGlassCard
import com.superkent.familydrugcabinet.ui.components.GlassScaffold
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyKitsScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: EmergencyKitViewModel = viewModel(
        factory = EmergencyKitViewModel.provideFactory(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme = isSystemInDarkTheme()

    // Show kit detail if selected
    val selectedKit = uiState.selectedKitForItems
    if (selectedKit != null) {
        KitDetailScreen(
            kit = selectedKit,
            items = uiState.kitItems,
            onBackClick = { viewModel.clearSelectedKit() },
            onToggleItem = { viewModel.toggleItemChecked(it) },
            onAddItem = { viewModel.addCustomItem(it) },
            onDeleteItem = { viewModel.deleteItem(it) },
            onDeleteKit = { viewModel.deleteKit(selectedKit) },
            onMarkChecked = { viewModel.markKitAsChecked(selectedKit) },
            isDarkTheme = isDarkTheme
        )
        return
    }

    GlassScaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.kit_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.kit_back),
                            tint = if (isDarkTheme) Color.White else Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showCreateDialog() },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.kit_add_new))
            }
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.kits.isEmpty()) {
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
                    Text(
                        text = "🎒",
                        fontSize = 64.sp
                    )
                    Text(
                        text = stringResource(R.string.kit_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                    Text(
                        text = stringResource(R.string.kit_empty_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                    Button(onClick = { viewModel.showCreateDialog() }) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.kit_add_new))
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.kits) { kit ->
                    KitCard(
                        kit = kit,
                        onClick = { viewModel.selectKit(kit) },
                        isDarkTheme = isDarkTheme
                    )
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }

    // Create kit dialog
    if (uiState.showCreateDialog) {
        CreateKitDialog(
            onDismiss = { viewModel.hideCreateDialog() },
            onCreate = { name, type -> viewModel.createKit(name, type) }
        )
    }
}

@Composable
private fun KitCard(
    kit: EmergencyKitEntity,
    onClick: () -> Unit,
    isDarkTheme: Boolean
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    
    BlurredGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = kit.iconEmoji,
                fontSize = 40.sp
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = kit.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) Color.White else Color.Black
                )
                Text(
                    text = stringResource(R.string.kit_created, kit.createdAt.format(dateFormatter)),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                kit.lastCheckedAt?.let { lastChecked ->
                    Text(
                        text = stringResource(R.string.kit_checked, lastChecked.format(dateFormatter)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateKitDialog(
    onDismiss: () -> Unit,
    onCreate: (String, KitType) -> Unit
) {
    var selectedType by remember { mutableStateOf(KitType.TRAVEL) }
    var customName by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.kit_create_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.kit_select_type), fontWeight = FontWeight.Medium)
                
                KitType.entries.forEach { type ->
                    val info = PresetKitData.getKitTypeInfo(type)
                    val title = stringResource(info.titleResId)
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { 
                            selectedType = type
                            if (type != KitType.CUSTOM) {
                                customName = title
                            }
                        },
                        label = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(info.emoji)
                                Text(title)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text(stringResource(R.string.kit_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            val defaultTitle = stringResource(PresetKitData.getKitTypeInfo(selectedType).titleResId)
            Button(
                onClick = { onCreate(customName.ifBlank { defaultTitle }, selectedType) },
                enabled = customName.isNotBlank() || selectedType != KitType.CUSTOM
            ) {
                Text(stringResource(R.string.kit_create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KitDetailScreen(
    kit: EmergencyKitEntity,
    items: List<KitItemEntity>,
    onBackClick: () -> Unit,
    onToggleItem: (KitItemEntity) -> Unit,
    onAddItem: (String) -> Unit,
    onDeleteItem: (KitItemEntity) -> Unit,
    onDeleteKit: () -> Unit,
    onMarkChecked: () -> Unit,
    isDarkTheme: Boolean
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    
    val checkedCount = items.count { it.isChecked }
    val totalCount = items.size
    val progress = if (totalCount > 0) checkedCount.toFloat() / totalCount else 0f

    GlassScaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(kit.iconEmoji)
                        Text(
                            text = kit.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color.White else Color.Black
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.kit_back),
                            tint = if (isDarkTheme) Color.White else Color.Black
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.kit_delete),
                            tint = Color(0xFFEF4444)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.kit_add_item))
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Progress card
            item {
                BlurredGlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.kit_progress),
                                fontWeight = FontWeight.Medium,
                                color = if (isDarkTheme) Color.White else Color.Black
                            )
                            Text(
                                text = "$checkedCount / $totalCount",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            trackColor = Color.Gray.copy(alpha = 0.2f)
                        )
                        
                        if (progress >= 1f) {
                            Button(
                                onClick = onMarkChecked,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.kit_mark_checked))
                            }
                        }
                    }
                }
            }
            
            // Checklist items
            items(items, key = { it.id }) { item ->
                ChecklistItem(
                    item = item,
                    onClick = { onToggleItem(item) },
                    onDelete = { onDeleteItem(item) },
                    isDarkTheme = isDarkTheme
                )
            }
            
            // Empty state
            if (items.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.kit_empty_items),
                            color = Color.Gray
                        )
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
    
    // Add item dialog
    if (showAddDialog) {
        var newItemName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(stringResource(R.string.kit_add_item_title)) },
            text = {
                OutlinedTextField(
                    value = newItemName,
                    onValueChange = { newItemName = it },
                    label = { Text(stringResource(R.string.kit_item_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddItem(newItemName)
                        showAddDialog = false
                    },
                    enabled = newItemName.isNotBlank()
                ) {
                    Text(stringResource(R.string.kit_add))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            }
        )
    }
    
    // Delete confirmation
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            icon = {
                Icon(
                    Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = Color(0xFFEF4444)
                )
            },
            title = { Text(stringResource(R.string.kit_delete_title)) },
            text = { Text(stringResource(R.string.kit_delete_message, kit.name)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteKit()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEF4444)
                    )
                ) {
                    Text(stringResource(R.string.kit_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            }
        )
    }
}

@Composable
private fun ChecklistItem(
    item: KitItemEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    isDarkTheme: Boolean
) {
    BlurredGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isChecked,
                onCheckedChange = { onClick() }
            )
            
            Text(
                text = item.categoryLabel,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = if (isDarkTheme) Color.White else Color.Black,
                textDecoration = if (item.isChecked) TextDecoration.LineThrough else null
            )
            
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.drug_ref_clear),
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
