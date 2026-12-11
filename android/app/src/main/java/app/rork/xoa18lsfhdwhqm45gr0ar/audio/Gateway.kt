package app.rork.xoa18lsfhdwhqm45gr0ar.audio

import android.content.Context
import android.util.Base64
import app.rork.xoa18lsfhdwhqm45gr0ar.Config
import app.rork.xoa18lsfhdwhqm45gr0ar.data.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

class GatewayException(message: String) : Exception(message)

/** Calls Rork's AI gateway with the same model, headers and body as the iOS app. */
internal object Gateway {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun post(path: String, modelId: String, body: JsonObject): JsonObject = withContext(Dispatchers.IO) {
        val base = Config.EXPO_PUBLIC_TOOLKIT_URL
        val key = Config.EXPO_PUBLIC_RORK_TOOLKIT_SECRET_KEY
        if (base.isEmpty() || key.isEmpty()) throw GatewayException("unavailable")
        val connection = (URL("$base$path").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 30_000
            readTimeout = 120_000
            doOutput = true
            setRequestProperty("Authorization", "Bearer $key")
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("ai-model-id", modelId)
            setRequestProperty("ai-gateway-protocol-version", "0.0.1")
        }
        try {
            connection.outputStream.use { it.write(body.toString().toByteArray()) }
            if (connection.responseCode != 200) throw GatewayException("status ${connection.responseCode}")
            val text = connection.inputStream.bufferedReader().use { it.readText() }
            json.parseToJsonElement(text).jsonObject
        } finally {
            connection.disconnect()
        }
    }
}

object Transcriber {
    suspend fun transcribe(file: File): String {
        val audio = withContext(Dispatchers.IO) { Base64.encodeToString(file.readBytes(), Base64.NO_WRAP) }
        val body = buildJsonObject {
            put("audio", audio)
            put("mediaType", "audio/wav")
        }
        val result = Gateway.post("/v2/vercel/v4/ai/transcription-model", "microsoft/mai-transcribe-2", body)
        return result["text"]?.jsonPrimitive?.content?.trim() ?: throw GatewayException("no text")
    }
}

/** Natural narration clips, cached on disk so each phrase is generated at most once. */
object Narrator {
    private const val MODEL = "elevenlabs/eleven-v3"
    private val voices = mapOf(
        AppLanguage.ES to "lP1VZ61RLnDtOoz41b3D",
        AppLanguage.EN to "EXAVITQu4vr4xnSDxMaL",
        AppLanguage.PT to "NS7yU4WmAouJsg84X3Mg",
    )

    suspend fun speechFile(context: Context, text: String, language: AppLanguage): File {
        val cache = cacheFile(context, text, language)
        if (cache.exists() && cache.length() > 0) return cache
        val voice = voices.getValue(language)
        val body = buildJsonObject {
            put("text", text)
            put("voice", voice)
            putJsonObject("providerOptions") {
                putJsonObject("elevenlabs") {
                    putJsonObject("voiceSettings") {
                        put("stability", 0.6)
                        put("similarityBoost", 0.75)
                        put("useSpeakerBoost", true)
                    }
                }
            }
        }
        val result = Gateway.post("/v2/vercel/v4/ai/speech-model", MODEL, body)
        val encoded = result["audio"]?.jsonPrimitive?.content ?: throw GatewayException("no audio")
        val bytes = Base64.decode(encoded, Base64.DEFAULT)
        if (bytes.isEmpty()) throw GatewayException("empty audio")
        withContext(Dispatchers.IO) {
            cache.parentFile?.mkdirs()
            val tmp = File(cache.parentFile, cache.name + ".tmp")
            tmp.writeBytes(bytes)
            tmp.renameTo(cache)
        }
        return cache
    }

    private fun cacheFile(context: Context, text: String, language: AppLanguage): File {
        val voice = voices[language] ?: "system"
        val digest = MessageDigest.getInstance("SHA-256").digest("${language.code}|$voice|$text".toByteArray())
        val hash = digest.joinToString("") { "%02x".format(it) }
        return File(context.filesDir, "TTSCache/v2/$hash.mp3")
    }
}
