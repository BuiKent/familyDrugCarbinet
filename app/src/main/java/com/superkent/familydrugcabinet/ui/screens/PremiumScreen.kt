package com.superkent.familydrugcabinet.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.isSystemInDarkTheme
import com.superkent.familydrugcabinet.ui.components.GlassButton
import com.superkent.familydrugcabinet.ui.components.BlurredGlassCard
import com.superkent.familydrugcabinet.ui.components.GlassScaffold
import com.superkent.familydrugcabinet.ui.theme.ElectricCyan
import com.superkent.familydrugcabinet.ui.theme.ElectricOrange
import com.superkent.familydrugcabinet.ui.theme.TextDark
import com.superkent.familydrugcabinet.ui.theme.LightTextPrimary
import com.superkent.familydrugcabinet.ui.theme.LightTextSecondary
import com.superkent.familydrugcabinet.R

/**
 * Premium Screen - Placeholder for premium upgrade UI
 * Note: Full billing integration requires Google Play Console setup
 */
@Composable
fun PremiumScreen(
    onBackClick: () -> Unit
) {
    // Placeholder premium status - will be connected to BillingManager later
    var isPremium by remember { mutableStateOf(false) }
    
    // Theme-aware colors
    val isDarkTheme = isSystemInDarkTheme()
    val textColor = if (isDarkTheme) Color.White else TextDark
    val subTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else TextDark.copy(alpha = 0.7f)
    
    // Text colors for inside glass cards (which have theme-aware backgrounds)
    val cardTextColor = if (isDarkTheme) Color.White else LightTextPrimary
    val cardSubTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else LightTextSecondary
    
    GlassScaffold(
        topBar = {
            TopAppBar(
                title = { Text("Premium") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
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
            // Show different UI based on premium status
            AnimatedContent(
                targetState = isPremium,
                transitionSpec = {
                    fadeIn() + slideInVertically() togetherWith fadeOut() + slideOutVertically()
                },
                label = "premium_transition"
            ) { premium ->
                if (premium) {
                    // Thank you card for premium users
                    ThankYouCard()
                } else {
                    // Purchase UI
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        PremiumBenefitsSection()
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Pricing card
                        PricingCard(
                            price = "$9.99",
                            onPurchaseClick = {
                                // TODO: Implement billing when Google Play Console is set up
                                // For now, just show a message
                            }
                        )
                        
                        // Restore purchases placeholder
                        TextButton(
                            onClick = { /* TODO: Implement restore */ }
                        ) {
                            Text(stringResource(R.string.premium_restore), color = ElectricCyan)
                        }
                        
                        // Info message
                        Text(
                            text = stringResource(R.string.premium_coming_soon),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = subTextColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThankYouCard() {
    val isDarkTheme = isSystemInDarkTheme()
    val cardTextColor = if (isDarkTheme) Color.White else LightTextPrimary
    val cardSubTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else LightTextSecondary
    
    BlurredGlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Success icon
            Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = ElectricCyan
            )
            
            Text(
                text = stringResource(R.string.premium_thank_you),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = ElectricCyan
            )
            
            Text(
                text = stringResource(R.string.premium_unlocked),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = cardTextColor
            )
            
            Text(
                text = stringResource(R.string.premium_enjoy),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = cardSubTextColor
            )
            
            // Premium features
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PremiumFeatureChip(icon = Icons.Default.Block, label = stringResource(R.string.chip_no_ads))
                PremiumFeatureChip(icon = Icons.Default.AllInclusive, label = stringResource(R.string.chip_unlimited))
                PremiumFeatureChip(icon = Icons.Default.Speed, label = stringResource(R.string.chip_fast))
            }
        }
    }
}

@Composable
private fun PremiumFeatureChip(icon: ImageVector, label: String) {
    val isDarkTheme = isSystemInDarkTheme()
    val chipTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else LightTextSecondary
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ElectricCyan,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = chipTextColor
        )
    }
}

@Composable
private fun PremiumBenefitsSection() {
    val isDarkTheme = isSystemInDarkTheme()
    val sectionTextColor = if (isDarkTheme) Color.White else LightTextPrimary
    
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.premium_unlock),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp),
            color = sectionTextColor
        )
        
        BenefitItem(
            icon = Icons.Default.Block,
            title = stringResource(R.string.benefit_no_ads_title),
            description = stringResource(R.string.benefit_no_ads_desc)
        )
        
        BenefitItem(
            icon = Icons.Default.AllInclusive,
            title = stringResource(R.string.benefit_unlimited_title),
            description = stringResource(R.string.benefit_unlimited_desc)
        )
        
        BenefitItem(
            icon = Icons.Default.Speed,
            title = stringResource(R.string.benefit_priority_title),
            description = stringResource(R.string.benefit_priority_desc)
        )
        
        BenefitItem(
            icon = Icons.Default.Favorite,
            title = stringResource(R.string.benefit_support_title),
            description = stringResource(R.string.benefit_support_desc)
        )
    }
}

@Composable
private fun BenefitItem(
    icon: ImageVector,
    title: String,
    description: String
) {
    val isDarkTheme = isSystemInDarkTheme()
    val cardTextColor = if (isDarkTheme) Color.White else LightTextPrimary
    val cardSubTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else LightTextSecondary
    
    BlurredGlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(32.dp)
            )
            
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = cardTextColor
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = cardSubTextColor
                )
            }
        }
    }
}

@Composable
private fun PricingCard(
    price: String,
    onPurchaseClick: () -> Unit
) {
    val isDarkTheme = isSystemInDarkTheme()
    val cardTextColor = if (isDarkTheme) Color.White else LightTextPrimary
    val cardSubTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else LightTextSecondary
    
    BlurredGlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.premium_lifetime),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = cardTextColor
            )
            
            Text(
                text = price,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = ElectricOrange
            )
            
            Text(
                text = stringResource(R.string.premium_one_time),
                style = MaterialTheme.typography.bodySmall,
                color = cardSubTextColor
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            GlassButton(
                onClick = onPurchaseClick,
                text = stringResource(R.string.premium_buy_now),
                modifier = Modifier.fillMaxWidth(),
                containerColor = ElectricOrange
            )
        }
    }
}
