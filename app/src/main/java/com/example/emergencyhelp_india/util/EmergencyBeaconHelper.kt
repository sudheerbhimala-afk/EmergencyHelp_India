package com.example.emergencyhelp_india.util

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.cos
import kotlin.math.sin

class EmergencyBeaconHelper(private val context: Context) {

    private val tag = "EmergencyBeaconHelper"
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private var cameraId: String? = null

    private val isStrobeActive = AtomicBoolean(false)
    private var strobeThread: Thread? = null

    private val isSirenActive = AtomicBoolean(false)
    private var sirenThread: Thread? = null
    private var audioTrack: AudioTrack? = null
    private var fallbackToneGenerator: ToneGenerator? = null
    private var fallbackThread: Thread? = null

    init {
        try {
            cameraManager?.cameraIdList?.forEach { id ->
                val characteristics = cameraManager.getCameraCharacteristics(id)
                val hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
                if (hasFlash && cameraId == null) {
                    if (facing == CameraCharacteristics.LENS_FACING_BACK) {
                        cameraId = id
                    } else if (cameraId == null) {
                        cameraId = id
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(tag, "Camera initialization warning: ${e.message}")
        }
    }

    // --- Flashlight Strobe / Torch ---

    fun toggleStrobe(onStateChanged: (Boolean) -> Unit) {
        if (isStrobeActive.get()) {
            stopStrobe()
            onStateChanged(false)
        } else {
            startStrobe()
            onStateChanged(true)
        }
    }

    fun isStrobeRunning(): Boolean = isStrobeActive.get()

    fun startStrobe() {
        if (isStrobeActive.getAndSet(true)) return
        val cid = cameraId
        if (cid == null) {
            Log.w(tag, "No camera with flash available on this device")
            return
        }

        strobeThread = Thread {
            var state = false
            while (isStrobeActive.get()) {
                try {
                    state = !state
                    cameraManager?.setTorchMode(cid, state)
                    Thread.sleep(if (state) 90 else 110)
                } catch (e: InterruptedException) {
                    break
                } catch (e: Exception) {
                    Log.w(tag, "Torch mode exception: ${e.message}")
                    break
                }
            }
            try {
                cameraManager?.setTorchMode(cid, false)
            } catch (_: Exception) {}
        }.apply {
            isDaemon = true
            start()
        }
    }

    fun stopStrobe() {
        isStrobeActive.set(false)
        strobeThread?.interrupt()
        strobeThread = null
        val cid = cameraId ?: return
        try {
            cameraManager?.setTorchMode(cid, false)
        } catch (_: Exception) {}
    }

    // --- Audio Siren & Synchronized Flashing Lights ---

    fun toggleSiren(onStateChanged: (Boolean) -> Unit) {
        if (isSirenActive.get()) {
            stopSiren()
            onStateChanged(false)
        } else {
            startSiren()
            onStateChanged(true)
        }
    }

    fun isSirenRunning(): Boolean = isSirenActive.get()

    fun startSiren() {
        if (isSirenActive.getAndSet(true)) return

        // 1. Activate flashlight strobe for flashing lights simultaneously
        startStrobe()

        // 2. Synthesize wailing emergency siren audio safely
        sirenThread = Thread {
            val sampleRate = 44100
            var track: AudioTrack? = null

            try {
                val minBufferSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufferSize = if (minBufferSize > 0) {
                    minBufferSize.coerceAtLeast(sampleRate / 4)
                } else {
                    8192
                }

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                if (track.state != AudioTrack.STATE_INITIALIZED) {
                    Log.w(tag, "AudioTrack uninitialized, falling back to ToneGenerator")
                    try {
                        track.release()
                    } catch (_: Throwable) {}
                    track = null
                    startFallbackToneSiren()
                    return@Thread
                }

                audioTrack = track
                track.play()

                val buffer = ShortArray(bufferSize)
                var phase = 0.0
                var sampleIndex = 0L
                val twoPi = 2.0 * Math.PI

                while (isSirenActive.get()) {
                    for (i in buffer.indices) {
                        val t = sampleIndex.toDouble() / sampleRate
                        // Smooth wailing oscillation between 650 Hz and 1350 Hz over a 1.2-second cycle
                        val cycle = (t % 1.2) / 1.2
                        val sweep = 0.5 * (1.0 - cos(twoPi * cycle))
                        val freq = 650.0 + (700.0 * sweep)

                        phase += twoPi * freq / sampleRate
                        if (phase > twoPi) {
                            phase -= twoPi
                        }

                        // Rich harmonic wail for maximum acoustic piercing attention
                        val fundamental = sin(phase)
                        val harmonic = 0.25 * sin(phase * 2.0)
                        val sampleValue = ((fundamental + harmonic) * Short.MAX_VALUE * 0.85).toInt()
                        buffer[i] = sampleValue.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        sampleIndex++
                    }

                    if (isSirenActive.get() && track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        track.write(buffer, 0, buffer.size)
                    } else {
                        break
                    }
                }

                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {}
            } catch (t: Throwable) {
                Log.e(tag, "Exception during siren AudioTrack playback", t)
                try {
                    track?.release()
                } catch (_: Throwable) {}
                if (isSirenActive.get()) {
                    startFallbackToneSiren()
                }
            } finally {
                audioTrack = null
            }
        }.apply {
            isDaemon = true
            start()
        }
    }

    private fun startFallbackToneSiren() {
        fallbackThread = Thread {
            try {
                val toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                fallbackToneGenerator = toneGen
                while (isSirenActive.get()) {
                    toneGen.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 750)
                    Thread.sleep(800)
                }
                toneGen.release()
            } catch (t: Throwable) {
                Log.e(tag, "Fallback ToneGenerator error", t)
            } finally {
                fallbackToneGenerator = null
            }
        }.apply {
            isDaemon = true
            start()
        }
    }

    fun stopSiren() {
        isSirenActive.set(false)
        sirenThread?.interrupt()
        sirenThread = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
            audioTrack = null
        } catch (_: Throwable) {}

        fallbackThread?.interrupt()
        fallbackThread = null
        try {
            fallbackToneGenerator?.release()
            fallbackToneGenerator = null
        } catch (_: Throwable) {}

        // Turn off flashing lights when siren stops
        stopStrobe()
    }

    // --- Tactile Haptic Feedback ---

    fun performHapticClick() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(35)
            }
        } catch (_: Exception) {}
    }

    fun releaseAll() {
        stopSiren()
        stopStrobe()
    }
}
