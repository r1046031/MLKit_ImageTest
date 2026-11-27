package be.ilonadefevere.mlkittest.ui.description

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import be.ilonadefevere.mlkittest.data.BirdIdentificationRepository
import be.ilonadefevere.mlkittest.data.FeatureAvailability
import be.ilonadefevere.mlkittest.data.ImageDescriptionRepository
import be.ilonadefevere.mlkittest.data.ImageLabelRepository
import be.ilonadefevere.mlkittest.data.loadPhoto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val Tag = "DescriptionViewModel"

/**
 * Loads the photo at [photoPath] and describes it with on-device Gemini Nano, or labels it with
 * the basic ML Kit model when the device cannot run Gemini Nano. On those devices the user can
 * then ask cloud Gemini for a full description with [describeInCloud].
 */
class DescriptionViewModel(
    private val photoPath       : String,
    private val repository      : ImageDescriptionRepository,
    private val labelRepository : ImageLabelRepository,
    private val cloudRepository : BirdIdentificationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DescriptionUiState())
    val uiState: StateFlow<DescriptionUiState> = _uiState.asStateFlow()

    private var describeJob: Job? = null

    /** The basic labels, kept so a failed cloud request can fall back to them. */
    private var basicLabels: List<String> = emptyList()

    init {
        describePhoto()
    }

    fun retry() {
        describePhoto()
    }

    /** Sends the photo to cloud Gemini; call only after the user agreed to upload it. */
    fun describeInCloud() {
        val photo = _uiState.value.photo ?: return
        describeJob?.cancel()
        describeJob = viewModelScope.launch {
            try {
                setStatus(DescriptionStatus.Generating(partialText = ""))
                streamDescription(cloudRepository.identify(photo), fromCloud = true)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(Tag, "Describing the photo in the cloud failed", exception)
                setStatus(DescriptionStatus.CloudError(basicLabels))
            }
        }
    }

    private fun describePhoto() {
        describeJob?.cancel()
        describeJob = viewModelScope.launch {
            try {
                val photo = _uiState.value.photo ?: loadPhoto()
                if (prepareModel()) {
                    streamDescription(repository.describe(photo), fromCloud = false)
                } else {
                    labelPhoto(photo)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(Tag, "Describing the photo failed", exception)
                setStatus(DescriptionStatus.Error)
            }
        }
    }

    private suspend fun loadPhoto(): Bitmap {
        val photo = loadPhoto(photoPath)
        _uiState.update { it.copy(photo = photo) }
        return photo
    }

    /**
     * Returns `true` once Gemini Nano can run, downloading it first when needed;
     * `false` when the device does not support it.
     */
    private suspend fun prepareModel(): Boolean {
        setStatus(DescriptionStatus.CheckingFeature)
        when (repository.checkAvailability()) {
            FeatureAvailability.Unavailable  -> return false
            FeatureAvailability.Downloadable -> {
                setStatus(DescriptionStatus.Downloading)
                repository.downloadModel()
            }
            // An inference request waits for a download that is already running.
            FeatureAvailability.Downloading  -> setStatus(DescriptionStatus.Downloading)
            FeatureAvailability.Available    -> Unit
        }
        return true
    }

    /** Shows [textSoFar] while it streams in, then the finished description. */
    private suspend fun streamDescription(textSoFar: Flow<String>, fromCloud: Boolean) {
        var description = ""
        textSoFar.collect { text ->
            description = text
            setStatus(DescriptionStatus.Generating(text))
        }
        check(description.isNotBlank()) { "The model returned an empty description" }
        setStatus(DescriptionStatus.Success(description, fromCloud))
    }

    private suspend fun labelPhoto(photo: Bitmap) {
        setStatus(DescriptionStatus.Generating(partialText = ""))
        val labels = labelRepository.labelPhoto(photo)
        basicLabels = labels
        setStatus(
            if (labels.isEmpty()) DescriptionStatus.NothingRecognised
            else DescriptionStatus.BasicSuccess(labels),
        )
    }

    private fun setStatus(status: DescriptionStatus) {
        _uiState.update { it.copy(description = status) }
    }

    override fun onCleared() {
        repository.close()
        labelRepository.close()
    }

    companion object {
        fun factory(
            photoPath : String,
            context   : Context,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DescriptionViewModel(
                    photoPath       = photoPath,
                    repository      = ImageDescriptionRepository(context.applicationContext),
                    labelRepository = ImageLabelRepository(),
                    cloudRepository = BirdIdentificationRepository(),
                )
            }
        }
    }
}
