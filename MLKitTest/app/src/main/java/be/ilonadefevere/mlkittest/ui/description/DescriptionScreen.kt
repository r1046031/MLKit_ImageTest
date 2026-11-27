package be.ilonadefevere.mlkittest.ui.description

import android.graphics.Bitmap
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import be.ilonadefevere.mlkittest.R
import be.ilonadefevere.mlkittest.ui.theme.MLKitTestTheme

@Composable
fun DescriptionScreen(viewModel: DescriptionViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DescriptionContent(
        uiState    = uiState,
        onIdentify = viewModel::identify,
    )
}

@Composable
private fun DescriptionContent(
    uiState    : DescriptionUiState,
    onIdentify : () -> Unit,
) {
    Scaffold { innerPadding ->
        Column(
            modifier            = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            uiState.photo?.let { photo -> PhotoToIdentify(photo) }
            IdentificationSection(
                status     = uiState.status,
                onIdentify = onIdentify,
            )
        }
    }
}

@Composable
private fun PhotoToIdentify(photo: Bitmap) {
    Image(
        bitmap             = photo.asImageBitmap(),
        contentDescription = stringResource(R.string.captured_photo),
        contentScale       = ContentScale.Fit,
        modifier           = Modifier
            .fillMaxWidth()
            .aspectRatio(photo.width.toFloat() / photo.height)
            .clip(RoundedCornerShape(16.dp)),
    )
}

@Composable
private fun IdentificationSection(
    status     : DescriptionStatus,
    onIdentify : () -> Unit,
) {
    when (status) {
        DescriptionStatus.LoadingPhoto   -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        DescriptionStatus.Ready          -> IdentifyButton(onIdentify)
        is DescriptionStatus.Identifying -> IdentifyingBird(status.partialText)
        is DescriptionStatus.Success     -> IdentificationResult(status.text)
        is DescriptionStatus.Error       -> ErrorMessage(status.reason, onRetry = onIdentify)
    }
}

/** The button text says the photo goes to Google, so tapping it is the user's consent for this one photo. */
@Composable
private fun IdentifyButton(onIdentify: () -> Unit) {
    Button(
        onClick  = onIdentify,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.identify_bird))
    }
}

@Composable
private fun IdentifyingBird(partialText: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        if (partialText.isEmpty()) {
            Text(stringResource(R.string.identifying_bird))
        } else {
            AnswerText(partialText)
        }
    }
}

@Composable
private fun IdentificationResult(text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AnswerText(text)
        Text(
            text  = stringResource(R.string.identified_by_gemini),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AnswerText(text: String) {
    Text(
        text  = text,
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
private fun ErrorMessage(reason: ErrorReason, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text  = stringResource(reason.messageRes()),
            color = MaterialTheme.colorScheme.error,
        )
        // Retrying cannot help when the photo itself could not be read.
        if (reason != ErrorReason.PhotoUnreadable) {
            Button(onClick = onRetry) {
                Text(stringResource(R.string.retry))
            }
        }
    }
}

@StringRes
private fun ErrorReason.messageRes(): Int = when (this) {
    ErrorReason.PhotoUnreadable -> R.string.error_photo_unreadable
    ErrorReason.NoInternet      -> R.string.error_no_internet
    ErrorReason.Configuration   -> R.string.error_configuration
    ErrorReason.QuotaExceeded   -> R.string.error_quota_exceeded
    ErrorReason.EmptyResponse   -> R.string.error_empty_response
    ErrorReason.Unknown         -> R.string.error_unknown
}

@Preview(showBackground = true)
@Composable
private fun ReadyPreview() {
    MLKitTestTheme {
        DescriptionContent(
            uiState    = DescriptionUiState(status = DescriptionStatus.Ready),
            onIdentify = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SuccessPreview() {
    MLKitTestTheme {
        DescriptionContent(
            uiState    = DescriptionUiState(
                status = DescriptionStatus.Success(
                    """
                    Species: Eurasian Blue Tit (Cyanistes caeruleus)
                    Confidence: high
                    Why: Blue cap, yellow breast and a dark stripe through the eye.
                    Similar species: Great Tit, which is larger with a black head.
                    """.trimIndent(),
                ),
            ),
            onIdentify = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorPreview() {
    MLKitTestTheme {
        DescriptionContent(
            uiState    = DescriptionUiState(status = DescriptionStatus.Error(ErrorReason.NoInternet)),
            onIdentify = {},
        )
    }
}
