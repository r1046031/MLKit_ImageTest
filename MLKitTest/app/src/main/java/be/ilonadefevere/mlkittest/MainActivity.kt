package be.ilonadefevere.mlkittest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import be.ilonadefevere.mlkittest.ui.navigation.AppNavigation
import be.ilonadefevere.mlkittest.ui.theme.MLKitTestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MLKitTestTheme {
                AppNavigation()
            }
        }
    }
}
