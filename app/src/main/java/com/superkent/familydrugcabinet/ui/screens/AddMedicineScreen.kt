package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.superkent.familydrugcabinet.data.local.entity.*
import com.superkent.familydrugcabinet.ui.cabinet.AddMedicineStep
import com.superkent.familydrugcabinet.ui.cabinet.AddMedicineViewModel
import com.superkent.familydrugcabinet.ui.components.*
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Add Medicine Screen - 4-step wizard to add new medicine
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicineScreen(
    onBackClick: () -> Unit,
    onSuccess: () -> Unit,
    onScanClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: AddMedicineViewModel = viewModel(
        factory = AddMedicineViewModel.provideFactory(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme = isSystemInDarkTheme()
    
    // Handle success
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            onSuccess()
        }
    }
    
    // Duplicate warning dialog
    if (uiState.showDuplicateWarning) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDuplicateWarning() },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B)
                )
            },
            title = {
                Text(stringResource(R.string.add_duplicate_title))
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.add_duplicate_message))
                    uiState.duplicateMedicines.forEach { medicine ->
                        Text(
                            text = "• $medicine",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = stringResource(R.string.add_duplicate_confirm_question),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.dismissDuplicateWarning() }) {
                    Text(stringResource(R.string.add_duplicate_continue))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { viewModel.clearMonographSelection() }) {
                    Text(stringResource(R.string.add_duplicate_choose_other))
                }
            }
        )
    }
    
    GlassScaffold(
        topBar = {
            TopAppBar(
                title = {
                    val stepTitle = when (uiState.currentStep) {
                        AddMedicineStep.SELECT_GROUP -> stringResource(R.string.add_step_group)
                        AddMedicineStep.SELECT_MONOGRAPH -> stringResource(R.string.add_step_monograph)
                        AddMedicineStep.MEDICINE_INFO -> stringResource(R.string.add_step_info)
                        AddMedicineStep.INVENTORY_INFO -> stringResource(R.string.add_step_inventory)
                    }
                    Text(
                        text = stepTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (uiState.currentStep == AddMedicineStep.SELECT_GROUP) {
                                onBackClick()
                            } else {
                                viewModel.goToPreviousStep()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.add_back),
                            tint = if (isDarkTheme) Color.White else Color.Black
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onScanClick) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = stringResource(R.string.add_scan),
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
                    bottom = 80.dp  // Space for banner ads + system nav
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
                text = stringResource(R.string.add_step_indicator, if (uiState.currentStep.ordinal >= 2) uiState.currentStep.ordinal else uiState.currentStep.ordinal + 1),
                style = MaterialTheme.typography.bodySmall,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                       else Color.Black.copy(alpha = 0.5f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Step content
            Box(modifier = Modifier.weight(1f)) {
                when (uiState.currentStep) {
                    AddMedicineStep.SELECT_GROUP -> Step1SelectGroup(
                        groups = uiState.groups,
                        selectedGroup = uiState.selectedGroup,
                        onGroupSelect = { viewModel.selectGroup(it) },
                        isDarkTheme = isDarkTheme
                    )
                    AddMedicineStep.SELECT_MONOGRAPH -> Step2SelectMonograph(
                        monographs = uiState.monographs,
                        selectedMonograph = uiState.selectedMonograph,
                        isManualEntry = uiState.isManualEntry,
                        searchQuery = uiState.monographSearchQuery,
                        onSearchChange = { viewModel.updateMonographSearch(it) },
                        onMonographSelect = { viewModel.selectMonograph(it) },
                        onManualEntry = { viewModel.setManualEntry() },
                        isDarkTheme = isDarkTheme
                    )
                    AddMedicineStep.MEDICINE_INFO -> Step3MedicineInfo(
                        viewModel = viewModel,
                        uiState = uiState,
                        isDarkTheme = isDarkTheme,
                        onScanClick = onScanClick
                    )
                    AddMedicineStep.INVENTORY_INFO -> Step4InventoryInfo(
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
                    if (uiState.currentStep == AddMedicineStep.INVENTORY_INFO) {
                        viewModel.saveMedicine()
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
                        text = if (uiState.currentStep == AddMedicineStep.INVENTORY_INFO) 
                            stringResource(R.string.btn_save_medicine) else stringResource(R.string.btn_continue),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (uiState.currentStep == AddMedicineStep.INVENTORY_INFO)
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
private fun Step1SelectGroup(
    groups: List<MedicineGroupEntity>,
    selectedGroup: MedicineGroupEntity?,
    onGroupSelect: (MedicineGroupEntity) -> Unit,
    isDarkTheme: Boolean
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(groups) { group ->
            val isSelected = selectedGroup?.id == group.id
            val groupColor = getGroupColor(group.colorKey)
            
            BlurredGlassCard(
                modifier = Modifier.height(100.dp),
                shape = RoundedCornerShape(16.dp),
                borderColor = if (isSelected) groupColor else Color.Transparent,
                onClick = { onGroupSelect(group) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = getGroupIcon(group.iconKey),
                        contentDescription = null,
                        tint = groupColor,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = medicineGroupLabel(group.id, group.label),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                }
                
                if (isSelected) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopEnd
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = groupColor,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Step2SelectMonograph(
    monographs: List<DrugMonographEntity>,
    selectedMonograph: DrugMonographEntity?,
    isManualEntry: Boolean,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onMonographSelect: (DrugMonographEntity) -> Unit,
    onManualEntry: () -> Unit,
    isDarkTheme: Boolean
) {
    Column {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.add_search_ingredient)) },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Manual entry option
        BlurredGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            borderColor = if (isManualEntry) MaterialTheme.colorScheme.primary else Color.Transparent,
            onClick = onManualEntry
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.add_manual_entry),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                    Text(
                        text = stringResource(R.string.add_manual_entry_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.6f)
                               else Color.Black.copy(alpha = 0.5f)
                    )
                }
                if (isManualEntry) {
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Monograph list
        val filtered = monographs.filter {
            searchQuery.isBlank() || 
            it.activeIngredient.contains(searchQuery, ignoreCase = true)
        }
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered) { monograph ->
                val isSelected = selectedMonograph?.id == monograph.id
                
                BlurredGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    onClick = { onMonographSelect(monograph) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = monograph.activeIngredient,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isDarkTheme) Color.White else Color.Black
                            )
                            Text(
                                text = monograph.therapeuticClass,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (isSelected) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Step3MedicineInfo(
    viewModel: AddMedicineViewModel,
    uiState: com.superkent.familydrugcabinet.ui.cabinet.AddMedicineUiState,
    isDarkTheme: Boolean,
    onScanClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Scan button
        OutlinedButton(
            onClick = onScanClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.add_scan_box))
        }
        
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            color = if (isDarkTheme) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.05f)
        )
        
        OutlinedTextField(
            value = uiState.medicineName,
            onValueChange = { viewModel.updateMedicineName(it) },
            label = { Text(stringResource(R.string.add_name_label)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        
        OutlinedTextField(
            value = uiState.brandName,
            onValueChange = { viewModel.updateBrandName(it) },
            label = { Text(stringResource(R.string.add_brand_label)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        
        // Form dropdown
        var formExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = formExpanded,
            onExpandedChange = { formExpanded = it }
        ) {
            OutlinedTextField(
                value = uiState.form,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.add_form_label)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = formExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(
                expanded = formExpanded,
                onDismissRequest = { formExpanded = false }
            ) {
                viewModel.formOptions.forEach { form ->
                    DropdownMenuItem(
                        text = { Text(form) },
                        onClick = {
                            viewModel.updateForm(form)
                            formExpanded = false
                        }
                    )
                }
            }
        }
        
        OutlinedTextField(
            value = uiState.strength,
            onValueChange = { viewModel.updateStrength(it) },
            label = { Text(stringResource(R.string.add_strength_label)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        
        /* Hiding medical fields for rebranding
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { viewModel.updateIsPrescription(!uiState.isPrescription) }
            ) {
                Checkbox(
                    checked = uiState.isPrescription,
                    onCheckedChange = { viewModel.updateIsPrescription(it) }
                )
                Text(stringResource(R.string.add_prescription), color = if (isDarkTheme) Color.White else Color.Black)
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { viewModel.updateIsForChildren(!uiState.isForChildren) }
            ) {
                Checkbox(
                    checked = uiState.isForChildren,
                    onCheckedChange = { viewModel.updateIsForChildren(it) }
                )
                Text(stringResource(R.string.add_for_children), color = if (isDarkTheme) Color.White else Color.Black)
            }
        }
        */
        
        OutlinedTextField(
            value = uiState.notes,
            onValueChange = { viewModel.updateNotes(it) },
            label = { Text(stringResource(R.string.add_notes)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
private fun Step4InventoryInfo(
    viewModel: AddMedicineViewModel,
    uiState: com.superkent.familydrugcabinet.ui.cabinet.AddMedicineUiState,
    isDarkTheme: Boolean
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    var showDatePicker by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cabinet selection
        Text(
            text = stringResource(R.string.add_cabinet_label),
            style = MaterialTheme.typography.labelLarge,
            color = if (isDarkTheme) Color.White else Color.Black
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            uiState.cabinets.forEach { cabinet ->
                FilterChip(
                    selected = uiState.selectedCabinet?.id == cabinet.id,
                    onClick = { viewModel.selectCabinet(cabinet) },
                    label = { Text(cabinetLabel(cabinet.name)) }
                )
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.quantity,
                onValueChange = { viewModel.updateQuantity(it) },
                label = { Text(stringResource(R.string.add_quantity_label)) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            
            // Unit dropdown
            var unitExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = unitExpanded,
                onExpandedChange = { unitExpanded = it },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = uiState.unit,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.add_unit_label)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = unitExpanded,
                    onDismissRequest = { unitExpanded = false }
                ) {
                    viewModel.unitOptions.forEach { unit ->
                        DropdownMenuItem(
                            text = { Text(unit) },
                            onClick = {
                                viewModel.updateUnit(unit)
                                unitExpanded = false
                            }
                        )
                    }
                }
            }
        }
        
        // Expiry date
        OutlinedTextField(
            value = uiState.expiryDate?.format(dateFormatter) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.add_expiry_label)) },
            placeholder = { Text(stringResource(R.string.add_select_date)) },
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = stringResource(R.string.add_select_date))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        
        OutlinedTextField(
            value = uiState.locationNote,
            onValueChange = { viewModel.updateLocationNote(it) },
            label = { Text(stringResource(R.string.add_location_label)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        
        // Owner selection
        if (uiState.members.isNotEmpty()) {
            Text(
                text = stringResource(R.string.add_owner_label),
                style = MaterialTheme.typography.labelLarge,
                color = if (isDarkTheme) Color.White else Color.Black
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = uiState.selectedMember == null,
                    onClick = { viewModel.selectMember(null) },
                    label = { Text(stringResource(R.string.add_owner_family)) }
                )
                uiState.members.forEach { member ->
                    FilterChip(
                        selected = uiState.selectedMember?.id == member.id,
                        onClick = { viewModel.selectMember(member) },
                        label = { Text(member.name) }
                    )
                }
            }
        }
    }
    
    // Date picker dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.expiryDate?.let { 
                it.toEpochDay() * 24 * 60 * 60 * 1000 
            }
        )
        
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val date = LocalDate.ofEpochDay(millis / (24 * 60 * 60 * 1000))
                            viewModel.updateExpiryDate(date)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
