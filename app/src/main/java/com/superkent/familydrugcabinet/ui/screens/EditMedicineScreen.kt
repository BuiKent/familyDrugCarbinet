package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.ui.components.BlurredGlassCard
import com.superkent.familydrugcabinet.ui.components.GlassScaffold
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class EditMedicineUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val notFound: Boolean = false,
    val medicineName: String = "",
    val brandName: String = "",
    val strength: String = "",
    val form: String = "",
    val quantity: String = "",
    val unit: String = "viên",
    val expiryDate: LocalDate? = null,
    val locationNote: String = "",
    val notes: String = ""
)

class EditMedicineViewModel(
    private val database: AppDatabase,
    private val inventoryId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditMedicineUiState())
    val uiState: StateFlow<EditMedicineUiState> = _uiState.asStateFlow()

    init {
        loadMedicine()
    }

    private fun loadMedicine() {
        viewModelScope.launch {
            database.inventoryDao().getInventoryItem(inventoryId).firstOrNull()?.let { item ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        medicineName = item.medicineName,
                        brandName = "",
                        strength = item.strength ?: "",
                        form = item.form,
                        quantity = item.inventory.quantity.toInt().toString(),
                        unit = item.inventory.unit,
                        expiryDate = item.inventory.expiryDate,
                        locationNote = item.inventory.locationNote ?: "",
                        notes = ""
                    )
                }
            } ?: run {
                _uiState.update { it.copy(isLoading = false, notFound = true) }
            }
        }
    }

    fun updateQuantity(value: String) {
        _uiState.update { it.copy(quantity = value) }
    }

    fun updateUnit(value: String) {
        _uiState.update { it.copy(unit = value) }
    }

    fun updateLocationNote(value: String) {
        _uiState.update { it.copy(locationNote = value) }
    }

    fun updateExpiryDate(date: LocalDate?) {
        _uiState.update { it.copy(expiryDate = date) }
    }

    fun save() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            
            val state = _uiState.value
            val quantity = state.quantity.toFloatOrNull() ?: 0f
            
            database.inventoryDao().updateInventoryQuantity(
                inventoryId, quantity
            )
            
            // Update location note if changed
            val currentItem = database.inventoryDao().getInventoryItem(inventoryId).firstOrNull()
            if (currentItem != null) {
                database.inventoryDao().updateInventoryItem(
                    id = inventoryId,
                    quantity = quantity,
                    expiryDate = state.expiryDate,
                    locationNote = state.locationNote.ifBlank { null }
                )
            }
            
            _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
        }
    }

    fun delete() {
        viewModelScope.launch {
            database.inventoryDao().deleteById(inventoryId)
            _uiState.update { it.copy(saveSuccess = true) }
        }
    }

    companion object {
        fun provideFactory(context: android.content.Context, inventoryId: Long): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val database = AppDatabase.getInstance(context)
                    return EditMedicineViewModel(database, inventoryId) as T
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMedicineScreen(
    inventoryId: Long,
    onBackClick: () -> Unit,
    onSuccess: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: EditMedicineViewModel = viewModel(
        factory = EditMedicineViewModel.provideFactory(context, inventoryId)
    )
    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme = isSystemInDarkTheme()
    val scrollState = rememberScrollState()
    
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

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
                        text = stringResource(R.string.edit_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.edit_back),
                            tint = if (isDarkTheme) Color.White else Color.Black
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.edit_delete),
                            tint = Color(0xFFEF4444)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.notFound -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.edit_not_found), color = Color.Gray)
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Medicine name (readonly)
                    BlurredGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.edit_medicine_name),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.Gray
                            )
                            Text(
                                text = uiState.medicineName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkTheme) Color.White else Color.Black
                            )
                            if (uiState.strength.isNotBlank()) {
                                Text(
                                    text = "${uiState.form} - ${uiState.strength}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
                                )
                            }
                        }
                    }

                    // Quantity
                    OutlinedTextField(
                        value = uiState.quantity,
                        onValueChange = { viewModel.updateQuantity(it) },
                        label = { Text(stringResource(R.string.edit_quantity)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            Text(
                                text = uiState.unit,
                                modifier = Modifier.padding(end = 12.dp),
                                color = Color.Gray
                            )
                        }
                    )

                    // Expiry Date
                    OutlinedTextField(
                        value = uiState.expiryDate?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) ?: "",
                        onValueChange = {},
                        label = { Text(stringResource(R.string.edit_expiry)) },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                            }
                        }
                    )

                    // Location Note
                    OutlinedTextField(
                        value = uiState.locationNote,
                        onValueChange = { viewModel.updateLocationNote(it) },
                        label = { Text(stringResource(R.string.edit_location)) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(stringResource(R.string.edit_location_placeholder)) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Save button
                    Button(
                        onClick = { viewModel.save() },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isSaving,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Rounded.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.edit_save))
                        }
                    }

                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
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
            title = { Text(stringResource(R.string.edit_delete_title)) },
            text = { Text(stringResource(R.string.edit_delete_message, uiState.medicineName)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.delete()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text(stringResource(R.string.edit_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            }
        )
    }

    // Date picker
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.expiryDate?.toEpochDay()?.times(86400000L)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = LocalDate.ofEpochDay(millis / 86400000L)
                        viewModel.updateExpiryDate(date)
                    }
                    showDatePicker = false
                }) {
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
