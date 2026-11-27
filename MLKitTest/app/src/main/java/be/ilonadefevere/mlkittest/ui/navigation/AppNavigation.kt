package be.ilonadefevere.mlkittest.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import be.ilonadefevere.mlkittest.ui.camera.CameraScreen
import be.ilonadefevere.mlkittest.ui.description.DescriptionScreen
import be.ilonadefevere.mlkittest.ui.description.DescriptionViewModel
import be.ilonadefevere.mlkittest.ui.home.HomeScreen

/** Home → Camera → Description, or Home → Description for a picked photo; Back from Description returns to Home. */
@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(Home)

    NavDisplay(
        backStack       = backStack,
        onBack          = { backStack.removeLastOrNull() },
        // The ViewModel decorator scopes each DescriptionViewModel to its own back stack entry.
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider   = entryProvider {
            entry<Home> {
                HomeScreen(
                    onOpenCamera  = dropUnlessResumed { backStack.add(Camera) },
                    onPhotoPicked = { photoPath -> backStack.add(Description(photoPath)) },
                )
            }
            entry<Camera> {
                CameraScreen(onPhotoCaptured = { photoPath -> backStack.replaceCamera(Description(photoPath)) })
            }
            entry<Description> { route ->
                DescriptionScreen(
                    viewModel = viewModel(factory = DescriptionViewModel.factory(route.photoPath)),
                )
            }
        },
    )
}

/** Swaps the Camera entry for [route], so the camera is not revisited with Back. */
private fun NavBackStack<NavKey>.replaceCamera(route: NavKey) {
    if (lastOrNull() == Camera) {
        set(lastIndex, route)
    }
}
