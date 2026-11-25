package be.ilonadefevere.mlkittest.ui.camera

import android.content.Context
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import be.ilonadefevere.mlkittest.R
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private val ShutterButtonSize = 80.dp
private val ShutterIconSize   = 36.dp
private const val PhotoDirectory = "photos"

/** Live camera preview with a shutter button; reports the saved JPEG's path to [onPhotoCaptured]. */
@Composable
fun CameraScreen(onPhotoCaptured: (photoPath: String) -> Unit) {
    CameraPermissionGate {
        CameraContent(onPhotoCaptured = onPhotoCaptured)
    }
}

@Composable
private fun CameraContent(onPhotoCaptured: (photoPath: String) -> Unit) {
    val context           = LocalContext.current
    val lifecycleOwner    = LocalLifecycleOwner.current
    val coroutineScope    = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val captureFailedText = stringResource(R.string.capture_failed)
    var surfaceRequest by remember { mutableStateOf<SurfaceRequest?>(null) }
    var isCapturing    by remember { mutableStateOf(false) }

    val preview = remember {
        Preview.Builder().build().apply {
            setSurfaceProvider { request -> surfaceRequest = request }
        }
    }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    LaunchedEffect(lifecycleOwner) {
        val cameraProvider = ProcessCameraProvider.getInstance(context).await()
        val cameraSelector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
            CameraSelector.DEFAULT_BACK_CAMERA
        } else {
            CameraSelector.DEFAULT_FRONT_CAMERA
        }
        cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageCapture)
        try {
            awaitCancellation()
        } finally {
            cameraProvider.unbindAll()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        surfaceRequest?.let { request ->
            CameraXViewfinder(
                surfaceRequest = request,
                modifier       = Modifier.fillMaxSize(),
            )
        }
        ShutterButton(
            isCapturing = isCapturing,
            onClick     = {
                isCapturing = true
                coroutineScope.launch {
                    try {
                        val photo = imageCapture.takePhoto(context.newPhotoFile(), context)
                        onPhotoCaptured(photo.absolutePath)
                    } catch (exception: ImageCaptureException) {
                        snackbarHostState.showSnackbar(captureFailedText)
                    } finally {
                        isCapturing = false
                    }
                }
            },
            modifier    = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(bottom = 32.dp),
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier  = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding(),
        )
    }
}

@Composable
private fun ShutterButton(
    isCapturing : Boolean,
    onClick     : () -> Unit,
    modifier    : Modifier = Modifier,
) {
    FilledIconButton(
        onClick  = onClick,
        enabled  = !isCapturing,
        shape    = CircleShape,
        modifier = modifier.size(ShutterButtonSize),
    ) {
        if (isCapturing) {
            CircularProgressIndicator()
        } else {
            Icon(
                painter            = painterResource(R.drawable.ic_photo_camera),
                contentDescription = stringResource(R.string.take_photo),
                modifier           = Modifier.size(ShutterIconSize),
            )
        }
    }
}

private fun Context.newPhotoFile(): File {
    val directory = File(cacheDir, PhotoDirectory).apply { mkdirs() }
    return File(directory, "photo_${System.currentTimeMillis()}.jpg")
}

/** Saves a JPEG (with EXIF orientation) to [file] and suspends until CameraX has written it. */
private suspend fun ImageCapture.takePhoto(file: File, context: Context): File =
    suspendCancellableCoroutine { continuation ->
        takePicture(
            ImageCapture.OutputFileOptions.Builder(file).build(),
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    continuation.resume(file)
                }

                override fun onError(exception: ImageCaptureException) {
                    continuation.resumeWithException(exception)
                }
            },
        )
    }
