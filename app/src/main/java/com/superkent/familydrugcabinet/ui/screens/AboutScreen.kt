package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.superkent.familydrugcabinet.BuildConfig
import com.superkent.familydrugcabinet.ui.components.BlurredGlassCard
import com.superkent.familydrugcabinet.ui.components.GlassScaffold
import com.superkent.familydrugcabinet.ui.theme.ElectricCyan
import com.superkent.familydrugcabinet.ui.theme.TextDark
import com.superkent.familydrugcabinet.ui.theme.LightTextPrimary
import com.superkent.familydrugcabinet.ui.theme.LightTextSecondary
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R

/**
 * About Screen - Displays app information, version, and credits
 */
@Composable
fun AboutScreen(
    onBackClick: () -> Unit
) {
    val isDarkTheme = isSystemInDarkTheme()
    val textColor = if (isDarkTheme) Color.White else TextDark
    val cardTextColor = if (isDarkTheme) Color.White else LightTextPrimary
    val cardSubTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else LightTextSecondary
    
    GlassScaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.about_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.about_back),
                            tint = textColor
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = textColor,
                    actionIconContentColor = textColor
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App Icon & Name
            BlurredGlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MedicalServices,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = ElectricCyan
                    )
                    
                    Text(
                        text = stringResource(R.string.about_app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = cardTextColor
                    )
                    
                    Text(
                        text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.bodyMedium,
                        color = cardSubTextColor
                    )
                }
            }
            
            // Description
            BlurredGlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.about_description_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = cardTextColor
                    )
                    Text(
                        text = stringResource(R.string.about_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = cardSubTextColor
                    )
                }
            }
            
            // Medical Disclaimer
            BlurredGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.about_disclaimer_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Text(
                        text = stringResource(R.string.about_disclaimer),
                        style = MaterialTheme.typography.bodyMedium,
                        color = cardTextColor
                    )
                    Text(
                        text = stringResource(R.string.about_data_source),
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = cardSubTextColor
                    )
                }
            }
            
            // Features
            BlurredGlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.about_features_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = cardTextColor
                    )
                    
                    FeatureRow(
                        icon = Icons.Default.Inventory2,
                        title = stringResource(R.string.about_feature_cabinet),
                        description = stringResource(R.string.about_feature_cabinet_desc)
                    )
                    FeatureRow(
                        icon = Icons.Default.Notifications,
                        title = stringResource(R.string.about_feature_reminder),
                        description = stringResource(R.string.about_feature_reminder_desc)
                    )
                    FeatureRow(
                        icon = Icons.Default.Book,
                        title = stringResource(R.string.about_feature_reference),
                        description = stringResource(R.string.about_feature_reference_desc)
                    )
                    FeatureRow(
                        icon = Icons.Default.LocalHospital,
                        title = stringResource(R.string.about_feature_kit),
                        description = stringResource(R.string.about_feature_kit_desc)
                    )
                }
            }
            
            // Developer Info
            BlurredGlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.about_developer),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = cardTextColor
                    )
                    Text(
                        text = "SuperKent Studio",
                        style = MaterialTheme.typography.bodyLarge,
                        color = cardTextColor
                    )
                    Text(
                        text = "Made with ❤️ in Vietnam",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cardSubTextColor
                    )
                }
            }
            
            // Copyright
            Text(
                text = stringResource(R.string.about_copyright),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.5f) else TextDark.copy(alpha = 0.5f),
                modifier = Modifier.padding(vertical = 8.dp)
            )
            
            // Extra padding for bottom nav
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun FeatureRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    val isDarkTheme = isSystemInDarkTheme()
    val textColor = if (isDarkTheme) Color.White else LightTextPrimary
    val subTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else LightTextSecondary
    
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ElectricCyan,
            modifier = Modifier.size(24.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = textColor
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = subTextColor
            )
        }
    }
}
