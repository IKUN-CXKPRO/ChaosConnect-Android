package com.chaosconnect.app.ui

import com.chaosconnect.app.protocol.RemoteEntry
import com.chaosconnect.app.protocol.RemoteStat
import java.util.Locale

data class FileUploadState(
    val active: Boolean = false,
    val fileName: String = "",
    val remotePath: String = "",
    val completed: Long = 0L,
    val total: Long = 0L,
    val message: String? = null,
    val confirmOverwrite: Boolean = false,
) {
    val progress: Float
        get() = if (total > 0L) (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
}

data class FileBrowserState(
    val path:String="/data",
    val entries:List<RemoteEntry> = emptyList(),
    val total:Int=0,
    val loading:Boolean=false,
    val loaded:Boolean=false,
    val message:String?=null,
    val selectedName:String?=null,
    val selectedStat:RemoteStat?=null,
    val upload:FileUploadState = FileUploadState(),
) {
    val hasMore get()=loaded && entries.size<total
    val busy get()=loading || upload.active
    fun child(name:String)=(if(path=="/")"" else path)+"/"+name
    val parent get()=path.substringBeforeLast('/').ifEmpty {"/"}
}

internal const val MAX_UPLOAD_BYTES: Long = 32L * 1024L * 1024L

internal fun sanitizeUploadFileName(raw: String?, fallbackMillis: Long = System.currentTimeMillis()): String {
    val candidate = raw
        ?.substringAfterLast('/')
        ?.substringAfterLast('\\')
        ?.filter { it.code >= 32 && it != '\u007f' }
        ?.trim()
        .orEmpty()
    if (candidate.isEmpty() || candidate == "." || candidate == "..") {
        return "upload_$fallbackMillis"
    }
    return candidate
}

fun formatFileSize(bytes: Long): String = when {
    bytes < 1024L -> "$bytes B"
    bytes < 1024L * 1024L -> String.format(Locale.ROOT, "%.1f KiB", bytes / 1024.0)
    else -> String.format(Locale.ROOT, "%.2f MiB", bytes / (1024.0 * 1024.0))
}
