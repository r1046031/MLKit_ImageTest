package be.ilonadefevere.mlkittest.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileNotFoundException

private const val PhotoDirectory = "photos"

/** Longest side, in pixels, of the bitmap sent to the model; larger photos only cost memory and upload time. */
private const val MaxPhotoSide = 1024

/** A new, empty file in `cacheDir/photos/` for a camera capture or a picked image. */
fun Context.newPhotoFile(): File {
    val directory = File(cacheDir, PhotoDirectory).apply { mkdirs() }
    return File(directory, "photo_${System.currentTimeMillis()}.jpg")
}

/**
 * Copies the image behind [uri] (from the Photo Picker) into the photo cache and returns its path.
 * The picker only grants temporary read access, so a private copy keeps the photo usable later.
 */
suspend fun Context.copyToPhotoCache(uri: Uri): String = withContext(Dispatchers.IO) {
    val photoFile = newPhotoFile()
    val input     = contentResolver.openInputStream(uri) ?: throw FileNotFoundException("Cannot open $uri")
    input.use { source ->
        photoFile.outputStream().use { target -> source.copyTo(target) }
    }
    photoFile.absolutePath
}

/** Decodes [photoPath] upright (EXIF orientation applied) and downscaled for the model. */
suspend fun loadPhoto(photoPath: String): Bitmap = withContext(Dispatchers.IO) {
    val source = ImageDecoder.createSource(File(photoPath))
    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
        val longestSide = maxOf(info.size.width, info.size.height)
        decoder.setTargetSampleSize(maxOf(1, longestSide / MaxPhotoSide))
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
    }
}
