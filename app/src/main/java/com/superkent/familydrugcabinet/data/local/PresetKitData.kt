package com.superkent.familydrugcabinet.data.local

import com.superkent.familydrugcabinet.data.local.entity.KitType

/**
 * Preset kit templates with suggested items
 */
object PresetKitData {
    
    /**
     * Get suggested items for a kit type
     * Returns list of category labels (not medicine names)
     */
    fun getSuggestedItems(kitType: KitType): List<String> = when (kitType) {
        KitType.TRAVEL -> listOf(
            "Thuốc hạ sốt",
            "Thuốc tiêu chảy",
            "Thuốc chống say tàu xe",
            "Thuốc dị ứng",
            "Băng cá nhân",
            "Dầu gió",
            "Thuốc sát trùng vết thương",
            "Kem chống côn trùng",
            "Dung dịch nhỏ mắt"
        )
        KitType.CAR -> listOf(
            "Thuốc hạ sốt",
            "Thuốc giảm đau",
            "Băng gạc y tế",
            "Cồn sát trùng",
            "Thuốc dị ứng",
            "Thuốc chống say xe",
            "Dầu gió",
            "Kéo y tế nhỏ"
        )
        KitType.KIDS -> listOf(
            "Thuốc hạ sốt trẻ em (siro)",
            "Thuốc tiêu chảy trẻ em",
            "Oresol",
            "Thuốc nhỏ mũi",
            "Kem chống hăm",
            "Thuốc ho trẻ em",
            "Nhiệt kế",
            "Băng cá nhân",
            "Dung dịch sát trùng"
        )
        KitType.ELDERLY -> listOf(
            "Thuốc huyết áp",
            "Thuốc tiểu đường (nếu có)",
            "Thuốc đau dạ dày",
            "Thuốc xương khớp",
            "Thuốc giảm đau",
            "Thuốc tim mạch (nếu có)",
            "Dầu xoa bóp",
            "Máy đo huyết áp",
            "Thuốc ngủ (nếu được kê)"
        )
        KitType.CUSTOM -> emptyList()
    }
    
    /**
     * Get display info for kit type
     */
    fun getKitTypeInfo(kitType: KitType): KitTypeInfo = when (kitType) {
        KitType.TRAVEL -> KitTypeInfo(
            emoji = "🧳",
            title = "Kit du lịch",
            description = "Thuốc cơ bản cho chuyến đi"
        )
        KitType.CAR -> KitTypeInfo(
            emoji = "🚗",
            title = "Kit xe hơi",
            description = "Sơ cứu trên xe"
        )
        KitType.KIDS -> KitTypeInfo(
            emoji = "👶",
            title = "Kit trẻ nhỏ",
            description = "Thuốc cho bé"
        )
        KitType.ELDERLY -> KitTypeInfo(
            emoji = "👴",
            title = "Kit người lớn tuổi",
            description = "Thuốc cho người cao tuổi"
        )
        KitType.CUSTOM -> KitTypeInfo(
            emoji = "📦",
            title = "Kit tùy chỉnh",
            description = "Tự tạo danh sách"
        )
    }
    
    data class KitTypeInfo(
        val emoji: String,
        val title: String,
        val description: String
    )
}
