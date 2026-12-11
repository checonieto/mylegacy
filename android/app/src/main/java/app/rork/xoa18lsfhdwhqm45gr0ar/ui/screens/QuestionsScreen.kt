package app.rork.xoa18lsfhdwhqm45gr0ar.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import app.rork.xoa18lsfhdwhqm45gr0ar.audio.VoiceRecorder
import app.rork.xoa18lsfhdwhqm45gr0ar.data.Strings
import app.rork.xoa18lsfhdwhqm45gr0ar.data.allQuestions
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.LocalServices
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.GoldProgressBar
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.HeirloomCard
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.NameBanner
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.OutlinePillButton
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.ParchmentBackground
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.VoiceToggleButton
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.WalnutButton
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.pressable
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.theme.Palette
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.theme.Serif
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private const val CHUNK_MS = 90_000L

@Composable
fun QuestionsScreen(onBack: () -> Unit, onOpenReview: () -> Unit) {
    val services = LocalServices.current
    val store = services.store
    val reader = services.reader
    val recorder = services.recorder
    val t = store.t
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val controller = remember { QuestionsController(store, reader, recorder, scope) }
    controller.haptic = { strong ->
        haptics.performHapticFeedback(if (strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
    }

    var showMicDenied by remember { mutableStateOf(false) }
    var showRemovePhoto by remember { mutableStateOf(false) }

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) controller.startRecording() else showMicDenied = true
    }
    fun onRecordTap() {
        when {
            recorder.phase == VoiceRecorder.Phase.RECORDING -> controller.stopRecording()
            recorder.phase == VoiceRecorder.Phase.TRANSCRIBING || controller.chunkActive -> Unit
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED ->
                controller.startRecording()
            else -> micLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            val id = controller.question.id
            scope.launch {
                if (store.savePhoto(uri, id)) controller.haptic(true) else controller.errorMessage = store.t.photoError
            }
        }
    }

    LaunchedEffect(Unit) { controller.onFirstAppear() }
    LaunchedEffect(Unit) {
        snapshotFlow { store.language }.drop(1).collect { controller.onLanguageChanged() }
    }
    // Every 1:30 the app pauses, writes the piece down and keeps going.
    LaunchedEffect(Unit) {
        snapshotFlow { recorder.phase == VoiceRecorder.Phase.RECORDING && recorder.elapsedMs >= CHUNK_MS }
            .filter { it }
            .collect { if (!controller.chunkActive) controller.runChunkPause() }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { controller.onLeave() }
    DisposableEffect(Unit) { onDispose { controller.onLeave() } }

    val question = controller.question
    val recording = recorder.phase == VoiceRecorder.Phase.RECORDING
    val transcribing = recorder.phase == VoiceRecorder.Phase.TRANSCRIBING
    val busyVoice = recording || transcribing || controller.chunkActive

    ParchmentBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar(
                title = t.navQuestions,
                reviewLabel = t.navReview,
                onBack = { controller.onLeave(); onBack() },
                onReview = { controller.onLeave(); onOpenReview() },
            )
            NameBanner(t.recordingFor, store.personName)

            // Progress header
            Column(Modifier.background(Palette.card.copy(alpha = 0.6f)).padding(horizontal = 20.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        t.fill(t.questionOf, "current" to (controller.index + 1), "total" to allQuestions.size),
                        color = Palette.walnut,
                        fontFamily = Serif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text("${store.answeredCount}/${store.totalCount}", color = Palette.goldDeep, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.width(12.dp))
                    VoiceToggleButton(store.voiceEnabled, t.soundOn, t.soundOff) { controller.toggleSound() }
                }
                Spacer(Modifier.height(8.dp))
                GoldProgressBar((controller.index + 1f) / allQuestions.size)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.border))

            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                CategoryBadge("${question.category.icon}  ${question.category.name(store.language)}")

                QuestionCard(
                    label = t.fill(t.questionLabel, "number" to question.id),
                    text = question.text(store.language),
                    speaking = reader.isSpeaking,
                    listenLabel = t.listen,
                    stopLabel = t.stopListening,
                    onListen = { controller.toggleListen() }
                )

                if (question.id == 1) HintCard(t.hint)

                ModePicker(
                    t = t,
                    mode = controller.mode,
                    enabled = !busyVoice,
                    onChange = {
                        controller.mode = it
                        if (it == QuestionsController.Mode.TEXT) controller.endVoiceSession()
                    }
                )

                if (controller.mode == QuestionsController.Mode.VOICE) {
                    RecordControl(
                        t = t,
                        recording = recording,
                        transcribing = transcribing,
                        elapsedMs = controller.chunkOffsetMs + recorder.elapsedMs,
                        level = recorder.level,
                        chunkNotice = controller.chunkNotice,
                        onTap = ::onRecordTap,
                        onFinishChunk = { controller.requestChunkStop() }
                    )
                }

                AnswerEditor(
                    value = controller.draft,
                    onChange = { controller.draft = it },
                    placeholder = if (controller.mode == QuestionsController.Mode.VOICE) t.voicePlaceholder else t.placeholder,
                    enabled = !busyVoice
                )

                AnimatedVisibility(
                    visible = controller.draft.isNotBlank(),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    SaveButton(
                        saved = controller.isDraftSaved,
                        saveLabel = t.saveButton,
                        savedLabel = t.saved,
                        pulse = controller.savedPulse,
                        onSave = { controller.commitDraft() }
                    )
                }

                PhotoSection(
                    t = t,
                    file = store.photos[question.id],
                    version = store.photoVersion,
                    onPick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    onRemove = { showRemovePhoto = true }
                )

                QuickNav(
                    title = t.quickNav,
                    current = controller.index,
                    answered = { store.hasAnswer(it) },
                    hasPhoto = { store.photos.containsKey(it) },
                    onSelect = { controller.goTo(it) }
                )
                Spacer(Modifier.height(8.dp))
            }

            BottomBar(
                t = t,
                canGoBack = controller.index > 0,
                isLast = controller.index == allQuestions.size - 1,
                onPrevious = { controller.goPrevious() },
                onNext = { controller.goNext() }
            )
        }
    }

    if (controller.showFinished) {
        AlertDialog(
            onDismissRequest = { controller.showFinished = false },
            containerColor = Palette.card,
            title = { Text(t.finishedTitle, fontFamily = Serif, color = Palette.walnut) },
            text = { Text(t.finishedMessage, color = Palette.ink) },
            confirmButton = {
                TextButton(onClick = {
                    controller.showFinished = false
                    controller.onLeave()
                    onOpenReview()
                }) { Text(t.viewAnswers, color = Palette.walnut, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { controller.showFinished = false }) { Text(t.stayHere, color = Palette.walnutLight) }
            }
        )
    }

    if (showMicDenied) {
        AlertDialog(
            onDismissRequest = { showMicDenied = false },
            containerColor = Palette.card,
            title = { Text(t.micPermissionTitle, fontFamily = Serif, color = Palette.walnut) },
            text = { Text(t.micPermissionMessage, color = Palette.ink) },
            confirmButton = {
                TextButton(onClick = {
                    showMicDenied = false
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }) { Text(t.openSettings, color = Palette.walnut, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showMicDenied = false }) { Text(t.cancel, color = Palette.walnutLight) }
            }
        )
    }

    if (showRemovePhoto) {
        AlertDialog(
            onDismissRequest = { showRemovePhoto = false },
            containerColor = Palette.card,
            title = { Text(t.removePhotoTitle, fontFamily = Serif, color = Palette.walnut) },
            text = { Text(t.removePhotoMessage, color = Palette.ink) },
            confirmButton = {
                TextButton(onClick = {
                    showRemovePhoto = false
                    store.removePhoto(question.id)
                }) { Text(t.remove, color = Palette.brick, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showRemovePhoto = false }) { Text(t.cancel, color = Palette.walnutLight) }
            }
        )
    }

    controller.errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { controller.errorMessage = null },
            containerColor = Palette.card,
            text = { Text(message, color = Palette.ink, fontSize = 18.sp) },
            confirmButton = {
                TextButton(onClick = { controller.errorMessage = null }) { Text(t.ok, color = Palette.walnut, fontWeight = FontWeight.Bold) }
            }
        )
    }
}

@Composable
internal fun TopBar(
    title: String,
    reviewLabel: String?,
    onBack: () -> Unit,
    onReview: (() -> Unit)?,
    reviewIcon: ImageVector = Icons.AutoMirrored.Filled.MenuBook,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Palette.cream)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).pressable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Palette.walnut, modifier = Modifier.size(26.dp))
        }
        Text(
            title,
            fontFamily = Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp,
            color = Palette.walnut,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
        )
        if (onReview != null && reviewLabel != null) {
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(Palette.chip)
                    .border(1.dp, Palette.border, CircleShape)
                    .pressable(onClick = onReview)
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(reviewIcon, null, tint = Palette.walnut, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(reviewLabel, color = Palette.walnut, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun CategoryBadge(text: String) {
    Text(
        text,
        color = Palette.walnut,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        modifier = Modifier
            .clip(CircleShape)
            .background(Palette.chip)
            .border(1.dp, Palette.border, CircleShape)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    )
}

@Composable
private fun QuestionCard(
    label: String,
    text: String,
    speaking: Boolean,
    listenLabel: String,
    stopLabel: String,
    onListen: () -> Unit,
) {
    HeirloomCard(padding = 0.dp) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(Brush.verticalGradient(listOf(Palette.gold, Palette.goldDeep))))
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(label.uppercase(), color = Palette.goldDeep, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.2.sp)
                Text(text, style = MaterialTheme.typography.headlineSmall, color = Palette.ink)
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(if (speaking) Palette.walnut else Palette.chip)
                        .border(1.dp, if (speaking) Palette.walnut else Palette.border, CircleShape)
                        .pressable(onClick = onListen)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (speaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                        null,
                        tint = if (speaking) Palette.onDark else Palette.walnut,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (speaking) stopLabel else listenLabel,
                        color = if (speaking) Palette.onDark else Palette.walnut,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun HintCard(text: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Palette.chip.copy(alpha = 0.6f))
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRoundRect(
                color = Palette.gold.copy(alpha = 0.7f),
                style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
                cornerRadius = CornerRadius(16.dp.toPx())
            )
        }
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Lightbulb, null, tint = Palette.gold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(text, color = Palette.walnutLight, fontStyle = FontStyle.Italic, fontSize = 17.sp, lineHeight = 24.sp)
        }
    }
}

@Composable
private fun ModePicker(t: Strings, mode: QuestionsController.Mode, enabled: Boolean, onChange: (QuestionsController.Mode) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(Palette.chip)
            .border(1.dp, Palette.border, CircleShape)
            .padding(4.dp)
    ) {
        listOf(
            Triple(QuestionsController.Mode.TEXT, t.writeMode, Icons.Filled.Edit),
            Triple(QuestionsController.Mode.VOICE, t.recordMode, Icons.Filled.Mic),
        ).forEach { (m, label, icon) ->
            val active = m == mode
            Row(
                Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (active) Palette.walnutGradient else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                    .pressable(enabled = enabled && !active) { onChange(m) }
                    .padding(vertical = 13.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, null, tint = if (active) Palette.onDark else Palette.walnutLight, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(label, color = if (active) Palette.onDark else Palette.walnutLight, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            }
        }
    }
}

@Composable
private fun RecordControl(
    t: Strings,
    recording: Boolean,
    transcribing: Boolean,
    elapsedMs: Long,
    level: Float,
    chunkNotice: String?,
    onTap: () -> Unit,
    onFinishChunk: () -> Unit,
) {
    HeirloomCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            if (chunkNotice != null) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Palette.chip)
                        .border(1.dp, Palette.gold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(color = Palette.gold, strokeWidth = 3.dp, modifier = Modifier.size(30.dp))
                    Text(chunkNotice, color = Palette.walnut, fontFamily = Serif, fontSize = 19.sp, lineHeight = 26.sp, textAlign = TextAlign.Center)
                    Text(formatTime(elapsedMs), color = Palette.walnutLight, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    OutlinePillButton(t.chunkFinish, leading = Icons.Filled.StopCircle, color = Palette.brick, borderColor = Palette.brick, onClick = onFinishChunk)
                }
            } else if (transcribing) {
                CircularProgressIndicator(color = Palette.gold, strokeWidth = 3.dp, modifier = Modifier.size(44.dp).padding(4.dp))
                Spacer(Modifier.height(12.dp))
                Text(t.transcribing, color = Palette.walnut, fontFamily = Serif, fontSize = 19.sp, textAlign = TextAlign.Center)
            } else {
                val pulse = rememberInfiniteTransition(label = "pulse")
                val breathe by pulse.animateFloat(1f, 1.12f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "breathe")
                val levelScale by animateFloatAsState(1f + level * 0.35f, tween(120), label = "level")
                Box(Modifier.size(150.dp), contentAlignment = Alignment.Center) {
                    if (recording) {
                        Box(
                            Modifier
                                .size(104.dp)
                                .scale(levelScale * breathe)
                                .clip(CircleShape)
                                .background(Palette.brick.copy(alpha = 0.18f))
                        )
                    }
                    Box(
                        Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(
                                if (recording) Brush.linearGradient(listOf(Palette.brick, Color(0xFF8F3624)))
                                else Palette.walnutGradient
                            )
                            .border(2.dp, Palette.gold.copy(alpha = 0.6f), CircleShape)
                            .pressable(onClick = onTap),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (recording) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = if (recording) t.stop else t.recordPrompt,
                            tint = Palette.onDark,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }
                if (recording) {
                    Text(formatTime(elapsedMs), color = Palette.brick, fontWeight = FontWeight.Bold, fontSize = 26.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(t.recordingNow, color = Palette.walnut, fontSize = 17.sp, textAlign = TextAlign.Center)
                } else {
                    Text(t.recordPrompt, color = Palette.walnut, fontFamily = Serif, fontSize = 18.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val total = ms / 1000
    return "%d:%02d".format(total / 60, total % 60)
}

@Composable
private fun AnswerEditor(value: String, onChange: (String) -> Unit, placeholder: String, enabled: Boolean) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        enabled = enabled,
        placeholder = { Text(placeholder, color = Palette.muted, fontSize = 18.sp) },
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = Serif, fontSize = 20.sp, lineHeight = 30.sp),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Palette.card,
            unfocusedContainerColor = Palette.card,
            disabledContainerColor = Palette.card.copy(alpha = 0.7f),
            focusedBorderColor = Palette.gold,
            unfocusedBorderColor = Palette.borderStrong,
            disabledBorderColor = Palette.border,
            cursorColor = Palette.walnut,
            disabledTextColor = Palette.ink.copy(alpha = 0.7f),
        ),
        modifier = Modifier.fillMaxWidth().heightIn(min = 200.dp)
    )
}

@Composable
private fun SaveButton(saved: Boolean, saveLabel: String, savedLabel: String, pulse: Int, onSave: () -> Unit) {
    val bump = remember { androidx.compose.animation.core.Animatable(1f) }
    LaunchedEffect(pulse) {
        if (pulse > 0) {
            bump.snapTo(1.06f)
            bump.animateTo(1f, tween(260))
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .scale(bump.value)
            .clip(CircleShape)
            .background(if (saved) Brush.linearGradient(listOf(Palette.chip, Palette.chip)) else Palette.goldGradient)
            .border(1.dp, if (saved) Palette.gold.copy(alpha = 0.6f) else Color.Transparent, CircleShape)
            .pressable(enabled = !saved, onClick = onSave)
            .padding(vertical = 15.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(if (saved) Icons.Filled.CheckCircle else Icons.Filled.Check, null, tint = if (saved) Palette.goldDeep else Palette.ink, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(8.dp))
        Text(if (saved) savedLabel else saveLabel, color = if (saved) Palette.goldDeep else Palette.ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

@Composable
private fun PhotoSection(t: Strings, file: File?, version: Int, onPick: () -> Unit, onRemove: () -> Unit) {
    HeirloomCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.PhotoLibrary, null, tint = Palette.gold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(t.photoTitle, style = MaterialTheme.typography.titleMedium, color = Palette.walnut)
        }
        Spacer(Modifier.height(4.dp))
        Text(t.photoSubtitle, color = Palette.walnutLight, fontSize = 15.sp, lineHeight = 21.sp)
        Spacer(Modifier.height(14.dp))
        if (file != null) {
            PhotoImage(file, version)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinePillButton(t.changePhoto, Modifier.weight(1f), leading = Icons.Filled.CameraAlt, onClick = onPick)
                OutlinePillButton(t.remove, Modifier.weight(1f), leading = Icons.Filled.Delete, color = Palette.brick, borderColor = Palette.brick.copy(alpha = 0.6f), onClick = onRemove)
            }
        } else {
            OutlinePillButton(t.addPhoto, leading = Icons.Filled.AddAPhoto, onClick = onPick)
        }
    }
}

/** Decodes the saved photo off the main thread; `version` refreshes it after a change. */
@Composable
internal fun PhotoImage(file: File, version: Int, modifier: Modifier = Modifier) {
    val bitmap by produceState<ImageBitmap?>(null, file, version) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.path, bounds)
                var sample = 1
                while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1000) sample *= 2
                BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })?.asImageBitmap()
            }.getOrNull()
        }
    }
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Palette.chip)
            .border(3.dp, Palette.card, shape),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bmp,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().aspectRatio(bmp.width.toFloat() / bmp.height.coerceAtLeast(1))
            )
        } else {
            Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Palette.gold, strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
private fun QuickNav(
    title: String,
    current: Int,
    answered: (Int) -> Boolean,
    hasPhoto: (Int) -> Boolean,
    onSelect: (Int) -> Unit,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(current) { listState.animateScrollToItem(maxOf(0, current - 2)) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Palette.walnut)
        LazyRow(state = listState, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(allQuestions, key = { _, q -> q.id }) { i, q ->
                val isCurrent = i == current
                val isAnswered = answered(q.id)
                val background = when {
                    isCurrent -> Palette.walnutGradient
                    isAnswered -> Palette.goldGradient
                    else -> Brush.linearGradient(listOf(Palette.card, Palette.card))
                }
                Box(Modifier.padding(top = 4.dp, end = 4.dp)) {
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(background)
                            .border(if (isCurrent) 2.dp else 1.dp, if (isCurrent) Palette.gold else Palette.borderStrong, CircleShape)
                            .pressable { onSelect(i) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${q.id}",
                            color = when {
                                isCurrent -> Palette.onDark
                                isAnswered -> Palette.ink
                                else -> Palette.walnutLight
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    if (hasPhoto(q.id)) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Palette.walnut)
                                .border(1.5.dp, Palette.card, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.CameraAlt, null, tint = Palette.onDark, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomBar(t: Strings, canGoBack: Boolean, isLast: Boolean, onPrevious: () -> Unit, onNext: () -> Unit) {
    Column(Modifier.background(Palette.cream)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.border))
        Row(
            Modifier
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinePillButton(
                t.previous,
                Modifier.weight(1f),
                leading = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                enabled = canGoBack,
                onClick = onPrevious
            )
            WalnutButton(
                if (isLast) t.finish else t.next,
                Modifier.weight(1.3f),
                trailing = if (isLast) Icons.Filled.Check else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                onClick = onNext
            )
        }
    }
}
