package com.superkent.familydrugcabinet.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R
import java.time.LocalDate

// ============ STATUS COLORS ============

/**
 * Expiry status for medicines
 */
enum class ExpiryStatus {
    OK,      // More than 90 days
    SOON,    // Less than 90 days
    EXPIRED  // Already expired
}

/**
 * Get color for expiry status
 */
@Composable
fun getExpiryColor(status: ExpiryStatus): Color {
    return when (status) {
        ExpiryStatus.OK -> Color(0xFF22C55E)      // Green
        ExpiryStatus.SOON -> Color(0xFFF59E0B)    // Amber
        ExpiryStatus.EXPIRED -> Color(0xFFEF4444) // Red
    }
}

/**
 * Calculate expiry status from date
 */
fun calculateExpiryStatus(expiryDate: LocalDate?): ExpiryStatus {
    if (expiryDate == null) return ExpiryStatus.OK
    val today = LocalDate.now()
    val daysUntilExpiry = java.time.temporal.ChronoUnit.DAYS.between(today, expiryDate)
    return when {
        daysUntilExpiry < 0 -> ExpiryStatus.EXPIRED
        daysUntilExpiry < 90 -> ExpiryStatus.SOON
        else -> ExpiryStatus.OK
    }
}

// ============ STATUS DOT ============

/**
 * Small colored dot indicating expiry status
 */
@Composable
fun StatusDot(
    status: ExpiryStatus,
    modifier: Modifier = Modifier,
    size: Int = 8
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(getExpiryColor(status))
    )
}

// ============ SUMMARY CARD ============

/**
 * Data class for cabinet summary
 */
data class CabinetSummary(
    val totalMedicines: Int,
    val expiringSoonCount: Int,
    val expiredCount: Int
)

/**
 * Summary card showing total medicines and expiry counts
 */
@Composable
fun SummaryCard(
    summary: CabinetSummary,
    onDetailClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    BlurredGlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        onClick = onDetailClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.cabinet_medicines_count, summary.totalMedicines),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) Color.White else Color.Black
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (summary.expiringSoonCount > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusDot(ExpiryStatus.SOON)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.cabinet_expiring_soon, summary.expiringSoonCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDarkTheme) Color.White.copy(alpha = 0.7f) 
                                       else Color.Black.copy(alpha = 0.6f)
                            )
                        }
                    }
                    if (summary.expiredCount > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusDot(ExpiryStatus.EXPIRED)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.cabinet_expired, summary.expiredCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDarkTheme) Color.White.copy(alpha = 0.7f) 
                                       else Color.Black.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
            
            TextButton(onClick = onDetailClick) {
                Text(stringResource(R.string.cabinet_view_detail))
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ============ GROUP CARD ============

/**
 * Data class for medicine group display
 */
data class MedicineGroupUi(
    val id: String,
    val label: String,
    val iconKey: String,
    val colorKey: String,
    val totalCount: Int,
    val expiringSoonCount: Int,
    val expiredCount: Int
)

/**
 * Get icon for group based on iconKey
 */
@Composable
fun getGroupIcon(iconKey: String): ImageVector {
    return when (iconKey) {
        "pill" -> Icons.Rounded.Medication
        "heart" -> Icons.Rounded.Favorite
        "stomach" -> Icons.Rounded.Restaurant
        "allergy" -> Icons.Rounded.AcUnit
        "bacteria" -> Icons.Rounded.BugReport
        "lungs" -> Icons.Rounded.Air
        "vitamin" -> Icons.Rounded.LocalFlorist
        "first_aid" -> Icons.Rounded.LocalHospital
        "skin" -> Icons.Rounded.Face
        "teddy" -> Icons.Rounded.ChildCare
        else -> Icons.Rounded.Medication
    }
}

/**
 * Get color for group based on colorKey
 */
@Composable
fun getGroupColor(colorKey: String): Color {
    return when (colorKey) {
        "teal" -> Color(0xFF14B8A6)
        "blue" -> Color(0xFF3B82F6)
        "orange" -> Color(0xFFF97316)
        "purple" -> Color(0xFF8B5CF6)
        "red" -> Color(0xFFEF4444)
        "indigo" -> Color(0xFF6366F1)
        "amber" -> Color(0xFFF59E0B)
        "rose" -> Color(0xFFF43F5E)
        "green" -> Color(0xFF22C55E)
        "cyan" -> Color(0xFF06B6D4)
        else -> Color(0xFF14B8A6)
    }
}

/**
 * Helper function to translate medicine group ID to localized label
 */
@Composable
fun MedicineGroupLabel(groupId: String, fallbackLabel: String): String {
    return when (groupId.lowercase()) {
        "pain_fever", "pain-fever" -> stringResource(R.string.group_pain_fever)
        "blood_pressure", "blood-pressure" -> stringResource(R.string.group_blood_pressure)
        "digestive" -> stringResource(R.string.group_digestive)
        "allergy" -> stringResource(R.string.group_allergy)
        "antibiotic" -> stringResource(R.string.group_antibiotic)
        "respiratory" -> stringResource(R.string.group_respiratory)
        "vitamins" -> stringResource(R.string.group_vitamins)
        "emergency" -> stringResource(R.string.group_emergency)
        "dermatology" -> stringResource(R.string.group_dermatology)
        "kids" -> stringResource(R.string.group_kids)
        else -> fallbackLabel
    }
}

/**
 * Helper function to translate cabinet name to localized label
 */
@Composable
fun CabinetLabel(name: String): String {
    return when (name) {
        "Nhà chính" -> stringResource(R.string.cabinet_main_house)
        "Tủ thuốc gia đình" -> stringResource(R.string.cabinet_family_cabinet)
        else -> name
    }
}

/**
 * Card representing a medicine group/category
 */
@Composable
fun GroupCard(
    group: MedicineGroupUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    val groupColor = getGroupColor(group.colorKey)
    val groupIcon = getGroupIcon(group.iconKey)
    
    BlurredGlassCard(
        modifier = modifier
            .height(120.dp),
        shape = RoundedCornerShape(20.dp),
        borderColor = groupColor.copy(alpha = 0.5f),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top: Icon + Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(groupColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = groupIcon,
                        contentDescription = null,
                        tint = groupColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = MedicineGroupLabel(group.id, group.label),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (isDarkTheme) Color.White else Color.Black,
                    modifier = Modifier.weight(1f)
                )
            }
            
            // Bottom: Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.cabinet_medicines_count, group.totalCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isDarkTheme) Color.White.copy(alpha = 0.8f) 
                           else Color.Black.copy(alpha = 0.7f)
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (group.totalCount > 0) {
                        StatusDot(ExpiryStatus.OK, size = 6)
                    }
                    if (group.expiringSoonCount > 0) {
                        StatusDot(ExpiryStatus.SOON, size = 6)
                    }
                    if (group.expiredCount > 0) {
                        StatusDot(ExpiryStatus.EXPIRED, size = 6)
                    }
                }
            }
        }
    }
}

// ============ MEDICINE CARD ============

/**
 * Data class for medicine display in cabinet
 */
data class MedicineCardUi(
    val id: Long,
    val name: String,
    val form: String,
    val strength: String?,
    val expiryDate: LocalDate?,
    val expiryStatus: ExpiryStatus,
    val quantity: Float,
    val unit: String,
    val groupColor: String
)

/**
 * Card representing individual medicine in a shelf
 */
@Composable
fun MedicineCard(
    medicine: MedicineCardUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    val cardColor = getGroupColor(medicine.groupColor)
    
    BlurredGlassCard(
        modifier = modifier
            .width(140.dp)
            .height(160.dp),
        shape = RoundedCornerShape(16.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
        ) {
            // Top: Medicine box visual
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                cardColor.copy(alpha = 0.3f),
                                cardColor.copy(alpha = 0.15f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Medication,
                    contentDescription = null,
                    tint = cardColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Name
            Text(
                text = medicine.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = if (isDarkTheme) Color.White else Color.Black
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Bottom: Expiry + Quantity
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusDot(medicine.expiryStatus, size = 6)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = medicine.expiryDate?.let { 
                            "${it.monthValue}/${it.year}" 
                        } ?: "N/A",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) 
                               else Color.Black.copy(alpha = 0.5f)
                    )
                }
                
                Text(
                    text = "${medicine.quantity.toInt()} ${medicine.unit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) 
                           else Color.Black.copy(alpha = 0.5f)
                )
            }
        }
    }
}

// ============ SHELF SECTION ============

/**
 * Data class for shelf display
 */
data class ShelfUi(
    val id: String,
    val title: String,
    val iconKey: String,
    val colorKey: String,
    val isExpanded: Boolean,
    val medicines: List<MedicineCardUi>
)

/**
 * Horizontal shelf section with medicines
 */
@Composable
fun ShelfSection(
    shelf: ShelfUi,
    onMedicineClick: (Long) -> Unit,
    onToggleExpand: () -> Unit,
    onAddMedicineClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    val shelfColor = getGroupColor(shelf.colorKey)
    val rotationState by animateFloatAsState(
        targetValue = if (shelf.isExpanded) 180f else 0f,
        animationSpec = tween(300),
        label = "chevron_rotation"
    )
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        // Shelf Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onToggleExpand() }
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(shelfColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getGroupIcon(shelf.iconKey),
                    contentDescription = null,
                    tint = shelfColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(10.dp))
            
            Text(
                text = shelf.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkTheme) Color.White else Color.Black,
                modifier = Modifier.weight(1f)
            )
            
            Text(
                text = stringResource(R.string.cabinet_medicines_count, shelf.medicines.size),
                style = MaterialTheme.typography.bodySmall,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) 
                       else Color.Black.copy(alpha = 0.5f)
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = if (shelf.isExpanded) stringResource(R.string.cabinet_collapse) else stringResource(R.string.cabinet_expand),
                tint = if (isDarkTheme) Color.White.copy(alpha = 0.6f) 
                      else Color.Black.copy(alpha = 0.5f),
                modifier = Modifier
                    .size(24.dp)
                    .rotate(rotationState)
            )
        }
        
        // Medicines Row
        if (shelf.isExpanded) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
            ) {
                items(shelf.medicines) { medicine ->
                    MedicineCard(
                        medicine = medicine,
                        onClick = { onMedicineClick(medicine.id) }
                    )
                }
                
                // Add card at the end
                item {
                    AddMedicineCard(
                        color = shelfColor,
                        onClick = onAddMedicineClick
                    )
                }
            }
        }
    }
}

/**
 * Add medicine card in shelf
 */
@Composable
private fun AddMedicineCard(
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    Box(
        modifier = modifier
            .width(100.dp)
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 2.dp,
                color = color.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.add_medicine),
                tint = color,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.cabinet_add),
                style = MaterialTheme.typography.bodySmall,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) 
                       else Color.Black.copy(alpha = 0.5f)
            )
        }
    }
}

// ============ GLASS CABINET ============

/**
 * Main glass cabinet container with shelves and groups
 */
@Composable
fun GlassCabinet(
    groups: List<MedicineGroupUi>,
    onGroupClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    // Glass cabinet container
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(
                if (isDarkTheme) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.08f),
                            Color.White.copy(alpha = 0.04f)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.9f),
                            Color.White.copy(alpha = 0.7f)
                        )
                    )
                }
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = if (isDarkTheme) {
                        listOf(
                            Color.White.copy(alpha = 0.2f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.8f),
                            Color(0xFFE5E7EB).copy(alpha = 0.5f)
                        )
                    }
                ),
                shape = RoundedCornerShape(28.dp)
            )
            .padding(12.dp)
    ) {
        // Groups grid (2 columns)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val rows = groups.chunked(2)
            items(rows.size) { rowIndex ->
                val rowGroups = rows[rowIndex]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowGroups.forEach { group ->
                        GroupCard(
                            group = group,
                            onClick = { onGroupClick(group.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Fill empty space if odd number
                    if (rowGroups.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// ============ MEDICINE ROW CARD (for list view) ============

/**
 * Data class for medicine row display
 */
data class MedicineRowUi(
    val id: Long,
    val name: String,
    val activeIngredient: String?,
    val expiryDisplay: String,
    val expiryStatus: ExpiryStatus,
    val quantityDisplay: String,
    val location: String?
)

/**
 * Row card for medicine list view
 */
@Composable
fun MedicineRowCard(
    medicine: MedicineRowUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    BlurredGlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = medicine.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                    medicine.activeIngredient?.let {
                        Text(
                            text = stringResource(R.string.cabinet_active_ingredient, it),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) 
                                   else Color.Black.copy(alpha = 0.5f)
                        )
                    }
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusDot(medicine.expiryStatus)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = medicine.expiryDisplay,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDarkTheme) Color.White.copy(alpha = 0.8f) 
                                   else Color.Black.copy(alpha = 0.7f)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = medicine.quantityDisplay,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) 
                               else Color.Black.copy(alpha = 0.5f)
                    )
                }
            }
            
            medicine.location?.let {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Place,
                        contentDescription = null,
                        tint = if (isDarkTheme) Color.White.copy(alpha = 0.4f) 
                              else Color.Black.copy(alpha = 0.4f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.5f) 
                               else Color.Black.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}
