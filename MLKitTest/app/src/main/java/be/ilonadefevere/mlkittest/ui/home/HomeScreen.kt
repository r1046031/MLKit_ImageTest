package be.ilonadefevere.mlkittest.ui.home

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import be.ilonadefevere.mlkittest.R
import be.ilonadefevere.mlkittest.data.copyToPhotoCache
import be.ilonadefevere.mlkittest.ui.theme.MLKitTestTheme
import kotlinx.coroutines.launch
import java.io.IOException

private const val Tag = "HomeScreen"

private val CameraButtonSize = 120.dp
private val CameraIconSize   = 56.dp

/** Opens the camera, or lets the user pick a photo and reports its cached path to [onPhotoPicked]. */
@Composable
fun HomeScreen(
    onOpenCamera  : () -> Unit,
    onPhotoPicked : (photoPath: String) -> Unit,
) {
    val context           = LocalContext.current
    val coroutineScope    = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val pickFailedText    = stringResource(R.string.pick_failed)

    // A null uri means the user closed the picker without choosing; there is nothing to do then.
    val photoPicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            try {
                onPhotoPicked(context.copyToPhotoCache(uri))
            } catch (exception: IOException) {
                Log.e(Tag, "Copying the picked photo failed", exception)
                snackbarHostState.showSnackbar(pickFailedText)
            }
        }
    }

    HomeContent(
        snackbarHostState = snackbarHostState,
        onOpenCamera      = onOpenCamera,
        onChooseImage     = { photoPicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
    )
}

@Composable
private fun HomeContent(
    snackbarHostState : SnackbarHostState,
    onOpenCamera      : () -> Unit,
    onChooseImage     : () -> Unit,
) {
    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Column(
            modifier            = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FilledIconButton(
                onClick  = onOpenCamera,
                shape    = CircleShape,
                modifier = Modifier.size(CameraButtonSize),
            ) {
                Icon(
                    painter            = painterResource(R.drawable.ic_photo_camera),
                    contentDescription = stringResource(R.string.open_camera),
                    modifier           = Modifier.size(CameraIconSize),
                )
            }
            OutlinedButton(onClick = onChooseImage) {
                Text(stringResource(R.string.choose_image))
            }
            Text(
                text  = stringResource(R.string.home_hint),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    MLKitTestTheme {
        HomeContent(
            snackbarHostState = remember { SnackbarHostState() },
            onOpenCamera      = {},
            onChooseImage     = {},
        )
    }
}
