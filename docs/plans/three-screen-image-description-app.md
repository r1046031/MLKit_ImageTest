# Three-screen image description app

Build the Home → Camera → Description flow in the existing `MLKitTest/` project
(package `be.ilonadefevere.mlkittest`, minSdk 36, targetSdk 37, Compose + Material 3).

## Architecture at a glance

- **Single activity**, Compose UI, edge-to-edge (already enabled in `MainActivity`).
- **Navigation 3**: a back stack of `NavKey` routes — `Home`, `Camera`, `Description(photoPath)` — shown by `NavDisplay`.
- **Photo hand-off**: the Camera screen saves the JPEG to the app's `cacheDir` and passes only the file path to the Description route. Passing a path (not a `Bitmap`) keeps the back stack small and saveable across configuration changes.
- **State**: a `DescriptionViewModel` exposes one `StateFlow<DescriptionUiState>` (sealed interface: `CheckingFeature`, `Downloading`, `Generating(partialText)`, `Success(text)`, `Unavailable`, `Error(message)`). The ViewModel owns the ML Kit `ImageDescriber` and closes it in `onCleared()`.
- **No Hilt**: three screens and one ViewModel do not justify dependency injection yet.

```
ui/
  navigation/   Routes.kt, AppNavigation.kt
  home/         HomeScreen.kt
  camera/       CameraScreen.kt, CameraPermission.kt
  description/  DescriptionScreen.kt, DescriptionViewModel.kt, DescriptionUiState.kt
data/
  ImageDescriptionRepository.kt   (wraps the ML Kit client)
```

## Implementation plan

1. [ ] **Add dependencies to the version catalog** — Navigation 3 (`navigation3-runtime`, `navigation3-ui`), `lifecycle-viewmodel-navigation3`, `lifecycle-viewmodel-compose`, CameraX (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-compose`), `kotlinx-serialization` plugin + runtime (for `NavKey`), and `com.google.mlkit:genai-image-description`. Reference them from `app/build.gradle.kts` via `libs.*` only. Verify current versions with the skills and Context7.
2. [ ] **Set up navigation** — define the three `@Serializable` `NavKey` routes and an `AppNavigation` composable with `rememberNavBackStack(Home)` and `NavDisplay`. Replace the template `Greeting` in `MainActivity`.
3. [ ] **Home screen** — a centered, large round camera button (`FilledIconButton` with `CircleShape`, camera icon, content description for accessibility) inside a `Scaffold`. Tapping it pushes `Camera`.
4. [ ] **Camera permission** — declare `<uses-permission android:name="android.permission.CAMERA" />` and `<uses-feature android:name="android.hardware.camera.any" />`. Request it with `rememberLauncherForActivityResult(RequestPermission())` using the three-state flow: granted → preview; rationale → explanation + retry; permanently denied → button to open app settings.
5. [ ] **Camera screen** — bind `Preview` + `ImageCapture` to the lifecycle with `ProcessCameraProvider`, show the preview with `CameraXViewfinder`, and add a capture button. On capture, write the JPEG to `cacheDir`, then replace `Camera` with `Description(photoPath)` on the back stack (so Back from Description returns to Home).
6. [ ] **ML Kit repository** — wrap `ImageDescription.getClient(...)`: `checkFeatureStatus()`, `downloadFeature(...)` when `DOWNLOADABLE`, and `runInference(...)` with streaming output. Expose these as `suspend` functions / `Flow`. Load the bitmap downscaled and rotated upright (EXIF orientation) before sending it.
7. [ ] **Description screen + ViewModel** — show the captured photo on top and the description below, rendering each `DescriptionUiState` (progress indicator, streamed text, "not supported on this device" message, error with retry). Close the describer in `onCleared()`.
8. [ ] **Edge-to-edge pass** — check all three screens use `Scaffold` padding or safe-drawing insets so buttons are never under the system bars.
9. [ ] **Update `AGENTS.md`** — record package name, SDK levels, and the repository structure (AGENTS.md says to do this once the project exists).
10. [ ] **Verify** — from `MLKitTest/`: `./gradlew assembleDebug` and `./gradlew test`. Manually test on a real Gemini Nano–supported device: permission grant/deny/permanent-deny, capture, rotation, description streaming, and the unsupported-device message on the emulator.

Each step that adds a file or makes a significant change goes through the committing skill (one approved commit per change).

## Constraints and guidance

- Follow the best practices and guidelines in `AGENTS.md`, including the `ub-quality` and `clean-code` skills.
- Skills used: `navigation-3` (steps 2, 5), `camerax` (step 5), `android-permissions-security` (step 4), `edge-to-edge` (step 8). `hilt` is not used.
- Use Context7 before step 6: the ML Kit GenAI API is beta and changes often; confirm class names, feature-status values, and the current artifact version.
- No hardcoded dependency strings in `build.gradle.kts`; everything goes through `gradle/libs.versions.toml`.
- Never commit `local.properties`, `.idea/` caches, or build output.
- The emulator usually cannot run Gemini Nano; the app must show a clear message there instead of crashing.

## Open decisions (recommended defaults assumed above)

1. **Back from Description goes to Home**, not back to the camera. *(Recommended — the flow is "take one photo, read about it".)*
2. **Stream the description** word-by-word instead of waiting for the full text. *(Recommended — feels faster and teaches `Flow`.)*
3. **No gallery picker**; camera only, as requested.
4. **Captured photos are temporary** (cache directory), not saved to the user's gallery.
