// app/src/main/java/com/ambuj/weathersnap/util/ImageFileManager.kt
package com.ambuj.weathersnap.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Owns all on-disk image lifecycle for WeatherSnap.
 *
 * Layout:
 *   cacheDir/snap_drafts/<draftId>/original.jpg
 *   cacheDir/snap_drafts/<draftId>/compressed.jpg
 *   filesDir/snap_reports/<draftId>_<ts>_*.jpg   (persisted on Save)
 *
 * Draft files live in cacheDir so the OS can reclaim them under storage pressure
 * without corrupting a saved report. On Save the bytes are copied into filesDir,
 * then the draft folder is deleted.
 */
@Singleton
class ImageFileManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val draftsRoot get() = File(context.cacheDir, "snap_drafts").apply { mkdirs() }
    private val reportsRoot get() = File(context.filesDir, "snap_reports").apply { mkdirs() }

    fun newDraftOriginalFile(draftId: String): File {
        val dir = File(draftsRoot, draftId).apply { mkdirs() }
        return File(dir, "original.jpg")
    }

    fun newDraftCompressedFile(draftId: String): File {
        val dir = File(draftsRoot, draftId).apply { mkdirs() }
        return File(dir, "compressed.jpg")
    }

    suspend fun compress(
        sourcePath: String,
        targetPath: String,
        quality: Int = 55,
        maxDimensionPx: Int = 1280
    ): Long = withContext(Dispatchers.IO) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(sourcePath, bounds)
        val sample = sampleSize(bounds.outWidth, bounds.outHeight, maxDimensionPx)
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val raw = BitmapFactory.decodeFile(sourcePath, opts)
            ?: throw IllegalStateException("Failed to decode $sourcePath")
        val rotated = applyExifRotation(sourcePath, raw)
        FileOutputStream(targetPath).use { fos ->
            rotated.compress(Bitmap.CompressFormat.JPEG, quality, fos)
        }
        rotated.recycle()
        File(targetPath).length() / 1024
    }

    /**
     * Copy draft image bytes into permanent storage under [reportsRoot] without
     * touching the cached originals — those are only deleted once the DB row is
     * committed (see [deleteDraftFiles]). Returns the persisted paths.
     */
    suspend fun copyDraftToReportStorage(
        draftId: String,
        draftOriginal: String,
        draftCompressed: String
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        val ts = System.currentTimeMillis()
        val savedOrig = File(reportsRoot, "${draftId}_${ts}_orig.jpg")
        val savedComp = File(reportsRoot, "${draftId}_${ts}_comp.jpg")
        File(draftOriginal).copyTo(savedOrig, overwrite = true)
        File(draftCompressed).copyTo(savedComp, overwrite = true)
        savedOrig.absolutePath to savedComp.absolutePath
    }

    fun deleteDraftFiles(draftId: String) {
        File(draftsRoot, draftId).deleteRecursively()
    }

    /**
     * Clean up any draft folders not referenced by a known live [draftId] set.
     * Called on app start to avoid leaking files from killed sessions.
     */
    suspend fun pruneOrphanDrafts(liveDraftIds: Set<String>) = withContext(Dispatchers.IO) {
        draftsRoot.listFiles()?.forEach { folder ->
            if (folder.isDirectory && folder.name !in liveDraftIds) {
                folder.deleteRecursively()
            }
        }
    }

    /**
     * Drop any report-image files that aren't referenced by a row in [reports].
     */
    suspend fun pruneOrphanReportImages(referencedPaths: Set<String>) = withContext(Dispatchers.IO) {
        reportsRoot.listFiles()?.forEach { f ->
            if (f.isFile && f.absolutePath !in referencedPaths) {
                f.delete()
            }
        }
    }

    private fun sampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sample = 1
        var w = width
        var h = height
        while (w / 2 >= maxDim || h / 2 >= maxDim) {
            w /= 2
            h /= 2
            sample *= 2
        }
        return sample
    }

    private fun applyExifRotation(path: String, bitmap: Bitmap): Bitmap {
        val exif = try { ExifInterface(path) } catch (_: Exception) { return bitmap }
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            else -> return bitmap
        }
        val out = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (out != bitmap) bitmap.recycle()
        return out
    }
}
