package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.data.local.entity.MemberEntity
import com.superkent.familydrugcabinet.ui.cabinet.MemberManagementUiState
import com.superkent.familydrugcabinet.ui.cabinet.MemberManagementViewModel
import com.superkent.familydrugcabinet.ui.components.AppButton
import com.superkent.familydrugcabinet.ui.components.AppOutlinedTextField
import com.superkent.familydrugcabinet.ui.components.BlurredGlassCard
import com.superkent.familydrugcabinet.ui.components.GlassScaffold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberManagementScreen(
    viewModel: MemberManagementViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    GlassScaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.member_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.startAddMember() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.member_add))
            }
        }
    ) { innerPadding ->
        
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.members) { member ->
                MemberCard(
                    member = member,
                    onClick = { viewModel.startEditMember(member) },
                    onDelete = { viewModel.deleteMember(member) }
                )
            }
            
            if (uiState.members.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.member_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
            
            // Padding footer for FAB
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }

        if (uiState.isEditing) {
            EditMemberDialog(
                uiState = uiState,
                viewModel = viewModel,
                onDismiss = { viewModel.cancelEdit() }
            )
        }
    }
}

@Composable
fun MemberCard(
    member: MemberEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    BlurredGlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar placeholder
            Surface(
                shape = androidx.compose.foundation.shape.CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = member.name.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.name,
                    style = MaterialTheme.typography.titleMedium
                )
                if (member.yearOfBirth != null || member.weightKg != null) {
                    val info = listOfNotNull(
                        member.yearOfBirth?.let { year -> stringResource(R.string.member_born_year, year) },
                        member.weightKg?.let { "${it}kg" }
                    ).joinToString(" • ")
                    Text(
                        text = info,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete, 
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun EditMemberDialog(
    uiState: MemberManagementUiState,
    viewModel: MemberManagementViewModel,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BlurredGlassCard(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(16.dp)
                .heightIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = if (uiState.selectedMember == null) stringResource(R.string.member_add_title) else stringResource(R.string.member_edit_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AppOutlinedTextField(
                        value = uiState.name,
                        onValueChange = viewModel::updateName,
                        label = stringResource(R.string.member_name),
                        error = uiState.nameErrorResId?.let { stringResource(it) }
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AppOutlinedTextField(
                            value = uiState.birthYear,
                            onValueChange = viewModel::updateBirthYear,
                            label = stringResource(R.string.member_birth_year),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        
                        AppOutlinedTextField(
                            value = uiState.weight,
                            onValueChange = viewModel::updateWeight,
                            label = stringResource(R.string.member_weight_kg),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    
                    /* Hiding medical fields for rebranding
                    AppOutlinedTextField(
                        value = uiState.allergies,
                        onValueChange = viewModel::updateAllergies,
                        label = stringResource(R.string.member_allergies),
                        placeholder = stringResource(R.string.member_allergies_hint),
                        minLines = 2
                    )
                    
                    AppOutlinedTextField(
                        value = uiState.conditions,
                        onValueChange = viewModel::updateConditions,
                        label = stringResource(R.string.member_conditions),
                        placeholder = stringResource(R.string.member_conditions_hint),
                        minLines = 2
                    )
                    */

                    AppOutlinedTextField(
                        value = uiState.notes,
                        onValueChange = viewModel::updateNotes,
                        label = stringResource(R.string.member_notes),
                        minLines = 2
                    )
                    
                    /* Hiding medical fields for rebranding
                    // Toggle for Special conditions (Female implied generally, but useful for profiles)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.updatePregnant(!uiState.isPregnant) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = uiState.isPregnant,
                            onCheckedChange = { viewModel.updatePregnant(it) }
                        )
                        Text(stringResource(R.string.member_pregnant))
                    }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.updateBreastfeeding(!uiState.isBreastfeeding) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = uiState.isBreastfeeding,
                            onCheckedChange = { viewModel.updateBreastfeeding(it) }
                        )
                        Text(stringResource(R.string.member_breastfeeding))
                    }
                    */
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.dialog_cancel))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    AppButton(
                        text = stringResource(R.string.member_save),
                        onClick = { viewModel.saveMember() },
                        enabled = !uiState.isSaving
                    )
                }
            }
        }
    }
}
