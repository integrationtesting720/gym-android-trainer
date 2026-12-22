package com.gymmis.trainer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource

// Native outline vectors adapted from forge-theme/icons.js.
internal enum class ForgeIcon(val resource: Int) {
    DUMBBELL(R.drawable.forge_dumbbell),
    HOME(R.drawable.forge_home),
    CALENDAR(R.drawable.forge_calendar),
    USER(R.drawable.forge_user),
    TIMER(R.drawable.forge_timer),
    CHART(R.drawable.forge_chart),
    CHECK(R.drawable.forge_check),
    BACK(R.drawable.forge_back),
    ARROW(R.drawable.forge_arrow),
    PLUS(R.drawable.forge_plus),
    BELL(R.drawable.forge_bell),
    FLAME(R.drawable.forge_flame),
    MAIL(R.drawable.forge_mail),
    LOCK(R.drawable.forge_lock),
    LOCATION(R.drawable.forge_location),
    WARNING(R.drawable.forge_warning),
    ALERT(R.drawable.forge_alert),
    BOLT(R.drawable.forge_bolt),
    HEART(R.drawable.forge_heart),
    FOOD(R.drawable.forge_food),
    EVENT(R.drawable.forge_event),
    COINS(R.drawable.forge_coins),
    EYE(R.drawable.forge_eye),
}

@Composable
internal fun ForgeGlyph(icon: ForgeIcon, modifier: Modifier = Modifier, tint: Color = Forge.colors.text, description: String? = null) {
    Icon(painterResource(icon.resource), contentDescription = description, modifier = modifier, tint = tint)
}
