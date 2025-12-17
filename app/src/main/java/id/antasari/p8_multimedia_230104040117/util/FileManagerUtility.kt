package id.antasari.p8_multimedia_230104040117.util

import android.content.Context
import android.media.MediaMetadataRetriever
import java.io.File
import kotlin.math.roundToInt

data class AudioFileData(
    val file: File,
    val durationMs: Long,
    val sizeText: String
)

object FileManagerUtility {

    // 1. Ambil AUDIO saja (Harus .mp4 DAN namanya "audio_...")
    fun getAllAudioFiles(context: Context): List<File> {
        return context.filesDir.listFiles()
            ?.filter {
                it.extension == "mp4" && it.name.startsWith("audio_")
            }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    // 2. Ambil VIDEO saja (Harus .mp4 DAN namanya "video_...")
    // INI YANG KITA PERBAIKI BIAR AUDIO GAK NYASAR KE SINI
    fun getAllVideoFiles(context: Context): List<File> {
        return context.filesDir.listFiles()
            ?.filter {
                it.extension == "mp4" && it.name.startsWith("video_")
            }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    // Hitung durasi
    fun getAudioDuration(context: Context, file: File): Long {
        return try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(file.absolutePath)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            retriever.release()
            duration?.toLong() ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    // Format ukuran file
    fun formatFileSize(bytes: Long): String {
        val kb = bytes / 1024f
        return if (kb > 1024) "${(kb / 1024).roundToInt()} MB" else "${kb.roundToInt()} KB"
    }

    // Format durasi
    fun formatDuration(ms: Long): String {
        val sec = (ms / 1000)
        val min = sec / 60
        val s = sec % 60
        return "%02d:%02d".format(min, s)
    }

    // Hapus file
    fun deleteFile(file: File): Boolean {
        return file.delete()
    }
}