package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.model.HistoriosCharacter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

data class SpeechUiState(
    val isSpeaking: Boolean = false,
    val speakingCharacter: HistoriosCharacter? = null,
    val previewText: String = "",
    val isEngineReady: Boolean = false
)

/**
 * Character-aware Arabic Text-To-Speech controller with smart sentence chunking
 * to prevent abrupt stops and clearly articulate diacritics (تشكيل).
 */
class CharacterVoiceManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var arabicVoices: List<Voice> = emptyList()
    private var lastUtteranceId: String? = null

    @Volatile
    var isMuted: Boolean = false
        set(value) {
            field = value
            if (value) stop()
        }

    private val _speechState = MutableStateFlow(SpeechUiState())
    val speechState: StateFlow<SpeechUiState> = _speechState.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        val engine = tts ?: return
        if (status == TextToSpeech.SUCCESS) {
            val arabicLocale = Locale.forLanguageTag("ar-DZ")
            val fallbackArabic = Locale.forLanguageTag("ar")
            val result = engine.setLanguage(arabicLocale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(fallbackArabic)
            }
            try {
                arabicVoices = engine.voices
                    ?.filter { it.locale.language.equals("ar", ignoreCase = true) }
                    ?.sortedBy { it.name }
                    ?: emptyList()
            } catch (_: Throwable) {
                arabicVoices = emptyList()
            }

            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit

                override fun onDone(utteranceId: String?) {
                    if (utteranceId == lastUtteranceId) {
                        _speechState.value = _speechState.value.copy(
                            isSpeaking = false,
                            speakingCharacter = null,
                            previewText = ""
                        )
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    if (utteranceId == lastUtteranceId) {
                        _speechState.value = _speechState.value.copy(
                            isSpeaking = false,
                            speakingCharacter = null,
                            previewText = ""
                        )
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    if (utteranceId == lastUtteranceId) {
                        _speechState.value = _speechState.value.copy(
                            isSpeaking = false,
                            speakingCharacter = null,
                            previewText = ""
                        )
                    }
                }
            })

            _speechState.value = _speechState.value.copy(isEngineReady = true)
        }
    }

    fun speak(character: HistoriosCharacter, text: String) {
        if (isMuted) return
        val engine = tts ?: return
        if (!_speechState.value.isEngineReady) return
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return

        engine.stop()
        applyCharacterVoiceProfile(engine, character)

        val chunks = splitIntoArabicChunks(cleaned)
        if (chunks.isEmpty()) return

        var finalId = ""
        chunks.forEachIndexed { index, chunk ->
            val id = "historios_${character.name}_${index}_${UUID.randomUUID()}"
            finalId = id
            val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(chunk, mode, null, id)
        }
        lastUtteranceId = finalId
        _speechState.value = _speechState.value.copy(
            isSpeaking = true,
            speakingCharacter = character,
            previewText = cleaned.take(72)
        )
    }

    fun stop() {
        tts?.stop()
        lastUtteranceId = null
        _speechState.value = _speechState.value.copy(
            isSpeaking = false,
            speakingCharacter = null,
            previewText = ""
        )
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
    }

    private fun applyCharacterVoiceProfile(engine: TextToSpeech, character: HistoriosCharacter) {
        // Select a matching voice timbre when multiple Arabic voices are installed on device
        if (arabicVoices.isNotEmpty()) {
            val preferred = when (character) {
                HistoriosCharacter.JUGURTHA -> arabicVoices.firstOrNull {
                    it.name.contains("male", true) || it.name.contains("ard", true) || it.name.contains("abn", true)
                } ?: arabicVoices.first()
                HistoriosCharacter.SARA -> arabicVoices.firstOrNull {
                    it.name.contains("female", true) || it.name.contains("arz", true) || it.name.contains("znb", true)
                } ?: arabicVoices.last()
                HistoriosCharacter.HISTORIOS -> arabicVoices.getOrNull(1) ?: arabicVoices.first()
                HistoriosCharacter.AMINE -> arabicVoices.firstOrNull {
                    it.name.contains("male", true)
                } ?: arabicVoices.first()
            }
            try {
                engine.voice = preferred
            } catch (_: Throwable) {
            }
        }

        // Distinct acoustic character profiles
        when (character) {
            HistoriosCharacter.JUGURTHA -> {
                // Deep, dignified historical commander voice
                engine.setPitch(0.72f)
                engine.setSpeechRate(0.86f)
            }
            HistoriosCharacter.HISTORIOS -> {
                // Cheerful, lively mascot voice
                engine.setPitch(1.18f)
                engine.setSpeechRate(1.03f)
            }
            HistoriosCharacter.SARA -> {
                // Warm, clear feminine narrator for terms, maps, documents
                engine.setPitch(1.24f)
                engine.setSpeechRate(0.94f)
            }
            HistoriosCharacter.AMINE -> {
                // Fast, energetic youth host for quizzes and challenges
                engine.setPitch(1.04f)
                engine.setSpeechRate(1.13f)
            }
        }
    }

    /**
     * Splits Arabic text on punctuation and safe lengths so TTS never cuts off abruptly
     * and pauses naturally between historical ideas.
     */
    private fun splitIntoArabicChunks(text: String, maxChunkLen: Int = 150): List<String> {
        val rawSegments = text
            .replace("\r", "\n")
            .split(Regex("(?<=[.!؟؛:\n])|(?<=،\\s)"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val result = mutableListOf<String>()
        var current = StringBuilder()

        for (seg in rawSegments) {
            if (seg.length > maxChunkLen) {
                if (current.isNotEmpty()) {
                    result.add(current.toString().trim())
                    current = StringBuilder()
                }
                val words = seg.split(" ")
                var sub = StringBuilder()
                for (w in words) {
                    if (sub.length + w.length + 1 > maxChunkLen && sub.isNotEmpty()) {
                        result.add(sub.toString().trim())
                        sub = StringBuilder()
                    }
                    if (sub.isNotEmpty()) sub.append(' ')
                    sub.append(w)
                }
                if (sub.isNotEmpty()) result.add(sub.toString().trim())
            } else if (current.length + seg.length + 1 <= maxChunkLen) {
                if (current.isNotEmpty()) current.append(' ')
                current.append(seg)
            } else {
                if (current.isNotEmpty()) result.add(current.toString().trim())
                current = StringBuilder(seg)
            }
        }
        if (current.isNotEmpty()) {
            result.add(current.toString().trim())
        }
        return result
    }
}
