package com.superkent.familydrugcabinet.presentation.cabinet

import kotlinx.datetime.LocalDate
import com.superkent.familydrugcabinet.domain.model.CabinetEntity

enum class GroupFilter {
    ALL,
    ADULTS,
    CHILDREN,
    EXPIRING_SOON,
    OTC,
    PRESCRIPTION
}

enum class ExpiryStatus {
    OK,      // More than 90 days
    SOON,    // Less than 90 days
    EXPIRED  // Already expired
}

data class CabinetSummary(
    val totalMedicines: Int,
    val expiringSoonCount: Int,
    val expiredCount: Int
)

data class MedicineGroupUi(
    val id: String,
    val label: String,
    val iconKey: String,
    val colorKey: String,
    val totalCount: Int,
    val expiringSoonCount: Int,
    val expiredCount: Int
)

data class SearchResult(
    val inventoryId: Long,
    val name: String,
    val activeIngredient: String?,
    val groupName: String,
    val quantity: Float,
    val unit: String
)

data class CabinetUiState(
    val isLoading: Boolean = true,
    val summary: CabinetSummary = CabinetSummary(0, 0, 0),
    val groups: List<MedicineGroupUi> = emptyList(),
    val filteredGroups: List<MedicineGroupUi> = emptyList(),
    val selectedFilter: GroupFilter = GroupFilter.ALL,
    val searchQuery: String = "",
    val hasExpiredMedicines: Boolean = false,
    val hasExpiringSoonMedicines: Boolean = false,
    // Cabinet selector
    val cabinets: List<CabinetEntity> = emptyList(), // Assumed CabinetEntity is in domain.model
    val selectedCabinetId: Long? = null // null = All cabinets
)
