package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

class VoiceAudioManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var mediaPlayer: MediaPlayer? = null
    private var mediaRecorder: MediaRecorder? = null
    private var currentRecordingFile: File? = null

    private val voicesDir: File by lazy {
        File(context.filesDir, "voices").apply { mkdirs() }
    }

    init {
        tts = try {
            TextToSpeech(context.applicationContext) { status ->
                isTtsReady = (status == TextToSpeech.SUCCESS)
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun playCustomOrTts(
        charText: String,
        word: String,
        langTag: String,
        customFilePath: String?,
        onFallbackToast: (String) -> Unit
    ) {
        stopPlayback()
        if (!customFilePath.isNullOrBlank()) {
            val file = File(customFilePath)
            if (file.exists() && file.length() > 0L) {
                try {
                    mediaPlayer = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .build()
                        )
                        setDataSource(file.absolutePath)
                        setOnCompletionListener { stopPlayback() }
                        setOnErrorListener { _, _, _ ->
                            stopPlayback()
                            speakWithTts(charText, word, langTag, onFallbackToast)
                            true
                        }
                        prepare()
                        start()
                    }
                    return
                } catch (_: Exception) {
                    stopPlayback()
                }
            }
        }
        speakWithTts(charText, word, langTag, onFallbackToast)
    }

    fun playPreview(filePath: String, onFinished: () -> Unit) {
        stopPlayback()
        val file = File(filePath)
        if (!file.exists()) {
            onFinished()
            return
        }
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    stopPlayback()
                    onFinished()
                }
                setOnErrorListener { _, _, _ ->
                    stopPlayback()
                    onFinished()
                    true
                }
                prepare()
                start()
            }
        } catch (_: Exception) {
            stopPlayback()
            onFinished()
        }
    }

    private fun speakWithTts(
        charText: String,
        word: String,
        langTag: String,
        onFallbackToast: (String) -> Unit
    ) {
        val engine = tts
        if (engine == null || !isTtsReady) {
            onFallbackToast("$charText - $word")
            return
        }
        val locale = if (langTag == "bn-BD") Locale("bn", "BD") else Locale.US
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (langTag == "bn-BD") {
                engine.setLanguage(Locale("bn", "IN"))
            }
        }
        engine.setSpeechRate(0.88f)
        val phrase = if (langTag == "bn-BD") "$charText তে $word" else "$charText for $word"
        engine.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "hatekhori_utterance")
    }

    fun stopPlayback() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun startRecording(): String? {
        stopRecording()
        val tempFile = File(voicesDir, "rec_temp_${System.currentTimeMillis()}.m4a")
        return try {
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(96000)
                setOutputFile(tempFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            currentRecordingFile = tempFile
            tempFile.absolutePath
        } catch (_: Exception) {
            tempFile.delete()
            mediaRecorder?.release()
            mediaRecorder = null
            currentRecordingFile = null
            null
        }
    }

    fun stopRecording(): String? {
        val file = currentRecordingFile
        return try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            currentRecordingFile = null
            if (file != null && file.exists() && file.length() > 0L) file.absolutePath else null
        } catch (_: Exception) {
            mediaRecorder?.release()
            mediaRecorder = null
            currentRecordingFile = null
            file?.delete()
            null
        }
    }

    suspend fun copyPickedAudioToInternal(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val destFile = File(voicesDir, "pick_temp_${System.currentTimeMillis()}.audio")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            if (destFile.exists() && destFile.length() > 0L) destFile.absolutePath else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun persistVoiceFile(charKey: String, tempPath: String): String? =
        withContext(Dispatchers.IO) {
            try {
                val src = File(tempPath)
                if (!src.exists()) return@withContext null
                val safeName = charKey.toByteArray(Charsets.UTF_8).joinToString("") { "%02x".format(it) }
                val dest = File(voicesDir, "voice_$safeName.audio")
                src.copyTo(dest, overwrite = true)
                if (src.absolutePath != dest.absolutePath && src.name.contains("_temp_")) {
                    src.delete()
                }
                dest.absolutePath
            } catch (_: Exception) {
                null
            }
        }

    fun deleteFileQuietly(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            File(path).delete()
        } catch (_: Exception) {
        }
    }

    fun release() {
        stopRecording()
        stopPlayback()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}
