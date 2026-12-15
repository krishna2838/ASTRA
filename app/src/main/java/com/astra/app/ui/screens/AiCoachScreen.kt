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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.util.Locale
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricSpinner
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricTopBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.astra.app.data.ai.AstraAiActionExecutor
import com.astra.app.data.ai.SmartCoachEngine
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.model.MealType
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AiCitationsStrip
import com.astra.app.ui.components.AiVisualBlocksSection
import com.astra.app.ui.components.AstraAiEmblem
import com.astra.app.ui.components.ExerciseDemoPlayer
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.LocalBottomDockClearance
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AiCoachScreen(
    state: AstraUiState,
    onSendPrompt: (String) -> Unit,
    onClearChat: () -> Unit,
    onSaveApiKey: (String) -> Unit,
    onQuickLogSuggestedFood: (FoodItemEntity, MealType) -> Unit,
    onApplyAiAction: (Long, Int, String) -> Unit = { _, _, _ -> },
    onDismissAiAction: (Long, Int) -> Unit = { _, _ -> },
    onExecuteAdHocAction: (String) -> Unit = {},
    initialPrompt: String? = null,
    onConsumeInitialPrompt: () -> Unit = {},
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
    val smartSuggestions = remember(remCal, remProtein, state.foodCatalog) {
        SmartCoachEngine.suggestSmartMeals(remCal, remProtein, state.foodCatalog)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = LocalBottomDockClearance.current)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ASTRA AI Header with Geometric Prism Emblem & Live Brain Status
            item {
                ElectricTopBar(
                    title = "ASTRA AI",
                    subtitle = when {
                        state.aiServerSettings.useSelfHostedAi && state.aiConnectionOnline == true ->
                            "Brain Online${if (state.aiActiveModel.isNotBlank()) " · ${state.aiActiveModel}" else ""}"
                        state.aiServerSettings.useSelfHostedAi && state.aiConnectionOnline == false ->
                            if (state.aiFallbackReason.isNotBlank()) {
                                "Offline Local Mode · ${state.aiFallbackReason}"
                            } else {
                                "Offline Local Mode"
                            }
                        state.hasGeminiKey ->
                            "Gemini 2.5 Flash (${state.geminiApiKeyMasked})"
                        state.aiServerSettings.useSelfHostedAi && state.aiServerSettings.serverBaseUrl.isNotBlank() ->
                            "Self-Hosted Ready · ${state.aiServerSettings.serverBaseUrl}"
                        else ->
                            "Offline Local Mode"
                    },
                    statusBadge = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AstraAiEmblem(sizeDp = 18.dp, emblemTint = AstraTheme.colors.accentPrimary)
                            val badgeLabel = when {
                                state.aiConnectionOnline == true -> "Brain Online"
                                state.aiConnectionOnline == false -> "Offline Local Mode"
                                state.hasGeminiKey -> "Cloud AI"
                                state.aiServerSettings.useSelfHostedAi && state.aiServerSettings.serverBaseUrl.isNotBlank() -> "Brain Ready"
                                else -> "Offline Local Mode"
                            }
                            ElectricStatusBadge(
                                label = badgeLabel,
                                active = state.aiConnectionOnline == true || state.hasGeminiKey ||
                                    (state.aiConnectionOnline == null && state.aiServerSettings.useSelfHostedAi && state.aiServerSettings.serverBaseUrl.isNotBlank())
                            )
                        }
                    },
                    actions = {
                        ElectricIconButton(
                            icon = if (speakReplies) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (speakReplies) "Speak Replies On" else "Speak Replies Off",
                            onClick = {
                                val next = !speakReplies
                                speakReplies = next
                                if (!next) runCatching { tts.stop() }
                            },
                            active = speakReplies
                        )
                        ElectricIconButton(
                            icon = Icons.Default.Key,
                            contentDescription = "Configure Gemini fallback key",
                            onClick = { showKeyDialog = true },
                            active = state.hasGeminiKey
                        )
                        if (state.aiMessages.isNotEmpty()) {
                            ElectricIconButton(
                                icon = Icons.Default.DeleteSweep,
                                contentDescription = "Clear chat",
                                onClick = onClearChat
                            )
                        }
                    }
                )
            }

            // Smart Macro-Budget Meal Suggestions
            item {
                BentoCard(
                    cornerRadius = 20.dp,
                    contentPadding = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Smart Picks for Today ($remCal kcal & ${remProtein.roundToInt()}g protein left)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        smartSuggestions.forEach { food ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(food.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${food.servingLabel} • ${food.calories} kcal • ${food.proteinG}g protein",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { onQuickLogSuggestedFood(food, MealType.SNACK) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("+ Log")
                                }
                            }
                        }
                    }
                }
            }

            // Dynamic Quick Prompt Chips driven by real Room state
            item {
                val quickPrompts = remember(
                    remCal,
                    remProtein.roundToInt(),
                    state.workoutSessions.size,
                    state.readiness.score
                ) {
                    listOf(
                        "Analyze my last 7 days",
                        "Plan today's workout",
                        "High-protein meal for ${remCal} kcal and ${remProtein.roundToInt()}g protein left"
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickPrompts.forEach { prompt ->
                        ElectricChip(
                            label = prompt,
                            selected = false,
                            onClick = { onSendPrompt(prompt) }
                        )
                    }
                }
            }

            // Chat History
            items(state.aiMessages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isUser) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!isUser && msg.sourceLabel.isNotBlank()) {
                                Text(
                                    text = msg.sourceLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = msg.content,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            val rich = if (!isUser) state.aiMessagePayloads[msg.id] else null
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
                                                    AstraTheme.colors.accentPrimary.copy(alpha = 0.45f)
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
                                                            color = AstraTheme.colors.accentPrimary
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
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ElectricSpinner(
                                spinnerSize = 18.dp,
                                label = state.aiStatusMessage.ifBlank { "Thinking" }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = state.aiStatusMessage.ifBlank { "Thinking..." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = AstraTheme.colors.accentPrimary
                            )
                        }
                        if (state.aiStreamingReply.isNotBlank()) {
                            BentoCard(cornerRadius = 16.dp, contentPadding = 12.dp) {
                                Text(
                                    text = state.aiStreamingReply,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Chat Input Bar + Hands-Free Voice Mic
        Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                val hint = voiceStatusHint
                if (!hint.isNullOrBlank()) {
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.labelSmall,
                        color = AstraTheme.colors.accentPrimary,
                        modifier = Modifier.padding(start = 16.dp, top = 6.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                        modifier = Modifier.then(
                            if (isListening) {
                                Modifier.border(
                                    width = 2.dp,
                                    color = AstraTheme.colors.accentPrimary.copy(alpha = pulseAlpha),
                                    shape = CircleShape
                                )
                            } else Modifier
                        )
                    ) {
                        ElectricIconButton(
                            icon = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = if (isListening) "Stop voice input" else "Speak question",
                            onClick = {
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
                            active = isListening,
                            sizeDp = 42.dp
                        )
                    }

                    ElectricTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = {
                            Text(if (isListening) "Listening..." else "Ask about meals, workouts, recovery...")
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricButton(
                        text = "Send",
                        icon = Icons.AutoMirrored.Filled.Send,
                        onClick = {
                            if (input.isNotBlank()) {
                                onSendPrompt(input)
                                input = ""
                            }
                        },
                        enabled = !state.aiBusy && input.isNotBlank(),
                        primaryAccent = true
                    )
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
