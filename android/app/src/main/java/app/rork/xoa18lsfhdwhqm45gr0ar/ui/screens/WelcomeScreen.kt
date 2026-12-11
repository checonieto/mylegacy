package app.rork.xoa18lsfhdwhqm45gr0ar.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import app.rork.xoa18lsfhdwhqm45gr0ar.data.Strings
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.LocalServices
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.BookEmblem
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.GoldProgressBar
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.HeirloomCard
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.LanguageToggle
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.Ornament
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.ParchmentBackground
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.VoiceToggleButton
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.WalnutButton
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.components.pressable
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.theme.Palette
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.theme.Serif
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@Composable
fun WelcomeScreen(onOpenQuestions: () -> Unit) {
    val services = LocalServices.current
    val store = services.store
    val reader = services.reader
    val t = store.t
    var showNameEntry by rememberSaveable { mutableStateOf(false) }
    val pager = rememberPagerState { 3 }
    val scope = rememberCoroutineScope()

    // Reads store.t each time so a language change is always spoken in the new language.
    fun spokenText(slide: Int): String {
        val s = store.t
        return when (slide) {
            0 -> listOf(s.welcomeTitle, s.welcomeText1, s.welcomeText2).joinToString(" ")
            1 -> (listOf(s.whoCanFillTitle, s.whoCanFillText) + s.bullets).joinToString(" ")
            else -> (listOf(s.howToUseTitle) + s.steps.map { "${it.title} ${it.text}" }).joinToString(" ")
        }
    }

    fun readSlide() {
        if (!store.voiceEnabled || showNameEntry) return
        reader.speak(spokenText(pager.currentPage), store.language)
    }

    fun start() {
        if (store.personName.isBlank()) {
            reader.stop()
            showNameEntry = true
        } else {
            reader.stop()
            onOpenQuestions()
        }
    }

    LaunchedEffect(Unit) {
        delay(700)
        readSlide()
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage }.drop(1).collect { readSlide() }
    }
    LaunchedEffect(Unit) {
        snapshotFlow { store.language }.drop(1).collect { readSlide() }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { reader.stop() }

    ParchmentBackground {
        AnimatedContent(
            targetState = showNameEntry,
            transitionSpec = {
                if (targetState) (slideInHorizontally { it / 3 } + fadeIn()) togetherWith fadeOut()
                else fadeIn() togetherWith fadeOut()
            },
            label = "welcome"
        ) { nameEntry ->
            if (nameEntry) {
                BackHandler { showNameEntry = false }
                NameEntry(
                    t = t,
                    onBack = { showNameEntry = false },
                    onSubmit = { name ->
                        store.updatePersonName(name)
                        showNameEntry = false
                        onOpenQuestions()
                    }
                )
            } else {
                Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 6.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VoiceToggleButton(store.voiceEnabled, t.soundOn, t.soundOff) {
                            val enabled = !store.voiceEnabled
                            store.updateVoiceEnabled(enabled)
                            if (enabled) readSlide() else reader.stop()
                        }
                        Spacer(Modifier.width(12.dp))
                        LanguageToggle(store.language) { store.updateLanguage(it) }
                    }

                    var appeared by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) { appeared = true }
                    AnimatedVisibility(appeared, enter = fadeIn() + slideInVertically { it / 8 }) {
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BookEmblem(size = 72.dp)
                            Text(t.title, style = MaterialTheme.typography.displaySmall.copy(fontSize = 30.sp, lineHeight = 36.sp), textAlign = TextAlign.Center, maxLines = 2)
                            Text(t.subtitle, fontFamily = Serif, fontStyle = FontStyle.Italic, fontSize = 17.sp, color = Palette.walnutLight, textAlign = TextAlign.Center)
                        }
                    }

                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(t.carouselTitle.uppercase(store.language.locale), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, color = Palette.goldDeep, modifier = Modifier.weight(1f))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(3) { index ->
                                val active = pager.currentPage == index
                                val width by animateDpAsState(if (active) 24.dp else 8.dp, label = "dot")
                                Box(
                                    Modifier
                                        .size(width, 8.dp)
                                        .background(if (active) Palette.gold else Palette.borderStrong, CircleShape)
                                        .clickable { scope.launch { pager.animateScrollToPage(index) } }
                                )
                            }
                        }
                    }

                    HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth()) { page ->
                        SlideCard {
                            when (page) {
                                0 -> {
                                    SlideTitle(t.welcomeTitle, Icons.AutoMirrored.Filled.MenuBook)
                                    BodyText(t.welcomeText1)
                                    BodyText(t.welcomeText2)
                                }
                                1 -> {
                                    SlideTitle(t.whoCanFillTitle, Icons.Filled.People)
                                    BodyText(t.whoCanFillText)
                                    t.bullets.forEach { bullet ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Text("❧", fontSize = 22.sp, color = Palette.gold)
                                            BodyText(bullet)
                                        }
                                    }
                                }
                                else -> {
                                    SlideTitle(t.howToUseTitle, Icons.Filled.FormatListNumbered)
                                    t.steps.forEachIndexed { index, step ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                            Box(
                                                Modifier.size(34.dp).background(Palette.chip, CircleShape).border(1.5.dp, Palette.gold, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("${index + 1}", fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Palette.walnut)
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(step.title, fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = Palette.ink)
                                                Text(step.text, fontSize = 16.sp, lineHeight = 22.sp, color = Palette.walnutLight)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Navigation row
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val page = pager.currentPage
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (page > 0) {
                                PillNav(t.carouselPrevious, leading = Icons.AutoMirrored.Filled.KeyboardArrowLeft) {
                                    scope.launch { pager.animateScrollToPage(page - 1) }
                                }
                            }
                        }
                        Text(
                            t.carouselSkip,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Palette.muted,
                            modifier = Modifier.clickable { start() }.padding(12.dp)
                        )
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                            PillNav(
                                if (page == 2) t.carouselStart else t.carouselNext,
                                trailing = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                filled = page == 2
                            ) {
                                if (page < 2) scope.launch { pager.animateScrollToPage(page + 1) } else start()
                            }
                        }
                    }

                    if (store.answeredCount > 0) {
                        Column(
                            Modifier.padding(horizontal = 20.dp).padding(bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HeirloomCard(padding = 16.dp, radius = 18.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(t.progressTitle, fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = Palette.ink, modifier = Modifier.weight(1f))
                                    Text("${store.answeredCount}/${store.totalCount}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Palette.goldDeep)
                                }
                                Spacer(Modifier.height(8.dp))
                                GoldProgressBar(store.answeredCount.toFloat() / store.totalCount)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    t.fill(t.progressText, "answered" to store.answeredCount, "total" to store.totalCount),
                                    fontSize = 14.sp,
                                    color = Palette.walnutLight
                                )
                            }
                            WalnutButton(t.continueButton, trailing = Icons.AutoMirrored.Filled.KeyboardArrowRight) { start() }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideCard(content: @Composable ColumnScope.() -> Unit) {
    HeirloomCard(
        Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
        padding = 0.dp,
        radius = 24.dp
    ) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

@Composable
private fun SlideTitle(text: String, icon: ImageVector) {
    Column(
        Modifier.fillMaxWidth().padding(bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, null, tint = Palette.gold, modifier = Modifier.size(26.dp))
        Text(text, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Ornament()
    }
}

@Composable
private fun BodyText(text: String) {
    Text(text, fontSize = 18.sp, lineHeight = 27.sp, color = Palette.walnut)
}

@Composable
private fun PillNav(
    title: String,
    leading: ImageVector? = null,
    trailing: ImageVector? = null,
    filled: Boolean = false,
    onClick: () -> Unit,
) {
    val color = if (filled) Palette.onDark else Palette.walnut
    Row(
        Modifier
            .background(if (filled) Palette.walnutGradient else androidx.compose.ui.graphics.SolidColor(Palette.card), CircleShape)
            .border(1.dp, if (filled) Palette.gold.copy(alpha = 0.5f) else Palette.border, CircleShape)
            .pressable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) Icon(leading, null, tint = color, modifier = Modifier.size(22.dp))
        Text(title, color = color, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
        if (trailing != null) Icon(trailing, null, tint = color, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun NameEntry(t: Strings, onBack: () -> Unit, onSubmit: (String) -> Unit) {
    val store = LocalServices.current.store
    val haptics = LocalHapticFeedback.current
    var name by rememberSaveable { mutableStateOf(store.personName) }
    val focus = remember { FocusRequester() }
    val valid = name.isNotBlank()
    fun submit() {
        if (!valid) return
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onSubmit(name.trim())
    }
    LaunchedEffect(Unit) {
        delay(300)
        runCatching { focus.requestFocus() }
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(44.dp).background(Palette.card, CircleShape).border(1.dp, Palette.border, CircleShape).pressable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, t.carouselPrevious, tint = Palette.walnut)
            }
            Spacer(Modifier.weight(1f))
            LanguageToggle(store.language) { store.updateLanguage(it) }
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp)) {
            HeirloomCard(padding = 26.dp, radius = 28.dp) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    BookEmblem(size = 92.dp)
                    Text(t.title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                    Ornament()
                    Text(t.namePrompt, fontFamily = Serif, fontStyle = FontStyle.Italic, fontSize = 20.sp, color = Palette.walnutLight, textAlign = TextAlign.Center)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = { Text(t.namePlaceholder, fontFamily = Serif, fontSize = 20.sp, color = Palette.muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                        textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal, textAlign = TextAlign.Center),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, autoCorrectEnabled = false, imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { submit() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Palette.cream,
                            unfocusedContainerColor = Palette.cream,
                            focusedBorderColor = Palette.gold,
                            unfocusedBorderColor = Palette.borderStrong,
                            cursorColor = Palette.walnut,
                        ),
                        modifier = Modifier.fillMaxWidth().focusRequester(focus)
                    )
                    WalnutButton(t.nameButton, trailing = Icons.AutoMirrored.Filled.KeyboardArrowRight, enabled = valid) { submit() }
                }
            }
        }
    }
}
