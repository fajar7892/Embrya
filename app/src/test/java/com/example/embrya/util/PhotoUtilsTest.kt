package com.example.embrya.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoUtilsTest {

    @Test
    fun isAppCacheString_matchingFileProvider_returnsTrue() {
        val uri = "content://com.example.embrya.fileprovider/photos/JPEG_123.jpg"
        val packageName = "com.example.embrya"
        assertTrue(PhotoUtils.isAppCacheString(uri, packageName))
    }

    @Test
    fun isAppCacheString_galleryUri_returnsFalse() {
        val uri = "content://com.google.android.apps.photos.contentprovider/1/1/content%3A%2F%2Fmedia%2Fexternal%2Fimages%2Fmedia%2F10"
        val packageName = "com.example.embrya"
        assertFalse(PhotoUtils.isAppCacheString(uri, packageName))
    }

    @Test
    fun isAppCacheString_nullUri_returnsFalse() {
        assertFalse(PhotoUtils.isAppCacheString(null, "com.example.embrya"))
    }
}
