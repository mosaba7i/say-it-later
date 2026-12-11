package com.sayitlater

import android.content.Context
import android.content.ContentValues
import android.media.*
import android.provider.MediaStore
import android.net.Uri
import java.io.File

class AudioManager(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var pausedAt: Long? = null
    private var pausedDuration: Long = 0
    var currentPath: String? = null
        private set
    var startedAt: Long = 0; private set
    fun start(): String {
        val file = File(context.filesDir, "voice_${System.currentTimeMillis()}.3gp")
        val quality = context.getSharedPreferences("say_it_later", Context.MODE_PRIVATE).getString("recording_quality", "Standard")
        recorder = if (android.os.Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
        recorder?.apply { setAudioSource(MediaRecorder.AudioSource.MIC); setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP); setAudioEncoder(if (quality == "High") MediaRecorder.AudioEncoder.AMR_WB else MediaRecorder.AudioEncoder.AMR_NB); setOutputFile(file.absolutePath); prepare(); start() }
        startedAt = System.currentTimeMillis(); pausedAt = null; pausedDuration = 0; currentPath = file.absolutePath; return file.absolutePath
    }
    fun pause() { if (pausedAt == null) { recorder?.pause(); pausedAt = System.currentTimeMillis() } }
    fun resume() { pausedAt?.let { pausedDuration += System.currentTimeMillis() - it; recorder?.resume(); pausedAt = null } }
    fun amplitude(): Int = recorder?.maxAmplitude ?: 0
    fun elapsed(): Long = (pausedAt ?: System.currentTimeMillis()) - startedAt - pausedDuration
    fun stop(): Long { recorder?.runCatching { stop(); release() }; recorder = null; val duration = elapsed(); currentPath = null; pausedAt = null; return duration }
    fun cancelRecording() {
        val path = currentPath
        recorder?.let { runCatching { it.stop() }; it.release() }
        recorder = null
        currentPath = null
        pausedAt = null
        path?.let { File(it).delete() }
    }
    fun play(path: String, onDone: () -> Unit = {}) {
        stopPlayback()
        val next = MediaPlayer()
        runCatching {
            if (path.startsWith("content://")) next.setDataSource(context, Uri.parse(path)) else next.setDataSource(path)
            next.setOnCompletionListener {
                if (player === next) player = null
                onDone()
                next.release()
            }
            next.setOnErrorListener { _, _, _ ->
                if (player === next) player = null
                onDone()
                next.release()
                true
            }
            next.prepare()
            next.start()
            player = next
        }.onFailure {
            next.release()
            onDone()
        }
    }
    fun stopPlayback() { player?.let { runCatching { if (it.isPlaying) it.stop(); it.release() } }; player = null }
    fun pausePlayback() { runCatching { if (player?.isPlaying == true) player?.pause() } }
    fun resumePlayback() { runCatching { if (player != null && player?.isPlaying == false) player?.start() } }
    fun playbackProgress(): Float = runCatching { player?.let { if (it.duration > 0) it.currentPosition.toFloat() / it.duration else 0f } ?: 0f }.getOrDefault(0f)
    fun seekPlayback(progress: Float) { runCatching { player?.let { it.seekTo((it.duration * progress.coerceIn(0f, 1f)).toInt()) } } }

    fun publish(path: String, title: String): String {
        if (android.os.Build.VERSION.SDK_INT < 29) return path
        val values = ContentValues().apply { put(MediaStore.Audio.Media.DISPLAY_NAME, "say_it_later_${System.currentTimeMillis()}.3gp"); put(MediaStore.Audio.Media.MIME_TYPE, "audio/3gpp"); put(MediaStore.Audio.Media.RELATIVE_PATH, "Music/Say It Later"); put(MediaStore.Audio.Media.IS_NOTIFICATION, 1); put(MediaStore.Audio.Media.IS_PENDING, 1) }
        val uri = context.contentResolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values) ?: return path
        context.contentResolver.openOutputStream(uri)?.use { output -> java.io.File(path).inputStream().use { it.copyTo(output) } }
        values.clear(); values.put(MediaStore.Audio.Media.IS_PENDING, 0); context.contentResolver.update(uri, values, null, null)
        java.io.File(path).delete(); return uri.toString()
    }
}
