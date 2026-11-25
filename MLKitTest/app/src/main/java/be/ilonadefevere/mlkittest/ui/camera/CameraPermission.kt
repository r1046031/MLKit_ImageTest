package be.ilonadefevere.mlkittest.ui.camera

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import be.ilonadefevere.mlkittest.R

private const val CameraPermission = Manifest.permission.CAMERA

private enum class CameraPermissionStatus { Granted, NotGranted, PermanentlyDenied }

/**
 * Shows [content] only while the `CAMERA` permission is granted.
 *
 * Otherwise it requests the permission (once automatically, then from a button) and, after a
 * permanent denial, offers a shortcut to the app's system settings.
 */
@Composable
fun CameraPermissionGate(content: @Composable () -> Unit) {
    val activity = checkNotNull(LocalActivity.current) { "CameraPermissionGate needs an Activity" }
    var hasRequested  by rememberSaveable { mutableStateOf(false) }
    var hasBeenDenied by rememberSaveable { mutableStateOf(false) }
    var status        by remember { mutableStateOf(activity.cameraPermissionStatus(hasBeenDenied)) }

    val launcher = rememberLauncherForActivityResult(RequestPermission()) { isGranted ->
        hasBeenDenied = !isGranted
        status        = activity.cameraPermissionStatus(hasBeenDenied)
    }

    // Re-check on every resume: the user may have changed the permission in Settings.
    LifecycleResumeEffect(Unit) {
        status = activity.cameraPermissionStatus(hasBeenDenied)
        onPauseOrDispose { }
    }

    LaunchedEffect(Unit) {
        val shouldAskDirectly = status == CameraPermissionStatus.NotGranted &&
            !activity.shouldShowRequestPermissionRationale(CameraPermission)
        if (shouldAskDirectly && !hasRequested) {
            hasRequested = true
            launcher.launch(CameraPermission)
        }
    }

    when (status) {
        CameraPermissionStatus.Granted           -> content()
        CameraPermissionStatus.NotGranted        -> PermissionMessage(
            message     = stringResource(R.string.camera_permission_rationale),
            actionLabel = stringResource(R.string.grant_camera_permission),
            onAction    = { launcher.launch(CameraPermission) },
        )
        CameraPermissionStatus.PermanentlyDenied -> PermissionMessage(
            message     = stringResource(R.string.camera_permission_denied),
            actionLabel = stringResource(R.string.open_settings),
            onAction    = { activity.openAppSettings() },
        )
    }
}

/**
 * Derives the status from the system on every call instead of caching it.
 * Without a rationale after a denial, the system will not show its dialog again.
 */
private fun Activity.cameraPermissionStatus(hasBeenDenied: Boolean): CameraPermissionStatus {
    val isGranted = ContextCompat.checkSelfPermission(this, CameraPermission) ==
        PackageManager.PERMISSION_GRANTED
    return when {
        isGranted                                              -> CameraPermissionStatus.Granted
        shouldShowRequestPermissionRationale(CameraPermission) -> CameraPermissionStatus.NotGranted
        hasBeenDenied                                          -> CameraPermissionStatus.PermanentlyDenied
        else                                                   -> CameraPermissionStatus.NotGranted
    }
}

private fun Activity.openAppSettings() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
    }
    startActivity(intent)
}

@Composable
private fun PermissionMessage(
    message     : String,
    actionLabel : String,
    onAction    : () -> Unit,
) {
    Scaffold { innerPadding ->
        Column(
            modifier            = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = message, textAlign = TextAlign.Center)
            Button(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}
