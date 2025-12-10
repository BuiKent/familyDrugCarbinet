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
                title = { Text("Về ứng dụng") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại",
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
                        text = "Tủ Thuốc Gia Đình",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = cardTextColor
                    )
                    
                    Text(
                        text = "Phiên bản ${BuildConfig.VERSION_NAME}",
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
                        text = "Mô tả",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = cardTextColor
                    )
                    Text(
                        text = "Ứng dụng quản lý tủ thuốc gia đình giúp bạn:\n" +
                                "• Quản lý thuốc và theo dõi hạn sử dụng\n" +
                                "• Nhắc nhở uống thuốc đúng giờ\n" +
                                "• Tra cứu thông tin thuốc an toàn\n" +
                                "• Tạo bộ kit cấp cứu du lịch",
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
                            text = "Tuyên bố miễn trừ trách nhiệm",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Text(
                        text = "Thông tin trong ứng dụng chỉ mang tính chất tham khảo. Không thay thế chẩn đoán, điều trị của bác sĩ hoặc dược sĩ. Luôn tham vấn chuyên gia y tế trước khi sử dụng thuốc.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cardTextColor
                    )
                    Text(
                        text = "Nguồn dữ liệu tham khảo: DrugBank, FDA, MIMS Vietnam.",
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
                        text = "Tính năng chính",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = cardTextColor
                    )
                    
                    FeatureRow(
                        icon = Icons.Default.Inventory2,
                        title = "Quản lý tủ thuốc",
                        description = "Theo dõi số lượng, hạn dùng"
                    )
                    FeatureRow(
                        icon = Icons.Default.Notifications,
                        title = "Nhắc nhở thông minh",
                        description = "Đặt lịch uống thuốc"
                    )
                    FeatureRow(
                        icon = Icons.Default.Book,
                        title = "Dược thư",
                        description = "Tra cứu thông tin thuốc"
                    )
                    FeatureRow(
                        icon = Icons.Default.LocalHospital,
                        title = "Kit cấp cứu",
                        description = "Chuẩn bị thuốc du lịch"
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
                        text = "Phát triển bởi",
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
                text = "© 2024 SuperKent. All rights reserved.",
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
