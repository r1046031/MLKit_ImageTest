package be.ilonadefevere.mlkittest.ui.description

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
        uiState = uiState,
        onRetry = viewModel::retry,
    )
}

@Composable
private fun DescriptionContent(
    uiState : DescriptionUiState,
    onRetry : () -> Unit,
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
            uiState.photo?.let { photo -> CapturedPhoto(photo) }
            DescriptionSection(
                status  = uiState.description,
                onRetry = onRetry,
            )
        }
    }
}

@Composable
private fun CapturedPhoto(photo: Bitmap) {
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
private fun DescriptionSection(
    status  : DescriptionStatus,
    onRetry : () -> Unit,
) {
    when (status) {
        DescriptionStatus.CheckingFeature   -> ProgressMessage(stringResource(R.string.checking_feature))
        DescriptionStatus.Downloading       -> ProgressMessage(stringResource(R.string.downloading_model))
        is DescriptionStatus.Generating     -> GeneratingDescription(status.partialText)
        is DescriptionStatus.Success        -> DescriptionText(status.text)
        is DescriptionStatus.BasicSuccess   -> BasicDescription(status.labels)
        is DescriptionStatus.CloudError     -> BasicDescription(status.labels)
        DescriptionStatus.NothingRecognised -> BasicNote(stringResource(R.string.nothing_recognised))
        DescriptionStatus.Error             -> ErrorMessage(onRetry)
    }
}

@Composable
private fun BasicDescription(labels: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DescriptionText(
            stringResource(R.string.basic_description, labels.joinToString { it.lowercase() }),
        )
        BasicNote(stringResource(R.string.basic_description_note))
    }
}

@Composable
private fun BasicNote(text: String) {
    Text(
        text  = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ProgressMessage(message: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(24.dp))
        Text(message)
    }
}

@Composable
private fun GeneratingDescription(partialText: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        if (partialText.isEmpty()) {
            Text(stringResource(R.string.generating_description))
        } else {
            DescriptionText(partialText)
        }
    }
}

@Composable
private fun DescriptionText(text: String) {
    Text(
        text  = text,
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
private fun ErrorMessage(onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.description_error))
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DescriptionContentPreview() {
    MLKitTestTheme {
        DescriptionContent(
            uiState = DescriptionUiState(
                description = DescriptionStatus.Success("A cup of coffee on a wooden table."),
            ),
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BasicDescriptionPreview() {
    MLKitTestTheme {
        DescriptionContent(
            uiState = DescriptionUiState(
                description = DescriptionStatus.BasicSuccess(listOf("Cup", "Table", "Food")),
            ),
            onRetry = {},
        )
    }
}
