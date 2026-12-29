package com.molaplus.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MolaVoiceAssistant(
    context: Context,
    private val onListeningChanged: (Boolean) -> Unit,
    private val onCommand: (String) -> Unit
) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    private var ttsReady = false
    private var recognizer: SpeechRecognizer? = null

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("tr", "TR"))
            ttsReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    fun speak(text: String) {
        if (ttsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "mola_tts_${System.currentTimeMillis()}")
        }
    }

    fun greetingForTimeOfDay(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Günaydın, seni dinliyorum."
            in 12..17 -> "Merhaba, nasıl yardımcı olabilirim?"
            in 18..22 -> "İyi akşamlar, seni dinliyorum."
            else -> "İyi geceler, seni dinliyorum."
        }
    }

    fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            speak("Ses tanıma bu cihazda kullanılamıyor.")
            return
        }
        stopListening()
        recognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { onListeningChanged(true) }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { onListeningChanged(false) }
                override fun onError(error: Int) { onListeningChanged(false) }
                override fun onResults(results: Bundle?) {
                    onListeningChanged(false)
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val spoken = matches?.firstOrNull()?.trim().orEmpty()
                    if (spoken.isNotEmpty()) {
                        handleCommand(spoken)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Mola+ dinliyor...")
        }
        onListeningChanged(true)
        recognizer?.startListening(intent)
    }

    fun stopListening() {
        recognizer?.stopListening()
        recognizer?.destroy()
        recognizer = null
        onListeningChanged(false)
    }

    private fun handleCommand(raw: String) {
        val text = raw.lowercase(Locale("tr", "TR"))
        when {
            text.contains("saat") -> {
                val time = SimpleDateFormat("HH:mm", Locale("tr", "TR")).format(Date())
                speak("Şu an saat $time.")
            }
            text.contains("öner") || text.contains("ne dinleyeyim") -> {
                speak("Son dinlediğin radyoyu açıyorum.")
                onCommand("radio")
            }
            text.contains("radyo") -> {
                speak("Radyo açılıyor.")
                onCommand("radio")
            }
            text.contains("tv") || text.contains("televizyon") -> {
                speak("Televizyon kanalları açılıyor.")
                onCommand("tv")
            }
            text.contains("video") || text.contains("youtube") -> {
                speak("Video oynatıcı açılıyor.")
                onCommand("youtube")
            }
            text.contains("harita") || text.contains("rota") || text.contains("web") -> {
                speak("Harita ve web ekranı açılıyor.")
                onCommand("maps")
            }
            text.contains("ayar") || text.contains("renk") -> {
                speak("Ayarlar açılıyor.")
                onCommand("settings")
            }
            text.contains("dur") || text.contains("kapat") -> {
                speak("Tamam, duraklatıyorum.")
                onCommand("pause")
            }
            else -> {
                speak("$raw komutunu aldım.")
                onCommand("unknown:$raw")
            }
        }
    }

    fun release() {
        stopListening()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
