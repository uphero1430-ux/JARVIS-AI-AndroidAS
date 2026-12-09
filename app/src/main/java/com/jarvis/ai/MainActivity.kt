
package com.jarvis.ai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            JarvisScreen()
        }
    }
}

@Composable
fun JarvisScreen() {

    val context = androidx.compose.ui.platform.LocalContext.current

    var listening by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Hello! I am JARVIS.") }
    var status by remember { mutableStateOf("READY TO ASSIST") }

    val tts = remember {
        TextToSpeech(context, null)
    }

    LaunchedEffect(tts) {
        tts.language = Locale("hi", "IN")
    }

    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    val speechIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
    }

    DisposableEffect(recognizer) {

        recognizer?.setRecognitionListener(object : RecognitionListener {

            override fun onReadyForSpeech(params: Bundle?) {
                status = "LISTENING..."
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {}

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                listening = false
                status = "PROCESSING..."
            }

            override fun onError(error: Int) {
                listening = false
                status = "TAP TO TRY AGAIN"
            }

            override fun onResults(results: Bundle?) {
                listening = false

                val words = results?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                )

                val spokenText = words?.firstOrNull()

                if (!spokenText.isNullOrBlank()) {
                    message = spokenText
                    status = "COMMAND RECEIVED"

                 val reply = CommandHandler.handle(context, spokenText)
                    message = reply

                    tts.speak(
                        reply,
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "jarvis_reply"
                    )
                } else {
                    status = "NO VOICE DETECTED"
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {}

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        onDispose {
            recognizer?.destroy()
            tts.stop()
            tts.shutdown()
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                listening = true
                recognizer?.startListening(speechIntent)
            } else {
                status = "MICROPHONE PERMISSION DENIED"
            }
        }

    val background = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF07172B),
            Color(0xFF020611),
            Color(0xFF000000)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "JARVIS AI",
                color = Color(0xFF35D9FF),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "YOUR PERSONAL AI ASSISTANT",
                color = Color.LightGray,
                fontSize = 11.sp,
                letterSpacing = 3.sp
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(210.dp)
                    .background(
                        Color(0xFF092D49),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {

                Box(
                    modifier = Modifier
                        .size(165.dp)
                        .background(
                            Color(0xFF10547A),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = if (listening) "◉" else "✦",
                        color = Color(0xFF51E5FF),
                        fontSize = 85.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = status,
                color = Color(0xFF42DFFF),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = message,
                color = Color.White,
                fontSize = 17.sp
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Button(
                onClick = {
                    if (recognizer == null) {
                        status = "VOICE RECOGNITION NOT AVAILABLE"
                    } else if (
                        context.checkSelfPermission(
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        listening = true
                        recognizer.startListening(speechIntent)
                    } else {
                        permissionLauncher.launch(
                            Manifest.permission.RECORD_AUDIO
                        )
                    }
                },
                modifier = Modifier
                    .size(110.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF087EA4)
                )
            ) {
                Text(
                    text = "🎙",
                    fontSize = 42.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "TAP TO SPEAK",
                color = Color.White,
                fontSize = 13.sp,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "POWERED BY JARVIS AI",
                color = Color.Gray,
                fontSize = 10.sp
            )
        }
    }
}
