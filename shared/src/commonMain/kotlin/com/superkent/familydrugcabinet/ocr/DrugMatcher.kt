package com.superkent.familydrugcabinet.ocr

import kotlin.math.min
import kotlin.math.max

/**
 * Fuzzy drug name matcher for OCR text correction
 * Uses multiple matching strategies:
 * - Levenshtein distance for typo correction
 * - Prefix matching for truncated names
 * - Vietnamese diacritics normalization
 * - Common suffix/ending removal patterns
 */
object DrugMatcher {
    
    /**
     * Match result with confidence score
     */
    data class MatchResult(
        val matchedName: String,
        val originalQuery: String,
        val confidence: Float,  // 0.0 - 1.0
        val matchType: MatchType
    )
    
    enum class MatchType {
        EXACT,           // 100% match
        NORMALIZED,      // Match after normalization (diacritics, case)
        LEVENSHTEIN,     // Typo correction
        PREFIX,          // First N chars match
        SUFFIX_REMOVED,  // Vietnamese ending removed
        CONTAINS,        // Query contained in name
        NONE
    }
    
    // Vietnamese diacritics mapping for normalization
    private val diacriticsMap = mapOf(
        'á' to 'a', 'à' to 'a', 'ả' to 'a', 'ã' to 'a', 'ạ' to 'a',
        'ă' to 'a', 'ắ' to 'a', 'ằ' to 'a', 'ẳ' to 'a', 'ẵ' to 'a', 'ặ' to 'a',
        'â' to 'a', 'ấ' to 'a', 'ầ' to 'a', 'ẩ' to 'a', 'ẫ' to 'a', 'ậ' to 'a',
        'é' to 'e', 'è' to 'e', 'ẻ' to 'e', 'ẽ' to 'e', 'ẹ' to 'e',
        'ê' to 'e', 'ế' to 'e', 'ề' to 'e', 'ể' to 'e', 'ễ' to 'e', 'ệ' to 'e',
        'í' to 'i', 'ì' to 'i', 'ỉ' to 'i', 'ĩ' to 'i', 'ị' to 'i',
        'ó' to 'o', 'ò' to 'o', 'ỏ' to 'o', 'õ' to 'o', 'ọ' to 'o',
        'ô' to 'o', 'ố' to 'o', 'ồ' to 'o', 'ổ' to 'o', 'ỗ' to 'o', 'ộ' to 'o',
        'ơ' to 'o', 'ớ' to 'o', 'ờ' to 'o', 'ở' to 'o', 'ỡ' to 'o', 'ợ' to 'o',
        'ú' to 'u', 'ù' to 'u', 'ủ' to 'u', 'ũ' to 'u', 'ụ' to 'u',
        'ư' to 'u', 'ứ' to 'u', 'ừ' to 'u', 'ử' to 'u', 'ữ' to 'u', 'ự' to 'u',
        'ý' to 'y', 'ỳ' to 'y', 'ỷ' to 'y', 'ỹ' to 'y', 'ỵ' to 'y',
        'đ' to 'd'
    )
    
    // Common Vietnamese drug name ending patterns that users often drop
    private val commonSuffixes = listOf(
        "ol", "in", "lin", "cin", "xin", "min", "fen", "rin", "tin",
        "ide", "ate", "one", "ine", "ase", "ium", "lam", "pam"
    )
    
    // Common OCR misreads
    private val ocrCorrections = mapOf(
        "0" to "o", "1" to "l", "5" to "s",
        "rn" to "m", "cl" to "d", "ii" to "n"
    )
    
    /**
     * Find best match from a list of known drug names
     * @param query The OCR-extracted text
     * @param knownNames List of known drug names to match against
     * @param minConfidence Minimum confidence threshold (default 0.5)
     * @return Best match or null if no good match found
     */
    fun findBestMatch(
        query: String,
        knownNames: List<String>,
        minConfidence: Float = 0.5f
    ): MatchResult? {
        if (query.isBlank() || query.length < 3) return null
        
        val normalizedQuery = normalize(query)
        var bestMatch: MatchResult? = null
        
        for (name in knownNames) {
            val normalizedName = normalize(name)
            
            // 1. Exact match (after normalization)
            if (normalizedQuery == normalizedName) {
                return MatchResult(name, query, 1.0f, MatchType.EXACT)
            }
            
            // 2. Case-insensitive exact match
            if (normalizedQuery.equals(normalizedName, ignoreCase = true)) {
                val result = MatchResult(name, query, 0.98f, MatchType.NORMALIZED)
                if (bestMatch == null || result.confidence > bestMatch.confidence) {
                    bestMatch = result
                }
                continue
            }
            
            // 3. Levenshtein distance (for typos)
            val distance = levenshteinDistance(normalizedQuery, normalizedName)
            val maxLen = max(normalizedQuery.length, normalizedName.length)
            if (distance <= 2 && maxLen >= 5) {
                val confidence = 1.0f - (distance.toFloat() / maxLen.toFloat())
                if (confidence >= 0.85f) {
                    val result = MatchResult(name, query, confidence, MatchType.LEVENSHTEIN)
                    if (bestMatch == null || result.confidence > bestMatch.confidence) {
                        bestMatch = result
                    }
                }
            }
            
            // 4. Prefix matching (Vietnamese often drop endings)
            val prefixLen = min(normalizedQuery.length, min(normalizedName.length, 5))
            if (prefixLen >= 4 && 
                normalizedQuery.take(prefixLen).equals(normalizedName.take(prefixLen), ignoreCase = true)) {
                val confidence = prefixLen.toFloat() / normalizedName.length.toFloat()
                if (confidence >= 0.6f) {
                    val result = MatchResult(name, query, confidence * 0.9f, MatchType.PREFIX)
                    if (bestMatch == null || result.confidence > bestMatch.confidence) {
                        bestMatch = result
                    }
                }
            }
            
            // 5. Contains match (query is part of name)
            if (normalizedName.contains(normalizedQuery, ignoreCase = true) && normalizedQuery.length >= 4) {
                val confidence = normalizedQuery.length.toFloat() / normalizedName.length.toFloat()
                if (confidence >= 0.5f) {
                    val result = MatchResult(name, query, confidence * 0.8f, MatchType.CONTAINS)
                    if (bestMatch == null || result.confidence > bestMatch.confidence) {
                        bestMatch = result
                    }
                }
            }
            
            // 6. Name contains query (for brand name matching)
            if (normalizedQuery.contains(normalizedName, ignoreCase = true) && normalizedName.length >= 4) {
                val confidence = normalizedName.length.toFloat() / normalizedQuery.length.toFloat()
                if (confidence >= 0.5f) {
                    val result = MatchResult(name, query, confidence * 0.75f, MatchType.CONTAINS)
                    if (bestMatch == null || result.confidence > bestMatch.confidence) {
                        bestMatch = result
                    }
                }
            }
        }
        
        return bestMatch?.takeIf { it.confidence >= minConfidence }
    }
    
    /**
     * Normalize text for matching: lowercase, remove diacritics, trim
     */
    fun normalize(text: String): String {
        return text.lowercase()
            .map { diacriticsMap[it] ?: it }
            .joinToString("")
            .replace(Regex("[^a-z0-9]"), "")
            .trim()
    }
    
    /**
     * Apply common OCR corrections
     */
    fun applyOcrCorrections(text: String): String {
        var result = text.lowercase()
        ocrCorrections.forEach { (wrong, right) ->
            result = result.replace(wrong, right)
        }
        return result
    }
    
    /**
     * Try to expand a truncated drug name
     * Vietnamese often say "Para" instead of "Paracetamol"
     */
    fun expandTruncatedName(shortName: String, knownNames: List<String>): String? {
        val normalized = normalize(shortName)
        if (normalized.length < 3) return null
        
        return knownNames.firstOrNull { name ->
            normalize(name).startsWith(normalized)
        }
    }
    
    /**
     * Calculate Levenshtein distance between two strings
     */
    fun levenshteinDistance(s1: String, s2: String): Int {
        val m = s1.length
        val n = s2.length
        
        if (m == 0) return n
        if (n == 0) return m
        
        val dp = Array(m + 1) { IntArray(n + 1) }
        
        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j
        
        for (i in 1..m) {
            for (j in 1..n) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[i][j] = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        
        return dp[m][n]
    }
    
    /**
     * Calculate similarity score (0-1) based on Levenshtein
     */
    fun similarityScore(s1: String, s2: String): Float {
        val maxLen = max(s1.length, s2.length)
        if (maxLen == 0) return 1.0f
        val distance = levenshteinDistance(s1.lowercase(), s2.lowercase())
        return 1.0f - (distance.toFloat() / maxLen.toFloat())
    }
    
    /**
     * Check if query matches any common suffix-removed pattern
     */
    fun matchWithSuffixRemoval(query: String, fullName: String): Boolean {
        val normalizedQuery = normalize(query)
        val normalizedFull = normalize(fullName)
        
        return commonSuffixes.any { suffix ->
            normalizedFull.endsWith(suffix) &&
            normalizedFull.removeSuffix(suffix).startsWith(normalizedQuery)
        }
    }
    
    // ========== Form/Strength Fuzzy Matching ==========
    
    /**
     * Common form name corrections (OCR typos)
     */
    private val formCorrections = mapOf(
        "viêm" to "viên",
        "vien" to "viên",
        "vỉ" to "vỉ",
        "goi" to "gói",
        "ong" to "ống",
        "lon" to "lọ",
        "chai" to "chai",
        "siro" to "siro",
        "sirô" to "siro"
    )
    
    /**
     * Fix common form OCR errors
     */
    fun correctFormName(input: String): String {
        val lower = input.lowercase().trim()
        return formCorrections[lower] ?: input
    }
    
    /**
     * Normalize strength format
     * "500 mg" → "500mg", "500MG" → "500mg", "0,5g" → "0.5g"
     */
    fun normalizeStrength(input: String): String {
        return input
            .replace(Regex("\\s+"), "")
            .replace(",", ".")
            .lowercase()
    }
}
