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

private const val DescriptionPrompt =
    "Describe this photo in one or two short sentences for someone who cannot see it."

/**
 * Describes a photo with cloud Gemini through Firebase AI Logic. Sends the photo to Google's
 * servers, so only call [describe] after the user has agreed to that.
 */
class CloudDescriptionRepository {

    // Created on first use, so devices that run Gemini Nano never set up the cloud client.
    private val model: GenerativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(ModelName)
    }

    /** Emits the description generated so far each time the model streams new text. */
    fun describe(photo: Bitmap): Flow<String> {
        val prompt = content {
            image(photo)
            text(DescriptionPrompt)
        }
        return model.generateContentStream(prompt)
            .mapNotNull { chunk -> chunk.text }
            .runningReduce { textSoFar, newText -> textSoFar + newText }
    }
}
