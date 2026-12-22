package com.gymmis.trainer

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import kotlin.math.tan

internal object ForgeMetrics {
    val touch = 48.dp
    val icon = 24.dp
    val iconSmall = 20.dp
    val tile = 44.dp
    val buttonHeight = 56.dp
    val progress = 4.dp
    val otpHeight = 64.dp
    val heroHeight = 180.dp
    val line = 1.dp
}

@Composable
internal fun ForgeHeading(text: String, size: TextUnit = Forge.type.h1) {
    Text(text.uppercase(), style = displayStyle(size), color = Forge.colors.text)
}

@Composable
internal fun ForgeEyebrow(text: String) {
    Text(text.uppercase(), color = Forge.colors.muted, fontSize = Forge.type.tiny,
        fontWeight = FontWeight.Bold, letterSpacing = Forge.type.tiny * .1f)
}

@Composable
internal fun ForgeBody(text: String, muted: Boolean = true) {
    Text(text, color = if (muted) Forge.colors.muted else Forge.colors.text,
        fontSize = Forge.type.body, lineHeight = Forge.type.body * 1.4f)
}

@Composable
internal fun ForgeCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(Forge.shapes.large).background(Forge.colors.surface)
        .border(ForgeMetrics.line, Forge.colors.line, Forge.shapes.large)
        .padding(Forge.spacing.lg), content = content)
}

@Composable
internal fun ForgeIconTile(icon: ForgeIcon, accent: Boolean = false) {
    Box(Modifier.size(ForgeMetrics.tile).clip(Forge.shapes.small)
        .background(if (accent) Forge.colors.fill else Forge.colors.secondarySurface),
        contentAlignment = Alignment.Center) {
        ForgeGlyph(icon, Modifier.size(ForgeMetrics.icon), if (accent) Forge.colors.onAccent else Forge.colors.accent)
    }
}

private fun slantedPath(width: Float, height: Float, radius: Float): Path {
    val skew = -tan(Math.toRadians(Forge.buttonSkew.toDouble())).toFloat() * height
    val inset = skew.coerceAtMost(width / 5)
    return Path().apply {
        moveTo(inset + radius, 0f)
        lineTo(width - radius, 0f)
        quadraticTo(width, 0f, width - radius / 2, radius)
        lineTo(width - inset + radius / 2, height - radius)
        quadraticTo(width - inset, height, width - inset - radius, height)
        lineTo(radius, height)
        quadraticTo(0f, height, radius / 2, height - radius)
        lineTo(inset - radius / 2, radius)
        quadraticTo(inset, 0f, inset + radius, 0f)
        close()
    }
}

@Composable
internal fun ForgePrimaryButton(label: String, busy: Boolean, action: () -> Unit) {
    val c = Forge.colors
    Box(Modifier.fillMaxWidth().height(ForgeMetrics.buttonHeight + Forge.spacing.sm)
        .padding(horizontal = Forge.spacing.xs, vertical = Forge.spacing.xs)
        .drawBehind {
            val r = Forge.shapes.button.topStart.toPx(size, this)
            val path = slantedPath(size.width, size.height, r)
            if (!busy) {
                translate(top = Forge.glowOffset.toPx()) {
                    for (layer in 6 downTo 1) {
                        val fraction = layer / 6f
                        drawPath(path, Forge.glowColor.copy(alpha = Forge.glowColor.alpha * (1f - fraction * .8f) / 6f),
                            style = Stroke(Forge.glowBlur.toPx() * fraction))
                    }
                }
            }
            drawPath(path, if (busy) SolidColor(c.secondarySurface) else Forge.primaryGradient)
        }.clickable(enabled = !busy, role = Role.Button, onClick = action),
        contentAlignment = Alignment.Center) {
        if (busy) CircularProgressIndicator(Modifier.size(ForgeMetrics.icon), color = c.text, strokeWidth = 2.dp)
        else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Forge.spacing.sm)) {
            Text(label.uppercase(), color = c.onAccent, fontSize = Forge.type.body, fontWeight = FontWeight.ExtraBold)
            ForgeGlyph(ForgeIcon.ARROW, Modifier.size(ForgeMetrics.iconSmall), c.onAccent)
        }
    }
}

@Composable
internal fun ForgeBanner(text: String, kind: String = "error") {
    val c = Forge.colors
    val (color, icon) = when (kind) {
        "success" -> c.success to ForgeIcon.CHECK
        "warning" -> c.warning to ForgeIcon.WARNING
        else -> c.danger to ForgeIcon.ALERT
    }
    Row(Modifier.fillMaxWidth().clip(Forge.shapes.small).background(color.copy(alpha = .10f))
        .border(ForgeMetrics.line, color.copy(alpha = .65f), Forge.shapes.small)
        .semantics { liveRegion = LiveRegionMode.Polite }.padding(Forge.spacing.md),
        horizontalArrangement = Arrangement.spacedBy(Forge.spacing.sm), verticalAlignment = Alignment.Top) {
        ForgeGlyph(icon, Modifier.size(ForgeMetrics.iconSmall), color)
        Text(text, color = color, fontSize = Forge.type.small, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun ForgeChoice(label: String, chosen: Boolean, icon: ForgeIcon? = null, pill: Boolean = false,
                         modifier: Modifier = Modifier, action: () -> Unit) {
    val c = Forge.colors
    val fill by animateColorAsState(if (chosen) c.fill else c.surface, tween(Forge.fast), label = "choice")
    val shape = if (pill) CircleShape else Forge.shapes.small
    Surface(onClick = action, modifier = modifier.semantics { selected = chosen }, shape = shape, color = fill,
        border = BorderStroke(ForgeMetrics.line, if (chosen) c.accentLight else c.strongLine)) {
        Row(Modifier.heightIn(min = ForgeMetrics.touch).padding(horizontal = Forge.spacing.md),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            val fg = if (chosen) c.onAccent else c.text
            if (icon != null) {
                ForgeGlyph(icon, Modifier.size(ForgeMetrics.iconSmall), fg)
                Spacer(Modifier.width(Forge.spacing.sm))
            }
            Text(label, color = fg, fontSize = Forge.type.small, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
internal fun ForgeField(label: String, value: String, change: (String) -> Unit, icon: ForgeIcon,
    keyboard: KeyboardType = KeyboardType.Text, valid: ((String) -> Boolean)? = null, hint: String? = null) {
    val c = Forge.colors
    var visible by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    var touched by remember { mutableStateOf(false) }
    val invalid = touched && valid?.invoke(value) == false
    Text(label, color = c.text, fontSize = Forge.type.small, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(Forge.spacing.sm))
    OutlinedTextField(value = value, onValueChange = change,
        modifier = Modifier.fillMaxWidth().onFocusChanged {
            if (focused && !it.hasFocus) touched = true
            focused = it.hasFocus
        }, singleLine = true, isError = invalid, shape = Forge.shapes.medium,
        leadingIcon = { ForgeGlyph(icon, Modifier.size(ForgeMetrics.icon), c.muted) },
        trailingIcon = if (keyboard == KeyboardType.Password) ({
            TextButton(onClick = { visible = !visible }) {
                Text(if (visible) "Hide" else "Show", color = c.text, fontSize = Forge.type.small)
            }
        }) else null,
        visualTransformation = if (keyboard == KeyboardType.Password && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = c.text, unfocusedTextColor = c.text, errorTextColor = c.text,
            focusedContainerColor = c.raised, unfocusedContainerColor = c.surface,
            focusedBorderColor = c.accent, unfocusedBorderColor = c.strongLine, cursorColor = c.accent,
            errorBorderColor = c.danger, errorLeadingIconColor = c.danger))
    if (invalid || hint != null) {
        Text(if (invalid) "Check " + label.lowercase() else hint.orEmpty(), color = if (invalid) c.danger else c.muted,
            fontSize = Forge.type.small, modifier = Modifier.padding(top = Forge.spacing.xs))
    }
    Spacer(Modifier.height(Forge.spacing.lg))
}

@Composable
internal fun ForgeProgress(progress: Float) {
    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(ForgeMetrics.progress)
        .clip(CircleShape), color = Forge.colors.accent, trackColor = Forge.colors.secondarySurface)
}

@Composable
internal fun ForgeEmptyState(icon: ForgeIcon, title: String, detail: String) {
    ForgeCard {
        ForgeIconTile(icon)
        Spacer(Modifier.height(Forge.spacing.md))
        Text(title, color = Forge.colors.text, fontWeight = FontWeight.Bold, fontSize = Forge.type.h3)
        ForgeBody(detail)
    }
}

@Composable
internal fun ForgeSection(text: String, detail: String? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = Forge.spacing.md), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { ForgeHeading(text, Forge.type.h2) }
        if (detail != null) Text(detail, color = Forge.colors.muted, fontSize = Forge.type.small)
    }
}
