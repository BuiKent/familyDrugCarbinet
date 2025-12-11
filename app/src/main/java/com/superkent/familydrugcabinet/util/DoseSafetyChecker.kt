package com.superkent.familydrugcabinet.util

import androidx.annotation.StringRes
import com.superkent.familydrugcabinet.R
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

    /**
     * Safety message with string resource IDs for i18n support
     */
    data class SafetyMessage(
        val type: SafetyMessageType,
        @param:StringRes val messageResId: Int,
        val messageArgs: List<Any> = emptyList(),
        @param:StringRes val detailResId: Int? = null,
        val detailArgs: List<Any> = emptyList()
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
                R.string.dose_no_monograph,
                emptyList(),
                R.string.dose_refer_packaging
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
                R.string.dose_exceeds_single,
                listOf(maxSingleDose.toInt()),
                R.string.dose_exceeds_single_detail,
                listOf(proposedDoseMg.toInt(), maxSingleDose.toInt())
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
                    R.string.dose_exceeds_daily,
                    listOf(maxDailyDose.toInt()),
                    R.string.dose_exceeds_daily_detail,
                    listOf(last24hTotal.toInt(), proposedDoseMg.toInt(), maxDailyDose.toInt())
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
                val hoursPart = hoursSinceLast.toInt()
                val minutesPart = ((hoursSinceLast * 60) % 60).toInt()
                warnings.add(SafetyMessage(
                    SafetyMessageType.INTERVAL_TOO_SHORT,
                    R.string.dose_interval_short,
                    listOf(hoursPart, minutesPart),
                    R.string.dose_interval_wait,
                    listOf(remainingHours, remainingMinutes, minInterval.toInt())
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
                R.string.dose_missing_weight,
                listOf(member.name),
                R.string.dose_update_weight
            ))
            return
        }

        val maxForWeight = monograph.childMaxMgPerKg?.let { it * weightKg }
        if (maxForWeight != null && proposedDoseMg > maxForWeight) {
            errors.add(SafetyMessage(
                SafetyMessageType.EXCEEDS_CHILD_DOSE,
                R.string.dose_exceeds_child,
                listOf(proposedDoseMg.toInt(), maxForWeight.toInt(), weightKg.toInt()),
                R.string.dose_child_limit_detail,
                listOf(monograph.childMaxMgPerKg?.toInt() ?: 0, weightKg.toInt(), maxForWeight.toInt())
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
                    R.string.dose_elderly_lower,
                    emptyList(),
                    R.string.dose_elderly_max,
                    listOf(elderlyMax.toInt())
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

