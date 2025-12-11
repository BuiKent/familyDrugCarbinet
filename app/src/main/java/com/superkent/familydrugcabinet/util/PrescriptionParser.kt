package com.superkent.familydrugcabinet.util

import android.util.Log

/**
 * Parser for prescription text from OCR
 * Uses smart text block grouping to link related fields (drug name + dosage + frequency)
 * Enhanced with structured Dosage class, multi-page support, and confidence warnings
 */
object PrescriptionParser {
    private const val TAG = "PrescriptionParser"
    
    // Known drug names for fuzzy matching (loaded from Dictionary + can be extended at runtime)
    private val knownDrugNames: List<String> by lazy {
        PrescriptionDictionary.getAllKnownDrugNames()
    }
    
    // Track last fuzzy match result for confidence adjustment
    private var lastFuzzyMatchResult: DrugMatcher.MatchResult? = null
    
    /**
     * Result wrapper with prescription, warnings, and confidence
     */
    data class PrescriptionParseResult(
        val prescription: ParsedPrescription,
        val warnings: List<String>,
        val overallConfidence: Float
    )
    
    /**
     * Parsed prescription result
     */
    data class ParsedPrescription(
        val doctorName: String? = null,
        val clinicName: String? = null,
        val patientName: String? = null,
        val patientAge: String? = null, // Added: "35", "42 tuổi"
        val prescriptionDate: String? = null,
        val diagnosis: String? = null,
        val medications: List<ParsedMedication> = emptyList(),
        val rawText: String = "",
        val detectedLanguage: String = "unknown" // "vi", "en", "mixed"
    )
    
    /**
     * Structured dosage information
     */
    data class Dosage(
        val unitPerDose: Float? = null,   // 1, 0.5, 2
        val unitType: String? = null,     // "viên", "gói", "ml"
        val timesPerDay: Float? = null,   // 1, 2, 3
        val scheduleNote: String? = null, // "sáng trưa tối", "sau ăn"
        val durationDays: Int? = null     // 5, 7, 10
    )
    
    /**
     * Parsed medication entry
     */
    data class ParsedMedication(
        val index: Int? = null,           // 1, 2, 3 from prescription
        val rawLine: String = "",         // Original OCR line for debugging
        val name: String,
        val strength: String? = null,
        val form: String? = null,
        val activeIngredient: String? = null,
        val dosage: Dosage? = null,       // Structured dosage
        val dosageText: String? = null,   // Legacy: "2 viên"
        val frequency: String? = null,    // "ngày 3 lần"
        val duration: String? = null,     // "7 ngày"
        val instructions: String? = null, // "sau ăn", "trước khi ngủ"
        val quantity: String? = null,     // "30 viên"
        val confidence: Float = 0f
    )
    
    /**
     * Text block for grouping related lines
     */
    private data class TextBlock(
        val lines: MutableList<String> = mutableListOf(),
        val lineNumbers: MutableList<Int> = mutableListOf(),
        var blockType: BlockType = BlockType.UNKNOWN
    )
    
    private enum class BlockType {
        HEADER, // Doctor, clinic, date info
        PATIENT, // Patient info
        DIAGNOSIS, // Diagnosis
        MEDICATION, // Drug info
        INSTRUCTION, // Usage instructions
        UNKNOWN
    }
    
    /**
     * Parse single page - returns full result with warnings
     */
    fun parseWithResult(rawText: String): PrescriptionParseResult {
        return parseFromPages(listOf(rawText))
    }
    
    /**
     * Parse multiple pages - combines text and returns full result
     */
    fun parseFromPages(pages: List<String>): PrescriptionParseResult {
        val joinedText = pages.joinToString("\n\n---PAGE BREAK---\n\n")
        val prescription = parse(joinedText)
        
        // Generate warnings
        val warnings = mutableListOf<String>()
        if (prescription.medications.isEmpty()) {
            warnings.add("Không phát hiện được thuốc nào trong đơn. Vui lòng chụp lại cho rõ hoặc kiểm tra OCR.")
        }
        if (prescription.medications.any { it.confidence < 0.5f }) {
            warnings.add("Một số dòng thuốc có độ tin cậy thấp, nên kiểm tra và chỉnh tay trước khi lưu.")
        }
        
        val overallConfidence = if (prescription.medications.isEmpty()) {
            0f
        } else {
            prescription.medications.map { it.confidence }.average().toFloat()
        }
        
        return PrescriptionParseResult(
            prescription = prescription,
            warnings = warnings,
            overallConfidence = overallConfidence
        )
    }
    
    /**
     * Main parse function (legacy, returns just prescription)
     */
    fun parse(rawText: String): ParsedPrescription {
        if (rawText.isBlank()) return ParsedPrescription(rawText = rawText)
        
        // Normalize lines: merge spaces, filter blank
        val lines = rawText
            .replace("\r\n", "\n")
            .replace("\r", "\n")
            .split("\n")
            .map { it.trim().replace("\\s+".toRegex(), " ") }
            .filter { it.isNotBlank() }
        
        val detectedLanguage = detectLanguage(rawText)
        
        Log.d(TAG, "Parsing ${lines.size} lines, detected language: $detectedLanguage")
        
        // Group lines into logical blocks
        val blocks = groupIntoBlocks(lines)
        
        // Extract header info (doctor, clinic, date, age)
        val headerInfo = extractHeaderInfo(blocks, lines)
        
        // Extract medications
        val medications = extractMedications(blocks, lines)
        
        return ParsedPrescription(
            doctorName = headerInfo["doctor"],
            clinicName = headerInfo["clinic"],
            patientName = headerInfo["patient"],
            patientAge = headerInfo["age"],
            prescriptionDate = headerInfo["date"],
            diagnosis = headerInfo["diagnosis"],
            medications = medications,
            rawText = rawText,
            detectedLanguage = detectedLanguage
        )
    }
    
    /**
     * Detect primary language of text
     */
    private fun detectLanguage(text: String): String {
        val lower = text.lowercase()
        
        // Vietnamese indicators
        val viIndicators = listOf("ngày", "thuốc", "viên", "uống", "bác sĩ", "bệnh nhân", "liều")
        val viCount = viIndicators.count { lower.contains(it) }
        
        // English indicators
        val enIndicators = listOf("tablet", "daily", "doctor", "patient", "take", "capsule", "mg")
        val enCount = enIndicators.count { lower.contains(it) }
        
        return when {
            viCount > enCount + 2 -> "vi"
            enCount > viCount + 2 -> "en"
            viCount > 0 && enCount > 0 -> "mixed"
            else -> "unknown"
        }
    }
    
    /**
     * Group lines into logical blocks based on content patterns
     */
    private fun groupIntoBlocks(lines: List<String>): List<TextBlock> {
        val blocks = mutableListOf<TextBlock>()
        var currentBlock = TextBlock()
        
        lines.forEachIndexed { index, line ->
            val trimmed = line.trim()
            val blockType = classifyLine(trimmed)
            
            // Start new block if type changes significantly
            if (shouldStartNewBlock(currentBlock, blockType)) {
                if (currentBlock.lines.isNotEmpty()) {
                    blocks.add(currentBlock)
                }
                currentBlock = TextBlock(blockType = blockType)
            }
            
            currentBlock.lines.add(trimmed)
            currentBlock.lineNumbers.add(index)
            
            // Update block type if we got more specific
            if (currentBlock.blockType == BlockType.UNKNOWN && blockType != BlockType.UNKNOWN) {
                currentBlock.blockType = blockType
            }
        }
        
        if (currentBlock.lines.isNotEmpty()) {
            blocks.add(currentBlock)
        }
        
        return blocks
    }
    
    /**
     * Classify a single line
     */
    private fun classifyLine(line: String): BlockType {
        val lower = line.lowercase()
        
        return when {
            PrescriptionDictionary.containsDoctorKeyword(line) -> BlockType.HEADER
            PrescriptionDictionary.containsDateKeyword(line) -> BlockType.HEADER
            PrescriptionDictionary.diagnosisKeywords.any { lower.contains(it) } -> BlockType.DIAGNOSIS
            PrescriptionDictionary.patientKeywords.any { lower.contains(it) } -> BlockType.PATIENT
            containsMedicationMarker(lower) -> BlockType.MEDICATION
            containsInstructionPattern(lower) -> BlockType.INSTRUCTION
            PrescriptionDictionary.calculateDrugNameScore(line) > 30 -> BlockType.MEDICATION
            else -> BlockType.UNKNOWN
        }
    }
    
    private fun containsMedicationMarker(text: String): Boolean {
        // Check for numbering patterns like "1.", "1)", "- ", etc.
        if (Regex("^\\d+[.)\\s]").containsMatchIn(text)) return true
        if (text.startsWith("-") || text.startsWith("•")) return true
        
        // Check for medication section keywords
        return PrescriptionDictionary.medicationSectionKeywords.any { text.contains(it) }
    }
    
    private fun containsInstructionPattern(text: String): Boolean {
        return PrescriptionDictionary.timeOfDayPatterns.keys.any { text.contains(it) } ||
                PrescriptionDictionary.frequencyPatterns.keys.any { text.contains(it) }
    }
    
    private fun shouldStartNewBlock(current: TextBlock, newType: BlockType): Boolean {
        if (current.lines.isEmpty()) return false
        if (newType == BlockType.UNKNOWN) return false
        if (current.blockType == BlockType.UNKNOWN) return false
        
        // Medication and instruction should stay together
        if (current.blockType == BlockType.MEDICATION && newType == BlockType.INSTRUCTION) return false
        
        return current.blockType != newType
    }
    
    /**
     * Extract header information from blocks
     */
    private fun extractHeaderInfo(blocks: List<TextBlock>, allLines: List<String>): Map<String, String?> {
        val result = mutableMapOf<String, String?>()
        
        val headerLines = blocks.filter { it.blockType == BlockType.HEADER || it.blockType == BlockType.PATIENT }
            .flatMap { it.lines }
        
        // Also scan first 6 lines for clinic name (often uppercase at top)
        val topLines = allLines.take(6)
        
        (headerLines + topLines).forEach { line ->
            val lower = line.lowercase()
            
            // Doctor
            if (PrescriptionDictionary.doctorKeywords.any { lower.contains(it) }) {
                val doctorName = extractValueAfterKeyword(line, PrescriptionDictionary.doctorKeywords)
                if (doctorName != null) result["doctor"] = doctorName
            }
            
            // Date
            if (PrescriptionDictionary.dateKeywords.any { lower.contains(it) }) {
                val date = extractDate(line)
                if (date != null) result["date"] = date
            }
            
            // Clinic/hospital - check for keywords OR uppercase ratio
            val clinicKeywords = listOf("phòng khám", "clinic", "bệnh viện", "hospital", "trung tâm", "pk", "bv")
            val isClinicLine = clinicKeywords.any { lower.contains(it) } || isLikelyClinicName(line)
            if (isClinicLine && result["clinic"] == null) {
                result["clinic"] = line.trim()
            }
            
            // Patient name
            val namePatterns = listOf("họ tên:", "họ và tên:", "bệnh nhân:", "patient:", "name:", "tên bn:")
            namePatterns.forEach { pattern ->
                if (lower.contains(pattern)) {
                    var value = line.substringAfter(pattern, "")
                        .substringBefore("\n")
                        .trim()
                    // Remove age portion if present (case-insensitive)
                    val tuoiIdx = value.lowercase().indexOf("tuổi")
                    val ageIdx = value.lowercase().indexOf("age")
                    if (tuoiIdx > 0) value = value.substring(0, tuoiIdx).trim()
                    if (ageIdx > 0) value = value.substring(0, ageIdx).trim()
                    value = value.trim(':', '-', ',', ' ')
                    if (value.isNotBlank() && value.length >= 2) result["patient"] = value
                }
            }
            
            // Age extraction (new)
            val agePatterns = listOf(
                Regex("(?i)(tuổi|age)[:：]?\\s*(\\d{1,3})"),
                Regex("(?i)(\\d{1,3})\\s*(tuổi|years?\\s*old)")
            )
            agePatterns.forEach { pattern ->
                val match = pattern.find(line)
                if (match != null && result["age"] == null) {
                    val ageValue = match.groupValues.getOrNull(2)?.takeIf { it.isNotBlank() }
                        ?: match.groupValues.getOrNull(1)?.takeIf { it.all { c -> c.isDigit() } }
                    if (ageValue != null && ageValue.toIntOrNull() in 1..120) {
                        result["age"] = ageValue
                    }
                }
            }
        }
        
        // Diagnosis
        blocks.filter { it.blockType == BlockType.DIAGNOSIS }
            .flatMap { it.lines }
            .firstOrNull()
            ?.let { line ->
                val diagValue = PrescriptionDictionary.diagnosisKeywords
                    .firstNotNullOfOrNull { keyword ->
                        if (line.lowercase().contains(keyword)) {
                            line.substringAfter(keyword, "")
                                .substringAfter(":")
                                .trim()
                                .takeIf { it.isNotBlank() }
                        } else null
                    }
                if (diagValue != null) result["diagnosis"] = diagValue
            }
        
        return result
    }
    
    /**
     * Check if line is likely a clinic/hospital name (uppercase ratio + length)
     */
    private fun isLikelyClinicName(line: String): Boolean {
        if (line.length < 10) return false
        val upperRatio = line.count { it.isUpperCase() }.toFloat() / line.length.toFloat()
        val hasMedicalKeyword = listOf("BV", "BỆNH VIỆN", "PHÒNG KHÁM", "PK", "HOSPITAL", "CLINIC", "TRUNG TÂM")
            .any { kw -> line.uppercase().contains(kw) }
        return upperRatio > 0.4f || hasMedicalKeyword
    }
    
    /**
     * Extract medications from blocks
     */
    private fun extractMedications(blocks: List<TextBlock>, allLines: List<String>): List<ParsedMedication> {
        val medications = mutableListOf<ParsedMedication>()
        
        // Find medication blocks
        val medBlocks = blocks.filter { 
            it.blockType == BlockType.MEDICATION || 
            (it.blockType == BlockType.UNKNOWN && it.lines.any { line -> 
                PrescriptionDictionary.calculateDrugNameScore(line) > 20 
            })
        }
        
        medBlocks.forEach { block ->
            val meds = parseMedicationBlock(block, allLines)
            medications.addAll(meds)
        }
        
        // Also scan all lines for missed medications
        allLines.forEachIndexed { index, line ->
            val score = PrescriptionDictionary.calculateDrugNameScore(line)
            if (score > 40) {
                // Check if already captured
                val alreadyCaptured = medications.any { med ->
                    med.name.equals(extractDrugName(line), ignoreCase = true)
                }
                if (!alreadyCaptured) {
                    val med = parseSingleMedicationLine(line, index, allLines)
                    if (med != null) medications.add(med)
                }
            }
        }
        
        return medications.distinctBy { it.name.lowercase() }
    }
    
    /**
     * Parse a medication block (possibly multiple lines per drug)
     */
    private fun parseMedicationBlock(block: TextBlock, allLines: List<String>): List<ParsedMedication> {
        val medications = mutableListOf<ParsedMedication>()
        
        var currentDrugLine: String? = null
        var currentInstructions = mutableListOf<String>()
        
        block.lines.forEachIndexed { i, line ->
            val score = PrescriptionDictionary.calculateDrugNameScore(line)
            
            if (score > 20 || containsMedicationMarker(line.lowercase())) {
                // New drug - save previous if exists
                if (currentDrugLine != null) {
                    val med = createMedication(currentDrugLine!!, currentInstructions)
                    if (med != null) medications.add(med)
                }
                currentDrugLine = line
                currentInstructions = mutableListOf()
            } else {
                // Continuation/instruction line
                currentInstructions.add(line)
            }
        }
        
        // Don't forget last drug
        if (currentDrugLine != null) {
            val med = createMedication(currentDrugLine!!, currentInstructions)
            if (med != null) medications.add(med)
        }
        
        return medications
    }
    
    // Track medication index for ordering
    private var medicationCounter = 0
    
    /**
     * Create medication from drug line and instruction lines
     */
    private fun createMedication(drugLine: String, instructions: List<String>): ParsedMedication? {
        val name = extractDrugName(drugLine) ?: return null
        
        val allText = (listOf(drugLine) + instructions).joinToString(" ")
        
        // Extract index from line if present (e.g., "1.", "2)")
        val indexMatch = Regex("^\\s*(\\d{1,2})[.)]").find(drugLine)
        val parsedIndex = indexMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: ++medicationCounter
        
        // Parse structured dosage
        val dosageStruct = parseDosageStructured(allText)
        
        return ParsedMedication(
            index = parsedIndex,
            rawLine = drugLine,
            name = name,
            strength = extractStrength(drugLine),
            form = PrescriptionDictionary.extractForm(allText),
            activeIngredient = PrescriptionDictionary.getIngredientFromBrand(name),
            dosage = dosageStruct,
            dosageText = extractDosageText(allText),
            frequency = extractFrequencyText(allText),
            duration = extractDuration(allText),
            instructions = extractUsageInstructions(allText),
            quantity = extractQuantity(allText),
            confidence = calculateConfidence(drugLine, instructions, dosageStruct)
        )
    }
    
    private fun parseSingleMedicationLine(line: String, index: Int, allLines: List<String>): ParsedMedication? {
        val name = extractDrugName(line) ?: return null
        
        // Look at next line for instructions
        val nextLines = if (index + 1 < allLines.size) {
            allLines.subList(index + 1, minOf(index + 3, allLines.size))
                .takeWhile { PrescriptionDictionary.calculateDrugNameScore(it) < 20 }
        } else emptyList()
        
        return createMedication(line, nextLines)
    }
    
    /**
     * Parse structured dosage from text - unitPerDose, unitType, timesPerDay, scheduleNote, durationDays
     */
    private fun parseDosageStructured(text: String): Dosage? {
        val lower = text.lowercase()
        
        // 1. unitPerDose + unitType (e.g., "1 viên", "2 gói", "0.5 ml")
        val unitPattern = Regex("(mỗi\\s*(lần|buổi)\\s*)?(\\d+([.,]\\d+)?)\\s*(viên|v\\b|giọt|gói|goi|ống|ong|ml|mL|cc)", RegexOption.IGNORE_CASE)
        val unitMatch = unitPattern.find(lower)
        val unitPerDose = unitMatch?.groupValues?.getOrNull(3)?.replace(",", ".")?.toFloatOrNull()
        val unitType = unitMatch?.groupValues?.getOrNull(5)?.trim()
        
        // 2. timesPerDay - explicit pattern or heuristic
        var timesPerDay: Float? = null
        val freqPattern = Regex("(\\d+([.,]\\d+)?)\\s*(lần/ngày|l/ngày|lần\\s*ngày|x/day|times daily)", RegexOption.IGNORE_CASE)
        val freqMatch = freqPattern.find(lower)
        if (freqMatch != null) {
            timesPerDay = freqMatch.groupValues[1].replace(",", ".").toFloatOrNull()
        } else {
            // Heuristic based on Vietnamese time words
            val hasSangTruaToi = lower.contains("sáng trưa tối") || 
                (lower.contains("sáng") && lower.contains("trưa") && lower.contains("tối"))
            val hasSangToi = lower.contains("sáng tối") || 
                (lower.contains("sáng") && lower.contains("tối") && !lower.contains("trưa"))
            val hasSang = lower.contains("sáng") || lower.contains("sang ")
            val hasToi = lower.contains("tối") || lower.contains("toi ")
            val hasTrua = lower.contains("trưa") || lower.contains("trua")
            
            timesPerDay = when {
                hasSangTruaToi -> 3f
                hasSangToi -> 2f
                hasSang && hasToi -> 2f
                hasSang || hasTrua || hasToi -> 1f
                else -> PrescriptionDictionary.extractFrequency(text)?.toFloat()
            }
        }
        
        // 3. durationDays
        var durationDays: Int? = null
        val durationPattern = Regex("(trong|x|uống)?\\s*(\\d{1,3})\\s*(ngày|days?)", RegexOption.IGNORE_CASE)
        val durationMatch = durationPattern.find(lower)
        if (durationMatch != null) {
            durationDays = durationMatch.groupValues.getOrNull(2)?.toIntOrNull()
        }
        
        // 4. scheduleNote (sau ăn, trước ăn, khi đau, etc.)
        val scheduleNote = extractScheduleNote(text)
        
        if (unitPerDose == null && timesPerDay == null && durationDays == null && scheduleNote == null) {
            return null
        }
        
        return Dosage(
            unitPerDose = unitPerDose,
            unitType = unitType,
            timesPerDay = timesPerDay,
            scheduleNote = scheduleNote,
            durationDays = durationDays
        )
    }
    
    /**
     * Extract schedule note (sau ăn, trước ăn, khi đau, etc.)
     */
    private fun extractScheduleNote(text: String): String? {
        val lower = text.lowercase()
        val keywords = listOf(
            "uống", "sau ăn", "trước ăn", "khi đau", "khi sốt", "khi cần",
            "sáng", "trưa", "tối", "trước khi ngủ", "buổi sáng", "buổi tối"
        )
        
        val notes = keywords.filter { lower.contains(it) }
        return notes.takeIf { it.isNotEmpty() }?.joinToString(", ")
    }
    
    // ==================== EXTRACTION HELPERS ====================
    
    private fun extractDrugName(line: String): String? {
        var name = line.trim()
        
        // Remove numbering prefix: "1.", "1)", "- "
        name = name.replace(Regex("^\\d+[.)\\s]+"), "")
        name = name.replace(Regex("^[-•]\\s*"), "")
        
        // Remove strength from end
        name = name.replace(Regex("\\d+(?:[.,]\\d+)?\\s*(mg|ml|g|mcg|iu|%).*$", RegexOption.IGNORE_CASE), "")
        
        // Remove quantity
        name = name.replace(Regex("\\s+x\\s*\\d+.*$", RegexOption.IGNORE_CASE), "")
        name = name.replace(Regex("\\s+\\d+\\s*(viên|gói|ống|chai).*$", RegexOption.IGNORE_CASE), "")
        
        name = name.trim()
        
        if (name.length < 3 || PrescriptionDictionary.isNoise(name)) return null
        
        // 1. Check exact match in dictionary
        if (PrescriptionDictionary.isKnownDrugName(name)) {
            lastFuzzyMatchResult = null
            return name
        }
        
        // 2. Try fuzzy matching
        val fuzzyResult = DrugMatcher.findBestMatch(name, knownDrugNames, minConfidence = 0.6f)
        if (fuzzyResult != null) {
            lastFuzzyMatchResult = fuzzyResult
            Log.d(TAG, "Fuzzy match: '$name' → '${fuzzyResult.matchedName}' (${(fuzzyResult.confidence * 100).toInt()}% ${fuzzyResult.matchType})")
            return fuzzyResult.matchedName
        }
        
        // 3. Try to expand truncated name (Vietnamese often drop endings)
        val expanded = DrugMatcher.expandTruncatedName(name, knownDrugNames)
        if (expanded != null) {
            lastFuzzyMatchResult = DrugMatcher.MatchResult(expanded, name, 0.7f, DrugMatcher.MatchType.SUFFIX_REMOVED)
            Log.d(TAG, "Expanded truncated name: '$name' → '$expanded'")
            return expanded
        }
        
        // 4. Apply OCR corrections and try again
        val ocrCorrected = DrugMatcher.applyOcrCorrections(name)
        if (ocrCorrected != name) {
            val ocrResult = DrugMatcher.findBestMatch(ocrCorrected, knownDrugNames, minConfidence = 0.6f)
            if (ocrResult != null) {
                lastFuzzyMatchResult = ocrResult
                Log.d(TAG, "OCR corrected: '$name' → '$ocrCorrected' → '${ocrResult.matchedName}'")
                return ocrResult.matchedName
            }
        }
        
        // 5. Return original name if no match (user can edit later)
        lastFuzzyMatchResult = null
        return name.takeIf { it.length >= 3 }
    }
    
    private fun extractStrength(text: String): String? {
        val patterns = listOf(
            Regex("(\\d+(?:[.,]\\d+)?\\s*mg\\s*/\\s*\\d*\\s*ml)", RegexOption.IGNORE_CASE),
            Regex("(\\d+(?:[.,]\\d+)?\\s*%)", RegexOption.IGNORE_CASE),
            Regex("(\\d+(?:[.,]\\d+)?\\s*(mg|ml|g|mcg|iu))", RegexOption.IGNORE_CASE)
        )
        return patterns.firstNotNullOfOrNull { it.find(text)?.value?.uppercase()?.replace(" ", "") }
    }
    
    private fun extractDosageText(text: String): String? {
        val patterns = listOf(
            Regex("(\\d+(?:[.,]\\d+)?\\s*(viên|gói|ống|ml|giọt|muỗng|thìa|tablets?|caps?))", RegexOption.IGNORE_CASE),
            Regex("(uống|dùng)\\s+(\\d+)", RegexOption.IGNORE_CASE)
        )
        return patterns.firstNotNullOfOrNull { it.find(text)?.value }
    }
    
    private fun extractFrequencyText(text: String): String? {
        PrescriptionDictionary.frequencyPatterns.keys.forEach { pattern ->
            if (text.lowercase().contains(pattern)) {
                return pattern
            }
        }
        
        val numericPattern = Regex("(\\d+)\\s*(lần/ngày|lần\\s*/\\s*ngày|x/day|times daily)", RegexOption.IGNORE_CASE)
        return numericPattern.find(text)?.value
    }
    
    private fun extractDuration(text: String): String? {
        val pattern = Regex("(\\d+)\\s*(ngày|tuần|tháng|days?|weeks?|months?)", RegexOption.IGNORE_CASE)
        return pattern.find(text)?.value
    }
    
    private fun extractUsageInstructions(text: String): String? {
        val instructions = mutableListOf<String>()
        
        PrescriptionDictionary.timeOfDayPatterns.keys.forEach { pattern ->
            if (text.lowercase().contains(pattern)) {
                instructions.add(pattern)
            }
        }
        
        return instructions.takeIf { it.isNotEmpty() }?.joinToString(", ")
    }
    
    private fun extractQuantity(text: String): String? {
        val patterns = listOf(
            Regex("số lượng:?\\s*(\\d+)", RegexOption.IGNORE_CASE),
            Regex("qty:?\\s*(\\d+)", RegexOption.IGNORE_CASE),
            Regex("(\\d+)\\s*(viên|gói|ống|chai|hộp|vỉ)", RegexOption.IGNORE_CASE),
            Regex("x\\s*(\\d+)\\s*(viên|gói|ống)", RegexOption.IGNORE_CASE)
        )
        return patterns.firstNotNullOfOrNull { it.find(text)?.value }
    }
    
    private fun extractDate(text: String): String? {
        val patterns = listOf(
            Regex("(\\d{1,2}[/.-]\\d{1,2}[/.-]\\d{2,4})"),
            Regex("(\\d{1,2}\\s*tháng\\s*\\d{1,2}\\s*năm\\s*\\d{2,4})", RegexOption.IGNORE_CASE)
        )
        return patterns.firstNotNullOfOrNull { it.find(text)?.value }
    }
    
    private fun extractValueAfterKeyword(text: String, keywords: List<String>): String? {
        val lower = text.lowercase()
        keywords.forEach { keyword ->
            if (lower.contains(keyword)) {
                val value = text.substringAfter(keyword, "")
                    .replace(Regex("^[:\\s]+"), "")
                    .trim()
                    .takeIf { it.isNotBlank() && it.length > 2 }
                if (value != null) return value
            }
        }
        return null
    }
    
    private fun calculateConfidence(drugLine: String, instructions: List<String>, dosage: Dosage?): Float {
        var confidence = 0.2f // base score
        val score = PrescriptionDictionary.calculateDrugNameScore(drugLine)
        
        // Drug name score
        confidence += (score / 100f).coerceIn(0f, 0.3f)
        
        // Has instructions
        if (instructions.isNotEmpty()) confidence += 0.1f
        
        // Has strength
        if (extractStrength(drugLine) != null) confidence += 0.15f
        
        // Has form
        if (PrescriptionDictionary.extractForm(drugLine) != null) confidence += 0.1f
        
        // Has structured dosage
        if (dosage != null) {
            if (dosage.unitPerDose != null && dosage.unitType != null) confidence += 0.1f
            if (dosage.timesPerDay != null) confidence += 0.05f
            if (dosage.durationDays != null) confidence += 0.05f
        }
        
        return confidence.coerceIn(0f, 1f)
    }
}
