package com.superkent.familydrugcabinet.core

import com.superkent.familydrugcabinet.domain.model.DrugMonograph
import com.superkent.familydrugcabinet.domain.model.Member
import com.superkent.familydrugcabinet.domain.model.UsageLog
import kotlinx.datetime.*
import kotlin.math.abs

object DoseSafetyChecker {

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
        val args: List<String> = emptyList(),
        val detailArgs: List<String> = emptyList()
    )

    enum class SafetyMessageType {
        EXCEEDS_SINGLE_DOSE,
        EXCEEDS_DAILY_DOSE,
        INTERVAL_TOO_SHORT,
        EXCEEDS_CHILD_DOSE,
        EXCEEDS_ELDERLY_DOSE,
        MISSING_WEIGHT,
        GENERAL_WARNING,
        NO_MONOGRAPH
    }

    fun checkDoseSafety(
        member: Member?,
        monograph: DrugMonograph?,
        proposedDoseMg: Float,
        recentLogs: List<UsageLog>
    ): SafetyCheckResult {
        /* Hiding medical logic for rebranding
        val warnings = mutableListOf<SafetyMessage>()
        val errors = mutableListOf<SafetyMessage>()

        if (monograph == null) {
            warnings.add(SafetyMessage(SafetyMessageType.NO_MONOGRAPH))
            return SafetyCheckResult(true, warnings, errors)
        }

        val isChild = member?.let { isChildMember(it) } ?: false
        val isElderly = member?.let { isElderlyMember(it) } ?: false

        checkSingleDoseLimit(monograph, proposedDoseMg, isChild, member, errors, warnings)
        checkDailyDoseLimit(monograph, proposedDoseMg, recentLogs, isChild, isElderly, member, errors)
        checkMinimumInterval(monograph, recentLogs, warnings)

        if (member != null && isChild) {
            checkChildWeightBasedDose(monograph, proposedDoseMg, member, errors, warnings)
        }

        if (isElderly) {
            checkElderlyDose(monograph, proposedDoseMg, recentLogs, warnings)
        }

        return SafetyCheckResult(
            isAllowed = errors.isEmpty(),
            warnings = warnings,
            errors = errors
        )
        */
        return SafetyCheckResult(isAllowed = true, warnings = emptyList(), errors = emptyList())
    }

    private fun checkSingleDoseLimit(
        monograph: DrugMonograph,
        proposedDoseMg: Float,
        isChild: Boolean,
        member: Member?,
        errors: MutableList<SafetyMessage>,
        warnings: MutableList<SafetyMessage>
    ) {
        val maxSingleDose = if (isChild && member?.weightKg != null && monograph.childMaxMgPerKg != null) {
            monograph.childMaxMgPerKg * member.weightKg
        } else {
            monograph.maxSingleDoseMg
        }

        if (maxSingleDose != null && proposedDoseMg > maxSingleDose) {
            errors.add(SafetyMessage(
                SafetyMessageType.EXCEEDS_SINGLE_DOSE,
                args = listOf(maxSingleDose.toInt().toString()),
                detailArgs = listOf(proposedDoseMg.toInt().toString(), maxSingleDose.toInt().toString())
            ))
        }
    }

    private fun checkDailyDoseLimit(
        monograph: DrugMonograph,
        proposedDoseMg: Float,
        recentLogs: List<UsageLog>,
        isChild: Boolean,
        isElderly: Boolean,
        member: Member?,
        errors: MutableList<SafetyMessage>
    ) {
        val last24hTotal = recentLogs
            .filter { isWithin24Hours(it.at) }
            .sumOf { abs(it.amount?.toDouble() ?: 0.0) }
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
                    args = listOf(maxDailyDose.toInt().toString()),
                    detailArgs = listOf(last24hTotal.toInt().toString(), proposedDoseMg.toInt().toString(), maxDailyDose.toInt().toString())
                ))
            }
        }
    }

    private fun checkMinimumInterval(
        monograph: DrugMonograph,
        recentLogs: List<UsageLog>,
        warnings: MutableList<SafetyMessage>
    ) {
        val minInterval = monograph.minIntervalHours ?: return

        val lastDose = recentLogs.maxByOrNull { it.at }
        if (lastDose != null) {
            val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            // Calculate hours difference
            val diffInMinutes = (now.toInstant(TimeZone.UTC) - lastDose.at.toInstant(TimeZone.UTC)).inWholeMinutes
            val hoursSinceLast = diffInMinutes / 60.0f

            if (hoursSinceLast < minInterval) {
                val remainingMinutesTotal = ((minInterval - hoursSinceLast) * 60).toInt()
                val remainingHours = remainingMinutesTotal / 60
                val remainingMinutes = remainingMinutesTotal % 60
                
                val hoursPart = hoursSinceLast.toInt()
                val minutesPart = (diffInMinutes % 60).toInt()
                
                warnings.add(SafetyMessage(
                    SafetyMessageType.INTERVAL_TOO_SHORT,
                    args = listOf(hoursPart.toString(), minutesPart.toString()),
                    detailArgs = listOf(remainingHours.toString(), remainingMinutes.toString(), minInterval.toInt().toString())
                ))
            }
        }
    }

    private fun checkChildWeightBasedDose(
        monograph: DrugMonograph,
        proposedDoseMg: Float,
        member: Member,
        errors: MutableList<SafetyMessage>,
        warnings: MutableList<SafetyMessage>
    ) {
        val weightKg = member.weightKg
        if (weightKg == null) {
            warnings.add(SafetyMessage(
                SafetyMessageType.MISSING_WEIGHT,
                args = listOf(member.name)
            ))
            return
        }

        val maxForWeight = monograph.childMaxMgPerKg?.let { it * weightKg }
        if (maxForWeight != null && proposedDoseMg > maxForWeight) {
            val maxMgPerKg = monograph.childMaxMgPerKg ?: 0f
            errors.add(SafetyMessage(
                SafetyMessageType.EXCEEDS_CHILD_DOSE,
                args = listOf(proposedDoseMg.toInt().toString(), maxForWeight.toInt().toString(), weightKg.toInt().toString()),
                detailArgs = listOf(maxMgPerKg.toInt().toString(), weightKg.toInt().toString(), maxForWeight.toInt().toString())
            ))
        }
    }

    private fun checkElderlyDose(
        monograph: DrugMonograph,
        proposedDoseMg: Float,
        recentLogs: List<UsageLog>,
        warnings: MutableList<SafetyMessage>
    ) {
        val elderlyMax = monograph.elderlyMaxDailyMg ?: return
        val regularMax = monograph.maxDailyDoseMg ?: return

        if (elderlyMax < regularMax) {
            val last24hTotal = recentLogs
                .filter { isWithin24Hours(it.at) }
                .sumOf { abs(it.amount?.toDouble() ?: 0.0) }
                .toFloat()

            val totalAfterDose = last24hTotal + proposedDoseMg
            if (totalAfterDose > elderlyMax * 0.8f) {
                warnings.add(SafetyMessage(
                    SafetyMessageType.EXCEEDS_ELDERLY_DOSE,
                    detailArgs = listOf(elderlyMax.toInt().toString())
                ))
            }
        }
    }

    private fun isChildMember(member: Member): Boolean {
        val yearOfBirth = member.yearOfBirth ?: return false
        val currentYear = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).year
        return (currentYear - yearOfBirth) < 12
    }

    private fun isElderlyMember(member: Member): Boolean {
        val yearOfBirth = member.yearOfBirth ?: return false
        val currentYear = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).year
        return (currentYear - yearOfBirth) >= 65
    }

    private fun isWithin24Hours(dateTime: LocalDateTime): Boolean {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val diffInHours = (now.toInstant(TimeZone.UTC) - dateTime.toInstant(TimeZone.UTC)).inWholeHours
        return diffInHours < 24
    }
}
