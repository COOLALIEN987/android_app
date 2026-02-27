package com.magicbump.core

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

class UltrasonicHandshakeManager {

    suspend fun confirmProximityAndExchangeIdentity(deviceName: String): Pair<HandshakeResult, SessionIdentity?> {
        return withContext(Dispatchers.Default) {
            emitChirp()
            val heard = listenForResponse()
            if (!heard) return@withContext Pair(HandshakeResult.TIMEOUT, null)

            val identity = SessionIdentity(
                sessionId = "session-${System.currentTimeMillis()}",
                deviceName = deviceName,
                avatarHash = deviceName.hashCode().toString(16),
                capabilityFlags = 0b111,
                expiresAtMs = System.currentTimeMillis() + 60_000
            )
            Pair(HandshakeResult.CONFIRMED, identity)
        }
    }

    private fun emitChirp() {
        val sampleRate = 48_000
        val durationSec = 0.08
        val sampleCount = (sampleRate * durationSec).toInt()
        val samples = ShortArray(sampleCount) { i ->
            val t = i / sampleRate.toDouble()
            val freq = 18_000 + (2_000 * t / durationSec)
            (Short.MAX_VALUE * 0.15 * sin(2 * PI * freq * t)).toInt().toShort()
        }

        val track = AudioTrack.Builder()
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(samples.size * 2)
            .build()

        track.play()
        track.write(samples, 0, samples.size)
        track.stop()
        track.release()
    }

    private suspend fun listenForResponse(): Boolean {
        val sampleRate = 48_000
        val minBuffer = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(sampleRate / 2)

        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            minBuffer
        )

        val data = ShortArray(minBuffer)
        recorder.startRecording()
        delay(120)
        val read = recorder.read(data, 0, data.size)
        recorder.stop()
        recorder.release()

        return read > 0 && data.any { kotlin.math.abs(it.toInt()) > 2000 }
    }
}
