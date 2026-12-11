package app.rork.xoa18lsfhdwhqm45gr0ar.ui

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import app.rork.xoa18lsfhdwhqm45gr0ar.audio.QuestionReader
import app.rork.xoa18lsfhdwhqm45gr0ar.audio.VoiceRecorder
import app.rork.xoa18lsfhdwhqm45gr0ar.data.LegacyStore

/** App-wide services, created once per process. */
class AppServices private constructor(context: Context) {
    val store = LegacyStore(context)
    val reader = QuestionReader(context)
    val recorder = VoiceRecorder(context)

    companion object {
        @Volatile private var instance: AppServices? = null
        fun get(context: Context): AppServices =
            instance ?: synchronized(this) { instance ?: AppServices(context.applicationContext).also { instance = it } }
    }
}

val LocalServices = staticCompositionLocalOf<AppServices> { error("AppServices not provided") }
