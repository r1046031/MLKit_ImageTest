package be.ilonadefevere.mlkittest.ui.description

import android.graphics.Bitmap

/** Everything the Description screen renders: the photo (once decoded) and the identification's progress. */
data class DescriptionUiState(
    val photo  : Bitmap?           = null,
    val status : DescriptionStatus = DescriptionStatus.LoadingPhoto,
)

sealed interface DescriptionStatus {
    data object LoadingPhoto : DescriptionStatus

    /** The photo is shown and waits for the user to agree to send it to Google. */
    data object Ready : DescriptionStatus
    data class Identifying(val partialText: String) : DescriptionStatus
    data class Success(val text: String) : DescriptionStatus
    data class Error(val reason: ErrorReason) : DescriptionStatus
}

enum class ErrorReason {
    /** The photo file could not be read. */
    PhotoUnreadable,
    NoInternet,

    /** Firebase is set up wrongly: API key, AI Logic not enabled, App Check, or region. */
    Configuration,
    QuotaExceeded,
    EmptyResponse,
    Unknown,
}
