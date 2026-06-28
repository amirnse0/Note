package com.abbas.note.feature.note.presentation.screen

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class AudioRecorderHelper(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var currentOutputFile: File? = null

    fun startRecording(): File? {
        val file = File(context.filesDir, "voice_record_${System.currentTimeMillis()}.3gp")
        currentOutputFile = file
        recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(file.absolutePath)
            try {
                prepare()
                start()
            } catch (e: Exception) {
                e.printStackTrace()
                return null
            }
        }
        return file
    }

    fun pauseRecording() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                recorder?.pause()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun resumeRecording() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                recorder?.resume()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun stopRecording(): File? {
        try {
            recorder?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        recorder = null
        return currentOutputFile
    }

    fun startPlaying(path: String, onCompletion: () -> Unit) {
        player = MediaPlayer().apply {
            try {
                setDataSource(path)
                prepare()
                start()
                setOnCompletionListener {
                    onCompletion()
                    stopPlaying()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun pausePlaying() {
        player?.pause()
    }

    fun resumePlaying() {
        player?.start()
    }

    fun getPlayerPosition(): Int {
        return player?.currentPosition ?: 0
    }

    fun getPlayerDuration(): Int {
        return player?.duration ?: 0
    }

    fun stopPlaying() {
        player?.release()
        player = null
    }
}
