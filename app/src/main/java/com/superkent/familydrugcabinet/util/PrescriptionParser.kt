package com.superkent.familydrugcabinet.util

import android.util.Log

/**
 * Parser for prescription text from OCR
 * Uses smart text block grouping to link related fields (drug name + dosage + frequency)
 */
object PrescriptionParser {
    private const val TAG = "PrescriptionParser"
    
    /**
     * Parsed prescription result
     */
    data class ParsedPrescription(
        val doctorName: String? = null,
        val clinicName: String? = null,
        val patientName: String? = null,
        val prescriptionDate: String? = null,
        val diagnosis: String? = null,
        val medications: List<ParsedMedication> = emptyList(),
        val rawText: String = "",
        val detectedLanguage: String = "unknown" // "vi", "en", "mixed"
    )
    
    /**
     * Parsed medication entry
     */
    data class ParsedMedication(
        val name: String,
        val strength: String? = null,
        val form: String? = null,
        val activeIngredient: String? = null,
        val dosage: String? = null, // e.g., "2 viên"
        val frequency: String? = null, // e.g., "ngày 3 lần"
        val timesPerDay: Int? = null,
        val duration: String? = null, // e.g., "7 ngày"
        val instructions: String? = null, // e.g., "sau ăn", "trước khi ngủ"
        val quantity: String? = null, // e.g., "30 viên"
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
     * Main parse function
     */
    fun parse(rawText: String): ParsedPrescription {
        if (rawText.isBlank()) return ParsedPrescription(rawText = rawText)
        
        val lines = rawText.lines().filter { it.isNotBlank() }
        val detectedLanguage = detectLanguage(rawText)
        
        Log.d(TAG, "Parsing ${lines.size} lines, detected language: $detectedLanguage")
        
        // Group lines into logical blocks
        val blocks = groupIntoBlocks(lines)
        
        // Extract header info (doctor, clinic, date)
        val headerInfo = extractHeaderInfo(blocks)
        
        // Extract medications
        val medications = extractMedications(blocks, lines)
        
        return ParsedPrescription(
            doctorName = headerInfo["doctor"],
            clinicName = headerInfo["clinic"],
            patientName = headerInfo["patient"],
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
    private fun extractHeaderInfo(blocks: List<TextBlock>): Map<String, String?> {
        val result = mutableMapOf<String, String?>()
        
        blocks.filter { it.blockType == BlockType.HEADER || it.blockType == BlockType.PATIENT }
            .flatMap { it.lines }
            .forEach { line ->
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
                
                // Clinic/hospital
                val clinicKeywords = listOf("phòng khám", "clinic", "bệnh viện", "hospital", "trung tâm")
                if (clinicKeywords.any { lower.contains(it) }) {
                    result["clinic"] = line.trim()
                }
                
                // Patient name
                val namePatterns = listOf("họ tên:", "họ và tên:", "patient:", "name:")
                namePatterns.forEach { pattern ->
                    if (lower.contains(pattern)) {
                        val value = line.substringAfter(pattern, "").substringBefore("\n").trim()
                        if (value.isNotBlank()) result["patient"] = value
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
    
    /**
     * Create medication from drug line and instruction lines
     */
    private fun createMedication(drugLine: String, instructions: List<String>): ParsedMedication? {
        val name = extractDrugName(drugLine) ?: return null
        
        val allText = (listOf(drugLine) + instructions).joinToString(" ")
        
        return ParsedMedication(
            name = name,
            strength = extractStrength(drugLine),
            form = PrescriptionDictionary.extractForm(allText),
            activeIngredient = PrescriptionDictionary.getIngredientFromBrand(name),
            dosage = extractDosage(allText),
            frequency = extractFrequencyText(allText),
            timesPerDay = PrescriptionDictionary.extractFrequency(allText),
            duration = extractDuration(allText),
            instructions = extractUsageInstructions(allText),
            quantity = extractQuantity(allText),
            confidence = calculateConfidence(drugLine, instructions)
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
        
        return name.trim().takeIf { it.length >= 3 && !PrescriptionDictionary.isNoise(it) }
    }
    
    private fun extractStrength(text: String): String? {
        val patterns = listOf(
            Regex("(\\d+(?:[.,]\\d+)?\\s*mg\\s*/\\s*\\d*\\s*ml)", RegexOption.IGNORE_CASE),
            Regex("(\\d+(?:[.,]\\d+)?\\s*%)", RegexOption.IGNORE_CASE),
            Regex("(\\d+(?:[.,]\\d+)?\\s*(mg|ml|g|mcg|iu))", RegexOption.IGNORE_CASE)
        )
        return patterns.firstNotNullOfOrNull { it.find(text)?.value?.uppercase()?.replace(" ", "") }
    }
    
    private fun extractDosage(text: String): String? {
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
    
    private fun calculateConfidence(drugLine: String, instructions: List<String>): Float {
        var confidence = 0f
        val score = PrescriptionDictionary.calculateDrugNameScore(drugLine)
        
        confidence += (score / 100f).coerceIn(0f, 0.5f)
        if (instructions.isNotEmpty()) confidence += 0.2f
        if (extractStrength(drugLine) != null) confidence += 0.15f
        if (PrescriptionDictionary.extractForm(drugLine) != null) confidence += 0.15f
        
        return confidence.coerceIn(0f, 1f)
    }
}
