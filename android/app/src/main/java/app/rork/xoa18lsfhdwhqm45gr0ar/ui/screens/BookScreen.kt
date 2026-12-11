package app.rork.xoa18lsfhdwhqm45gr0ar.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.xoa18lsfhdwhqm45gr0ar.data.StoryCategory
import app.rork.xoa18lsfhdwhqm45gr0ar.pdf.BookSharing
import app.rork.xoa18lsfhdwhqm45gr0ar.pdf.LegacyBookRenderer
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.LocalServices
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.BookEmblem
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.HeirloomCard
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.NameBanner
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.Ornament
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.ParchmentBackground
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.StartNewStoryButton
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.WalnutButton
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.pressable
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.theme.Palette
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.theme.Serif
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun BookScreen(onBack: () -> Unit, onStartOver: () -> Unit) {
    val store = LocalServices.current.store
    val t = store.t
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var pdfFile by remember { mutableStateOf<File?>(null) }
    var generating by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var showStartNew by remember { mutableStateOf(false) }

    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow)) }
    LaunchedEffect(Unit) { snapshotFlow { store.language }.drop(1).collect { pdfFile = null } }

    fun generate() {
        if (generating) return
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        generating = true
        val renderer = LegacyBookRenderer(
            context.applicationContext,
            store.personName,
            store.language,
            store.answers.toMap(),
            store.photos.toMap(),
        )
        scope.launch {
            delay(120)
            val result = withContext(Dispatchers.Default) { runCatching { renderer.render() } }
            generating = false
            result.onSuccess {
                pdfFile = it
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                showSuccess = true
            }.onFailure { showError = true }
        }
    }

    ParchmentBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar(title = t.navBook, reviewLabel = null, onBack = onBack, onReview = null)
            if (store.personName.isNotBlank()) NameBanner(t.recordingFor, store.personName)

            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                // Header
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.scale(0.6f + 0.4f * appear.value).alpha(appear.value.coerceIn(0f, 1f))) { BookEmblem(96.dp) }
                    Spacer(Modifier.height(14.dp))
                    Text(t.pdfTitle, style = MaterialTheme.typography.displaySmall, color = Palette.ink, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Ornament()
                    Spacer(Modifier.height(12.dp))
                    Text(t.pdfSubtitle, color = Palette.walnutLight, fontSize = 18.sp, lineHeight = 25.sp, textAlign = TextAlign.Center)
                }

                // Summary
                HeirloomCard(Modifier.fillMaxWidth()) {
                    Text(t.summaryTitle, style = MaterialTheme.typography.titleLarge, color = Palette.walnut)
                    Spacer(Modifier.height(14.dp))
                    SummaryRow(Icons.Filled.CheckCircle, t.questionsAnswered, "${store.answeredCount} / ${store.totalCount}")
                    Divider()
                    SummaryRow(Icons.Filled.CollectionsBookmark, t.categoriesCompleted, "${store.completedCategories} / ${StoryCategory.entries.size}")
                    Divider()
                    SummaryRow(Icons.Filled.Photo, t.photosIncluded, "${store.photos.size}")
                }

                AnimatedContent(
                    pdfFile,
                    transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.92f)) togetherWith fadeOut() },
                    label = "ready"
                ) { file ->
                    if (file != null) {
                        HeirloomCard(Modifier.fillMaxWidth(), padding = 22.dp) {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Icon(Icons.Filled.CheckCircle, null, tint = Palette.gold, modifier = Modifier.size(52.dp))
                                Text(t.bookReady, style = MaterialTheme.typography.headlineSmall, color = Palette.walnut, textAlign = TextAlign.Center)
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        Modifier
                                            .weight(1f)
                                            .clip(CircleShape)
                                            .background(Palette.chip)
                                            .border(1.dp, Palette.borderStrong, CircleShape)
                                            .pressable { BookSharing.print(context, file, t.navBook) }
                                            .padding(vertical = 15.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Print, null, tint = Palette.walnut, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(t.print, color = Palette.walnut, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                                    }
                                    Row(
                                        Modifier
                                            .weight(1f)
                                            .clip(CircleShape)
                                            .background(Palette.walnutGradient)
                                            .pressable { BookSharing.share(context, file, t.share) }
                                            .padding(vertical = 15.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Share, null, tint = Palette.onDark, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(t.share, color = Palette.onDark, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        HeirloomCard(Modifier.fillMaxWidth()) {
                            Text(t.previewTitle, style = MaterialTheme.typography.titleLarge, color = Palette.walnut)
                            Spacer(Modifier.height(14.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                t.previews.forEach { item ->
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(Icons.Filled.Verified, null, tint = Palette.gold, modifier = Modifier.padding(top = 2.dp).size(22.dp))
                                        Spacer(Modifier.width(12.dp))
                                        Text(item, color = Palette.ink, fontSize = 18.sp, lineHeight = 25.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Actions
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    WalnutButton(
                        title = if (generating) t.generating else if (pdfFile == null) t.generatePDF else t.regenerate,
                        leading = if (pdfFile == null) Icons.Filled.PictureAsPdf else Icons.Filled.Refresh,
                        enabled = store.answeredCount > 0,
                        loading = generating,
                        onClick = ::generate
                    )
                    Row(
                        Modifier.clip(CircleShape).pressable(onClick = onBack).padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = Palette.walnut, modifier = Modifier.size(24.dp))
                        Text(t.back, color = Palette.walnut, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    }
                    StartNewStoryButton(t.startNewButton) { showStartNew = true }
                }
            }
        }
    }

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { showSuccess = false },
            containerColor = Palette.card,
            title = { Text(t.successTitle, fontFamily = Serif, color = Palette.walnut) },
            text = { Text(t.successMessage, color = Palette.ink) },
            confirmButton = { TextButton(onClick = { showSuccess = false }) { Text(t.ok, color = Palette.walnut, fontWeight = FontWeight.Bold) } }
        )
    }
    if (showError) {
        AlertDialog(
            onDismissRequest = { showError = false },
            containerColor = Palette.card,
            title = { Text(t.errorTitle, fontFamily = Serif, color = Palette.walnut) },
            text = { Text(t.errorMessage, color = Palette.ink) },
            confirmButton = { TextButton(onClick = { showError = false }) { Text(t.ok, color = Palette.walnut, fontWeight = FontWeight.Bold) } }
        )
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
}

@Composable
private fun SummaryRow(icon: ImageVector, label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Palette.goldDeep, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, color = Palette.ink, fontSize = 18.sp, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value, fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 21.sp, color = Palette.walnut)
    }
}

@Composable
private fun Divider() {
    Box(Modifier.padding(vertical = 8.dp).fillMaxWidth().height(1.dp).background(Palette.border))
}
