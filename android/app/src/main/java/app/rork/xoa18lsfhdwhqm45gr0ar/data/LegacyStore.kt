package app.rork.xoa18lsfhdwhqm45gr0ar.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Locale

/**
 * Everything the person writes stays on this phone: answers and name in SharedPreferences,
 * photos as JPEG files. Mirrors the iOS LegacyStore, LanguageStore and VoiceSettings.
 */
class LegacyStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("legacy", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    var language by mutableStateOf(loadLanguage())
        private set

    val t: Strings get() = language.strings

    var voiceEnabled by mutableStateOf(prefs.getBoolean(KEY_VOICE, true))
        private set

    var personName by mutableStateOf(prefs.getString(KEY_NAME, "") ?: "")
        private set

    val answers = mutableStateMapOf<Int, String>()

    /** Photo files by question id; [photoVersion] changes whenever a photo changes so images reload. */
    val photos = mutableStateMapOf<Int, File>()
    var photoVersion by mutableIntStateOf(0)
        private set

    private val photosDir: File get() = File(appContext.filesDir, "LegacyPhotos")

    init {
        loadAnswers()
        allQuestions.forEach { q ->
            val file = photoFile(q.id)
            if (file.exists()) photos[q.id] = file
        }
    }

    val totalCount: Int get() = allQuestions.size
    val answeredCount: Int get() = answers.values.count { it.isNotBlank() }
    val completedCategories: Int
        get() = StoryCategory.entries.count { cat -> cat.questions.all { hasAnswer(it.id) } }

    fun hasAnswer(id: Int): Boolean = answers[id]?.isNotBlank() == true

    fun updateLanguage(value: AppLanguage) {
        language = value
        prefs.edit().putString(KEY_LANGUAGE, value.code).apply()
    }

    fun updateVoiceEnabled(value: Boolean) {
        voiceEnabled = value
        prefs.edit().putBoolean(KEY_VOICE, value).apply()
    }

    fun updatePersonName(value: String) {
        personName = value
        prefs.edit().putString(KEY_NAME, value).apply()
    }

    fun saveAnswer(text: String, id: Int) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        answers[id] = trimmed
        persistAnswers()
    }

    /** Sets an answer exactly, allowing it to be cleared (used by the editor). */
    fun setAnswer(text: String, id: Int) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) answers.remove(id) else answers[id] = trimmed
        persistAnswers()
    }

    suspend fun savePhoto(uri: Uri, id: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            val bitmap = decodeScaled(uri, 1600) ?: return@withContext false
            photosDir.mkdirs()
            val file = photoFile(id)
            val tmp = File(photosDir, "question-$id.tmp")
            tmp.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 82, it) }
            tmp.renameTo(file)
            withContext(Dispatchers.Main) {
                photos[id] = file
                photoVersion++
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun removePhoto(id: Int) {
        photoFile(id).delete()
        photos.remove(id)
        photoVersion++
    }

    fun clearAll() {
        answers.clear()
        photos.clear()
        photosDir.deleteRecursively()
        updatePersonName("")
        prefs.edit().remove(KEY_ANSWERS).remove(KEY_NAME).apply()
        photoVersion++
    }

    private fun photoFile(id: Int) = File(photosDir, "question-$id.jpg")

    private fun persistAnswers() {
        val map = answers.mapKeys { it.key.toString() }
        prefs.edit().putString(KEY_ANSWERS, json.encodeToString(map)).apply()
    }

    private fun loadAnswers() {
        val raw = prefs.getString(KEY_ANSWERS, null) ?: return
        try {
            val decoded: Map<String, String> = json.decodeFromString(raw)
            decoded.forEach { (k, v) -> k.toIntOrNull()?.let { answers[it] = v } }
        } catch (e: Exception) {
            prefs.edit().remove(KEY_ANSWERS).apply()
        }
    }

    private fun loadLanguage(): AppLanguage {
        AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, null))?.let { return it }
        return when (Locale.getDefault().language) {
            "en" -> AppLanguage.EN
            "pt" -> AppLanguage.PT
            else -> AppLanguage.ES
        }
    }

    private fun decodeScaled(uri: Uri, maxDimension: Int): Bitmap? {
        val resolver = appContext.contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(resolver, uri)
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val w = info.size.width
                val h = info.size.height
                val largest = maxOf(w, h)
                if (largest > maxDimension) {
                    val scale = maxDimension.toFloat() / largest
                    decoder.setTargetSize((w * scale).toInt().coerceAtLeast(1), (h * scale).toInt().coerceAtLeast(1))
                }
            }
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxDimension) sample *= 2
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null
        val largest = maxOf(decoded.width, decoded.height)
        if (largest <= maxDimension) return decoded
        val scale = maxDimension.toFloat() / largest
        return Bitmap.createScaledBitmap(decoded, (decoded.width * scale).toInt(), (decoded.height * scale).toInt(), true)
    }

    companion object {
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_ANSWERS = "legacy_answers"
        private const val KEY_NAME = "legacy_person_name"
        private const val KEY_VOICE = "voice_enabled"
    }
}
