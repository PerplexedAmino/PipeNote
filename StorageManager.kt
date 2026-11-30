package com.pyrizedsoftware.pipenotesx

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.time.Instant

class StorageManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("pipenote_studio_prefs", Context.MODE_PRIVATE)
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var activeRecordingFile: File? = null
    private var activePlaybackFile: File? = null

    companion object {
        private const val KEY_NOTES_JSON = "pipenote_notes"
        private const val KEY_PREFS_JSON = "pipenote_preferences"
    }

    fun createWelcomeNote(): NoteItem {
        return NoteItem(
            id = "n_${System.currentTimeMillis()}",
            title = "Welcome to PipeNote Studio",
            body = "**Created by Pyrized Software**\n" +
                "**One Man Studio History** - Pyrized Software is founded by Indie Developer PerplexedAmino (Mattheus Francis Creencia) in the year of 2026. It's a studio that provides free and open source software for Android users.\n" +
                "**History** - He's a Filipino Teenager Born in 2013, He Is a MNNHS Student That Is a Kotlin Intermediate Coder, Website Making Expert, Professional UI / UX Designer and Electronics Addict.",
            tag = "Software Credits",
            titleIcon = "ph-android-logo",
            pinned = false,
            pinLock = null,
            themeKey = CanvasTheme.DEFAULT.key,
            fontFamilyKey = NoteFontStyle.SANS.cssClass,
            checklist = listOf(
                ChecklistItem(text = "Explore PipeNote Studio canvas themes", completed = true),
                ChecklistItem(text = "Upload a custom company logo or font", completed = false),
                ChecklistItem(text = "Test voice memo and PIN lock", completed = false)
            ),
            audioDataBase64 = null,
            updatedAt = Instant.now().toString()
        )
    }

    fun loadNotes(): List<NoteItem> {
        return runCatching {
            val raw = prefs.getString(KEY_NOTES_JSON, null) ?: return emptyList()
            json.decodeFromString<List<NoteItem>>(raw)
        }.getOrElse { emptyList() }
    }

    fun saveNotes(notes: List<NoteItem>) {
        runCatching {
            val encoded = json.encodeToString(notes)
            prefs.edit().putString(KEY_NOTES_JSON, encoded).apply()
        }
    }

    fun loadPreferences(): PipeNotePreferences {
        return runCatching {
            val raw = prefs.getString(KEY_PREFS_JSON, null) ?: return PipeNotePreferences()
            json.decodeFromString<PipeNotePreferences>(raw)
        }.getOrElse { PipeNotePreferences() }
    }

    fun savePreferences(preferences: PipeNotePreferences) {
        runCatching {
            val encoded = json.encodeToString(preferences)
            prefs.edit().putString(KEY_PREFS_JSON, encoded).apply()
        }
    }

    fun startRecording(): File? {
        releaseRecorder()
        stopAudio()

        return runCatching {
            val outputFile = File(context.cacheDir, "memo_${System.currentTimeMillis()}.m4a")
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
                setAudioEncodingBitRate(96000)
                setAudioSamplingRate(44100)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }

            mediaRecorder = recorder
            activeRecordingFile = outputFile
            outputFile
        }.getOrElse {
            releaseRecorder()
            null
        }
    }

    fun stopRecording(): String? {
        val recorder = mediaRecorder ?: return null
        val file = activeRecordingFile

        val stoppedCleanly = runCatching {
            recorder.stop()
            true
        }.getOrDefault(false)

        releaseRecorder()

        if (!stoppedCleanly || file == null || !file.exists() || file.length() == 0L) {
            file?.delete()
            return null
        }

        return runCatching {
            val bytes = file.readBytes()
            file.delete()
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        }.getOrNull()
    }

    private fun releaseRecorder() {
        runCatching {
            mediaRecorder?.reset()
            mediaRecorder?.release()
        }
        mediaRecorder = null
        activeRecordingFile = null
    }

    fun playAudio(base64: String, onCompleted: (() -> Unit)? = null) {
        if (base64.isBlank()) return

        // Resume if already paused on the current clip
        val existingPlayer = mediaPlayer
        if (existingPlayer != null && !existingPlayer.isPlaying) {
            runCatching {
                existingPlayer.start()
                return
            }
        }

        stopAudio()

        runCatching {
            val cleanBase64 = base64.substringAfter(",")
            val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)
            val playbackFile = File(context.cacheDir, "play_${System.currentTimeMillis()}.m4a")
            FileOutputStream(playbackFile).use { it.write(bytes) }

            val player = MediaPlayer().apply {
                setDataSource(playbackFile.absolutePath)
                setOnCompletionListener {
                    stopAudio()
                    onCompleted?.invoke()
                }
                prepare()
                start()
            }

            mediaPlayer = player
            activePlaybackFile = playbackFile
        }.onFailure {
            stopAudio()
        }
    }

    fun pauseAudio() {
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
    }

    fun stopAudio() {
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.stop()
            }
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        activePlaybackFile?.delete()
        activePlaybackFile = null
    }

    fun getStorageUsedKb(): Float {
        val notesSize = prefs.getString(KEY_NOTES_JSON, "")?.length ?: 0
        val prefsSize = prefs.getString(KEY_PREFS_JSON, "")?.length ?: 0
        return (notesSize + prefsSize) / 1024f
    }
}