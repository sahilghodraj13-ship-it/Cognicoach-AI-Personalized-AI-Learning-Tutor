package com.example.voice

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import kotlin.math.sqrt

data class VoiceUiState(
    val isListening: Boolean = false,
    val isDirectRecording: Boolean = false,
    val partialTranscript: String = "",
    val rmsLevel: Float = 0f,
    val audioDetected: Boolean = false,
    val isSpeaking: Boolean = false,
    val activeSpeakingMessageId: Long? = null,
    val isTtsReady: Boolean = false,
    val ttsStatusText: String = "Initializing audio...",
    val isSttAvailable: Boolean = false,
    val shouldOfferSystemVoiceFallback: Boolean = false,
    val errorMessage: String? = null
)

class VoiceCoachManager(private val context: Context) {

    private val _state = MutableStateFlow(
        VoiceUiState(
            isSttAvailable = SpeechRecognizer.isRecognitionAvailable(context)
        )
    )
    val state: StateFlow<VoiceUiState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var ttsEngineRetryAttempted = false
    private var currentLanguageTag: String = "en-IN"
    private var loadedTtsLanguage: String = "en"
    private var onPartialTranscriptCallback: ((String) -> Unit)? = null
    private var onFinalTranscriptCallback: ((String) -> Unit)? = null

    private var maxRmsDbInSession: Float = -10f
    private var lastPartialInSession: String = ""

    private var audioRecord: AudioRecord? = null
    private var recordJob: Job? = null
    private var recordedPcmBuffer = ByteArrayOutputStream()
    private var recordedPeakAmplitude = 0

    init {
        initTextToSpeech(preferredEngine = null)
    }

    fun setLanguageTag(tag: String) {
        val cleaned = tag.trim().ifBlank { "en-IN" }
        if (cleaned == currentLanguageTag) return
        currentLanguageTag = cleaned
        applyTtsLanguage(textToSpeech)
    }

    private fun applyTtsLanguage(tts: TextToSpeech?): Locale? {
        tts ?: return null
        val desired = Locale.forLanguageTag(currentLanguageTag)
        val baseLang = Locale(desired.language)
        val candidates = listOf(desired, baseLang, Locale.forLanguageTag("en-IN"), Locale.getDefault(), Locale.US, Locale.ENGLISH)
        for (loc in candidates) {
            if (loc.language.isBlank()) continue
            val res = tts.setLanguage(loc)
            if (res >= TextToSpeech.LANG_AVAILABLE) {
                loadedTtsLanguage = loc.language
                val note = if (loc.language == desired.language) {
                    "Voice Out Ready (${loc.displayLanguage})"
                } else {
                    "Voice Out (${loc.displayLanguage} fallback)"
                }
                _state.update { it.copy(isTtsReady = true, ttsStatusText = note) }
                return loc
            }
        }
        return null
    }

    private fun initTextToSpeech(preferredEngine: String?) {
        runCatching {
            textToSpeech?.shutdown()
            val listener = TextToSpeech.OnInitListener { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val tts = textToSpeech ?: return@OnInitListener
                    tts.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )

                    val selectedLocale = applyTtsLanguage(tts)
                    if (selectedLocale == null) {
                        if (!ttsEngineRetryAttempted) {
                            ttsEngineRetryAttempted = true
                            initTextToSpeech("com.google.android.tts")
                            return@OnInitListener
                        }
                        _state.update {
                            it.copy(
                                isTtsReady = false,
                                ttsStatusText = "No TTS voice pack installed"
                            )
                        }
                        return@OnInitListener
                    }

                    tts.setSpeechRate(0.98f)
                    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _state.update { it.copy(isSpeaking = true) }
                        }

                        override fun onDone(utteranceId: String?) {
                            _state.update { it.copy(isSpeaking = false, activeSpeakingMessageId = null) }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _state.update {
                                it.copy(
                                    isSpeaking = false,
                                    activeSpeakingMessageId = null,
                                    errorMessage = "Device audio playback failed for Text-to-Speech."
                                )
                            }
                        }
                    })
                } else {
                    if (!ttsEngineRetryAttempted && preferredEngine == null) {
                        ttsEngineRetryAttempted = true
                        initTextToSpeech("com.google.android.tts")
                    } else {
                        _state.update {
                            it.copy(
                                isTtsReady = false,
                                ttsStatusText = "TTS engine unavailable on device"
                            )
                        }
                    }
                }
            }

            textToSpeech = if (preferredEngine != null) {
                TextToSpeech(context.applicationContext, listener, preferredEngine)
            } else {
                TextToSpeech(context.applicationContext, listener)
            }
        }.onFailure {
            _state.update {
                it.copy(isTtsReady = false, ttsStatusText = "TTS initialization error")
            }
        }
    }

    private fun ensureSpeechRecognizer(): SpeechRecognizer? {
        if (speechRecognizer == null) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        maxRmsDbInSession = -10f
                        lastPartialInSession = ""
                        _state.update {
                            it.copy(
                                isListening = true,
                                partialTranscript = "",
                                audioDetected = false,
                                shouldOfferSystemVoiceFallback = false,
                                errorMessage = null
                            )
                        }
                    }

                    override fun onBeginningOfSpeech() {
                        _state.update { it.copy(audioDetected = true) }
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        if (rmsdB > maxRmsDbInSession) {
                            maxRmsDbInSession = rmsdB
                        }
                        val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                        _state.update {
                            it.copy(
                                rmsLevel = normalized,
                                audioDetected = it.audioDetected || rmsdB > 1.5f
                            )
                        }
                    }

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        _state.update { it.copy(isListening = false, rmsLevel = 0f) }
                    }

                    override fun onError(error: Int) {
                        val salvaged = lastPartialInSession.trim()
                        if ((error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) &&
                            salvaged.isNotBlank()
                        ) {
                            lastPartialInSession = ""
                            _state.update {
                                it.copy(
                                    isListening = false,
                                    partialTranscript = "",
                                    rmsLevel = 0f,
                                    errorMessage = null
                                )
                            }
                            onFinalTranscriptCallback?.invoke(salvaged)
                            return
                        }

                        val hadAudio = _state.value.audioDetected || maxRmsDbInSession > 1.5f
                        val msg = when (error) {
                            SpeechRecognizer.ERROR_AUDIO ->
                                "Microphone audio unavailable. Use 'Record Audio' or type below."
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                                "Microphone permission is required for voice input."
                            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                                "System speech service offline. Try 'Record Audio' or type below."
                            SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                                if (hadAudio) {
                                    "Audio heard, but system speech didn't match words. Try 'Record Audio' (Gemini) or Voice Dialog."
                                } else {
                                    "No microphone audio reached Android. Check browser/emulator mic permission, or use 'Record Audio'."
                                }
                            }
                            SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                                "Voice recognizer resetting—please tap mic again."
                            else ->
                                "System speech unavailable ($error). Try 'Record Audio' or Voice Dialog."
                        }
                        _state.update {
                            it.copy(
                                isListening = false,
                                rmsLevel = 0f,
                                shouldOfferSystemVoiceFallback = error != SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS,
                                errorMessage = msg
                            )
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull()?.trim().orEmpty().ifBlank { lastPartialInSession.trim() }
                        lastPartialInSession = ""
                        _state.update {
                            it.copy(
                                isListening = false,
                                partialTranscript = "",
                                rmsLevel = 0f,
                                shouldOfferSystemVoiceFallback = false,
                                errorMessage = null
                            )
                        }
                        if (text.isNotBlank()) {
                            onFinalTranscriptCallback?.invoke(text)
                        } else {
                            _state.update {
                                it.copy(
                                    shouldOfferSystemVoiceFallback = true,
                                    errorMessage = "No words transcribed. Try 'Record Audio' or Voice Dialog."
                                )
                            }
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull().orEmpty().trim()
                        if (partial.isNotBlank()) {
                            lastPartialInSession = partial
                            _state.update { it.copy(partialTranscript = partial, audioDetected = true) }
                            onPartialTranscriptCallback?.invoke(partial)
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }
        }
        return speechRecognizer
    }

    fun buildRecognizerIntent(): Intent {
        val tag = currentLanguageTag.ifBlank { Locale.getDefault().toLanguageTag() }
        val langName = com.example.curriculum.LanguageCatalog.byCode(tag).name
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, tag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, tag)
            putExtra("android.speech.extra.EXTRA_ADDITIONAL_LANGUAGES", arrayOf(tag, "en-IN"))
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 4500L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2400L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1900L)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak in $langName...")
        }
    }

    fun startListening(
        onPartialResult: ((String) -> Unit)? = null,
        onFinalResult: (String) -> Unit
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _state.update {
                it.copy(
                    isSttAvailable = false,
                    shouldOfferSystemVoiceFallback = true,
                    errorMessage = "System speech service unavailable on this device. Use 'Record Audio' or type below."
                )
            }
            return
        }

        stopSpeaking()
        onPartialTranscriptCallback = onPartialResult
        onFinalTranscriptCallback = onFinalResult
        maxRmsDbInSession = -10f
        lastPartialInSession = ""

        runCatching {
            val recognizer = ensureSpeechRecognizer() ?: error("Recognizer unavailable")
            if (_state.value.isListening) {
                recognizer.cancel()
            }
            _state.update {
                it.copy(
                    isListening = true,
                    audioDetected = false,
                    errorMessage = null,
                    shouldOfferSystemVoiceFallback = false
                )
            }
            recognizer.startListening(buildRecognizerIntent())
        }.onFailure {
            _state.update {
                it.copy(
                    isListening = false,
                    shouldOfferSystemVoiceFallback = true,
                    errorMessage = "Could not start system speech input. Use 'Record Audio' or type below."
                )
            }
        }
    }

    fun stopListening() {
        runCatching { speechRecognizer?.stopListening() }
        _state.update { it.copy(isListening = false, rmsLevel = 0f) }
    }

    @SuppressLint("MissingPermission")
    fun startDirectAudioRecording() {
        stopListening()
        stopSpeaking()
        val sampleRate = 16000
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        runCatching {
            val recorder = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf
            )
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                recorder.release()
                error("Microphone AudioRecord failed to initialize")
            }

            recordedPcmBuffer = ByteArrayOutputStream()
            recordedPeakAmplitude = 0
            audioRecord = recorder
            recorder.startRecording()

            _state.update {
                it.copy(
                    isDirectRecording = true,
                    audioDetected = false,
                    rmsLevel = 0f,
                    errorMessage = null
                )
            }

            recordJob?.cancel()
            recordJob = scope.launch {
                val buffer = ShortArray(1024)
                val byteBuf = ByteArray(buffer.size * 2)
                while (isActive && _state.value.isDirectRecording) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        var sumSq = 0.0
                        for (i in 0 until read) {
                            val s = buffer[i].toInt()
                            val absVal = kotlin.math.abs(s)
                            if (absVal > recordedPeakAmplitude) recordedPeakAmplitude = absVal
                            sumSq += s * s.toDouble()
                            byteBuf[i * 2] = (s and 0xFF).toByte()
                            byteBuf[i * 2 + 1] = ((s shr 8) and 0xFF).toByte()
                        }
                        recordedPcmBuffer.write(byteBuf, 0, read * 2)
                        val rms = sqrt(sumSq / read).toFloat()
                        val norm = (rms / 6000f).coerceIn(0f, 1f)
                        _state.update {
                            it.copy(
                                rmsLevel = norm,
                                audioDetected = it.audioDetected || recordedPeakAmplitude > 250
                            )
                        }
                    }
                }
            }
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isDirectRecording = false,
                    errorMessage = "Mic recording failed: ${err.message ?: "Hardware unavailable"}"
                )
            }
        }
    }

    /**
     * Stops direct recording and returns (wavBytes, hasNonZeroAudio).
     */
    fun stopDirectAudioRecording(): Pair<ByteArray, Boolean> {
        _state.update { it.copy(isDirectRecording = false, rmsLevel = 0f) }
        recordJob?.cancel()
        runCatching {
            audioRecord?.stop()
            audioRecord?.release()
        }
        audioRecord = null
        val pcm = recordedPcmBuffer.toByteArray()
        val hasAudio = recordedPeakAmplitude > 250 && pcm.size > 3200
        return wrapPcmAsWav(pcm, sampleRate = 16000) to hasAudio
    }

    private fun wrapPcmAsWav(pcmData: ByteArray, sampleRate: Int): ByteArray {
        val totalDataLen = pcmData.size + 36
        val byteRate = sampleRate * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(totalDataLen)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1.toShort()) // PCM
            putShort(1.toShort()) // Mono
            putInt(sampleRate)
            putInt(byteRate)
            putShort(2.toShort())
            putShort(16.toShort())
            put("data".toByteArray())
            putInt(pcmData.size)
        }.array()
        return header + pcmData
    }

    fun speak(messageId: Long, rawText: String, isAutoTriggered: Boolean = false) {
        if (!_state.value.isTtsReady) {
            if (!isAutoTriggered) {
                _state.update {
                    it.copy(errorMessage = "Audio voice output unavailable (${_state.value.ttsStatusText}). Check device TTS settings or emulator audio.")
                }
            }
            return
        }
        val cleanText = cleanForSpeech(rawText)
        if (cleanText.isBlank()) return
        _state.update { it.copy(isSpeaking = true, activeSpeakingMessageId = messageId, errorMessage = null) }
        val result = textToSpeech?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "msg_$messageId")
        if (result == TextToSpeech.ERROR) {
            _state.update {
                it.copy(
                    isSpeaking = false,
                    activeSpeakingMessageId = null,
                    errorMessage = "Failed to play voice output on this device."
                )
            }
        }
    }

    fun testVoiceOutput() {
        speak(-1L, "CogniCoach voice output is working. Ask me any science question!")
    }

    fun stopSpeaking() {
        runCatching { textToSpeech?.stop() }
        _state.update { it.copy(isSpeaking = false, activeSpeakingMessageId = null) }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null, shouldOfferSystemVoiceFallback = false) }
    }

    private fun cleanForSpeech(text: String): String {
        return text
            .replace("•", "")
            .replace("**", "")
            .replace("`", "")
            .replace("→", " leads to ")
            .replace("∝", " is proportional to ")
            .replace("Δ", " delta ")
            .replace("²", " squared")
            .trim()
    }

    fun destroy() {
        recordJob?.cancel()
        scope.cancel()
        runCatching { audioRecord?.release() }
        audioRecord = null
        runCatching { speechRecognizer?.destroy() }
        speechRecognizer = null
        runCatching {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        }
        textToSpeech = null
    }
}
