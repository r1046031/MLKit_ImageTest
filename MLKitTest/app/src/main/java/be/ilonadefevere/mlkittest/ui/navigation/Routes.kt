package be.ilonadefevere.mlkittest.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Home : NavKey

@Serializable
data object Camera : NavKey

/** Shows the photo stored at [photoPath] together with its generated description. */
@Serializable
data class Description(val photoPath: String) : NavKey
