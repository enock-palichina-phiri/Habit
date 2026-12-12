package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEngine(context: Context) {
  private val appContext = context.applicationContext
  private val scope = CoroutineScope(Dispatchers.Default)
  private var alarmJob: Job? = null

  fun playTimerCompleteChime() {
    scope.launch {
      // Crisp 4-note ascending harmonic chime
      val notes = listOf(523.25, 659.25, 783.99, 1046.50)
      for (freq in notes) {
        playTone(frequencyHz = freq, durationMs = 220, volume = 0.45)
        delay(40)
      }
    }
  }

  fun playCheckOffTap() {
    scope.launch { playTone(frequencyHz = 880.0, durationMs = 70, volume = 0.18) }
  }

  fun startAlarmRingLoop() {
    if (alarmJob?.isActive == true) return
    alarmJob =
      scope.launch {
        while (isActive) {
          vibratePulse()
          playTone(frequencyHz = 783.99, durationMs = 180, volume = 0.6)
          delay(60)
          playTone(frequencyHz = 987.77, durationMs = 240, volume = 0.6)
          delay(60)
          playTone(frequencyHz = 1174.66, durationMs = 300, volume = 0.65)
          delay(900)
        }
      }
  }

  fun stopAlarmRingLoop() {
    alarmJob?.cancel()
    alarmJob = null
  }

  private fun vibratePulse() {
    runCatching {
      val vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          val manager =
            appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
          manager?.defaultVibrator
        } else {
          @Suppress("DEPRECATION")
          appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
      if (vibrator?.hasVibrator() == true) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          vibrator.vibrate(VibrationEffect.createOneShot(250L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
          @Suppress("DEPRECATION") vibrator.vibrate(250L)
        }
      }
    }
  }

  private fun playTone(frequencyHz: Double, durationMs: Int, volume: Double) {
    runCatching {
      val sampleRate = 44100
      val numSamples = (sampleRate * durationMs) / 1000
      val buffer = ShortArray(numSamples)
      for (i in 0 until numSamples) {
        val t = i.toDouble() / sampleRate
        val envelope = exp(-4.5 * t) * (1.0 - exp(-80.0 * t))
        val fundamental = sin(2.0 * PI * frequencyHz * t)
        val overtone = 0.25 * sin(2.0 * PI * (frequencyHz * 2.0) * t)
        val sample = (fundamental + overtone) * envelope * volume * Short.MAX_VALUE
        buffer[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
      }

      val minBufBytes =
        AudioTrack.getMinBufferSize(
          sampleRate,
          AudioFormat.CHANNEL_OUT_MONO,
          AudioFormat.ENCODING_PCM_16BIT,
        )
      val track =
        AudioTrack.Builder()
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
          .setBufferSizeInBytes(maxOf(minBufBytes, buffer.size * 2))
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()

      track.write(buffer, 0, buffer.size)
      track.play()
      Thread.sleep(durationMs.toLong() + 20L)
      track.stop()
      track.release()
    }
  }
}
