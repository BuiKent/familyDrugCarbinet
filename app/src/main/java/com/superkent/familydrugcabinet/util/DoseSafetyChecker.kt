package com.superkent.familydrugcabinet.util

import com.superkent.familydrugcabinet.data.local.entity.DrugMonographEntity
import com.superkent.familydrugcabinet.data.local.entity.MemberEntity
import com.superkent.familydrugcabinet.data.local.entity.UsageLogEntity
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

/**
 * Dose Safety Checker - Rule-based safety validation for medication usage
 * 
 * Checks:
 * 1. Single dose limit (max mg per dose)
 * 2. Daily cumulative dose (max mg per 24 hours)
 * 3. Minimum interval between doses
 * 4. Weight-based dosing for children (mg/kg)
 * 5. Elderly dose reduction
 * 
 * Data sources: MIMS Vietnam, Vietnamese National Drug Formulary
 */
object DoseSafetyChecker {

    /**
     * Safety check result containing warnings and errors
     */
    data class SafetyCheckResult(
        val isAllowed: Boolean,
        val warnings: List<SafetyMessage>,
        val errors: List<SafetyMessage>
    ) {
        val hasErrors: Boolean get() = errors.isNotEmpty()
        val hasWarnings: Boolean get() = warnings.isNotEmpty()
    }

    data class SafetyMessage(
        val type: SafetyMessageType,
        val message: String,
        val details: String? = null
    )

    enum class SafetyMessageType {
        EXCEEDS_SINGLE_DOSE,
        EXCEEDS_DAILY_DOSE,
        INTERVAL_TOO_SHORT,
        EXCEEDS_CHILD_DOSE,
        EXCEEDS_ELDERLY_DOSE,
        MISSING_WEIGHT,
        GENERAL_WARNING
    }

    /**
     * Check if a proposed dose is safe for the given member
     * 
     * @param member The family member taking the dose (nullable for anonymous usage)
     * @param monograph The drug monograph with dosage limits
     * @param proposedDoseMg The proposed dose in mg
     * @param recentLogs Recent usage logs for this medicine (last 24h)
     * @return SafetyCheckResult with warnings and/or errors
     */
    fun checkDoseSafety(
        member: MemberEntity?,
        monograph: DrugMonographEntity?,
        proposedDoseMg: Float,
        recentLogs: List<UsageLogEntity>
    ): SafetyCheckResult {
        val warnings = mutableListOf<SafetyMessage>()
        val errors = mutableListOf<SafetyMessage>()

        if (monograph == null) {
            // No monograph data - allow but warn
            warnings.add(SafetyMessage(
                SafetyMessageType.GENERAL_WARNING,
                "Không có thông tin liều lượng cho thuốc này",
                "Vui lòng tham khảo hướng dẫn sử dụng trên bao bì"
            ))
            return SafetyCheckResult(true, warnings, errors)
        }

        val isChild = member?.let { isChildMember(it) } ?: false
        val isElderly = member?.let { isElderlyMember(it) } ?: false

        // Check 1: Single dose limit
        checkSingleDoseLimit(monograph, proposedDoseMg, isChild, member, errors, warnings)

        // Check 2: Daily cumulative dose
        checkDailyDoseLimit(monograph, proposedDoseMg, recentLogs, isChild, isElderly, member, errors)

        // Check 3: Minimum interval
        checkMinimumInterval(monograph, recentLogs, warnings)

        // Check 4: Weight-based for children
        if (isChild) {
            checkChildWeightBasedDose(monograph, proposedDoseMg, member!!, errors, warnings)
        }

        // Check 5: Elderly dose reduction
        if (isElderly) {
            checkElderlyDose(monograph, proposedDoseMg, recentLogs, warnings)
        }

        return SafetyCheckResult(
            isAllowed = errors.isEmpty(),
            warnings = warnings,
            errors = errors
        )
    }

    private fun checkSingleDoseLimit(
        monograph: DrugMonographEntity,
        proposedDoseMg: Float,
        isChild: Boolean,
        member: MemberEntity?,
        errors: MutableList<SafetyMessage>,
        warnings: MutableList<SafetyMessage>
    ) {
        val maxSingleDose = if (isChild && member?.weightKg != null && monograph.childMaxMgPerKg != null) {
            // Use weight-based max for children
            monograph.childMaxMgPerKg * member.weightKg
        } else {
            monograph.maxSingleDoseMg
        }

        if (maxSingleDose != null && proposedDoseMg > maxSingleDose) {
            errors.add(SafetyMessage(
                SafetyMessageType.EXCEEDS_SINGLE_DOSE,
                "Vượt quá liều tối đa ${maxSingleDose.toInt()}mg/lần",
                "Liều đề xuất: ${proposedDoseMg.toInt()}mg. Giới hạn: ${maxSingleDose.toInt()}mg"
            ))
        }
    }

    private fun checkDailyDoseLimit(
        monograph: DrugMonographEntity,
        proposedDoseMg: Float,
        recentLogs: List<UsageLogEntity>,
        isChild: Boolean,
        isElderly: Boolean,
        member: MemberEntity?,
        errors: MutableList<SafetyMessage>
    ) {
        val last24hTotal = recentLogs
            .filter { isWithin24Hours(it.at) }
            .sumOf { kotlin.math.abs(it.amount?.toDouble() ?: 0.0) }
            .toFloat()

        val maxDailyDose = when {
            isChild && member?.weightKg != null && monograph.childMaxDailyMgPerKg != null -> {
                monograph.childMaxDailyMgPerKg * member.weightKg
            }
            isElderly && monograph.elderlyMaxDailyMg != null -> {
                monograph.elderlyMaxDailyMg
            }
            else -> monograph.maxDailyDoseMg
        }

        if (maxDailyDose != null) {
            val totalAfterDose = last24hTotal + proposedDoseMg
            if (totalAfterDose > maxDailyDose) {
                errors.add(SafetyMessage(
                    SafetyMessageType.EXCEEDS_DAILY_DOSE,
                    "Tổng liều 24h sẽ vượt ${maxDailyDose.toInt()}mg",
                    "Đã dùng: ${last24hTotal.toInt()}mg. Đề xuất thêm: ${proposedDoseMg.toInt()}mg. Giới hạn: ${maxDailyDose.toInt()}mg"
                ))
            }
        }
    }

    private fun checkMinimumInterval(
        monograph: DrugMonographEntity,
        recentLogs: List<UsageLogEntity>,
        warnings: MutableList<SafetyMessage>
    ) {
        val minInterval = monograph.minIntervalHours ?: return

        val lastDose = recentLogs.maxByOrNull { it.at }
        if (lastDose != null) {
            val hoursSinceLast = ChronoUnit.MINUTES.between(lastDose.at, LocalDateTime.now()) / 60.0f
            if (hoursSinceLast < minInterval) {
                val remainingHours = (minInterval - hoursSinceLast).toInt()
                val remainingMinutes = ((minInterval - hoursSinceLast) * 60 % 60).toInt()
                warnings.add(SafetyMessage(
                    SafetyMessageType.INTERVAL_TOO_SHORT,
                    "Mới uống cách đây ${hoursSinceLast.toInt()}h${((hoursSinceLast * 60) % 60).toInt()}p",
                    "Nên đợi thêm ${remainingHours}h${remainingMinutes}p nữa (khoảng cách tối thiểu: ${minInterval.toInt()}h)"
                ))
            }
        }
    }

    private fun checkChildWeightBasedDose(
        monograph: DrugMonographEntity,
        proposedDoseMg: Float,
        member: MemberEntity,
        errors: MutableList<SafetyMessage>,
        warnings: MutableList<SafetyMessage>
    ) {
        val weightKg = member.weightKg
        if (weightKg == null) {
            warnings.add(SafetyMessage(
                SafetyMessageType.MISSING_WEIGHT,
                "Chưa có thông tin cân nặng của ${member.name}",
                "Vui lòng cập nhật cân nặng trong hồ sơ thành viên để tính liều chính xác"
            ))
            return
        }

        val maxForWeight = monograph.childMaxMgPerKg?.let { it * weightKg }
        if (maxForWeight != null && proposedDoseMg > maxForWeight) {
            errors.add(SafetyMessage(
                SafetyMessageType.EXCEEDS_CHILD_DOSE,
                "Liều ${proposedDoseMg.toInt()}mg vượt quá ${maxForWeight.toInt()}mg cho trẻ ${weightKg.toInt()}kg",
                "Liều tối đa cho trẻ: ${monograph.childMaxMgPerKg?.toInt()}mg/kg × ${weightKg.toInt()}kg = ${maxForWeight.toInt()}mg"
            ))
        }
    }

    private fun checkElderlyDose(
        monograph: DrugMonographEntity,
        proposedDoseMg: Float,
        recentLogs: List<UsageLogEntity>,
        warnings: MutableList<SafetyMessage>
    ) {
        val elderlyMax = monograph.elderlyMaxDailyMg ?: return
        val regularMax = monograph.maxDailyDoseMg ?: return

        if (elderlyMax < regularMax) {
            val last24hTotal = recentLogs
                .filter { isWithin24Hours(it.at) }
                .sumOf { kotlin.math.abs(it.amount?.toDouble() ?: 0.0) }
                .toFloat()

            val totalAfterDose = last24hTotal + proposedDoseMg
            if (totalAfterDose > elderlyMax * 0.8f) {
                warnings.add(SafetyMessage(
                    SafetyMessageType.EXCEEDS_ELDERLY_DOSE,
                    "Người cao tuổi nên dùng liều thấp hơn",
                    "Liều tối đa khuyến cáo cho người cao tuổi: ${elderlyMax.toInt()}mg/ngày"
                ))
            }
        }
    }

    // Helper functions
    private fun isChildMember(member: MemberEntity): Boolean {
        val yearOfBirth = member.yearOfBirth ?: return false
        val currentYear = java.time.Year.now().value
        return (currentYear - yearOfBirth) < 12
    }

    private fun isElderlyMember(member: MemberEntity): Boolean {
        val yearOfBirth = member.yearOfBirth ?: return false
        val currentYear = java.time.Year.now().value
        return (currentYear - yearOfBirth) >= 65
    }

    private fun isWithin24Hours(dateTime: LocalDateTime): Boolean {
        return ChronoUnit.HOURS.between(dateTime, LocalDateTime.now()) < 24
    }
}
