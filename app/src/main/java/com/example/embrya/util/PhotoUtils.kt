package com.example.embrya.util

import android.content.Context
import android.net.Uri

object PhotoUtils {
    /**
     * Memeriksa apakah suatu URI berasal dari file provider cache aplikasi (.fileprovider).
     * Galeri (PickVisualMedia) tidak akan pernah memiliki authority fileprovider aplikasi.
     */
    fun isAppCacheUri(uriString: String?, packageName: String): Boolean {
        if (uriString == null) return false
        return try {
            val uri = Uri.parse(uriString)
            uri.authority == "$packageName.fileprovider"
        } catch (e: Exception) {
            isAppCacheString(uriString, packageName)
        }
    }

    /**
     * Versi murni string untuk pemeriksaan authority yang dapat diuji di unit test JVM (tanpa Android runtime).
     */
    fun isAppCacheString(uriString: String?, packageName: String): Boolean {
        if (uriString == null) return false
        return uriString.contains("$packageName.fileprovider")
    }

    /**
     * Helper untuk menghapus file cache milik aplikasi jika URI valid dan milik fileprovider.
     */
    fun deleteIfAppCacheFile(context: Context, uriString: String?) {
        if (uriString == null) return
        try {
            if (isAppCacheUri(uriString, context.packageName)) {
                val uri = Uri.parse(uriString)
                context.contentResolver.delete(uri, null, null)
            }
        } catch (_: Exception) {}
    }
}
