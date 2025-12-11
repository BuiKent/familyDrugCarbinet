package com.superkent.familydrugcabinet.ui.screens

import android.app.Activity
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.isSystemInDarkTheme
import com.superkent.familydrugcabinet.FamilyDrugCabinetApp
import com.superkent.familydrugcabinet.billing.BillingManager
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
 * Premium Screen - Full Google Play Billing Integration for Lifetime Premium
 */
@Composable
fun PremiumScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    
    // Get BillingManager from Application
    val app = context.applicationContext as FamilyDrugCabinetApp
    val billingManager = app.billingManager
    val premiumManager = app.premiumManager
    
    // Observe billing state
    val billingState by billingManager.billingState.collectAsState()
    val formattedPrice by billingManager.formattedPrice.collectAsState()
    val isPremium by premiumManager.isPremium.collectAsState(initial = false)
    
    // UI States
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    // Handle billing state changes
    LaunchedEffect(billingState) {
        when (val state = billingState) {
            is BillingManager.BillingState.Error -> {
                errorMessage = state.message
                showErrorDialog = true
                billingManager.resetState()
            }
            else -> {}
        }
    }
    
    // Theme-aware colors
    val isDarkTheme = isSystemInDarkTheme()
    val textColor = if (isDarkTheme) Color.White else TextDark
    val subTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else TextDark.copy(alpha = 0.7f)
    
    // Text colors for inside glass cards
    val cardTextColor = if (isDarkTheme) Color.White else LightTextPrimary
    val cardSubTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else LightTextSecondary
    
    // Error dialog
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("Lỗi thanh toán") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
    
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Show different UI based on premium status
                AnimatedContent(
                    targetState = isPremium || billingState is BillingManager.BillingState.PurchaseSuccess,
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
                            
                            // Pricing card with real price
                            PricingCard(
                                price = formattedPrice ?: "$9.99",
                                isLoading = billingState is BillingManager.BillingState.Loading,
                                onPurchaseClick = {
                                    activity?.let { act ->
                                        billingManager.launchPurchaseFlow(act)
                                    }
                                }
                            )
                            
                            // Restore purchases
                            TextButton(
                                onClick = { billingManager.restorePurchases() },
                                enabled = billingState !is BillingManager.BillingState.Loading
                            ) {
                                if (billingState is BillingManager.BillingState.Loading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = ElectricCyan
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(stringResource(R.string.premium_restore), color = ElectricCyan)
                            }
                        }
                    }
                }
            }
            
            // Loading overlay
            if (billingState is BillingManager.BillingState.Loading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ElectricCyan)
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
    isLoading: Boolean,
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
                text = if (isLoading) "Đang xử lý..." else stringResource(R.string.premium_buy_now),
                modifier = Modifier.fillMaxWidth(),
                containerColor = ElectricOrange,
                enabled = !isLoading
            )
        }
    }
}
