package com.astra.app.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.text.NumberFormat
import java.util.Locale
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricSpinner
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.ElectricTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.astra.app.data.ai.AstraAiActionExecutor
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.model.MealType
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AiCitationsStrip
import com.astra.app.ui.components.AiVisualBlocksSection
import com.astra.app.ui.components.AstraAiAvatar
import com.astra.app.ui.components.AstraBrandDefaults
import com.astra.app.ui.components.AstraLogoMark
import com.astra.app.ui.components.ExerciseDemoPlayer
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import kotlin.math.max
import kotlin.math.roundToInt

@Suppress("UNUSED_PARAMETER")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCoachScreen(
    state: AstraUiState,
    onSendPrompt: (String) -> Unit,
    onClearChat: () -> Unit,
    onSaveApiKey: (String) -> Unit,
    onQuickLogSuggestedFood: (FoodItemEntity, MealType) -> Unit = { _, _ -> },
    onApplyAiAction: (Long, Int, String) -> Unit = { _, _, _ -> },
    onDismissAiAction: (Long, Int) -> Unit = { _, _ -> },
    onExecuteAdHocAction: (String) -> Unit = {},
    initialPrompt: String? = null,
    onConsumeInitialPrompt: () -> Unit = {},
    onBack: () -> Unit = {},
    onOpenSettings: (() -> Unit)? = null,
    isAuthenticated: Boolean = false,
    authBusy: Boolean = false,
    authError: String? = null,
    onSignInWithGoogle: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var input by rememberSaveable { mutableStateOf("") }
    var showKeyDialog by remember { mutableStateOf(false) }
    var demoSheetExercise by remember { mutableStateOf<Pair<ExerciseEntity?, String>?>(null) }
    var speakReplies by rememberSaveable { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var voiceStatusHint by remember { mutableStateOf<String?>(null) }
    var lastSpokenMessageId by rememberSaveable { mutableStateOf(-1L) }

    LaunchedEffect(initialPrompt) {
        val seed = initialPrompt?.trim()
        if (!seed.isNullOrEmpty()) {
            input = seed
            onConsumeInitialPrompt()
        }
    }

    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.getDefault()
                ttsReady = true
            }
        }
        engine
    }
    DisposableEffect(tts) {
        onDispose {
            runCatching { tts.stop() }
            runCatching { tts.shutdown() }
        }
    }

    LaunchedEffect(state.aiMessages.lastOrNull()?.id, speakReplies, ttsReady) {
        if (!speakReplies || !ttsReady) return@LaunchedEffect
        val latest = state.aiMessages.lastOrNull { it.role == "assistant" } ?: return@LaunchedEffect
        if (latest.id != lastSpokenMessageId && latest.content.isNotBlank()) {
            lastSpokenMessageId = latest.id
            val cleanSpeech = latest.content.replace(Regex("[*_`#]"), " ").trim()
            runCatching { tts.speak(cleanSpeech, TextToSpeech.QUEUE_FLUSH, null, "astra_${latest.id}") }
        }
    }

    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    DisposableEffect(context) {
        onDispose {
            runCatching { speechRecognizer?.destroy() }
            speechRecognizer = null
        }
    }

    fun startVoiceCapture() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            voiceStatusHint = "On-device speech recognition not available on this device."
            return
        }
        runCatching { speechRecognizer?.destroy() }
        val sr = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = sr
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                voiceStatusHint = "Listening... speak your question"
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isListening = false
            }

            override fun onError(error: Int) {
                isListening = false
                voiceStatusHint = if (error == SpeechRecognizer.ERROR_NO_MATCH) {
                    "Didn't catch that — tap mic to try again."
                } else {
                    null
                }
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                voiceStatusHint = null
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim()
                if (!spoken.isNullOrEmpty()) {
                    input = ""
                    onSendPrompt(spoken)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim()
                if (!partial.isNullOrEmpty()) {
                    input = partial
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        isListening = true
        sr.startListening(recognizerIntent)
    }

    val audioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceCapture()
        } else {
            voiceStatusHint = "Microphone permission is required for hands-free voice input."
        }
    }

    val targets = state.targets
    val remCal = max(0, (targets?.calorieTarget ?: 2000) - state.totalCalories)
    val remProtein = max(0.0, (targets?.proteinTargetG ?: 120) - state.totalProteinG)
    val completedWorkoutsCount = remember(state.workoutSessions) {
        state.workoutSessions.count { it.completedAt != null }
    }
    val firstName = remember(state.profile?.name) {
        val raw = state.profile?.name?.trim().orEmpty()
        if (raw.isBlank() ||
            raw.equals("ASTRA Athlete", ignoreCase = true) ||
            raw.equals("ASTRA", ignoreCase = true) ||
            raw.equals("Athlete", ignoreCase = true)
        ) {
            null
        } else {
            raw.split(Regex("\\s+")).firstOrNull()?.takeIf { it.isNotBlank() }
        }
    }
    val greetingHeadline = if (firstName != null) {
        "How can I help, $firstName?"
    } else {
        "How can I help today?"
    }
    val intFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val listState = rememberLazyListState()
    val accent = AstraTheme.colors.accentPrimary

    val isOnline = state.aiConnectionOnline == true || (!state.aiServerSettings.useSelfHostedAi && state.hasGeminiKey)
    val statusDotColor = if (isOnline) Color(0xFF22C55E) else Color(0xFFF59E0B)

    LaunchedEffect(state.aiMessages.size, state.aiBusy, state.aiStreamingReply.length) {
        val totalItems = state.aiMessages.size + if (state.aiBusy) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding()
    ) {
        // Single Clean 56.dp Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
                AstraLogoMark(size = 22.dp, tint = AstraBrandDefaults.logoTint())
                Text(
                    text = "ASTRA AI",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isAuthenticated) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusDotColor)
                    )
                }
            }

            if (isAuthenticated) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            runCatching { tts.stop() }
                            onClearChat()
                        },
                        enabled = state.aiMessages.isNotEmpty(),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = "New chat",
                            tint = if (state.aiMessages.isNotEmpty()) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val next = !speakReplies
                            speakReplies = next
                            if (!next) runCatching { tts.stop() }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (speakReplies) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (speakReplies) "Voice readout on" else "Voice readout off",
                            tint = if (speakReplies) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (onOpenSettings != null) {
                                onOpenSettings()
                            } else {
                                showKeyDialog = true
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "AI Coach settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = AstraTheme.colors.divider.copy(alpha = 0.55f))

        if (!isAuthenticated) {
            AiCoachSignInGate(
                accent = accent,
                authBusy = authBusy,
                authError = authError,
                onSignInWithGoogle = onSignInWithGoogle,
                onNotNow = onBack,
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (state.aiMessages.isEmpty() && !state.aiBusy) {
                item(key = "editorial_welcome") {
                    Column(
                        modifier = Modifier
                            .fillParentMaxHeight()
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val brandInk = AstraBrandDefaults.logoTint()
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            brandInk.copy(alpha = if (AstraTheme.colors.isDark) 0.10f else 0.07f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            AstraLogoMark(size = 54.dp, tint = brandInk)
                        }

                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = greetingHeadline,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, AstraTheme.colors.cardBorder)
                        ) {
                            Text(
                                text = "${intFmt.format(remCal)} kcal left · ${remProtein.roundToInt()}g protein · $completedWorkoutsCount workout${if (completedWorkoutsCount == 1) "" else "s"}",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        Spacer(Modifier.height(22.dp))

                        val starterCards = remember(remCal, remProtein) {
                            listOf(
                                Triple("Plan today's workout", Icons.Rounded.FitnessCenter, "Plan today's workout"),
                                Triple("Hit my remaining protein", Icons.Rounded.Restaurant, "Help me hit my remaining ${remProtein.roundToInt()}g protein in ${intFmt.format(remCal)} kcal"),
                                Triple("Analyze my last 7 days", Icons.Rounded.BarChart, "Analyze my last 7 days"),
                                Triple("Improve my recovery", Icons.Rounded.DarkMode, "Improve my recovery")
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            starterCards.chunked(2).forEach { rowCards ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowCards.forEach { (label, icon, prompt) ->
                                        StarterBentoCard(
                                            label = label,
                                            icon = icon,
                                            accent = accent,
                                            onClick = { onSendPrompt(prompt) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                items(state.aiMessages, key = { it.id }) { msg ->
                    val isUser = msg.role == "user"
                    if (isUser) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp,
                                    bottomStart = 20.dp,
                                    bottomEnd = 6.dp
                                ),
                                color = AstraTheme.colors.contrastHeroCard,
                                contentColor = AstraTheme.colors.contrastHeroContent,
                                modifier = Modifier.widthIn(max = 300.dp)
                            ) {
                                Text(
                                    text = msg.content,
                                    fontSize = 15.sp,
                                    lineHeight = 21.sp,
                                    color = AstraTheme.colors.contrastHeroContent,
                                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp)
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AstraAiAvatar(size = 18.dp, pulsing = false, tint = AstraBrandDefaults.logoTint())
                                Text(
                                    text = msg.sourceLabel.ifBlank { "ASTRA AI" },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            val formattedBody = remember(msg.content) {
                                formatEditorialMarkdown(msg.content)
                            }
                            Text(
                                text = formattedBody,
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            val rich = state.aiMessagePayloads[msg.id]
                            if (rich != null && rich.uiBlocksJson.isNotEmpty()) {
                                AiVisualBlocksSection(
                                    uiBlocksJson = rich.uiBlocksJson,
                                    exercisesCatalog = state.exercises,
                                    onSaveWorkoutPlan = onExecuteAdHocAction,
                                    onOpenExerciseDemo = { matchedExercise, fallbackName ->
                                        demoSheetExercise = matchedExercise to fallbackName
                                    }
                                )
                            }
                            if (rich != null && rich.citations.isNotEmpty()) {
                                AiCitationsStrip(citations = rich.citations)
                            }
                            if (rich != null && rich.appActionsJson.isNotEmpty()) {
                                rich.appActionsJson.forEachIndexed { actionIdx, rawActionJson ->
                                    if (actionIdx !in rich.dismissedActionIndices) {
                                        val parsedAction = AstraAiActionExecutor.parseAction(rawActionJson)
                                        if (parsedAction != null) {
                                            val isApplied = actionIdx in rich.appliedActionIndices
                                            BentoCard(
                                                cornerRadius = 14.dp,
                                                contentPadding = 12.dp,
                                                borderColor = if (isApplied) {
                                                    AstraTheme.colors.success.copy(alpha = 0.55f)
                                                } else {
                                                    accent.copy(alpha = 0.45f)
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = parsedAction.actionTitle,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = FontWeight.Bold,
                                                            color = accent
                                                        )
                                                        if (isApplied) {
                                                            ElectricStatusBadge(label = "✓ Applied", active = true)
                                                        }
                                                    }
                                                    Text(
                                                        text = parsedAction.previewDescription,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (!isApplied) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            ElectricButton(
                                                                text = "Apply",
                                                                primaryAccent = true,
                                                                onClick = {
                                                                    onApplyAiAction(msg.id, actionIdx, rawActionJson)
                                                                },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                            ElectricButton(
                                                                text = "Dismiss",
                                                                onClick = { onDismissAiAction(msg.id, actionIdx) },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (state.aiBusy) {
                item(key = "ai_thinking") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AstraAiAvatar(size = 18.dp, pulsing = true, tint = AstraBrandDefaults.logoTint())
                            Text(
                                text = state.aiStatusMessage.ifBlank { "Thinking..." },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (state.aiStreamingReply.isNotBlank()) {
                            val streamBody = remember(state.aiStreamingReply) {
                                formatEditorialMarkdown(state.aiStreamingReply)
                            }
                            Text(
                                text = streamBody,
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Unified Floating Pill Composer
        val hint = voiceStatusHint
        if (!hint.isNullOrBlank()) {
            Text(
                text = hint,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 2.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, AstraTheme.colors.cardBorder),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (input.isEmpty()) {
                        Text(
                            text = if (isListening) "Listening..." else "Ask ASTRA anything...",
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        maxLines = 4,
                        textStyle = TextStyle(
                            fontSize = 15.sp,
                            lineHeight = 21.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val pulseAlpha = if (isListening) {
                    val trans = rememberInfiniteTransition(label = "voicePulse")
                    val alphaVal by trans.animateFloat(
                        initialValue = 0.35f,
                        targetValue = 1.0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(550),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "voicePulseAlpha"
                    )
                    alphaVal
                } else 0f

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .then(
                            if (isListening) {
                                Modifier
                                    .background(accent.copy(alpha = 0.14f))
                                    .border(2.dp, accent.copy(alpha = pulseAlpha), CircleShape)
                            } else Modifier
                        )
                        .clickable {
                            if (isListening) {
                                isListening = false
                                voiceStatusHint = null
                                runCatching { speechRecognizer?.stopListening() }
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    startVoiceCapture()
                                } else {
                                    audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (isListening) "Stop voice input" else "Voice input",
                        tint = if (isListening) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }

                val canSend = !state.aiBusy && input.isNotBlank()
                Surface(
                    onClick = {
                        if (canSend) {
                            onSendPrompt(input.trim())
                            input = ""
                        }
                    },
                    enabled = canSend,
                    shape = CircleShape,
                    color = if (canSend) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = "Send",
                            tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showKeyDialog) {
        GeminiKeyDialog(
            hasExistingKey = state.hasGeminiKey,
            onDismiss = { showKeyDialog = false },
            onSave = { key ->
                onSaveApiKey(key)
                showKeyDialog = false
            }
        )
    }

    if (demoSheetExercise != null) {
        val (matchedExercise, fallbackTitle) = demoSheetExercise!!
        ElectricBottomSheet(
            onDismissRequest = { demoSheetExercise = null },
            title = matchedExercise?.name ?: fallbackTitle
        ) {
            if (matchedExercise != null) {
                ExerciseDemoPlayer(
                    exercise = matchedExercise,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${matchedExercise.muscleGroup.label} · ${matchedExercise.equipment}",
                    style = MaterialTheme.typography.labelLarge,
                    color = AstraTheme.colors.accentPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                if (matchedExercise.formCue.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = matchedExercise.formCue,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    text = "No offline video asset matched \"$fallbackTitle\" in the 1,796 exercise catalog.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun AiCoachSignInGate(
    accent: Color,
    authBusy: Boolean,
    authError: String?,
    onSignInWithGoogle: () -> Unit,
    onNotNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val brandInk = AstraBrandDefaults.logoTint()
        Box(
            modifier = Modifier
                .size(98.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            brandInk.copy(alpha = if (AstraTheme.colors.isDark) 0.10f else 0.07f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            AstraLogoMark(size = 54.dp, tint = brandInk)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, AstraTheme.colors.cardBorder),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(24.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Sign in required",
                        tint = brandInk,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = "Sign in to use ASTRA AI",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(22.dp))

        val benefits = listOf(
            Icons.Rounded.FitnessCenter to "Personalized coaching from your workouts & macros",
            Icons.Rounded.Restaurant to "Custom routines, meal plans & recovery insights",
            Icons.Rounded.CloudDone to "Cloud-synced workout photos & multi-device backup"
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, AstraTheme.colors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                benefits.forEach { (icon, text) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (!authError.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = authError,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(22.dp))

        Button(
            onClick = onSignInWithGoogle,
            enabled = !authBusy,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (authBusy) {
                ElectricSpinner(spinnerSize = 18.dp, label = "Signing in")
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = if (authBusy) "Connecting Google..." else "Continue with Google",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(6.dp))
        TextButton(onClick = onNotNow) {
            Text(
                text = "Not now",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StarterBentoCard(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, AstraTheme.colors.cardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatEditorialMarkdown(raw: String): AnnotatedString {
    val normalizedLines = raw.lines().map { line ->
        val trimmed = line.trimStart()
        when {
            trimmed.startsWith("- ") -> "• ${trimmed.drop(2)}"
            trimmed.startsWith("* ") -> "• ${trimmed.drop(2)}"
            trimmed.startsWith("### ") -> "**${trimmed.drop(4)}**"
            trimmed.startsWith("## ") -> "**${trimmed.drop(3)}**"
            trimmed.startsWith("# ") -> "**${trimmed.drop(2)}**"
            else -> line
        }
    }.joinToString("\n")

    return buildAnnotatedString {
        var idx = 0
        while (idx < normalizedLines.length) {
            val open = normalizedLines.indexOf("**", idx)
            if (open < 0) {
                append(normalizedLines.substring(idx))
                break
            }
            val close = normalizedLines.indexOf("**", open + 2)
            if (close < 0) {
                append(normalizedLines.substring(idx))
                break
            }
            if (open > idx) {
                append(normalizedLines.substring(idx, open))
            }
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                append(normalizedLines.substring(open + 2, close))
            }
            idx = close + 2
        }
    }
}

@Composable
fun GeminiKeyDialog(
    hasExistingKey: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var keyText by remember { mutableStateOf("") }
    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gemini API Key") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Optional: add your Gemini API key to enable live AI coaching, Gemini food-photo recognition, and LLM meal parsing. Stored privately on-device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ElectricTextField(
                    value = keyText,
                    onValueChange = { keyText = it },
                    label = { Text(if (hasExistingKey) "Enter new key (or leave blank to clear)" else "AIza...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ElectricButton(
                text = if (keyText.isBlank() && hasExistingKey) "Clear Key" else "Save Key",
                onClick = { onSave(keyText) },
                primaryAccent = true
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
