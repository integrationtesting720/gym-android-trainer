package com.gymmis.trainer

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*

private fun tokenColor(key: String) = Color(ForgeTokens.colors.getValue(key))
private fun sizeToken(key: String) = ForgeTokens.sizes.getValue(key)

@Immutable
internal data class ForgeColors(
    val background: Color = tokenColor("bg"), val raised: Color = tokenColor("bg-raised"),
    val surface: Color = tokenColor("surface"), val secondarySurface: Color = tokenColor("surface-2"),
    val line: Color = tokenColor("line"), val strongLine: Color = tokenColor("line-strong"),
    val text: Color = tokenColor("text"), val muted: Color = tokenColor("text-muted"),
    val accent: Color = tokenColor("accent"), val fill: Color = tokenColor("accent-fill"),
    val onAccent: Color = tokenColor("on-accent"), val success: Color = tokenColor("success"),
    val warning: Color = tokenColor("warning"), val danger: Color = tokenColor("danger"),
    val accentLight: Color = tokenColor("red-300"), val accentDark: Color = tokenColor("red-700")
)

@Immutable
internal data class ForgeSpacing(
    val xs: Dp = sizeToken("s1").dp, val sm: Dp = sizeToken("s2").dp,
    val md: Dp = sizeToken("s3").dp, val lg: Dp = sizeToken("s4").dp,
    val xl: Dp = sizeToken("s5").dp, val xxl: Dp = sizeToken("s6").dp,
    val gutter: Dp = sizeToken("gutter").dp
)

@Immutable
internal data class ForgeType(
    val hero: TextUnit = sizeToken("fs-hero").sp, val h1: TextUnit = sizeToken("fs-h1").sp,
    val h2: TextUnit = sizeToken("fs-h2").sp, val h3: TextUnit = sizeToken("fs-h3").sp,
    val body: TextUnit = sizeToken("fs-body").sp, val small: TextUnit = sizeToken("fs-sm").sp,
    val tiny: TextUnit = sizeToken("fs-xs").sp
)

internal object ForgeShapes {
    val button = RoundedCornerShape(sizeToken("r-btn").dp)
    val small = RoundedCornerShape(sizeToken("r-sm").dp)
    val medium = RoundedCornerShape(sizeToken("r-md").dp)
    val large = RoundedCornerShape(sizeToken("r-lg").dp)
}
internal object Forge {
    val colors = ForgeColors()
    val spacing = ForgeSpacing()
    val type = ForgeType()
    val shapes = ForgeShapes
    val primaryGradient = Brush.horizontalGradient(listOf(Color(ForgeTokens.gradientStart), Color(ForgeTokens.gradientEnd)))
    val glowColor = Color(ForgeTokens.glowColor)
    val glowOffset = ForgeTokens.glowOffset.dp
    val glowBlur = ForgeTokens.glowBlur.dp
    val buttonSkew = ForgeTokens.skew
    val fast = ForgeTokens.fastMillis
    val medium = ForgeTokens.mediumMillis
}

internal val Barlow = FontFamily(
    Font(R.font.barlow_regular, FontWeight.Normal), Font(R.font.barlow_medium, FontWeight.Medium),
    Font(R.font.barlow_semibold, FontWeight.SemiBold), Font(R.font.barlow_bold, FontWeight.Bold)
)
internal val BarlowDisplay = FontFamily(
    Font(R.font.barlow_condensed_extra_bold_italic, FontWeight.ExtraBold, FontStyle.Italic)
)
internal fun displayStyle(size: TextUnit) = TextStyle(
    fontFamily = BarlowDisplay, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
    fontSize = size, lineHeight = size * .98f
)

@Composable
internal fun ForgeTheme(content: @Composable () -> Unit) {
    val c = Forge.colors
    val scheme = darkColorScheme(
        primary = c.fill, onPrimary = c.onAccent, background = c.background, onBackground = c.text,
        surface = c.surface, onSurface = c.text, surfaceVariant = c.secondarySurface,
        onSurfaceVariant = c.muted, outline = c.strongLine, error = c.danger
    )
    val base = Typography()
    val typography = base.copy(
        bodyLarge = base.bodyLarge.copy(fontFamily = Barlow, fontSize = Forge.type.body),
        bodyMedium = base.bodyMedium.copy(fontFamily = Barlow, fontSize = Forge.type.body),
        bodySmall = base.bodySmall.copy(fontFamily = Barlow, fontSize = Forge.type.small),
        labelLarge = base.labelLarge.copy(fontFamily = Barlow, fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontFamily = Barlow, fontWeight = FontWeight.Bold),
        headlineLarge = displayStyle(Forge.type.h1), headlineMedium = displayStyle(Forge.type.h2)
    )
    MaterialTheme(colorScheme = scheme, typography = typography, content = content)
}
