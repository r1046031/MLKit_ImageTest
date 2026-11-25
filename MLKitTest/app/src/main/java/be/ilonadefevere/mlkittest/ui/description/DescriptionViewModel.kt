package be.ilonadefevere.mlkittest.ui.description

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import be.ilonadefevere.mlkittest.data.FeatureAvailability
import be.ilonadefevere.mlkittest.data.ImageDescriptionRepository
import be.ilonadefevere.mlkittest.data.ImageLabelRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val Tag = "DescriptionViewModel"

/**
 * Loads the photo at [photoPath] and describes it with on-device Gemini Nano, or labels it with
 * the basic ML Kit model when the device cannot run Gemini Nano.
 */
class DescriptionViewModel(
    private val photoPath       : String,
    private val repository      : ImageDescriptionRepository,
    private val labelRepository : ImageLabelRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DescriptionUiState())
    val uiState: StateFlow<DescriptionUiState> = _uiState.asStateFlow()

    private var describeJob: Job? = null

    init {
        describePhoto()
    }

    fun retry() {
        describePhoto()
    }

    private fun describePhoto() {
        describeJob?.cancel()
        describeJob = viewModelScope.launch {
            try {
                val photo = _uiState.value.photo ?: loadPhoto()
                if (prepareModel()) {
                    generateDescription(photo)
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
        val photo = repository.loadPhoto(photoPath)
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

    private suspend fun generateDescription(photo: Bitmap) {
        var description = ""
        repository.describe(photo).collect { textSoFar ->
            description = textSoFar
            setStatus(DescriptionStatus.Generating(textSoFar))
        }
        setStatus(DescriptionStatus.Success(description))
    }

    private suspend fun labelPhoto(photo: Bitmap) {
        setStatus(DescriptionStatus.Generating(partialText = ""))
        val labels = labelRepository.labelPhoto(photo)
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
                )
            }
        }
    }
}
