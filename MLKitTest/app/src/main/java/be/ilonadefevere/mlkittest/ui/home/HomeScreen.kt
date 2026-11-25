package be.ilonadefevere.mlkittest.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import be.ilonadefevere.mlkittest.R
import be.ilonadefevere.mlkittest.ui.theme.MLKitTestTheme

private val CameraButtonSize = 120.dp
private val CameraIconSize   = 56.dp

@Composable
fun HomeScreen(onOpenCamera: () -> Unit) {
    Scaffold { innerPadding ->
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
        HomeScreen(onOpenCamera = {})
    }
}
