package com.superkent.familydrugcabinet.ui.model

import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.core.SafetyWarning
import com.superkent.familydrugcabinet.core.WarningType
import com.superkent.familydrugcabinet.core.DoseSafetyChecker

object UiMappers {

    fun mapToUiWarning(coreWarning: SafetyWarning): UiSafetyWarning {
        val messageResId = when (coreWarning.type) {
            WarningType.ALLERGY -> R.string.warning_allergy
            WarningType.PREGNANCY -> R.string.warning_pregnancy
            WarningType.BREASTFEEDING -> R.string.warning_breastfeeding
            WarningType.LIVER_ISSUE -> R.string.warning_liver
            WarningType.KIDNEY_ISSUE -> R.string.warning_kidney
            WarningType.CHRONIC_CONDITION -> R.string.warning_chronic_condition
            WarningType.GENERAL -> R.string.monograph_safety // Fallback
        }

        return UiSafetyWarning(
            type = coreWarning.type,
            messageResId = messageResId,
            messageArgs = coreWarning.args,
            severity = coreWarning.severity
        )
    }


    fun mapToUiDoseMessage(
        coreMessage: DoseSafetyChecker.SafetyMessage,
        isError: Boolean
    ): UiDoseSafetyMessage {
        val (resId, argsToUse) = when (coreMessage.type) {
            DoseSafetyChecker.SafetyMessageType.EXCEEDS_SINGLE_DOSE -> Pair(R.string.dose_exceeds_single, coreMessage.args)
            DoseSafetyChecker.SafetyMessageType.EXCEEDS_DAILY_DOSE -> Pair(R.string.dose_exceeds_daily, coreMessage.args)
            DoseSafetyChecker.SafetyMessageType.INTERVAL_TOO_SHORT -> Pair(R.string.dose_interval_wait, coreMessage.detailArgs)
            DoseSafetyChecker.SafetyMessageType.EXCEEDS_CHILD_DOSE -> Pair(R.string.dose_exceeds_child, coreMessage.args)
            DoseSafetyChecker.SafetyMessageType.EXCEEDS_ELDERLY_DOSE -> Pair(R.string.dose_elderly_max, coreMessage.detailArgs)
            DoseSafetyChecker.SafetyMessageType.MISSING_WEIGHT -> Pair(R.string.dose_missing_weight, coreMessage.args)
            DoseSafetyChecker.SafetyMessageType.GENERAL_WARNING -> Pair(R.string.monograph_safety, coreMessage.args) // Fallback
            DoseSafetyChecker.SafetyMessageType.NO_MONOGRAPH -> Pair(R.string.dose_no_monograph, emptyList())
        }

        return UiDoseSafetyMessage(
            type = coreMessage.type,
            messageResId = resId,
            messageArgs = argsToUse,
            isError = isError
        )
    }
    
    // Interaction Helpers
    fun getSeverityColor(severity: com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity): Long {
        return when (severity) {
            com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity.HIGH -> 0xFFEF4444 // Red
            com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity.MODERATE -> 0xFFF59E0B // Amber
            com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity.LOW -> 0xFF3B82F6 // Blue
        }
    }

    fun getSeverityTextResId(severity: com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity): Int {
        return when (severity) {
            com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity.HIGH -> R.string.severity_high
            com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity.MODERATE -> R.string.severity_moderate
            com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity.LOW -> R.string.severity_low
        }
    }
    
    fun hasHighSeverityInteraction(interactions: List<com.superkent.familydrugcabinet.data.local.entity.DrugInteractionEntity>): Boolean {
        return interactions.any { it.severity == com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity.HIGH }
    }
}
