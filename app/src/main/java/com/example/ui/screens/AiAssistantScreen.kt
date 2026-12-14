package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.repository.AiIslamicAssistantRepository
import com.example.data.repository.SpeechSegment
import com.example.ui.components.SheetDragHandle
import com.example.ui.theme.ArabicDisplayTextStyle
import com.example.ui.theme.DarkForestElevated
import com.example.ui.theme.ForestDark
import com.example.ui.theme.MasjidTheme
import com.example.ui.theme.StatusConflict
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.UrduBodyTextStyle
import com.example.ui.viewmodel.AssistantMessage
import com.example.ui.viewmodel.AssistantUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.ArrayDeque
import java.util.Locale

private val SUGGESTED_PROMPTS = listOf(
    "Masjid mein dakhil hone ki dua sunao",
    "مسجد میں داخل ہونے کی دعا سناؤ",
    "Which mosques are available in Kahuta?",
    "What are the Faraiz of Wudu?"
)

@Composable
fun AiAssistantScreen(
    uiState: AssistantUiState,
    messages: List<AssistantMessage>,
    recognizedSpeechPreview: String,
    autoSpeakEnabled: Boolean,
    buildSpeechSegments: (AssistantMessage) -> List<SpeechSegment>,
    onToggleAutoSpeak: () -> Unit,
    onListeningStarted: () -> Unit,
    onPartialSpeech: (String) -> Unit,
    onSpeechError: (String) -> Unit,
    onSpeechEndedWithoutResult: () -> Unit,
    onSpeakingStarted: () -> Unit,
    onSpeakingFinished: () -> Unit,
    onAskQuestion: (String, (List<SpeechSegment>) -> Unit) -> Unit,
    onClearConversation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sectionColors = MasjidTheme.sectionColors
    val listState = rememberLazyListState()
    var typedInput by remember { mutableStateOf("") }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    // Chained Multi-Language TTS queue (supports Arabic Dua pronunciation + Urdu + English)
    var ttsReady by remember { mutableStateOf(false) }
    val segmentQueue = remember { ArrayDeque<SpeechSegment>() }
    var speakNextSegmentRef by remember { mutableStateOf<() -> Unit>({}) }

    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                instance?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        scope.launch(Dispatchers.Main) { onSpeakingStarted() }
                    }

                    override fun onDone(utteranceId: String?) {
                        scope.launch(Dispatchers.Main) {
                            if (segmentQueue.isNotEmpty()) {
                                speakNextSegmentRef()
                            } else {
                                onSpeakingFinished()
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        scope.launch(Dispatchers.Main) {
                            if (segmentQueue.isNotEmpty()) {
                                speakNextSegmentRef()
                            } else {
                                onSpeakingFinished()
                            }
                        }
                    }
                })
            }
        }
        instance
    }

    val applyBestLocale: (String) -> Unit = remember(tts) {
        { tag ->
            val candidates = when (tag) {
                "ar-SA" -> listOf(
                    Locale.forLanguageTag("ar-SA"),
                    Locale.forLanguageTag("ar"),
                    Locale.forLanguageTag("ur-PK"),
                    Locale.US
                )
                "ur-PK" -> listOf(
                    Locale.forLanguageTag("ur-PK"),
                    Locale.forLanguageTag("ur"),
                    Locale.US
                )
                else -> listOf(Locale.US)
            }
            for (loc in candidates) {
                val res = tts.setLanguage(loc)
                if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                    break
                }
            }
        }
    }

    val speakNextSegment: () -> Unit = remember(tts, ttsReady) {
        {
            if (ttsReady && segmentQueue.isNotEmpty()) {
                val next = segmentQueue.poll()
                if (next != null) {
                    applyBestLocale(next.languageTag)
                    if (next.languageTag == "ar-SA") {
                        tts.setSpeechRate(0.88f)
                    } else {
                        tts.setSpeechRate(1.0f)
                    }
                    tts.speak(
                        next.text,
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "seg_${System.nanoTime()}"
                    )
                }
            }
        }
    }
    speakNextSegmentRef = speakNextSegment

    val speakSegments: (List<SpeechSegment>) -> Unit = remember(tts, ttsReady) {
        { segments ->
            if (ttsReady && segments.isNotEmpty()) {
                tts.stop()
                segmentQueue.clear()
                segmentQueue.addAll(segments)
                speakNextSegment()
            }
        }
    }

    val stopSpeaking: () -> Unit = remember(tts) {
        {
            segmentQueue.clear()
            tts.stop()
            onSpeakingFinished()
        }
    }

    // SpeechRecognizer setup with bilingual Urdu/English hint
    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                onListeningStarted()
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "Could not hear clearly. Tap mic or type below."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Listening timed out. Tap mic to try again."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required for voice input."
                    else -> "Voice input unavailable right now. You can type below."
                }
                onSpeechError(msg)
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = matches?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) {
                    onAskQuestion(spoken, speakSegments)
                } else {
                    onSpeechEndedWithoutResult()
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                if (partial.isNotBlank()) {
                    onPartialSpeech(partial)
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        onDispose {
            segmentQueue.clear()
            speechRecognizer?.destroy()
            tts.stop()
            tts.shutdown()
        }
    }

    val startVoiceCapture: () -> Unit = {
        stopSpeaking()
        if (speechRecognizer == null) {
            onSpeechError("On-device Speech Recognition is not available here. Type your question below.")
        } else {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra("android.speech.extra.EXTRA_ADDITIONAL_LANGUAGES", arrayOf("ur-PK", "en-US"))
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak in English or Urdu...")
            }
            onListeningStarted()
            speechRecognizer.startListening(intent)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            startVoiceCapture()
        } else {
            permissionDeniedNote = true
        }
    }

    LaunchedEffect(messages.size, uiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (uiState is AssistantUiState.Listening || uiState is AssistantUiState.Speaking) 1.15f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Clean Minimal Header: Title + New Chat + Auto-Speak toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Islamic Voice Agent",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = sectionColors.onSurfaceCard
                    )
                    Text(
                        text = "Auto-detects English & Urdu • Recites Duas",
                        style = MaterialTheme.typography.labelSmall,
                        color = sectionColors.amberAccent
                    )
                }
                IconButton(
                    onClick = onToggleAutoSpeak,
                    modifier = Modifier.testTag("ai_tts_toggle")
                ) {
                    Icon(
                        imageVector = if (autoSpeakEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = if (autoSpeakEnabled) "Mute automatic voice replies" else "Enable automatic voice replies",
                        tint = sectionColors.onSurfaceCard
                    )
                }
                OutlinedButton(
                    onClick = {
                        stopSpeaking()
                        onClearConversation()
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, sectionColors.amberAccent),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("ai_new_chat_btn")
                ) {
                    Icon(Icons.Default.AddComment, contentDescription = null, tint = sectionColors.amberAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Chat", style = MaterialTheme.typography.labelMedium, color = sectionColors.amberAccent)
                }
            }

            if (permissionDeniedNote) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusConflict.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.error_mic_permission),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Simple Chat Conversation Area
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = sectionColors.surfaceCardBg,
                            shadowElevation = 3.dp,
                            border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SheetDragHandle()
                                Text(
                                    text = "Assalamu Alaikum! Ask me anything in English or Urdu.",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = sectionColors.onSurfaceCard
                                )
                                Text(
                                    text = "Ask for Kahuta mosque timings, Deen Essentials, or ask me to recite any Masnoon Dua aloud.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sectionColors.onSurfaceCardMuted
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(SUGGESTED_PROMPTS) { prompt ->
                                        AssistChip(
                                            onClick = { onAskQuestion(prompt, speakSegments) },
                                            label = { Text(prompt) },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    AssistantBubble(
                        message = msg,
                        onReciteClick = { speakSegments(buildSpeechSegments(msg)) }
                    )
                }

                if (uiState is AssistantUiState.Streaming) {
                    item {
                        AssistantBubble(
                            message = AssistantMessage(
                                id = "streaming",
                                isUser = false,
                                text = uiState.partialText,
                                sourceLabel = "Responding..."
                            ),
                            onReciteClick = null
                        )
                    }
                }
            }

            // Focused Microphone Dock (#0C3B2E + #FFBA00)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = sectionColors.darkCardBg,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, sectionColors.highlightGold.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val statusLabel = when (uiState) {
                        AssistantUiState.Idle -> "Tap microphone to speak (English / Urdu)"
                        AssistantUiState.Listening -> "Listening... Speak clearly"
                        AssistantUiState.Loading -> "Processing your question..."
                        is AssistantUiState.Streaming -> "Responding..."
                        AssistantUiState.Speaking -> "Reciting response aloud..."
                        is AssistantUiState.Error -> uiState.message
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Surface(
                                shape = CircleShape,
                                color = sectionColors.highlightGold.copy(
                                    alpha = if (uiState is AssistantUiState.Listening || uiState is AssistantUiState.Speaking) 0.30f else 0.14f
                                ),
                                modifier = Modifier
                                    .size(78.dp)
                                    .scale(pulseScale)
                            ) {}
                            Surface(
                                onClick = {
                                    if (uiState is AssistantUiState.Listening) {
                                        speechRecognizer?.stopListening()
                                    } else {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            startVoiceCapture()
                                        } else {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                },
                                shape = CircleShape,
                                color = if (uiState is AssistantUiState.Listening) StatusConflict else sectionColors.highlightGold,
                                modifier = Modifier
                                    .size(64.dp)
                                    .testTag("ai_mic_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (uiState is AssistantUiState.Loading) {
                                        CircularProgressIndicator(
                                            color = ForestDark,
                                            strokeWidth = 3.dp,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (uiState is AssistantUiState.Listening) Icons.Default.Stop else Icons.Default.Mic,
                                            contentDescription = "Voice Microphone",
                                            tint = if (uiState is AssistantUiState.Listening) TextOnDark else ForestDark,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (uiState is AssistantUiState.Error) MaterialTheme.colorScheme.errorContainer else TextOnDark
                            )
                            if (recognizedSpeechPreview.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "\"$recognizedSpeechPreview\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sectionColors.highlightGold,
                                    maxLines = 2
                                )
                            }
                        }

                        if (uiState is AssistantUiState.Speaking) {
                            FilledTonalButton(
                                onClick = stopSpeaking,
                                modifier = Modifier.testTag("ai_stop_speaking_btn")
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Stop")
                            }
                        }
                    }
                }
            }

            // Compact Typed Input Fallback
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = typedInput,
                    onValueChange = { typedInput = it },
                    placeholder = { Text("Ask in English or Urdu...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = sectionColors.surfaceCardBg,
                        unfocusedContainerColor = sectionColors.surfaceCardBg,
                        focusedBorderColor = sectionColors.sageButton,
                        unfocusedBorderColor = sectionColors.surfaceCardBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_text_input")
                )
                Surface(
                    onClick = {
                        if (typedInput.isNotBlank() && uiState !is AssistantUiState.Loading) {
                            val q = typedInput
                            typedInput = ""
                            onAskQuestion(q, speakSegments)
                        }
                    },
                    shape = CircleShape,
                    color = sectionColors.sageButton,
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("ai_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send question",
                            tint = sectionColors.onSageButton
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.ai_disclaimer),
                style = MaterialTheme.typography.labelSmall,
                color = sectionColors.onSurfaceCardMuted
            )
        }
    }
}

@Composable
private fun AssistantBubble(
    message: AssistantMessage,
    onReciteClick: (() -> Unit)?
) {
    val arabicDua = message.arabicDuaText?.trim()
    val nonArabicBody = if (!arabicDua.isNullOrBlank()) {
        message.text.lines()
            .filterNot { it.trim() == arabicDua }
            .joinToString("\n")
            .trim()
    } else {
        message.text
    }

    val sectionColors = MasjidTheme.sectionColors
    val isUrduText = AiIslamicAssistantRepository.containsArabicOrUrduScript(nonArabicBody)
    val arabicPanelColor = if (sectionColors.isDark) DarkForestElevated else sectionColors.darkCardBg

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (message.isUser) sectionColors.sageButton else sectionColors.surfaceCardBg,
            shadowElevation = 2.dp,
            border = if (message.isUser) null else BorderStroke(1.dp, sectionColors.surfaceCardBorder),
            modifier = Modifier.widthIn(max = 560.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (!arabicDua.isNullOrBlank() && !message.isUser) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = arabicPanelColor,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = arabicDua,
                                style = ArabicDisplayTextStyle,
                                textAlign = TextAlign.Right,
                                color = TextOnDark,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                    if (nonArabicBody.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                if (nonArabicBody.isNotBlank()) {
                    if (isUrduText) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = nonArabicBody,
                                style = UrduBodyTextStyle,
                                color = if (message.isUser) TextOnDark else sectionColors.onSurfaceCard,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Text(
                            text = nonArabicBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (message.isUser) TextOnDark else sectionColors.onSurfaceCard
                        )
                    }
                }

                if (!message.isUser && (message.sourceLabel.isNotBlank() || onReciteClick != null)) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = message.sourceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = sectionColors.amberAccent,
                            modifier = Modifier.weight(1f)
                        )
                        if (onReciteClick != null) {
                            IconButton(
                                onClick = onReciteClick,
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("ai_recite_${message.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Recite aloud",
                                    tint = sectionColors.amberAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
