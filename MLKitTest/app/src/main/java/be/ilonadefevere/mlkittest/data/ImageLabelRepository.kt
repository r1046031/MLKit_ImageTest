package be.ilonadefevere.mlkittest.data

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeler
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.tasks.await

/** Labels below this confidence are too unreliable to show. */
const val MinLabelConfidence = 0.6f

/** More labels than this make the description hard to read. */
const val MaxLabelCount = 5

/** One thing the labeler recognised in a photo, independent of the ML Kit types. */
data class RecognizedLabel(
    val text       : String,
    val confidence : Float,
)

/** Keeps the [MaxLabelCount] most confident labels that reach [MinLabelConfidence]. */
fun topLabels(labels: List<RecognizedLabel>): List<String> =
    labels
        .filter { it.confidence >= MinLabelConfidence }
        .sortedByDescending { it.confidence }
        .take(MaxLabelCount)
        .map { it.text }

/**
 * Wraps the bundled ML Kit Image Labeling base model, which runs on any supported Android
 * version without Gemini Nano. Call [close] when done to release the labeler.
 */
class ImageLabelRepository : AutoCloseable {

    private val labeler: ImageLabeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)

    /** Returns the most confident labels for [photo]; empty when nothing was recognised. */
    suspend fun labelPhoto(photo: Bitmap): List<String> {
        val image  = InputImage.fromBitmap(photo, 0)
        val labels = labeler.process(image).await()
        return topLabels(labels.map { RecognizedLabel(it.text, it.confidence) })
    }

    override fun close() {
        labeler.close()
    }
}
