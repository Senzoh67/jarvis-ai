
package com.jarvis.mk3

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var statusText: TextView
    private lateinit var responseText: TextView
    private lateinit var listenButton: Button

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false
    private var isListening = false

    private val audioPermissionCode = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Firebase.
        FirebaseApp.initializeApp(this)

        // Install Firebase App Check Debug Provider.
        val appCheck = FirebaseAppCheck.getInstance()

        appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )

        // Request an App Check token to trigger the debug provider.
        appCheck.getAppCheckToken(false)
            .addOnSuccessListener {
                Log.d(
                    "JARVIS_AppCheck",
                    "App Check token request succeeded."
                )
            }
            .addOnFailureListener { exception ->
                Log.e(
                    "JARVIS_AppCheck",
                    "App Check token request failed.",
                    exception
                )
            }

        textToSpeech = TextToSpeech(this, this)

        createInterface()
        setupSpeechRecognition()
    }

    private fun createInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 40, 32, 40)
            setBackgroundColor(0xFF071225.toInt())
        }

        val title = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 32f
            gravity = Gravity.CENTER
            setTextColor(0xFF55DFFF.toInt())
        }

        val subtitle = TextView(this).apply {
            text = "MARK III • NATIVE VOICE SYSTEM"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(0xFF9BAFC8.toInt())
        }

        statusText = TextView(this).apply {
            text = "SYSTEM ONLINE"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(0xFF55DFFF.toInt())
        }

        responseText = TextView(this).apply {
            text = "Good day. JARVIS is ready."
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
        }

        listenButton = Button(this).apply {
            text = "ACTIVATE JARVIS"
            textSize = 16f
            setOnClickListener {
                startListening()
            }
        }

        val helpText = TextView(this).apply {
            text = "Try: Hello Jarvis, What time is it, Open YouTube, Open Chrome."
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(0xFF9BAFC8.toInt())
        }

        root.addView(title)
        root.addView(subtitle, spacingParams(12))
        root.addView(statusText, spacingParams(36))
        root.addView(responseText, spacingParams(24))
        root.addView(listenButton, spacingParams(32))
        root.addView(helpText, spacingParams(24))

        setContentView(root)
    }

    private fun spacingParams(top: Int): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = top
        }
    }

    private fun setupSpeechRecognition() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            statusText.text = "VOICE RECOGNITION UNAVAILABLE"
            listenButton.isEnabled = false
            return
        }

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)

        speechRecognizer?.setRecognitionListener(
            object : RecognitionListener {

                override fun onReadyForSpeech(params: Bundle?) {
                    statusText.text = "LISTENING..."
                    listenButton.text = "LISTENING..."
                    isListening = true
                }

                override fun onBeginningOfSpeech() {
                    statusText.text = "HEARING YOUR VOICE"
                }

                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    statusText.text = "PROCESSING..."
                }

                override fun onError(error: Int) {
                    isListening = false
                    listenButton.text = "ACTIVATE JARVIS"
                    statusText.text = "VOICE INPUT ERROR"
                    responseText.text = "Please try speaking again."
                }

                override fun onResults(results: Bundle?) {
                    isListening = false
                    listenButton.text = "ACTIVATE JARVIS"

                    val matches = results?.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                    )

                    val command = matches?.firstOrNull()

                    if (command.isNullOrBlank()) {
                        respond("I didn't catch that. Please repeat.")
                    } else {
                        processCommand(command)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            }
        )
    }

    private fun startListening() {
        if (isListening) {
            speechRecognizer?.cancel()
            isListening = false
            listenButton.text = "ACTIVATE JARVIS"
            statusText.text = "SYSTEM ONLINE"
            return
        }

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                audioPermissionCode
            )
            return
        }

        val intent = Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        ).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault()
            )
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Speak to JARVIS"
            )
        }

        try {
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            statusText.text = "VOICE SYSTEM ERROR"
            respond("Voice recognition could not start.")
        }
    }

    private fun processCommand(rawCommand: String) {
        val command = rawCommand.lowercase(Locale.getDefault()).trim()

        responseText.text = "You said: $rawCommand"

        when {
            command.contains("hello") ||
            command.contains("hi jarvis") -> {
                respond("Good day. How may I assist you?")
            }

            command.contains("your name") -> {
                respond("I am JARVIS, your Mark Three assistant.")
            }

            command.contains("how are you") ||
            command.contains("status") -> {
                respond("All systems are operational.")
            }

            command.contains("time") -> {
                val time = SimpleDateFormat(
                    "hh:mm a",
                    Locale.getDefault()
                ).format(Date())

                respond("The current time is $time.")
            }

            command.contains("date") ||
            command.contains("today") -> {
                val date = SimpleDateFormat(
                    "EEEE, dd MMMM yyyy",
                    Locale.getDefault()
                ).format(Date())

                respond("Today is $date.")
            }

            command.contains("open youtube") -> {
                openApp("com.google.android.youtube", "YouTube")
            }

            command.contains("open chrome") -> {
                openApp("com.android.chrome", "Chrome")
            }

            command.contains("open settings") -> {
                try {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                    respond("Opening device settings.")
                } catch (e: Exception) {
                    respond("I could not open settings.")
                }
            }

            command.contains("help") -> {
                respond(
                    "You can ask me the time and date, or ask me to open YouTube, Chrome, or Settings."
                )
            }

            else -> {
                respond(
                    "I heard you say: $rawCommand. My conversational AI connection is not configured yet."
                )
            }
        }
    }

    private fun openApp(packageName: String, appName: String) {
        val launchIntent =
            packageManager.getLaunchIntentForPackage(packageName)

        if (launchIntent != null) {
            respond("Opening $appName.")
            startActivity(launchIntent)
        } else {
            respond("$appName is not available on this device.")
        }
    }

    private fun respond(message: String) {
        responseText.text = message
        statusText.text = "SYSTEM ONLINE"

        if (ttsReady) {
            textToSpeech?.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "JARVIS_RESPONSE"
            )
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = textToSpeech?.setLanguage(Locale.US)

            ttsReady =
                result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED

            if (ttsReady) {
                textToSpeech?.setSpeechRate(0.92f)
                textToSpeech?.setPitch(0.88f)
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == audioPermissionCode) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                startListening()
            } else {
                Toast.makeText(
                    this,
                    "Microphone permission is required.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null

        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null

        super.onDestroy()
    }
}
