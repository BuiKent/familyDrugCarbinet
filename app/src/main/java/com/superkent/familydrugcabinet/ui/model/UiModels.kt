package com.superkent.familydrugcabinet.ui.model

import androidx.annotation.StringRes
import com.superkent.familydrugcabinet.core.WarningSeverity
import com.superkent.familydrugcabinet.core.WarningType
import com.superkent.familydrugcabinet.core.DoseSafetyChecker

/**
 * UI representation of a Safety Warning (Allergy, Contraindication)
 */
data class UiSafetyWarning(
    val type: WarningType,
    @StringRes val messageResId: Int,
    val messageArgs: List<String> = emptyList(),
    val severity: WarningSeverity
)

/**
 * UI representation of a Dose Safety Message (Error/Warning)
 */
data class UiDoseSafetyMessage(
    val type: DoseSafetyChecker.SafetyMessageType,
    @StringRes val messageResId: Int,
    val messageArgs: List<String> = emptyList(),
    val isError: Boolean = false
)

/**
 * UI representation of a Safety Check Result for Doses
 */
data class UiSafetyCheckResult(
    val isAllowed: Boolean,
    val warnings: List<UiDoseSafetyMessage>,
    val errors: List<UiDoseSafetyMessage>
) {
    val hasErrors: Boolean get() = errors.isNotEmpty()
    val hasWarnings: Boolean get() = warnings.isNotEmpty()
}
