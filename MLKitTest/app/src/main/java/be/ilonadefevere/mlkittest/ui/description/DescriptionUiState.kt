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
    data class Success(val text: String) : DescriptionStatus

    /** The device cannot run Gemini Nano (for example most emulators). */
    data object Unavailable : DescriptionStatus
    data object Error       : DescriptionStatus
}
