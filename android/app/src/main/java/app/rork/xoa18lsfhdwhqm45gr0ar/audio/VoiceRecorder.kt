package app.rork.xoa18lsfhdwhqm45gr0ar.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import java.util.UUID
import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Records 16 kHz mono 16-bit PCM straight into a WAV file
 * (the transcription service rejects compressed uploads, same as on iOS).
 */
class VoiceRecorder(context: Context) {
    enum class Phase { IDLE, RECORDING, TRANSCRIBING }

    private val cacheDir = context.applicationContext.cacheDir
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    var phase by mutableStateOf(Phase.IDLE)
        private set

    /** Milliseconds recorded in the current piece. */
    var elapsedMs by mutableLongStateOf(0L)
        private set

    /** Normalised microphone level 0..1 for the live waveform. */
    var level by mutableFloatStateOf(0f)
        private set

    private var record: AudioRecord? = null
    private var job: Job? = null
    private var file: File? = null

    @SuppressLint("MissingPermission")
    fun start(): Boolean {
        val minBuffer = AudioRecord.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if (minBuffer <= 0) return false
        val bufferSize = maxOf(minBuffer, SAMPLE_RATE / 2)
        val recorder = try {
            AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, bufferSize)
        } catch (e: Exception) {
            return false
        }
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            return false
        }
        val out = File(cacheDir, "answer-${UUID.randomUUID()}.wav")
        try {
            recorder.startRecording()
        } catch (e: Exception) {
            recorder.release()
            return false
        }
        record = recorder
        file = out
        elapsedMs = 0
        level = 0f
        phase = Phase.RECORDING

        job = scope.launch(Dispatchers.IO) {
            val raf = RandomAccessFile(out, "rw")
            raf.setLength(0)
            raf.write(ByteArray(44))
            val buffer = ShortArray(bufferSize / 2)
            val bytes = ByteArray(buffer.size * 2)
            var total = 0L
            try {
                while (isActive) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read <= 0) {
                        if (read < 0) break else continue
                    }
                    var sum = 0.0
                    for (i in 0 until read) {
                        val s = buffer[i].toInt()
                        bytes[i * 2] = (s and 0xff).toByte()
                        bytes[i * 2 + 1] = ((s shr 8) and 0xff).toByte()
                        sum += s.toDouble() * s
                    }
                    raf.write(bytes, 0, read * 2)
                    total += read * 2
                    val rms = sqrt(sum / read)
                    val db = if (rms > 0) 20 * log10(rms / 32768.0) else -60.0
                    val normalized = ((db + 50) / 50).coerceIn(0.0, 1.0).toFloat()
                    val ms = total * 1000 / (SAMPLE_RATE * 2)
                    withContext(Dispatchers.Main) {
                        level = normalized
                        elapsedMs = ms
                    }
                }
            } finally {
                writeHeader(raf, total)
                raf.close()
            }
        }
        return true
    }

    private suspend fun stopCapture(): File? {
        val recorder = record
        record = null
        try { recorder?.stop() } catch (_: Exception) {}
        job?.let { it.cancel(); it.join() }
        job = null
        recorder?.release()
        level = 0f
        val out = file
        file = null
        return out
    }

    fun cancel() {
        scope.launch {
            stopCapture()?.delete()
            elapsedMs = 0
            phase = Phase.IDLE
        }
    }

    /** Closes the current piece of a long answer; the caller owns and deletes the file. */
    suspend fun finishChunk(): File? {
        val out = stopCapture()
        elapsedMs = 0
        phase = Phase.IDLE
        return out
    }

    suspend fun stopAndTranscribe(): String {
        val out = stopCapture() ?: run {
            phase = Phase.IDLE
            throw GatewayException("no recording")
        }
        phase = Phase.TRANSCRIBING
        try {
            return Transcriber.transcribe(out)
        } finally {
            out.delete()
            elapsedMs = 0
            phase = Phase.IDLE
        }
    }

    fun markTranscribing(active: Boolean) {
        phase = if (active) Phase.TRANSCRIBING else Phase.IDLE
    }

    private fun writeHeader(raf: RandomAccessFile, dataLength: Long) {
        val byteRate = SAMPLE_RATE * 2
        val header = java.nio.ByteBuffer.allocate(44).order(java.nio.ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray()); putInt((36 + dataLength).toInt()); put("WAVE".toByteArray())
            put("fmt ".toByteArray()); putInt(16); putShort(1); putShort(1)
            putInt(SAMPLE_RATE); putInt(byteRate); putShort(2); putShort(16)
            put("data".toByteArray()); putInt(dataLength.toInt())
        }.array()
        raf.seek(0)
        raf.write(header)
    }

    companion object {
        const val SAMPLE_RATE = 16_000
    }
}
