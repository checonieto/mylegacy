package app.rork.xoa18lsfhdwhqm45gr0ar.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.rork.xoa18lsfhdwhqm45gr0ar.audio.QuestionReader
import app.rork.xoa18lsfhdwhqm45gr0ar.audio.Transcriber
import app.rork.xoa18lsfhdwhqm45gr0ar.audio.VoiceRecorder
import app.rork.xoa18lsfhdwhqm45gr0ar.data.Question
import app.rork.xoa18lsfhdwhqm45gr0ar.data.LegacyStore
import app.rork.xoa18lsfhdwhqm45gr0ar.data.allQuestions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Holds the question screen's state and the voice logic, ported from the iOS QuestionsView. */
class QuestionsController(
    private val store: LegacyStore,
    private val reader: QuestionReader,
    private val recorder: VoiceRecorder,
    private val scope: CoroutineScope,
) {
    enum class Mode { TEXT, VOICE }

    var index by mutableIntStateOf(0)
        private set
    var draft by mutableStateOf("")
    var mode by mutableStateOf(Mode.TEXT)
    var chunkNotice by mutableStateOf<String?>(null)
        private set
    var chunkOffsetMs by mutableLongStateOf(0L)
        private set
    var chunkStopRequested by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
    var showFinished by mutableStateOf(false)
    var savedPulse by mutableIntStateOf(0)
        private set

    private var chunkJob: Job? = null
    val chunkActive: Boolean get() = chunkJob != null

    /** Haptic hook set by the screen: true = medium/success, false = light tap. */
    var haptic: (Boolean) -> Unit = {}

    val question: Question get() = allQuestions[index]
    private val t get() = store.t
    private val spokenText: String
        get() {
            val text = question.text(store.language)
            return if (question.id == 1) "$text ${t.hint}" else text
        }

    val isDraftSaved: Boolean get() = store.answers[question.id] == draft.trim()

    fun onFirstAppear() {
        val firstUnanswered = allQuestions.indexOfFirst { !store.hasAnswer(it.id) }
        if (store.answeredCount > 0 && firstUnanswered >= 0) index = firstUnanswered
        loadQuestion()
    }

    fun loadQuestion() {
        draft = store.answers[question.id] ?: ""
        reader.stop()
        if (store.voiceEnabled) reader.speak(spokenText, store.language)
    }

    fun commitDraft() {
        val text = draft.trim()
        if (text.isEmpty() || store.answers[question.id] == text) return
        store.saveAnswer(text, question.id)
        savedPulse++
        haptic(true)
    }

    fun goTo(i: Int) {
        if (i == index) return
        endVoiceSession()
        commitDraft()
        index = i
        loadQuestion()
    }

    fun goNext() {
        endVoiceSession()
        commitDraft()
        if (index < allQuestions.size - 1) {
            index++
            loadQuestion()
        } else {
            showFinished = true
        }
    }

    fun goPrevious() {
        endVoiceSession()
        commitDraft()
        if (index > 0) {
            index--
            loadQuestion()
        }
    }

    fun toggleListen() {
        if (reader.isSpeaking) reader.stop() else reader.speak(spokenText, store.language)
    }

    fun toggleSound() {
        val enabled = !store.voiceEnabled
        store.updateVoiceEnabled(enabled)
        if (enabled) reader.speak(spokenText, store.language) else reader.stop()
    }

    fun onLanguageChanged() {
        if (store.voiceEnabled && recorder.phase == VoiceRecorder.Phase.IDLE && chunkJob == null) {
            reader.speak(spokenText, store.language)
        }
    }

    /** Called once the microphone permission is granted. */
    fun startRecording() {
        if (chunkJob != null || recorder.phase != VoiceRecorder.Phase.IDLE) return
        reader.stop()
        chunkOffsetMs = 0
        haptic(true)
        prewarmChunkPhrases()
        if (!recorder.start()) errorMessage = t.recordError
    }

    fun stopRecording() {
        if (recorder.phase != VoiceRecorder.Phase.RECORDING) return
        haptic(true)
        val questionId = question.id
        scope.launch {
            try {
                val text = recorder.stopAndTranscribe()
                chunkOffsetMs = 0
                appendTranscript(text, questionId)
            } catch (e: Exception) {
                chunkOffsetMs = 0
                errorMessage = t.transcribeError
            }
        }
    }

    /** Adds transcribed speech to the right answer, even after moving to another question. */
    private fun appendTranscript(text: String, questionId: Int) {
        if (text.isEmpty()) return
        if (questionId == question.id) {
            draft = if (draft.isEmpty()) text else "$draft $text"
            commitDraft()
        } else {
            val existing = store.answers[questionId]?.trim().orEmpty()
            store.saveAnswer(if (existing.isEmpty()) text else "$existing $text", questionId)
        }
    }

    /** At 1:30 the app pauses, writes this part down, then resumes recording on its own. */
    fun runChunkPause() {
        if (chunkJob != null || recorder.phase != VoiceRecorder.Phase.RECORDING) return
        val pieceLength = recorder.elapsedMs
        val questionId = question.id
        val lang = store.language
        val pauseText = t.chunkPause
        val continueText = t.chunkContinue
        val speakAloud = store.voiceEnabled

        chunkOffsetMs += pieceLength
        chunkStopRequested = false
        chunkNotice = pauseText
        haptic(true)

        chunkJob = scope.launch {
            val file = recorder.finishChunk()
            if (file == null) {
                finishChunkSession()
                return@launch
            }
            try {
                if (speakAloud) reader.speak(pauseText, lang)

                var transcript: String? = null
                for (attempt in 0 until 2) {
                    try {
                        transcript = Transcriber.transcribe(file)
                        break
                    } catch (e: Exception) {
                        if (attempt == 0) delay(1000)
                    }
                }
                if (transcript == null) {
                    reader.stop()
                    finishChunkSession()
                    errorMessage = t.transcribeError
                    return@launch
                }
                appendTranscript(transcript, questionId)

                val deadline = System.currentTimeMillis() + 20_000
                while (reader.isSpeaking && System.currentTimeMillis() < deadline && !chunkStopRequested) delay(150)
                if (chunkStopRequested || questionId != question.id) {
                    finishChunkSession()
                    return@launch
                }

                chunkNotice = continueText
                haptic(true)
                if (speakAloud) reader.speakAndWait(continueText, lang) else delay(1500)
                if (chunkStopRequested || questionId != question.id) {
                    finishChunkSession()
                    return@launch
                }

                if (recorder.start()) {
                    haptic(true)
                } else {
                    chunkOffsetMs = 0
                    errorMessage = t.recordError
                }
                chunkNotice = null
                chunkJob = null
            } finally {
                file.delete()
            }
        }
    }

    fun requestChunkStop() {
        chunkStopRequested = true
        reader.stop()
    }

    private fun finishChunkSession() {
        chunkNotice = null
        chunkJob = null
        chunkOffsetMs = 0
        chunkStopRequested = false
    }

    /** Stops any recording; a piece already being written down is still saved to its question. */
    fun endVoiceSession() {
        if (chunkJob != null) {
            chunkStopRequested = true
            reader.stop()
        }
        if (recorder.phase == VoiceRecorder.Phase.RECORDING) recorder.cancel()
    }

    fun onLeave() {
        reader.stop()
        endVoiceSession()
        commitDraft()
    }

    private fun prewarmChunkPhrases() {
        if (!store.voiceEnabled) return
        reader.prewarm(t.chunkPause, store.language)
        reader.prewarm(t.chunkContinue, store.language)
    }
}
