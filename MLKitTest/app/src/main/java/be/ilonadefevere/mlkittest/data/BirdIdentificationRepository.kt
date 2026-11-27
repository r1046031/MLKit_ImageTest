package be.ilonadefevere.mlkittest.data

import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.runningReduce

/** Stable, free-tier Gemini Developer API model; see the Firebase AI Logic models page. */
private const val ModelName = "gemini-4-hydrogen"

private val IdentificationPrompt = """
    You are an expert ornithologist identifying a bird from a photograph.

    Look carefully at plumage, colour patterns, bill shape, leg colour, size, posture and habitat.

    If the photo shows a bird, answer in exactly this layout:
    Species: <common English name> (<scientific name>)
    Confidence: <high, medium or low>
    Why: <one or two sentences about the visual features you used>
    Similar species: <species it could be confused with, and how to tell them apart>

    If you cannot tell the exact species, do not guess one. Name the most specific group you are
    sure of instead, for example "Species: a gull (Larus), exact species unclear".

    If the photo does not show a bird, answer only: "No bird found in this photo."
""".trimIndent()

/**
 * Identifies the bird in a photo with cloud Gemini through Firebase AI Logic. Sends the photo to
 * Google's servers, so only call [identify] after the user has agreed to that.
 */
class BirdIdentificationRepository {

    // Created on first use, so the Firebase client is only set up once a photo is really sent.
    private val model: GenerativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(ModelName)
    }

    /** Emits the answer generated so far each time the model streams new text. */
    fun identify(photo: Bitmap): Flow<String> {
        val prompt = content {
            image(photo)
            text(IdentificationPrompt)
        }
        return model.generateContentStream(prompt)
            .mapNotNull { chunk -> chunk.text }
            .runningReduce { textSoFar, newText -> textSoFar + newText }
    }
}
