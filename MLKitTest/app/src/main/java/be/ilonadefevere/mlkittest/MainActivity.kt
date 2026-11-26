package be.ilonadefevere.mlkittest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import be.ilonadefevere.mlkittest.ui.navigation.AppNavigation
import be.ilonadefevere.mlkittest.ui.theme.MLKitTestTheme
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installAppCheck()
        enableEdgeToEdge()
        setContent {
            MLKitTestTheme {
                AppNavigation()
            }
        }
    }

    /**
     * Firebase AI Logic rejects requests without a valid App Check token. The debug provider logs a
     * secret to Logcat that must be allow-listed in the Firebase console; it is for development only,
     * and release builds need a real attestation provider such as Play Integrity.
     */
    private fun installAppCheck() {
        Firebase.appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
    }
}
