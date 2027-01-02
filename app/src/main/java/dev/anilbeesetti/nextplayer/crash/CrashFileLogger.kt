package dev.anilbeesetti.nextplayer.crash

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import dev.anilbeesetti.nextplayer.BuildConfig
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CrashFileLogger {
    private const val FILE_NAME = "miku-crash.txt"

    @Volatile
    private var installed = false

    fun installIfEnabled(context: Context) {
        if (installed) return
        val enabled = BuildConfig.DEBUG || BuildConfig.BUILD_TYPE == "release-with-debug-signing"
        if (!enabled) return
        installed = true

        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                writeCrashToDownloads(
                    context = appContext,
                    report = formatReport(thread = thread, throwable = throwable),
                )
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    internal fun formatReport(thread: Thread, throwable: Throwable): String {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.US).format(Date())
        return buildString {
            appendLine("Miku crash report")
            appendLine("Time: $timestamp")
            appendLine("Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine("Build type: ${BuildConfig.BUILD_TYPE}")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} (${Build.DEVICE})")
            appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("Thread: ${thread.name} (id=${thread.id})")
            appendLine()
            appendLine(throwable.stackTraceToString())
        }
    }

    private fun writeCrashToDownloads(context: Context, report: String) {
        val bytes = report.toByteArray(Charsets.UTF_8)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
            val existingUri = findExistingDownload(resolver = resolver, collection = collection)
            val targetUri = existingUri ?: resolver.insert(
                collection,
                ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, FILE_NAME)
                    put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                },
            )
            if (targetUri != null) {
                resolver.openOutputStream(targetUri, "wt")?.use { stream ->
                    stream.write(bytes)
                    stream.flush()
                    return
                }
            }
        }
        val fallbackDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
        File(fallbackDir, FILE_NAME).writeBytes(bytes)
    }

    private fun findExistingDownload(
        resolver: android.content.ContentResolver,
        collection: Uri,
    ): Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val projection = arrayOf(MediaStore.Downloads._ID)
        val selection = "${MediaStore.Downloads.DISPLAY_NAME} = ?"
        val selectionArgs = arrayOf(FILE_NAME)
        return resolver.query(collection, projection, selection, selectionArgs, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID))
                ContentUris.withAppendedId(collection, id)
            } else {
                null
            }
        }
    }
}
