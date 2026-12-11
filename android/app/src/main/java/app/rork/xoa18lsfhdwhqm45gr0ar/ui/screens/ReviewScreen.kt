package app.rork.xoa18lsfhdwhqm45gr0ar.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.xoa18lsfhdwhqm45gr0ar.data.Question
import app.rork.xoa18lsfhdwhqm45gr0ar.data.StoryCategory
import app.rork.xoa18lsfhdwhqm45gr0ar.data.allQuestions
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.LocalServices
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.GoldProgressBar
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.HeirloomCard
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.NameBanner
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.Ornament
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.ParchmentBackground
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.StartNewStoryButton
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.WalnutButton
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.pressable
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.theme.Palette
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.theme.Serif

@Composable
fun ReviewScreen(
    onBack: () -> Unit,
    onOpenQuestions: () -> Unit,
    onOpenBook: () -> Unit,
    onStartOver: () -> Unit,
) {
    val store = LocalServices.current.store
    val t = store.t
    val language = store.language
    val haptics = LocalHapticFeedback.current

    var editingId by remember { mutableStateOf<Int?>(null) }
    var draft by remember { mutableStateOf("") }
    var showStartNew by remember { mutableStateOf(false) }
    var showNoAnswers by remember { mutableStateOf(false) }
    var showIncomplete by remember { mutableStateOf(false) }

    fun shown(q: Question) = store.hasAnswer(q.id) || store.photos.containsKey(q.id)
    val categories = StoryCategory.entries.filter { cat -> cat.questions.any(::shown) }

    ParchmentBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar(title = t.navReview, reviewLabel = null, onBack = onBack, onReview = null)
            if (store.personName.isNotBlank()) NameBanner(t.recordingFor, store.personName)

            LazyColumn(
                Modifier.weight(1f).fillMaxWidth().imePadding(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(t.reviewTitle, style = MaterialTheme.typography.displaySmall, color = Palette.ink, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(10.dp))
                        Ornament()
                        Spacer(Modifier.height(10.dp))
                        Text(
                            t.fill(t.reviewSubtitle, "answered" to store.answeredCount, "total" to store.totalCount),
                            color = Palette.walnutLight,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        GoldProgressBar(store.answeredCount.toFloat() / maxOf(store.totalCount, 1), Modifier.padding(horizontal = 30.dp))
                    }
                }

                if (categories.isEmpty()) {
                    item {
                        HeirloomCard(Modifier.fillMaxWidth(), padding = 28.dp) {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, null, tint = Palette.goldDeep, modifier = Modifier.size(48.dp))
                                Text(t.emptyState, fontFamily = Serif, fontSize = 21.sp, lineHeight = 28.sp, color = Palette.walnut, textAlign = TextAlign.Center)
                                WalnutButton(t.startNow, trailing = Icons.AutoMirrored.Filled.ArrowForward, onClick = onOpenQuestions)
                            }
                        }
                    }
                } else {
                    categories.forEach { category ->
                        item(key = "cat-${category.name}") {
                            Column(Modifier.padding(top = 8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(category.icon, fontSize = 24.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(category.name(language), style = MaterialTheme.typography.headlineSmall, color = Palette.walnut)
                                }
                                Spacer(Modifier.height(10.dp))
                                Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.gold.copy(alpha = 0.5f)))
                            }
                        }
                        items(category.questions.filter(::shown), key = { it.id }) { question ->
                            AnswerCard(
                                question = question,
                                editing = editingId == question.id,
                                draft = draft,
                                onDraftChange = { draft = it },
                                onEdit = {
                                    draft = store.answers[question.id] ?: ""
                                    editingId = question.id
                                },
                                onCancel = { editingId = null },
                                onSave = {
                                    store.setAnswer(draft, question.id)
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    editingId = null
                                }
                            )
                        }
                    }
                }

                item {
                    Box(Modifier.padding(top = 8.dp)) {
                        StartNewStoryButton(t.startNewButton) { showStartNew = true }
                    }
                }
            }

            Column(Modifier.background(Palette.card.copy(alpha = 0.96f))) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.border))
                Box(Modifier.navigationBarsPadding().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 10.dp)) {
                    WalnutButton(t.generateBookButton, leading = Icons.AutoMirrored.Filled.MenuBook) {
                        when {
                            store.answeredCount == 0 -> showNoAnswers = true
                            store.answeredCount < store.totalCount -> showIncomplete = true
                            else -> onOpenBook()
                        }
                    }
                }
            }
        }
    }

    if (showStartNew) {
        AlertDialog(
            onDismissRequest = { showStartNew = false },
            containerColor = Palette.card,
            title = { Text(t.startNewTitle, fontFamily = Serif, color = Palette.walnut) },
            text = { Text(t.startNewMessage, color = Palette.ink) },
            confirmButton = {
                TextButton(onClick = {
                    showStartNew = false
                    store.clearAll()
                    onStartOver()
                }) { Text(t.startNewButton, color = Palette.brick, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showStartNew = false }) { Text(t.cancel, color = Palette.walnutLight) } }
        )
    }
    if (showNoAnswers) {
        AlertDialog(
            onDismissRequest = { showNoAnswers = false },
            containerColor = Palette.card,
            title = { Text(t.noAnswersTitle, fontFamily = Serif, color = Palette.walnut) },
            text = { Text(t.noAnswersMessage, color = Palette.ink) },
            confirmButton = { TextButton(onClick = { showNoAnswers = false }) { Text(t.ok, color = Palette.walnut, fontWeight = FontWeight.Bold) } }
        )
    }
    if (showIncomplete) {
        AlertDialog(
            onDismissRequest = { showIncomplete = false },
            containerColor = Palette.card,
            title = { Text(t.incompleteTitle, fontFamily = Serif, color = Palette.walnut) },
            text = { Text(t.fill(t.incompleteMessage, "answered" to store.answeredCount, "total" to store.totalCount), color = Palette.ink) },
            confirmButton = {
                TextButton(onClick = {
                    showIncomplete = false
                    onOpenBook()
                }) { Text(t.generateBookButton, color = Palette.walnut, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showIncomplete = false }) { Text(t.cancel, color = Palette.walnutLight) } }
        )
    }
}

@Composable
private fun AnswerCard(
    question: Question,
    editing: Boolean,
    draft: String,
    onDraftChange: (String) -> Unit,
    onEdit: () -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
) {
    val store = LocalServices.current.store
    val t = store.t
    val number = allQuestions.indexOfFirst { it.id == question.id } + 1
    val hasAnswer = store.hasAnswer(question.id)

    HeirloomCard(Modifier.fillMaxWidth(), padding = 18.dp, radius = 18.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                t.fill(t.questionLabel, "number" to number).uppercase(store.language.locale),
                color = Palette.goldDeep,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 1.2.sp,
                modifier = Modifier.weight(1f)
            )
            if (!editing) {
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(Palette.chip)
                        .pressable(onClick = onEdit)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Edit, null, tint = Palette.walnut, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(t.edit, color = Palette.walnut, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(question.text(store.language), style = MaterialTheme.typography.titleMedium, color = Palette.ink)
        Spacer(Modifier.height(12.dp))

        AnimatedContent(editing, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "edit") { isEditing ->
            if (isEditing) {
                val focus = remember { FocusRequester() }
                LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = onDraftChange,
                        placeholder = { Text(t.placeholderEdit, color = Palette.muted, fontSize = 18.sp) },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 19.sp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Palette.cream,
                            unfocusedContainerColor = Palette.cream,
                            focusedBorderColor = Palette.gold,
                            unfocusedBorderColor = Palette.gold,
                            cursorColor = Palette.walnut,
                        ),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp).focusRequester(focus)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(Palette.chip)
                                .border(1.dp, Palette.borderStrong, CircleShape)
                                .pressable(onClick = onCancel)
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) { Text(t.cancel, color = Palette.walnut, fontWeight = FontWeight.SemiBold, fontSize = 17.sp) }
                        Row(
                            Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(Palette.walnutGradient)
                                .pressable(onClick = onSave)
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Check, null, tint = Palette.onDark, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(t.save, color = Palette.onDark, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                        }
                    }
                }
            } else {
                Row(Modifier.height(IntrinsicSize.Min)) {
                    Box(Modifier.width(3.dp).fillMaxHeight().background(Palette.gold))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        if (hasAnswer) store.answers[question.id].orEmpty() else t.noAnswer,
                        fontFamily = Serif,
                        fontSize = 19.sp,
                        lineHeight = 28.sp,
                        fontStyle = if (hasAnswer) FontStyle.Normal else FontStyle.Italic,
                        color = if (hasAnswer) Palette.ink else Palette.muted,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        store.photos[question.id]?.let { file ->
            Spacer(Modifier.height(12.dp))
            PhotoImage(file, store.photoVersion)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Photo, null, tint = Palette.walnutLight, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(t.photoLabel, color = Palette.walnutLight, fontSize = 14.sp)
            }
        }
    }
}
