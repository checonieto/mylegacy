package app.rork.xoa18lsfhdwhqm45gr0ar.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.xoa18lsfhdwhqm45gr0ar.R
import app.rork.xoa18lsfhdwhqm45gr0ar.data.AppLanguage
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.theme.Palette
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.theme.Serif

/** Parchment backdrop with a soft golden glow, behind every screen. */
@Composable
fun ParchmentBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Palette.cream, Palette.parchment)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                Brush.radialGradient(
                    listOf(Palette.gold.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width / 2, 0f),
                    radius = 420.dp.toPx()
                )
            )
            drawRect(
                Brush.radialGradient(
                    listOf(Palette.walnut.copy(alpha = 0.06f), Color.Transparent),
                    center = Offset(size.width, size.height),
                    radius = 380.dp.toPx()
                )
            )
        }
        content()
    }
}

/** Scale-and-fade on press, with a light haptic, for every tappable surface. */
@Composable
fun Modifier.pressable(enabled: Boolean = true, role: Role = Role.Button, onClick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium), label = "press")
    val haptics = LocalHapticFeedback.current
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            alpha = if (pressed) 0.88f else 1f
        }
        .clickable(interaction, indication = null, enabled = enabled, role = role) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
}

/** Cream card with a warm border and soft walnut shadow. */
@Composable
fun HeirloomCard(
    modifier: Modifier = Modifier,
    padding: Dp = 20.dp,
    radius: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier
            .shadow(6.dp, shape, ambientColor = Palette.walnut.copy(alpha = 0.25f), spotColor = Palette.walnut.copy(alpha = 0.25f))
            .clip(shape)
            .background(Palette.card)
            .border(1.dp, Palette.border, shape)
            .padding(padding),
        content = content
    )
}

/** Thin gold rule with a sparkle — the book's ornament. */
@Composable
fun Ornament(width: Dp = 44.dp, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.width(width).height(1.dp).background(Palette.gold.copy(alpha = 0.55f)))
        Icon(Icons.Filled.AutoAwesome, null, tint = Palette.gold, modifier = Modifier.size(15.dp))
        Box(Modifier.width(width).height(1.dp).background(Palette.gold.copy(alpha = 0.55f)))
    }
}

/** Large walnut-gradient pill button. */
@Composable
fun WalnutButton(
    title: String,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    trailing: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    onClick: () -> Unit,
) {
    val brush = if (enabled) Palette.walnutGradient else Brush.horizontalGradient(listOf(Palette.disabled, Palette.disabledDeep))
    Row(
        modifier
            .fillMaxWidth()
            .shadow(if (enabled) 8.dp else 0.dp, CircleShape, spotColor = Palette.walnut, ambientColor = Palette.walnut)
            .clip(CircleShape)
            .background(brush)
            .border(1.dp, Palette.gold.copy(alpha = if (enabled) 0.45f else 0f), CircleShape)
            .pressable(enabled = enabled && !loading, onClick = onClick)
            .padding(vertical = 17.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) {
            CircularProgressIndicator(color = Palette.onDark, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
        } else if (leading != null) {
            Icon(leading, null, tint = Palette.onDark, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(
            title,
            color = Palette.onDark,
            fontFamily = Serif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 21.sp,
            textAlign = TextAlign.Center
        )
        if (trailing != null && !loading) {
            Spacer(Modifier.width(10.dp))
            Icon(trailing, null, tint = Palette.onDark, modifier = Modifier.size(24.dp))
        }
    }
}

/** Cream outline pill used for secondary actions. */
@Composable
fun OutlinePillButton(
    title: String,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    color: Color = Palette.walnut,
    borderColor: Color = Palette.borderStrong,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(Palette.card)
            .border(BorderStroke(2.dp, borderColor), CircleShape)
            .pressable(enabled = enabled, onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            Icon(leading, null, tint = if (enabled) color else Palette.disabled, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(title, color = if (enabled) color else Palette.disabled, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, textAlign = TextAlign.Center)
    }
}

/** "Recording the story and legacy of …" banner on every inner screen. */
@Composable
fun NameBanner(prefix: String, name: String) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Palette.card)
                .padding(vertical = 10.dp, horizontal = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.MenuBook, null, tint = Palette.gold, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                buildAnnotatedString {
                    append("$prefix ")
                    withStyle(SpanStyle(fontFamily = Serif, fontWeight = FontWeight.Bold, color = Palette.walnut)) { append(name) }
                },
                color = Palette.walnutLight,
                fontSize = 15.sp,
                maxLines = 2,
                textAlign = TextAlign.Center
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.border))
    }
}

/** ES / EN / PT pill switch. */
@Composable
fun LanguageToggle(current: AppLanguage, onChange: (AppLanguage) -> Unit) {
    val haptics = LocalHapticFeedback.current
    Row(
        Modifier
            .shadow(3.dp, CircleShape, spotColor = Palette.walnut.copy(alpha = 0.3f))
            .clip(CircleShape)
            .background(Palette.card)
            .border(1.dp, Palette.border, CircleShape)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Language, null, tint = Palette.walnutLight, modifier = Modifier.padding(start = 8.dp, end = 2.dp).size(16.dp))
        AppLanguage.entries.forEach { lang ->
            val active = lang == current
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(if (active) Palette.walnut else Color.Transparent)
                    .clickable(role = Role.RadioButton) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onChange(lang)
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(lang.label, color = if (active) Palette.onDark else Palette.walnutLight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

/** Gold-ringed cream medallion holding the logo mark. */
@Composable
fun BookEmblem(size: Dp = 88.dp) {
    Box(
        Modifier
            .size(size)
            .shadow(10.dp, CircleShape, spotColor = Palette.walnut)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Palette.card, Palette.cream)))
            .border(size * 0.035f, Palette.gold, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.fillMaxSize().padding(size * 0.09f).border(1.dp, Palette.gold.copy(alpha = 0.35f), CircleShape))
        Image(
            painterResource(R.drawable.logo_mark),
            contentDescription = null,
            modifier = Modifier.padding(horizontal = size * 0.19f, vertical = size * 0.26f)
        )
    }
}

/** Speaker on/off circle used on the welcome and question screens. */
@Composable
fun VoiceToggleButton(isOn: Boolean, onLabel: String, offLabel: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (isOn) Palette.walnutGradient else Brush.linearGradient(listOf(Palette.card, Palette.card)))
            .border(1.5.dp, if (isOn) Palette.gold.copy(alpha = 0.6f) else Palette.border, CircleShape)
            .pressable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            if (isOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
            contentDescription = if (isOn) onLabel else offLabel,
            tint = if (isOn) Palette.onDark else Palette.muted,
            modifier = Modifier.size(20.dp)
        )
    }
}

/** Gold progress bar. */
@Composable
fun GoldProgressBar(value: Float, modifier: Modifier = Modifier) {
    val animated by animateFloatAsState(value.coerceIn(0f, 1f), spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow), label = "progress")
    Canvas(modifier.fillMaxWidth().height(8.dp)) {
        val r = androidx.compose.ui.geometry.CornerRadius(size.height / 2)
        drawRoundRect(Palette.border, cornerRadius = r)
        val w = maxOf(8.dp.toPx(), size.width * animated)
        drawRoundRect(Palette.goldGradient, size = androidx.compose.ui.geometry.Size(w, size.height), cornerRadius = r)
    }
}

/** Destructive "Start New Story" outline button. */
@Composable
fun StartNewStoryButton(title: String, onClick: () -> Unit) {
    OutlinePillButton(title, leading = Icons.Filled.Refresh, color = Palette.brick, borderColor = Palette.brick, onClick = onClick)
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.titleLarge, color = Palette.walnut, modifier = modifier)
}
