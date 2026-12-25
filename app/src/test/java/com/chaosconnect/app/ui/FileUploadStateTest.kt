package com.chaosconnect.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FileUploadStateTest {
    @Test fun sanitizeUploadFileNameHandlesPathsControlCharsAndInvalidNames() {
        assertEquals("demo.txt", sanitizeUploadFileName("primary:Download/demo.txt", 123L))
        assertEquals("font.ttf", sanitizeUploadFileName("C:\\temp\\font.ttf", 123L))
        assertEquals("clean.bin", sanitizeUploadFileName("  clean\u0000\n.bin  ", 123L))
        assertEquals("upload_123", sanitizeUploadFileName("", 123L))
        assertEquals("upload_123", sanitizeUploadFileName("..", 123L))
        assertEquals("upload_123", sanitizeUploadFileName(".", 123L))
        assertEquals("upload_123", sanitizeUploadFileName(null, 123L))
    }

    @Test fun formatFileSizeFormatsBytesKiBAndMiB() {
        assertEquals("0 B", formatFileSize(0L))
        assertEquals("512 B", formatFileSize(512L))
        assertEquals("1.5 KiB", formatFileSize(1536L))
        assertEquals("2.00 MiB", formatFileSize(2L * 1024L * 1024L))
    }

    @Test fun uploadProgressAndBrowserBusyFlagsWork() {
        val idle = FileBrowserState()
        assertFalse(idle.busy)
        assertEquals(0f, idle.upload.progress, 1e-6f)

        val uploading = idle.copy(upload = FileUploadState(active = true, completed = 500L, total = 1000L))
        assertTrue(uploading.busy)
        assertEquals(0.5f, uploading.upload.progress, 1e-6f)

        val overflow = FileUploadState(active = true, completed = 2000L, total = 1000L)
        assertEquals(1f, overflow.progress, 1e-6f)
    }
}
