package app.rork.xoa18lsfhdwhqm45gr0ar.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.rork.xoa18lsfhdwhqm45gr0ar.data.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

/**
 * Reads text aloud with the natural AI voice (cached after the first listen),
 * falling back to the phone's own voice when offline — same as iOS.
 */
class QuestionReader(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    var isSpeaking by mutableStateOf(false)
        private set

    private var player: MediaPlayer? = null
    private var loadJob: Job? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSystem: Pair<String, AppLanguage>? = null

    fun speak(text: String, language: AppLanguage) {
        stop()
        isSpeaking = true
        loadJob = scope.launch {
            try {
                val file = Narrator.speechFile(appContext, text, language)
                if (!isActive) return@launch
                play(file.absolutePath)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (isActive) speakWithSystemVoice(text, language)
            }
        }
    }

    /** Fetches a clip into the cache without playing it. */
    fun prewarm(text: String, language: AppLanguage) {
        scope.launch {
            try { Narrator.speechFile(appContext, text, language) } catch (_: Exception) {}
        }
    }

    suspend fun speakAndWait(text: String, language: AppLanguage, timeoutMs: Long = 25_000) {
        speak(text, language)
        val deadline = System.currentTimeMillis() + timeoutMs
        while (isSpeaking && System.currentTimeMillis() < deadline && coroutineContext.isActive) {
            delay(150)
        }
    }

    fun stop() {
        loadJob?.cancel()
        loadJob = null
        player?.let {
            try { it.stop() } catch (_: Exception) {}
            it.release()
        }
        player = null
        pendingSystem = null
        tts?.stop()
        isSpeaking = false
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
    }

    private fun play(path: String) {
        val mp = MediaPlayer()
        player = mp
        try {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            mp.setDataSource(path)
            mp.setOnCompletionListener {
                if (player === it) {
                    it.release()
                    player = null
                    isSpeaking = false
                }
            }
            mp.setOnErrorListener { p, _, _ ->
                if (player === p) {
                    p.release()
                    player = null
                    isSpeaking = false
                }
                true
            }
            mp.prepare()
            mp.start()
        } catch (e: Exception) {
            mp.release()
            player = null
            isSpeaking = false
        }
    }

    private fun speakWithSystemVoice(text: String, language: AppLanguage) {
        val engine = tts
        if (engine == null) {
            pendingSystem = text to language
            tts = TextToSpeech(appContext) { status ->
                scope.launch {
                    ttsReady = status == TextToSpeech.SUCCESS
                    if (!ttsReady) {
                        isSpeaking = false
                        return@launch
                    }
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {}
                        override fun onDone(utteranceId: String?) { scope.launch { isSpeaking = false } }
                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) { scope.launch { isSpeaking = false } }
                    })
                    pendingSystem?.let { (t, l) -> systemSpeak(t, l) }
                    pendingSystem = null
                }
            }
            return
        }
        if (!ttsReady) {
            isSpeaking = false
            return
        }
        systemSpeak(text, language)
    }

    private fun systemSpeak(text: String, language: AppLanguage) {
        val engine = tts ?: return
        engine.language = language.locale
        engine.setSpeechRate(0.92f)
        isSpeaking = true
        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "legacy-${System.nanoTime()}")
        if (result != TextToSpeech.SUCCESS) isSpeaking = false
    }
}
