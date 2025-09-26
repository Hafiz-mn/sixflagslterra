package com.sixflags.android.map.utils

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class DownloadHelper {

    /**
     * Helper method to download a file using the provided [url] and save it to the app's
     * cache directory. If a file with passed [fileName] is already present, the download
     * is skipped and file is returned.
     */
    suspend fun fetchFileFromCache(
        context: Context,
        url: String,
        fileName: String,
    ): File {
        return withContext(Dispatchers.IO) {
            val cacheDir = context.cacheDir
            val file = File(cacheDir, fileName)

            if (file.exists()) {
                return@withContext file
            }

            val client = OkHttpClient.Builder().build()
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                throw IOException("Failed to download file located at: $url")
            }

            FileOutputStream(file).use { outputStream ->
                response.body?.byteStream()?.use { inputStream ->
                    val buffer = ByteArray(FILE_SIZE)
                    var bytesRead: Int
                    while (inputStream.read(buffer).also { bytesRead = it } != END_OF_FILE) {
                        outputStream.write(buffer, 0, bytesRead)
                    }
                    outputStream.flush()
                }
            }

            return@withContext file
        }
    }
}

private const val FILE_SIZE = 4096
private const val END_OF_FILE = -1
