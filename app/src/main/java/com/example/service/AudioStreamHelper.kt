package com.example.service

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.log10

class AudioStreamHelper(private val context: Context) {

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming.asStateFlow()

    private val _decibels = MutableStateFlow(0f)
    val decibels: StateFlow<Float> = _decibels.asStateFlow()

    private val _amplitudes = MutableStateFlow<List<Float>>(List(16) { 0.1f })
    val amplitudes: StateFlow<List<Float>> = _amplitudes.asStateFlow()

    private var recordJob: Job? = null
    private var audioRecord: AudioRecord? = null

    @SuppressLint("MissingPermission")
    fun startStreaming(scope: CoroutineScope) {
        if (_isStreaming.value) return
        _isStreaming.value = true

        recordJob = scope.launch(Dispatchers.IO) {
            val sampleRate = 44100
            val channelConfig = AudioFormat.CHANNEL_IN_MONO
            val audioFormat = AudioFormat.ENCODING_PCM_16BIT
            val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)

            if (SystemPermissionHelper.hasRecordAudioPermission(context) && bufferSize > 0) {
                try {
                    audioRecord = AudioRecord(
                        MediaRecorder.AudioSource.MIC,
                        sampleRate,
                        channelConfig,
                        audioFormat,
                        bufferSize
                    )
                    if (audioRecord?.state == AudioRecord.STATE_INITIALIZED) {
                        audioRecord?.startRecording()
                        val buffer = ShortArray(bufferSize)

                        while (isActive && _isStreaming.value) {
                            val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                            if (read > 0) {
                                var sum = 0.0
                                for (i in 0 until read) {
                                    sum += buffer[i] * buffer[i]
                                }
                                val rms = Math.sqrt(sum / read)
                                val db = if (rms > 0) (20 * log10(rms / 32767.0) + 90).toFloat().coerceIn(20f, 95f) else 20f
                                _decibels.value = db

                                val currentList = _amplitudes.value.toMutableList()
                                currentList.removeAt(0)
                                val normalized = ((db - 20f) / 75f).coerceIn(0.1f, 1.0f)
                                currentList.add(normalized)
                                _amplitudes.value = currentList
                            }
                            delay(60)
                        }
                    } else {
                        _isStreaming.value = false
                        _streamError.value = "Microphone initialization failed. Please verify hardware permissions."
                    }
                } catch (e: Exception) {
                    _isStreaming.value = false
                    _streamError.value = "Microphone recording error: ${e.localizedMessage ?: "Unknown error"}"
                }
            } else {
                _isStreaming.value = false
                _streamError.value = "Microphone permission required on child device."
            }
        }
    }

    private val _streamError = MutableStateFlow<String?>(null)
    val streamError: StateFlow<String?> = _streamError.asStateFlow()

    fun stopStreaming() {
        _isStreaming.value = false
        recordJob?.cancel()
        recordJob = null
        try {
            audioRecord?.stop()
            audioRecord?.release()
        } catch (e: Exception) {
            // Ignore cleanup exceptions
        }
        audioRecord = null
        _decibels.value = 0f
        _amplitudes.value = List(16) { 0.1f }
    }
}
