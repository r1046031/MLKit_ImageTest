package be.ilonadefevere.mlkittest.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import com.google.mlkit.genai.common.DownloadCallback
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import com.google.mlkit.genai.imagedescription.ImageDescriber
import com.google.mlkit.genai.imagedescription.ImageDescriberOptions
import com.google.mlkit.genai.imagedescription.ImageDescription
import com.google.mlkit.genai.imagedescription.ImageDescriptionRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Longest side, in pixels, of the bitmap sent to the model; larger photos only cost memory. */
private const val MaxPhotoSide = 1024

/** Whether Gemini Nano's image description feature can run on this device. */
enum class FeatureAvailability { Unavailable, Downloadable, Downloading, Available }

/**
 * Wraps the ML Kit GenAI [ImageDescriber] in coroutine-friendly calls.
 * Call [close] when done to release the on-device model.
 */
class ImageDescriptionRepository(context: Context) : AutoCloseable {

    private val describer: ImageDescriber = ImageDescription.getClient(
        ImageDescriberOptions.builder(context.applicationContext).build(),
    )

    suspend fun checkAvailability(): FeatureAvailability =
        when (describer.checkFeatureStatus().await()) {
            FeatureStatus.AVAILABLE    -> FeatureAvailability.Available
            FeatureStatus.DOWNLOADING  -> FeatureAvailability.Downloading
            FeatureStatus.DOWNLOADABLE -> FeatureAvailability.Downloadable
            else                       -> FeatureAvailability.Unavailable
        }

    /** Downloads the model and suspends until it is ready; throws [GenAiException] on failure. */
    suspend fun downloadModel(): Unit = suspendCancellableCoroutine { continuation ->
        describer.downloadFeature(object : DownloadCallback {
            override fun onDownloadStarted(bytesToDownload: Long) = Unit

            override fun onDownloadProgress(totalBytesDownloaded: Long) = Unit

            override fun onDownloadCompleted() {
                continuation.resume(Unit)
            }

            override fun onDownloadFailed(exception: GenAiException) {
                continuation.resumeWithException(exception)
            }
        })
    }

    /** Emits the description generated so far each time the model streams new text. */
    fun describe(photo: Bitmap): Flow<String> = callbackFlow {
        val request         = ImageDescriptionRequest.builder(photo).build()
        val generatedText   = StringBuilder()
        val inferenceResult = describer.runInference(request) { newText ->
            generatedText.append(newText)
            trySend(generatedText.toString())
        }
        send(inferenceResult.await().description)
        close()
        awaitClose { inferenceResult.cancel(true) }
    }

    /** Decodes [photoPath] upright (EXIF orientation applied) and downscaled for the model. */
    suspend fun loadPhoto(photoPath: String): Bitmap = withContext(Dispatchers.IO) {
        val source = ImageDecoder.createSource(File(photoPath))
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val longestSide = maxOf(info.size.width, info.size.height)
            decoder.setTargetSampleSize(maxOf(1, longestSide / MaxPhotoSide))
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    }

    override fun close() {
        describer.close()
    }
}
