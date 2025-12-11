package com.superkent.familydrugcabinet.util

import android.content.Context
import android.util.Log
import com.superkent.familydrugcabinet.data.local.AppDatabase
import kotlinx.coroutines.flow.first

/**
 * Bilingual dictionary for prescription OCR parsing
 * Provides keywords and patterns for extracting prescription fields in Vietnamese and English
 */
object PrescriptionDictionary {
    private const val TAG = "PrescriptionDict"
    
    // ==================== PRESCRIPTION FIELD KEYWORDS ====================
    
    /**
     * Keywords indicating doctor/clinic information
     */
    val doctorKeywords = listOf(
        // Vietnamese
        "bác sĩ", "bs.", "bs:", "bác sỹ", "bsi", "dr.", "tiến sĩ", "ths.",
        "phòng khám", "pk", "phòng mạch", "bệnh viện", "viện", "trung tâm y tế",
        "bv.", "khoa", "chuyên khoa",
        // English
        "doctor", "dr", "physician", "clinic", "hospital", "medical center",
        "md", "m.d.", "specialist"
    )
    
    /**
     * Keywords indicating patient information
     */
    val patientKeywords = listOf(
        // Vietnamese
        "bệnh nhân", "họ tên", "họ và tên", "tên", "bn:", "bn.", "tuổi", "năm sinh",
        "giới tính", "nam", "nữ", "địa chỉ",
        // English
        "patient", "name", "age", "gender", "male", "female", "address", "dob"
    )
    
    /**
     * Keywords indicating prescription date
     */
    val dateKeywords = listOf(
        // Vietnamese
        "ngày", "ngày khám", "ngày kê đơn", "ngày cấp", "ngày lập",
        // English
        "date", "prescription date", "issued", "written"
    )
    
    /**
     * Keywords indicating diagnosis
     */
    val diagnosisKeywords = listOf(
        // Vietnamese
        "chẩn đoán", "cđ:", "cđ.", "bệnh", "triệu chứng",
        // English
        "diagnosis", "dx:", "dx.", "condition", "symptoms"
    )
    
    /**
     * Keywords indicating medication section
     */
    val medicationSectionKeywords = listOf(
        // Vietnamese
        "thuốc", "đơn thuốc", "rp:", "rp.", "kê đơn", "chỉ định", "liều dùng",
        // English
        "medication", "medicine", "drug", "rx:", "rx.", "prescription"
    )
    
    // ==================== DOSAGE & FREQUENCY PATTERNS ====================
    
    /**
     * Time of day patterns for dosage
     */
    val timeOfDayPatterns = mapOf(
        // Vietnamese
        "sáng" to "morning",
        "trưa" to "noon", 
        "chiều" to "afternoon",
        "tối" to "evening",
        "đêm" to "night",
        "trước ăn" to "before_meal",
        "sau ăn" to "after_meal",
        "lúc đói" to "empty_stomach",
        "trước khi ngủ" to "before_sleep",
        // English
        "morning" to "morning",
        "noon" to "noon",
        "afternoon" to "afternoon",
        "evening" to "evening",
        "night" to "night",
        "before meal" to "before_meal",
        "after meal" to "after_meal",
        "on empty stomach" to "empty_stomach",
        "before bed" to "before_sleep",
        "at bedtime" to "before_sleep"
    )
    
    /**
     * Frequency patterns
     */
    val frequencyPatterns = mapOf(
        // Vietnamese
        "ngày 1 lần" to 1,
        "ngày 2 lần" to 2,
        "ngày 3 lần" to 3,
        "ngày 4 lần" to 4,
        "1 lần/ngày" to 1,
        "2 lần/ngày" to 2,
        "3 lần/ngày" to 3,
        "4 lần/ngày" to 4,
        "mỗi ngày" to 1,
        "cách ngày" to -1, // every other day
        // English
        "once daily" to 1,
        "twice daily" to 2,
        "three times daily" to 3,
        "four times daily" to 4,
        "1x/day" to 1,
        "2x/day" to 2,
        "3x/day" to 3,
        "bid" to 2,
        "tid" to 3,
        "qid" to 4,
        "qd" to 1,
        "every other day" to -1
    )
    
    /**
     * Duration patterns
     */
    val durationPatterns = mapOf(
        // Vietnamese
        "ngày" to "day",
        "tuần" to "week",
        "tháng" to "month",
        // English
        "day" to "day",
        "days" to "day",
        "week" to "week",
        "weeks" to "week",
        "month" to "month",
        "months" to "month"
    )
    
    // ==================== MEDICATION FORM KEYWORDS ====================
    
    /**
     * Medication forms - keys for lookup, values are display forms
     */
    val formKeywords = mapOf(
        // Tablets
        "viên" to "tablet",
        "viên nén" to "tablet",
        "tablet" to "tablet",
        "tab" to "tablet",
        "tabs" to "tablet",
        // Capsules
        "viên nang" to "capsule",
        "nang mềm" to "capsule",
        "capsule" to "capsule",
        "caps" to "capsule",
        "softgel" to "capsule",
        // Syrup
        "siro" to "syrup",
        "si-rô" to "syrup",
        "syrup" to "syrup",
        "suspension" to "suspension",
        "hỗn dịch" to "suspension",
        // Injection
        "tiêm" to "injection",
        "ống tiêm" to "injection",
        "injection" to "injection",
        "inj" to "injection",
        "ampul" to "injection",
        // Drops
        "nhỏ mắt" to "eye_drops",
        "nhỏ mũi" to "nasal_drops",
        "nhỏ tai" to "ear_drops",
        "eye drops" to "eye_drops",
        "nasal drops" to "nasal_drops",
        // Topical
        "kem" to "cream",
        "cream" to "cream",
        "gel" to "gel",
        "mỡ" to "ointment",
        "ointment" to "ointment",
        // Others
        "gói" to "sachet",
        "bột" to "powder",
        "sachet" to "sachet",
        "powder" to "powder",
        "viên sủi" to "effervescent",
        "effervescent" to "effervescent",
        "thuốc đặt" to "suppository",
        "suppository" to "suppository",
        "xịt" to "spray",
        "spray" to "spray",
        "inhaler" to "inhaler",
        "hít" to "inhaler",
        "miếng dán" to "patch",
        "patch" to "patch"
    )
    
    // ==================== COMMON DRUG NAMES & ACTIVE INGREDIENTS ====================
    
    /**
     * Common active ingredients for scoring matches
     */
    val commonIngredients = listOf(
        // Pain/Fever
        "paracetamol", "acetaminophen", "ibuprofen", "aspirin", "diclofenac",
        "naproxen", "meloxicam", "celecoxib", "tramadol",
        // Antibiotics
        "amoxicillin", "azithromycin", "ciprofloxacin", "levofloxacin",
        "cephalexin", "cefuroxime", "ceftriaxone", "metronidazole",
        "doxycycline", "clarithromycin", "augmentin", "co-amoxiclav",
        // Stomach
        "omeprazole", "esomeprazole", "pantoprazole", "lansoprazole",
        "ranitidine", "famotidine", "antacid", "loperamide",
        // Allergy
        "cetirizine", "loratadine", "fexofenadine", "diphenhydramine",
        "chlorpheniramine", "desloratadine",
        // Respiratory
        "salbutamol", "albuterol", "budesonide", "fluticasone",
        "montelukast", "dextromethorphan", "guaifenesin", "bromhexine",
        // Cardiovascular
        "amlodipine", "lisinopril", "losartan", "atenolol", "metoprolol",
        "simvastatin", "atorvastatin", "rosuvastatin", "aspirin",
        // Diabetes
        "metformin", "glibenclamide", "gliclazide", "insulin",
        // Vitamins
        "vitamin c", "vitamin d", "vitamin b", "calcium", "iron", "zinc",
        "folic acid", "omega"
    )
    
    /**
     * Common brand names mapping to active ingredients
     */
    val brandToIngredient = mapOf(
        // Paracetamol brands
        "panadol" to "paracetamol",
        "hapacol" to "paracetamol",
        "efferalgan" to "paracetamol",
        "tylenol" to "paracetamol",
        // Ibuprofen brands
        "advil" to "ibuprofen",
        "motrin" to "ibuprofen",
        "nurofen" to "ibuprofen",
        "brufen" to "ibuprofen",
        // Antibiotic brands
        "augmentin" to "amoxicillin/clavulanate",
        "zithromax" to "azithromycin",
        "cipro" to "ciprofloxacin",
        // PPI brands
        "nexium" to "esomeprazole",
        "losec" to "omeprazole",
        "prilosec" to "omeprazole",
        // Allergy brands
        "zyrtec" to "cetirizine",
        "claritin" to "loratadine",
        "allegra" to "fexofenadine",
        // Respiratory brands
        "ventolin" to "salbutamol",
        "singulair" to "montelukast",
        // Blood pressure brands
        "norvasc" to "amlodipine",
        "cozaar" to "losartan"
    )
    
    /**
     * Common Vietnamese pharmaceutical manufacturers
     */
    val manufacturers = listOf(
        "dhg pharma", "dược hậu giang", "pymepharco", "imexpharm",
        "stada", "sanofi", "pfizer", "novartis", "abbott", "bayer",
        "glaxosmithkline", "gsk", "astrazeneca", "roche", "merck",
        "johnson", "traphaco", "hasan", "bidiphar", "pharimexco",
        "danapha", "mediplantex", "pharbaco", "mekophar"
    )
    
    // ==================== NOISE PATTERNS ====================
    
    /**
     * Patterns indicating non-medication text to filter out
     */
    val noisePatterns = listOf(
        Regex("bảo quản.*°c", RegexOption.IGNORE_CASE),
        Regex("để xa tầm tay trẻ em", RegexOption.IGNORE_CASE),
        Regex("đọc kỹ hướng dẫn", RegexOption.IGNORE_CASE),
        Regex("thuốc kê đơn|rx only", RegexOption.IGNORE_CASE),
        Regex("^(www\\.|http|\\d{10,})", RegexOption.IGNORE_CASE),
        Regex("made in|sản xuất tại|xuất xứ", RegexOption.IGNORE_CASE),
        Regex("ghi chú|note|lưu ý quan trọng", RegexOption.IGNORE_CASE),
        Regex("tái khám|follow.?up|hẹn", RegexOption.IGNORE_CASE)
    )
    
    // ==================== HELPER FUNCTIONS ====================
    
    /**
     * Check if text contains doctor-related keywords
     */
    fun containsDoctorKeyword(text: String): Boolean {
        val lower = text.lowercase()
        return doctorKeywords.any { lower.contains(it) }
    }
    
    /**
     * Check if text contains date-related keywords
     */
    fun containsDateKeyword(text: String): Boolean {
        val lower = text.lowercase()
        return dateKeywords.any { lower.contains(it) }
    }
    
    /**
     * Check if text is likely a drug name
     */
    fun isDrugName(text: String): Boolean {
        val lower = text.lowercase().trim()
        if (lower.length < 3) return false
        
        // Check against known ingredients
        if (commonIngredients.any { lower.contains(it) }) return true
        
        // Check against known brands
        if (brandToIngredient.keys.any { lower.contains(it) }) return true
        
        return false
    }
    
    /**
     * Get active ingredient from brand name
     */
    fun getIngredientFromBrand(brandName: String): String? {
        val lower = brandName.lowercase().trim()
        return brandToIngredient.entries.firstOrNull { (brand, _) ->
            lower.contains(brand)
        }?.value
    }
    
    /**
     * Check if text matches noise patterns
     */
    fun isNoise(text: String): Boolean {
        return noisePatterns.any { it.containsMatchIn(text) }
    }
    
    /**
     * Extract frequency from text
     */
    fun extractFrequency(text: String): Int? {
        val lower = text.lowercase()
        
        // Check explicit patterns
        frequencyPatterns.entries.forEach { (pattern, freq) ->
            if (lower.contains(pattern)) return freq
        }
        
        // Check numeric pattern: "X lần" or "X times"
        val numericPattern = Regex("(\\d+)\\s*(lần|times?)", RegexOption.IGNORE_CASE)
        numericPattern.find(lower)?.let {
            return it.groupValues[1].toIntOrNull()
        }
        
        return null
    }
    
    /**
     * Extract form from text
     */
    fun extractForm(text: String): String? {
        val lower = text.lowercase()
        return formKeywords.entries.firstOrNull { (keyword, _) ->
            lower.contains(keyword)
        }?.value
    }
    
    /**
     * Calculate match score for a potential drug name
     */
    fun calculateDrugNameScore(text: String): Int {
        val lower = text.lowercase().trim()
        var score = 0
        
        // Known ingredient: +50
        if (commonIngredients.any { lower.contains(it) }) score += 50
        
        // Known brand: +40
        if (brandToIngredient.keys.any { lower.contains(it) }) score += 40
        
        // Contains strength pattern: +20
        if (Regex("\\d+\\s*(mg|ml|g|mcg|%|iu)", RegexOption.IGNORE_CASE).containsMatchIn(lower)) score += 20
        
        // Contains form keyword: +10
        if (formKeywords.keys.any { lower.contains(it) }) score += 10
        
        // Reasonable length (3-50 chars): +10
        if (lower.length in 3..50) score += 10
        
        // Starts with capital letter in original: +5
        if (text.firstOrNull()?.isUpperCase() == true) score += 5
        
        // Contains manufacturer (likely not drug name): -20
        if (manufacturers.any { lower.contains(it) }) score -= 20
        
        // Is noise: -100
        if (isNoise(text)) score -= 100
        
        return score
    }
    
    /**
     * Asynchronously enhance dictionary with database entries
     */
    suspend fun enhanceWithDatabase(context: Context) {
        try {
            val database = AppDatabase.getInstance(context)
            
            // Load medicine names from database
            val medicineNames = database.medicineNameDao().searchByName("")
            Log.d(TAG, "Loaded ${medicineNames.size} medicine names from database")
            
            // These could be used to enhance matching
            // For now, just log the count
        } catch (e: Exception) {
            Log.e(TAG, "Error loading database entries", e)
        }
    }
}
