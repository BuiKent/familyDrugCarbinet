package com.superkent.familydrugcabinet.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.superkent.familydrugcabinet.core.permissions.NotificationPermissionManager
import com.superkent.familydrugcabinet.data.SettingsStore
import com.superkent.familydrugcabinet.ui.components.BlurredGlassCard
import com.superkent.familydrugcabinet.ui.components.GlassScaffold
import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.ui.theme.ElectricCyan
import com.superkent.familydrugcabinet.ui.theme.ElectricOrange
import com.superkent.familydrugcabinet.ui.theme.LightElectricCyan
import com.superkent.familydrugcabinet.ui.theme.MidnightBlue
import androidx.core.net.toUri
import com.superkent.familydrugcabinet.ui.theme.LocalBottomBarPadding

/**
 * Settings Screen - App settings with glass morphism UI
 * 
 * Notification toggle uses system state as single source of truth:
 * - Toggle ON: Request permission dialog (Android 13+)
 * - Toggle OFF: Open system settings (permission dialog cannot revoke)
 */
@Composable
fun SettingsScreen(
    onNavigateToPremium: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {},
    onNavigateToPrivacyPolicy: () -> Unit = {},
    onNavigateToTermsOfService: () -> Unit = {},
    onNavigateToEmergencyKits: () -> Unit = {},
    onNavigateToManageMembers: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val settingsStore = remember { SettingsStore.getInstance(context) }
    val notificationPermissionManager = remember { NotificationPermissionManager.getInstance() }
    val coroutineScope = rememberCoroutineScope()
    
    // System notification state as single source of truth
    var systemNotificationEnabled by remember { mutableStateOf(false) }
    
    // Language state
    var currentLanguage by remember { mutableStateOf("vi") }
    var languageMenuExpanded by remember { mutableStateOf(false) }
    
    // Load language from DataStore
    LaunchedEffect(Unit) {
        settingsStore.language.collect { lang ->
            currentLanguage = lang
        }
    }
    
    // Initialize state synchronously (avoid UI flash)
    DisposableEffect(Unit) {
        systemNotificationEnabled = notificationPermissionManager.areNotificationsEnabled(context)
        onDispose { }
    }
    
    // Refresh state on lifecycle resume (when returning from system settings)
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            delay(120) // Stabilize delay for OEM devices
            val first = notificationPermissionManager.areNotificationsEnabled(context)
            systemNotificationEnabled = first
            
            // Retry logic for Samsung/Xiaomi delayed permission updates
            if (!first) {
                repeat(3) { attempt ->
                    delay(180)
                    val now = notificationPermissionManager.areNotificationsEnabled(context)
                    if (now != systemNotificationEnabled) {
                        systemNotificationEnabled = now
                        return@repeatOnLifecycle
                    }
                }
            }
        }
    }
    
    // Permission launcher for Android 13+
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        coroutineScope.launch {
            delay(150) // Allow system to settle
            systemNotificationEnabled = notificationPermissionManager.areNotificationsEnabled(context)
            
            // Handle "Don't ask again" - open system settings
            if (!isGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val shouldShowRationale = ActivityCompat.shouldShowRequestPermissionRationale(
                    context as Activity,
                    Manifest.permission.POST_NOTIFICATIONS
                )
                if (!shouldShowRationale) {
                    notificationPermissionManager.openSystemSettings(context)
                }
            }
            
            // Sync with DataStore
            settingsStore.setNotificationsEnabled(isGranted)
        }
    }
    
    /**
     * Handle notification toggle change
     * - ON: Request permission (Android 13+) or enable directly
     * - OFF: Open system settings (permission dialog cannot revoke)
     */
    fun onNotificationToggleChanged(wantsToEnable: Boolean) {
        if (wantsToEnable && !systemNotificationEnabled) {
            // Toggle ON: Request permission
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                // Pre-Android 13: Enable directly
                coroutineScope.launch {
                    settingsStore.setNotificationsEnabled(true)
                    systemNotificationEnabled = true
                }
            }
        } else if (!wantsToEnable && systemNotificationEnabled) {
            // Toggle OFF: Open system settings
            coroutineScope.launch {
                settingsStore.setNotificationsEnabled(false)
            }
            notificationPermissionManager.openSystemSettings(context)
        }
    }
    
    // Get version info
    val versionName = try {
        val pkgInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        pkgInfo.versionName ?: "1.0.0"
    } catch (e: Exception) {
        "1.0.0"
    }
    
    val versionCode = try {
        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(context.packageName, android.content.pm.PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(pkgInfo).toInt()
    } catch (e: Exception) {
        1
    }
    
    // Theme detection for adaptive styling
    val isDarkTheme = isSystemInDarkTheme()
    
    // Load strings for use in lambda contexts
    val shareSubject = stringResource(R.string.share_subject)
    val shareText = stringResource(R.string.share_text, context.packageName)
    val shareVia = stringResource(R.string.share_via)
    val privacyPolicyUrl = stringResource(R.string.privacy_policy_url)
    val termsOfServiceUrl = stringResource(R.string.terms_of_service_url)
    
    val bottomPadding = LocalBottomBarPadding.current
    
    GlassScaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                ),
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 16.dp,
                bottom = bottomPadding.total + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card: Family Members
            item {
                BlurredGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onNavigateToManageMembers
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_family_members),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.settings_family_members_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(180f),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Card: Language Selection (improved dropdown style)
            item {
                BlurredGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = ElectricCyan
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.settings_language),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        
                        // Language dropdown with glass styling
                        Box {
                            Surface(
                                onClick = { 
                                    android.util.Log.d("LanguageSwitch", "=== MENU OPENED ===")
                                    android.util.Log.d("LanguageSwitch", "Current language state: '$currentLanguage'")
                                    languageMenuExpanded = true 
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDarkTheme) 
                                    Color(0xFF1A1A2E).copy(alpha = 0.7f) 
                                else 
                                    Color.White.copy(alpha = 0.7f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isDarkTheme) ElectricCyan.copy(alpha = 0.5f) else ElectricCyan.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.widthIn(min = 130.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (currentLanguage == "vi") 
                                            stringResource(R.string.language_vietnamese) 
                                        else 
                                            stringResource(R.string.language_english),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isDarkTheme) Color.White else Color.Black
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = if (languageMenuExpanded) 
                                            Icons.Default.KeyboardArrowUp 
                                        else 
                                            Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = ElectricCyan
                                    )
                                }
                            }
                            
                            DropdownMenu(
                                expanded = languageMenuExpanded,
                                onDismissRequest = { languageMenuExpanded = false },
                                modifier = Modifier
                                    .widthIn(min = 130.dp)
                                    .background(
                                        if (isDarkTheme) 
                                            Color(0xFF1A1A2E) 
                                        else 
                                            Color.White,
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
                                            Text(
                                                text = "🇻🇳",
                                                fontSize = 18.sp
                                            )
                                            Text(
                                                text = stringResource(R.string.language_vietnamese),
                                                color = if (isDarkTheme) Color.White else Color.Black,
                                                fontWeight = if (currentLanguage == "vi") FontWeight.Bold else FontWeight.Normal
                                            )
                                            if (currentLanguage == "vi") {
                                                Text(
                                                    text = "✓",
                                                    color = ElectricCyan,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        android.util.Log.d("LanguageSwitch", "=== USER CLICKED VIETNAMESE ===")
                                        android.util.Log.d("LanguageSwitch", "Previous language: '$currentLanguage' -> New: 'vi'")
                                        currentLanguage = "vi"
                                        languageMenuExpanded = false
                                        android.util.Log.d("LanguageSwitch", "UI state updated, menu closed")
                                        coroutineScope.launch {
                                            android.util.Log.d("LanguageSwitch", "Saving 'vi' to DataStore...")
                                            settingsStore.setLanguage("vi")
                                            android.util.Log.d("LanguageSwitch", "DataStore saved! Calling AppCompatDelegate.setApplicationLocales('vi')...")
                                            AppCompatDelegate.setApplicationLocales(
                                                LocaleListCompat.forLanguageTags("vi")
                                            )
                                            android.util.Log.d("LanguageSwitch", "=== LOCALE CHANGE COMPLETE: vi ===")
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
                                            Text(
                                                text = "🇺🇸",
                                                fontSize = 18.sp
                                            )
                                            Text(
                                                text = stringResource(R.string.language_english),
                                                color = if (isDarkTheme) Color.White else Color.Black,
                                                fontWeight = if (currentLanguage == "en") FontWeight.Bold else FontWeight.Normal
                                            )
                                            if (currentLanguage == "en") {
                                                Text(
                                                    text = "✓",
                                                    color = ElectricCyan,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        android.util.Log.d("LanguageSwitch", "=== USER CLICKED ENGLISH ===")
                                        android.util.Log.d("LanguageSwitch", "Previous language: '$currentLanguage' -> New: 'en'")
                                        currentLanguage = "en"
                                        languageMenuExpanded = false
                                        android.util.Log.d("LanguageSwitch", "UI state updated, menu closed")
                                        coroutineScope.launch {
                                            android.util.Log.d("LanguageSwitch", "Saving 'en' to DataStore...")
                                            settingsStore.setLanguage("en")
                                            android.util.Log.d("LanguageSwitch", "DataStore saved! Calling AppCompatDelegate.setApplicationLocales('en')...")
                                            AppCompatDelegate.setApplicationLocales(
                                                LocaleListCompat.forLanguageTags("en")
                                            )
                                            android.util.Log.d("LanguageSwitch", "=== LOCALE CHANGE COMPLETE: en ===")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
            
            // Toggle: Notifications (uses system state)
            item {
                BlurredGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = ElectricCyan
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_notifications),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_notifications_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                        Switch(
                            checked = systemNotificationEnabled,
                            onCheckedChange = { enabled ->
                                onNotificationToggleChanged(enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = if (isDarkTheme) ElectricCyan else LightElectricCyan,
                                checkedTrackColor = if (isDarkTheme) MidnightBlue else LightElectricCyan.copy(alpha = 0.3f),
                                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }
                }
            }
            
            // Warning card when notifications are disabled
            if (!systemNotificationEnabled) {
                item {
                    BlurredGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_notifications_disabled_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.settings_notifications_disabled_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
            
            // Card: Premium
            item {
                BlurredGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = ElectricOrange.copy(alpha = 0.5f),
                    onClick = onNavigateToPremium
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = ElectricOrange
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_go_premium),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.settings_go_premium_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(180f),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            
            // Card: Emergency Kits
            item {
                BlurredGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = Color(0xFF10B981).copy(alpha = 0.5f),
                    onClick = onNavigateToEmergencyKits
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🎒",
                                fontSize = 24.sp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_emergency_kits),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.settings_emergency_kits_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(180f),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            
            // Card: Rate App
            item {
                BlurredGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            "https://play.google.com/store/apps/details?id=${context.packageName}".toUri()
                        )
                        context.startActivity(intent)
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_rate_app),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.settings_rate_app_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(180f),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            
            // Card: Share App
            item {
                BlurredGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, shareSubject)
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, shareVia))
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_share_app),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.settings_share_app_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(180f),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            
            // Card: About
            item {
                SettingsNavigationCard(
                    title = stringResource(R.string.settings_about),
                    subtitle = stringResource(R.string.settings_about_desc),
                    onClick = onNavigateToAbout
                )
            }
            
            // Card: Privacy Policy (opens external link)
            item {
                BlurredGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, privacyPolicyUrl.toUri())
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_privacy_policy),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.settings_privacy_policy_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(180f),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            
            // Card: Terms of Service (opens external link)
            item {
                BlurredGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, termsOfServiceUrl.toUri())
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_terms_of_service),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.settings_terms_of_service_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(180f),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            
            // Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.footer_copyright),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.footer_rights),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.footer_version, versionName, versionCode),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsNavigationCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    icon: ImageVector? = null
) {
    BlurredGlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(180f),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}
