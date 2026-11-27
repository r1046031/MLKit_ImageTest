package be.ilonadefevere.mlkittest.ui.description

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import be.ilonadefevere.mlkittest.data.BirdIdentificationRepository
import be.ilonadefevere.mlkittest.data.loadPhoto
import com.google.firebase.ai.type.APINotConfiguredException
import com.google.firebase.ai.type.InvalidAPIKeyException
import com.google.firebase.ai.type.InvalidLocationException
import com.google.firebase.ai.type.PermissionMissingException
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServiceDisabledException
import com.google.firebase.ai.type.UnsupportedUserLocationException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

private const val Tag = "DescriptionViewModel"

/**
 * Loads the photo at [photoPath] and, once the user taps Identify, asks cloud Gemini which bird it
 * shows. Nothing is uploaded before [identify] is called.
 */
class DescriptionViewModel(
    private val photoPath  : String,
    private val repository : BirdIdentificationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DescriptionUiState())
    val uiState: StateFlow<DescriptionUiState> = _uiState.asStateFlow()

    private var identifyJob: Job? = null

    init {
        viewModelScope.launch {
            try {
                val photo = loadPhoto(photoPath)
                _uiState.update { it.copy(photo = photo, status = DescriptionStatus.Ready) }
            } catch (exception: IOException) {
                Log.e(Tag, "Loading the photo failed", exception)
                setStatus(DescriptionStatus.Error(ErrorReason.PhotoUnreadable))
            }
        }
    }

    /** Sends the photo to cloud Gemini; call only after the user agreed to upload it. */
    fun identify() {
        val photo = _uiState.value.photo ?: return
        identifyJob?.cancel()
        identifyJob = viewModelScope.launch {
            try {
                setStatus(streamIdentification(photo))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(Tag, "Identifying the bird failed", exception)
                setStatus(DescriptionStatus.Error(errorReasonFor(exception)))
            }
        }
    }

    /** Shows the answer while it streams in and returns the final status. */
    private suspend fun streamIdentification(photo: Bitmap): DescriptionStatus {
        setStatus(DescriptionStatus.Identifying(partialText = ""))
        var answer = ""
        repository.identify(photo).collect { textSoFar ->
            answer = textSoFar
            setStatus(DescriptionStatus.Identifying(textSoFar))
        }
        return if (answer.isBlank()) {
            DescriptionStatus.Error(ErrorReason.EmptyResponse)
        } else {
            DescriptionStatus.Success(answer.trim())
        }
    }

    private fun setStatus(status: DescriptionStatus) {
        _uiState.update { it.copy(status = status) }
    }

    companion object {
        fun factory(photoPath: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DescriptionViewModel(
                    photoPath  = photoPath,
                    repository = BirdIdentificationRepository(),
                )
            }
        }
    }
}

/**
 * Maps a Firebase AI Logic failure to a message the user can act on. The SDK has no dedicated
 * offline exception, so a network problem shows up as an [IOException] somewhere in the cause chain.
 */
private fun errorReasonFor(exception: Throwable): ErrorReason = when {
    exception is QuotaExceededException          -> ErrorReason.QuotaExceeded
    exception is RequestTimeoutException         -> ErrorReason.NoInternet
    exception.isConfigurationProblem()           -> ErrorReason.Configuration
    exception.causes().any { it is IOException } -> ErrorReason.NoInternet
    else                                         -> ErrorReason.Unknown
}

private fun Throwable.isConfigurationProblem(): Boolean =
    this is InvalidAPIKeyException ||
        this is APINotConfiguredException ||
        this is ServiceDisabledException ||
        this is PermissionMissingException ||
        this is InvalidLocationException ||
        this is UnsupportedUserLocationException

private fun Throwable.causes(): Sequence<Throwable> = generateSequence(this) { it.cause }
