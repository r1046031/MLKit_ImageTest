package be.ilonadefevere.mlkittest.ui.description

import android.graphics.Bitmap

/** Everything the Description screen renders: the photo (once decoded) and the description's progress. */
data class DescriptionUiState(
    val photo       : Bitmap?           = null,
    val description : DescriptionStatus = DescriptionStatus.CheckingFeature,
)

sealed interface DescriptionStatus {
    data object CheckingFeature : DescriptionStatus
    data object Downloading     : DescriptionStatus
    data class Generating(val partialText: String) : DescriptionStatus
    /** A full description; [fromCloud] is `true` when cloud Gemini wrote it instead of Gemini Nano. */
    data class Success(val text: String, val fromCloud: Boolean = false) : DescriptionStatus

    /** Labels from the basic on-device model, used when the device cannot run Gemini Nano. */
    data class BasicSuccess(val labels: List<String>) : DescriptionStatus

    /** The cloud request failed; the basic [labels] stay on screen so the user still has a result. */
    data class CloudError(val labels: List<String>) : DescriptionStatus

    /** The basic model recognised nothing with enough confidence. */
    data object NothingRecognised : DescriptionStatus
    data object Error             : DescriptionStatus
}
