package com.superkent.familydrugcabinet.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.data.SettingsStore
import com.superkent.familydrugcabinet.ui.components.GlassButton
import com.superkent.familydrugcabinet.ui.components.BlurredGlassCard
import com.superkent.familydrugcabinet.ui.components.GlassScaffold
import com.superkent.familydrugcabinet.ui.theme.ElectricCyan
import com.superkent.familydrugcabinet.ui.theme.ElectricOrange
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import com.superkent.familydrugcabinet.ui.theme.TextDark
import com.superkent.familydrugcabinet.ui.theme.LightTextPrimary
import com.superkent.familydrugcabinet.ui.theme.LightTextSecondary
import androidx.compose.ui.text.*
import androidx.compose.foundation.text.ClickableText
import kotlinx.coroutines.launch
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.compose.material.icons.filled.Language
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable

/**
 * Onboarding Screen - 4-page pager with app introduction
 */
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    onNavigateToRate: () -> Unit = {}
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val currentPage = pagerState.currentPage
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val settingsStore = remember { SettingsStore.getInstance(context) }
    val currentLanguage by settingsStore.language.collectAsState(initial = "vi")
    
    // Theme-aware colors for elements outside BlurredGlassCard
    val isDarkTheme = isSystemInDarkTheme()
    val titleColor = if (isDarkTheme) Color.White else TextDark
    val buttonTextColor = if (isDarkTheme) Color.White else TextDark
    val buttonBorderColor = if (isDarkTheme) Color.White.copy(alpha = 0.5f) else TextDark.copy(alpha = 0.5f)
    
    // Language dropdown state
    var languageMenuExpanded by remember { mutableStateOf(false) }
    
    // Notification permission launcher (Android 13+)
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            coroutineScope.launch {
                settingsStore.setNotificationsEnabled(true)
            }
        }
        // Navigate to next page regardless of result
        coroutineScope.launch {
            pagerState.animateScrollToPage(3)
        }
    }
    
    GlassScaffold(
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Title with Language Icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_welcome),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = titleColor
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Language Icon with Dropdown
                    Box {
                        IconButton(
                            onClick = { languageMenuExpanded = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = stringResource(R.string.settings_language),
                                tint = ElectricCyan,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        
                        DropdownMenu(
                            expanded = languageMenuExpanded,
                            onDismissRequest = { languageMenuExpanded = false },
                            modifier = Modifier
                                .background(
                                    if (isDarkTheme) Color(0xFF1A1A2E) else Color.White,
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            // Vietnamese option
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(text = "🇻🇳", fontSize = 18.sp)
                                        Text(
                                            text = stringResource(R.string.language_vietnamese),
                                            color = if (isDarkTheme) Color.White else Color.Black,
                                            fontWeight = if (currentLanguage == "vi") FontWeight.Bold else FontWeight.Normal
                                        )
                                        if (currentLanguage == "vi") {
                                            Text(text = "✓", color = ElectricCyan, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                },
                                onClick = {
                                    languageMenuExpanded = false
                                    coroutineScope.launch {
                                        settingsStore.setLanguage("vi")
                                        AppCompatDelegate.setApplicationLocales(
                                            LocaleListCompat.forLanguageTags("vi")
                                        )
                                    }
                                }
                            )
                            
                            // English option
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(text = "🇺🇸", fontSize = 18.sp)
                                        Text(
                                            text = "English",
                                            color = if (isDarkTheme) Color.White else Color.Black,
                                            fontWeight = if (currentLanguage == "en") FontWeight.Bold else FontWeight.Normal
                                        )
                                        if (currentLanguage == "en") {
                                            Text(text = "✓", color = ElectricCyan, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                },
                                onClick = {
                                    languageMenuExpanded = false
                                    coroutineScope.launch {
                                        settingsStore.setLanguage("en")
                                        AppCompatDelegate.setApplicationLocales(
                                            LocaleListCompat.forLanguageTags("en")
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Pager
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { page ->
                    BlurredGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(),
                        shape = RoundedCornerShape(24.dp),
                        elevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OnboardingPageContent(page = page)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Page indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    repeat(4) { index ->
                        val alpha by animateFloatAsState(
                            targetValue = if (index == currentPage) 1f else 0.3f,
                            animationSpec = tween(300),
                            label = "indicator"
                        )
                        Box(
                            modifier = Modifier
                                .size(if (index == currentPage) 10.dp else 6.dp)
                                .alpha(alpha)
                                .background(
                                    color = ElectricCyan,
                                    shape = RoundedCornerShape(50)
                                )
                        )
                    }
                }
                
                // Navigation buttons
                if (currentPage == 3) {
                    // Last page - CTA buttons
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(bottom = 16.dp),
                         verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Terms agreement text (clickable)
                        val fullText = if (currentLanguage == "vi") {
                            "Bằng cách tiếp tục, bạn đồng ý với Chính sách bảo mật và Điều khoản dịch vụ"
                        } else {
                            "By continuing, you agree to our Privacy Policy and Terms of Service"
                        }
                        val privacyText = if (currentLanguage == "vi") "Chính sách bảo mật" else "Privacy Policy"
                        val termsText = if (currentLanguage == "vi") "Điều khoản dịch vụ" else "Terms of Service"
                        
                        val privacyStart = fullText.indexOf(privacyText)
                        val privacyEnd = privacyStart + privacyText.length
                        val termsStart = fullText.indexOf(termsText)
                        val termsEnd = termsStart + termsText.length
                        
                        val privacyUrl = stringResource(R.string.privacy_policy_url)
                        val termsUrl = stringResource(R.string.terms_of_service_url)
                        
                        val agreementText = buildAnnotatedString {
                            append(fullText)
                            
                            // Style for Privacy Policy
                            addStyle(
                                style = SpanStyle(
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.Medium
                                ),
                                start = privacyStart,
                                end = privacyEnd
                            )
                            addStringAnnotation(
                                tag = "PRIVACY",
                                annotation = privacyUrl,
                                start = privacyStart,
                                end = privacyEnd
                            )
                            
                            // Style for Terms of Service
                            addStyle(
                                style = SpanStyle(
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.Medium
                                ),
                                start = termsStart,
                                end = termsEnd
                            )
                            addStringAnnotation(
                                tag = "TERMS",
                                annotation = termsUrl,
                                start = termsStart,
                                end = termsEnd
                            )
                        }
                        
                        @Suppress("DEPRECATION")
                        ClickableText(
                            text = agreementText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            onClick = { offset ->
                                agreementText.getStringAnnotations(
                                    tag = "PRIVACY",
                                    start = offset,
                                    end = offset
                                ).firstOrNull()?.let {
                                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, it.item.toUri())
                                    context.startActivity(intent)
                                    return@ClickableText
                                }
                                
                                agreementText.getStringAnnotations(
                                    tag = "TERMS",
                                    start = offset,
                                    end = offset
                                ).firstOrNull()?.let {
                                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, it.item.toUri())
                                    context.startActivity(intent)
                                }
                            }
                        )
                        
                        // Rate App button
                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    settingsStore.setOnboardingCompleted(true)
                                }
                                onComplete()
                                onNavigateToRate()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = ElectricCyan
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
                        ) {
                            Text(stringResource(R.string.rate_app))
                        }
                        
                        GlassButton(
                            onClick = {
                                coroutineScope.launch {
                                    settingsStore.setOnboardingCompleted(true)
                                }
                                onComplete()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            text = stringResource(R.string.onboarding_get_started),
                            containerColor = ElectricOrange
                        )
                    }
                } else {
                    // Other pages - Back/Next buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (currentPage > 0) {
                            OutlinedButton(
                                onClick = {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(currentPage - 1)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = buttonTextColor
                                ),
                                border = androidx.compose.foundation.BorderStroke(1.dp, buttonBorderColor)
                            ) {
                                Text(stringResource(R.string.back))
                            }
                        }
                        Button(
                            onClick = {
                                when (currentPage) {
                                    2 -> {
                                        // Page 2: Request notification permission
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            val hasPermission = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                            
                                            if (!hasPermission) {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                coroutineScope.launch {
                                                    settingsStore.setNotificationsEnabled(true)
                                                    pagerState.animateScrollToPage(3)
                                                }
                                            }
                                        } else {
                                            coroutineScope.launch {
                                                settingsStore.setNotificationsEnabled(true)
                                                pagerState.animateScrollToPage(3)
                                            }
                                        }
                                    }
                                    else -> {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(currentPage + 1)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = Color.Black
                            )
                        ) {
                            Text(stringResource(R.string.next))
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun OnboardingPageContent(page: Int) {
    val isDarkTheme = isSystemInDarkTheme()
    val cardTextColor = if (isDarkTheme) Color.White else LightTextPrimary
    val cardSubTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else LightTextSecondary
    val cardMutedColor = if (isDarkTheme) Color.White.copy(alpha = 0.5f) else LightTextSecondary.copy(alpha = 0.7f)
    
    when (page) {
        0 -> {
            // Page 0: App introduction
            Text(
                text = stringResource(R.string.onboarding_app_name),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = ElectricCyan
            )
            Text(
                text = stringResource(R.string.onboarding_description),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                color = cardSubTextColor
            )
        }
        1 -> {
            // Page 1: Key features
            Text(
                text = stringResource(R.string.onboarding_features_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = ElectricCyan
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureItem(
                    title = stringResource(R.string.onboarding_feature1_title),
                    description = stringResource(R.string.onboarding_feature1_desc)
                )
                FeatureItem(
                    title = stringResource(R.string.onboarding_feature2_title),
                    description = stringResource(R.string.onboarding_feature2_desc)
                )
                FeatureItem(
                    title = stringResource(R.string.onboarding_feature3_title),
                    description = stringResource(R.string.onboarding_feature3_desc)
                )
            }
        }
        2 -> {
            // Page 2: Notification permission
            Text(
                text = stringResource(R.string.onboarding_notifications_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = ElectricCyan
            )
            Text(
                text = stringResource(R.string.onboarding_notifications_desc),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                color = cardSubTextColor
            )
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.onboarding_notifications_default),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = cardMutedColor
                )
            }
        }
        3 -> {
            // Page 3: CTA
            Text(
                text = stringResource(R.string.onboarding_ready_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = ElectricCyan
            )
            Text(
                text = stringResource(R.string.onboarding_ready_desc),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                color = cardSubTextColor
            )
            
            // Medical Disclaimer Box
            Spacer(modifier = Modifier.height(8.dp))
            androidx.compose.material3.Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF3CD).copy(alpha = if (isDarkTheme) 0.3f else 0.9f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_disclaimer_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF856404)
                    )
                    Text(
                        text = stringResource(R.string.onboarding_disclaimer_text),
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 16.sp,
                        color = Color(0xFF856404)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureItem(
    title: String,
    description: String
) {
    val isDarkTheme = isSystemInDarkTheme()
    val featureTextColor = if (isDarkTheme) Color.White else LightTextPrimary
    val featureSubTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else LightTextSecondary
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = ElectricCyan,
            modifier = Modifier.size(24.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = featureTextColor
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = featureSubTextColor
            )
        }
    }
}
