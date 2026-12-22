package com.gymmis.trainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val vm: TrainerViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val transparent = android.graphics.Color.TRANSPARENT
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(transparent),
            navigationBarStyle = SystemBarStyle.dark(transparent))
        if (android.os.Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        setContent { ForgeTheme { TrainerApp(vm) } }
    }
}

private fun isSetup(screen: Screen) = screen in listOf(Screen.SPECIALTIES, Screen.SCHEDULE, Screen.GYM)

@Composable
private fun TrainerApp(vm: TrainerViewModel) {
    val s by vm.state.collectAsStateWithLifecycle()
    val c = Forge.colors
    BackHandler(enabled = s.screen !in listOf(Screen.WELCOME, Screen.HOME) &&
        (s.screen != Screen.SPECIALTIES || s.editing)) { vm.back() }
    Column(Modifier.fillMaxSize().background(c.background)) {
        Spacer(Modifier.fillMaxWidth().background(c.background).windowInsetsTopHeight(WindowInsets.statusBars))
        Column(Modifier.fillMaxWidth().weight(1f)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))) {
            if (s.screen != Screen.WELCOME) {
                ForgeAppBar(s, vm)
                if (isSetup(s.screen)) SetupTabs(s.screen, vm)
            }
            AnimatedContent(targetState = s.screen, modifier = Modifier.weight(1f),
                transitionSpec = { fadeIn(tween(Forge.medium)) togetherWith fadeOut(tween(Forge.fast)) },
                label = "screen") { screen ->
                when (screen) {
                    Screen.WELCOME -> Welcome(s, vm)
                    Screen.DETAILS -> Details(s, vm)
                    Screen.OTP -> Otp(s, vm)
                    Screen.SPECIALTIES -> Specialties(s, vm)
                    Screen.SCHEDULE -> Schedule(s, vm)
                    Screen.GYM -> Gym(s, vm)
                    Screen.COMPLETE -> Complete(s, vm)
                    Screen.HOME -> Home(s, vm)
                }
            }
        }
    }
}

@Composable
private fun BrandMark() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Forge.spacing.sm)) {
        ForgeGlyph(ForgeIcon.DUMBBELL, Modifier.size(ForgeMetrics.icon), Forge.colors.accent)
        ForgeHeading("Forge", Forge.type.h2)
        Text("COACH", color = Forge.colors.muted, fontSize = Forge.type.tiny, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ForgeAppBar(s: TrainerState, vm: TrainerViewModel) {
    val title = when (s.screen) {
        Screen.DETAILS -> "Trainer details"
        Screen.OTP -> "Email verification"
        Screen.COMPLETE -> "Setup complete"
        Screen.HOME -> "Trainer home"
        else -> "Profile setup"
    }
    Column(Modifier.fillMaxWidth().background(Forge.colors.raised)
        .padding(horizontal = Forge.spacing.gutter, vertical = Forge.spacing.sm)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (s.screen != Screen.HOME && (s.screen != Screen.SPECIALTIES || s.editing)) {
                IconButton(onClick = vm::back, enabled = !s.busy, modifier = Modifier.size(ForgeMetrics.touch)) {
                    ForgeGlyph(ForgeIcon.BACK, Modifier.size(ForgeMetrics.icon), description = "Back")
                }
            } else {
                ForgeGlyph(ForgeIcon.DUMBBELL, Modifier.size(ForgeMetrics.icon), Forge.colors.accent)
            }
            Text(title.uppercase(), Modifier.padding(start = Forge.spacing.md), color = Forge.colors.text,
                fontSize = Forge.type.small, fontWeight = FontWeight.Bold)
        }
        val progress = when (s.screen) {
            Screen.DETAILS -> .2f
            Screen.OTP -> .4f
            Screen.SPECIALTIES -> .6f
            Screen.SCHEDULE -> .8f
            Screen.GYM, Screen.COMPLETE -> 1f
            else -> 0f
        }
        if (progress > 0f) ForgeProgress(progress)
    }
}

@Composable
private fun SetupTabs(screen: Screen, vm: TrainerViewModel) {
    val tabs = listOf(Screen.SPECIALTIES to "Specialties", Screen.SCHEDULE to "Schedule", Screen.GYM to "Gym")
    Row(Modifier.fillMaxWidth().padding(horizontal = Forge.spacing.gutter, vertical = Forge.spacing.md),
        horizontalArrangement = Arrangement.spacedBy(Forge.spacing.sm)) {
        tabs.forEachIndexed { index, (target, label) ->
            val active = screen == target
            Surface(onClick = { vm.selectSection(target) }, modifier = Modifier.weight(1f).semantics { selected = active },
                shape = Forge.shapes.small, color = if (active) Forge.colors.fill else Forge.colors.surface,
                border = BorderStroke(ForgeMetrics.line, if (active) Forge.colors.accent else Forge.colors.line)) {
                Column(Modifier.heightIn(min = ForgeMetrics.touch).padding(Forge.spacing.sm),
                    verticalArrangement = Arrangement.Center) {
                    Text("STEP " + ('A' + index), color = if (active) Forge.colors.onAccent else Forge.colors.muted,
                        fontSize = Forge.type.tiny, fontWeight = FontWeight.Bold)
                    Text(label, color = if (active) Forge.colors.onAccent else Forge.colors.text,
                        fontSize = Forge.type.small, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Footer(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Forge.colors.background)
        .padding(horizontal = Forge.spacing.gutter, vertical = Forge.spacing.md),
        verticalArrangement = Arrangement.spacedBy(Forge.spacing.sm), content = content)
}

@Composable
private fun Welcome(s: TrainerState, vm: TrainerViewModel) {
    val c = Forge.colors
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Column(Modifier.fillMaxWidth().background(c.background).drawBehind {
                val path = Path().apply {
                    moveTo(0f, 0f); lineTo(size.width, 0f)
                    lineTo(size.width, size.height * .45f); lineTo(0f, size.height * .7f); close()
                }
                drawPath(path, Brush.linearGradient(listOf(c.accentDark, c.background)))
            }.padding(Forge.spacing.gutter), verticalArrangement = Arrangement.spacedBy(Forge.spacing.md)) {
                BrandMark()
                Box(Modifier.fillMaxWidth().height(ForgeMetrics.heroHeight), contentAlignment = Alignment.Center) {
                    ForgeGlyph(ForgeIcon.DUMBBELL, Modifier.fillMaxHeight().aspectRatio(1.6f), c.accent)
                }
                ForgeEyebrow("Trainer onboarding")
                ForgeHeading("Coach more.\nAdmin less.", Forge.type.hero)
                ForgeBody("Set up your trainer profile and share your coaching availability.")
            }
            Column(Modifier.padding(Forge.spacing.gutter), verticalArrangement = Arrangement.spacedBy(Forge.spacing.sm)) {
                FeatureRow(ForgeIcon.DUMBBELL, "Training focus", "Choose your coaching specialties")
                FeatureRow(ForgeIcon.CALENDAR, "Weekly schedule", "Set days, times and session length")
                FeatureRow(ForgeIcon.LOCATION, "Gym profile", "Add your main training location")
            }
        }
        Footer {
            s.error?.let { ForgeBanner(it) }
            if (vm.hasSession()) {
                ForgePrimaryButton("Retry session", s.busy) { vm.restore() }
                TextButton(onClick = vm::forgetSession, enabled = !s.busy) { Text("Clear saved session") }
            } else ForgePrimaryButton("Get started", s.busy) { vm.go(Screen.DETAILS) }
        }
    }
}

@Composable
private fun FeatureRow(icon: ForgeIcon, title: String, detail: String) {
    ForgeCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Forge.spacing.md)) {
            ForgeIconTile(icon)
            Column {
                Text(title, color = Forge.colors.text, fontSize = Forge.type.h3, fontWeight = FontWeight.Bold)
                Text(detail, color = Forge.colors.muted, fontSize = Forge.type.small)
            }
        }
    }
}

@Composable
private fun Page(s: TrainerState, eyebrow: String, title: String, subtitle: String,
    button: String, action: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(Forge.spacing.gutter),
            verticalArrangement = Arrangement.spacedBy(Forge.spacing.md)) {
            ForgeEyebrow(eyebrow)
            ForgeHeading(title)
            ForgeBody(subtitle)
            Spacer(Modifier.height(Forge.spacing.xs))
            content()
        }
        Footer {
            s.error?.let { ForgeBanner(it) }
            ForgePrimaryButton(button, s.busy, action)
        }
    }
}

@Composable
private fun Details(s: TrainerState, vm: TrainerViewModel) {
    Page(s, "Your details", "What should clients call you?", "Create your trainer account and review your profile.",
        "Create account", { vm.register() }) {
        Column {
            ForgeField("Full name", s.name, { v -> vm.change { it.copy(name = v.take(20), requestId = "") } },
                ForgeIcon.USER, valid = FormRules::name, hint = "2 to 20 characters")
            ForgeField("Email address", s.email, { v -> vm.change { it.copy(email = v, requestId = "") } },
                ForgeIcon.MAIL, KeyboardType.Email, FormRules::email)
            ForgeField("Password", s.password, { v -> vm.change { it.copy(password = v, requestId = "") } },
                ForgeIcon.LOCK, KeyboardType.Password, FormRules::password, "At least 5 characters")
        }
        ForgeCard {
            ForgeEyebrow("Trainer card preview")
            Spacer(Modifier.height(Forge.spacing.md))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Forge.spacing.md)) {
                ForgeIconTile(ForgeIcon.USER)
                Column {
                    Text(s.name.ifBlank { "Your name" }, color = Forge.colors.text, fontSize = Forge.type.h3, fontWeight = FontWeight.Bold)
                    Text(s.email.ifBlank { "your.email@domain.com" }, color = Forge.colors.muted, fontSize = Forge.type.small)
                }
            }
            if (FormRules.name(s.name) && FormRules.email(s.email)) {
                Spacer(Modifier.height(Forge.spacing.sm))
                ForgeBanner("Profile details entered", "success")
            }
        }
    }
}

@Composable
private fun Otp(s: TrainerState, vm: TrainerViewModel) {
    val c = Forge.colors
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(s.otpExpiresAt) {
        while (now < s.otpExpiresAt) { delay(1000); now = System.currentTimeMillis() }
    }
    val seconds = ((s.otpExpiresAt - now + 999) / 1000).coerceAtLeast(0)
    Page(s, "Verify code", "Check your inbox", "Enter the six digit code for " + s.email + ".",
        "Verify and continue", { vm.verify() }) {
        ForgeIconTile(ForgeIcon.MAIL, accent = true)
        BasicTextField(value = s.otp, onValueChange = { v -> vm.change { it.copy(otp = v.filter(Char::isDigit).take(6)) } },
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Six digit verification code" },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(color = Color.Transparent), cursorBrush = SolidColor(Color.Transparent),
            decorationBox = { inner ->
                Box {
                    Row(horizontalArrangement = Arrangement.spacedBy(Forge.spacing.sm)) {
                        repeat(6) { index ->
                            Box(Modifier.weight(1f).height(ForgeMetrics.otpHeight).clip(Forge.shapes.medium).background(c.surface)
                                .border(ForgeMetrics.line, if (index <= s.otp.length) c.accent else c.strongLine, Forge.shapes.medium),
                                contentAlignment = Alignment.Center) {
                                Text(s.otp.getOrNull(index)?.toString() ?: "", style = displayStyle(Forge.type.h2), color = c.text)
                            }
                        }
                    }
                    Box(Modifier.size(1.dp)) { inner() }
                }
            })
        ForgeBody(if (seconds > 0) "Code expires in " + seconds / 60 + ":" + (seconds % 60).toString().padStart(2, '0')
            else "Code expired. Go back to register again.")
        if (BuildConfig.DEBUG) ForgeBanner("Development code 123456", "warning")
    }
}

private fun specialtyIcon(name: String): ForgeIcon = when (name) {
    "HIIT", "Athletic performance" -> ForgeIcon.BOLT
    "Mobility", "Rehab", "Yoga", "Pre/Postnatal" -> ForgeIcon.HEART
    "Nutrition" -> ForgeIcon.FOOD
    "Endurance" -> ForgeIcon.TIMER
    "Boxing" -> ForgeIcon.FLAME
    else -> ForgeIcon.DUMBBELL
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Specialties(s: TrainerState, vm: TrainerViewModel) {
    Page(s, "Step A", "What do you coach?", "Pick at least one. Clients see these on your profile.",
        "Continue", { vm.next() }) {
        ForgeBody(s.specialties.size.toString() + " selected")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Forge.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Forge.spacing.sm)) {
            s.metadata?.SPECIALTIES.orEmpty().forEach { item ->
                ForgeChoice(item, item in s.specialties, specialtyIcon(item), pill = true) {
                    vm.change { it.copy(specialties = if (item in it.specialties) it.specialties - item else it.specialties + item, error = null) }
                }
            }
        }
    }
}

@Composable
private fun Schedule(s: TrainerState, vm: TrainerViewModel) {
    Page(s, "Step B", "When are you free?", "Choose training days, start times and your session rate.",
        "Continue", { vm.next() }) {
        ForgeSection("Training days", s.days.size.toString() + " days")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Forge.spacing.xs)) {
            s.metadata?.TRAINING_DAYS.orEmpty().forEach { day ->
                ForgeChoice(day.take(3), day in s.days) {
                    vm.change { it.copy(days = if (day in it.days) it.days - day else it.days + day, error = null) }
                }
            }
        }
        ForgeSection("Start times", s.times.size.toString() + " selected")
        s.metadata?.START_TIMES.orEmpty().chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Forge.spacing.sm)) {
                row.forEach { time ->
                    ForgeChoice(time.label, time.value in s.times, modifier = Modifier.weight(1f)) {
                        vm.change { it.copy(times = if (time.value in it.times) it.times - time.value else it.times + time.value, error = null) }
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        ForgeSection("Session length")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Forge.spacing.sm)) {
            s.metadata?.SESSION_LENGTHS.orEmpty().forEach { length ->
                ForgeChoice(length.toString() + " min", s.length == length, modifier = Modifier.weight(1f)) {
                    vm.change { it.copy(length = length, error = null) }
                }
            }
        }
        ForgeField("Rate per session (₹)", s.rate, { v -> vm.change { it.copy(rate = v.filter(Char::isDigit).take(6), error = null) } },
            ForgeIcon.COINS, KeyboardType.Number, FormRules::rate, "Enter a whole amount in INR")
    }
}

@Composable
private fun Gym(s: TrainerState, vm: TrainerViewModel) {
    Page(s, "Step C", "Where do you train?", "Add your main gym or training location.",
        "Finish setup", { vm.save() }) {
        FeatureRow(ForgeIcon.LOCATION, "Main location", "Shown on your trainer profile")
        ForgeField("Gym name", s.gym, { v -> vm.change { it.copy(gym = v.take(120), error = null) } },
            ForgeIcon.LOCATION, valid = FormRules::gym, hint = "2 to 120 characters")
    }
}

@Composable
private fun SummaryLine(icon: ForgeIcon, label: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = Forge.spacing.sm), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Forge.spacing.md)) {
        ForgeGlyph(icon, Modifier.size(ForgeMetrics.icon), Forge.colors.accent)
        Text(label, color = Forge.colors.text, fontSize = Forge.type.small)
    }
}

@Composable
private fun ProfileSummary(s: TrainerState) {
    ForgeCard {
        ForgeEyebrow("Trainer profile")
        ForgeHeading(s.name.ifBlank { "Trainer" }, Forge.type.h2)
        SummaryLine(ForgeIcon.DUMBBELL, s.specialties.joinToString(", ").ifBlank { "No specialties" })
        SummaryLine(ForgeIcon.LOCATION, s.gym.ifBlank { "No gym added" })
        SummaryLine(ForgeIcon.CALENDAR, s.metadata?.TRAINING_DAYS.orEmpty().filter { it in s.days }.joinToString(", "))
        SummaryLine(ForgeIcon.TIMER, s.metadata?.START_TIMES.orEmpty().filter { it.value in s.times }.joinToString(", ") { it.label })
        SummaryLine(ForgeIcon.CHART, (s.length?.toString() ?: "—") + " min · ₹" + s.rate + " per session")
    }
}

@Composable
private fun Complete(s: TrainerState, vm: TrainerViewModel) {
    var shown by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (shown) 1f else .85f, tween(Forge.medium), label = "success")
    LaunchedEffect(Unit) { shown = true }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(Forge.spacing.gutter),
            verticalArrangement = Arrangement.spacedBy(Forge.spacing.md)) {
            ForgeEyebrow("You're set up")
            ForgeHeading("Welcome, " + s.name.substringBefore(' ').ifBlank { "Coach" })
            Box(Modifier.scale(scale)) { ForgeBanner("Profile complete", "success") }
            ForgeCard {
                ForgeEyebrow("Weekly availability")
                ForgeHeading((s.days.size * s.times.size).toString() + " open slots", Forge.type.h2)
                ForgeBody(s.specialties.size.toString() + " specialties · " + s.gym)
            }
            ProfileSummary(s)
        }
        Footer { ForgePrimaryButton("Start coaching", false) { vm.go(Screen.HOME) } }
    }
}

@Composable
private fun Home(s: TrainerState, vm: TrainerViewModel) {
    val today = remember { LocalDate.now() }
    var selectedDay by remember { mutableStateOf(today) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Forge.spacing.gutter),
        verticalArrangement = Arrangement.spacedBy(Forge.spacing.md)) {
        ForgeEyebrow("Let's go")
        ForgeHeading(s.name.substringBefore(' ').ifBlank { "Coach" }, Forge.type.h1)
        ForgeSection(selectedDay.format(DateTimeFormatter.ofPattern("MMMM d", Locale.getDefault())), "Availability")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Forge.spacing.sm)) {
            repeat(7) { offset ->
                val date = today.plusDays(offset.toLong())
                ForgeChoice(date.format(DateTimeFormatter.ofPattern("EEE d", Locale.ENGLISH)), date == selectedDay) { selectedDay = date }
            }
        }
        val day = selectedDay.format(DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH))
        ForgeCard {
            ForgeEyebrow("Training availability")
            ForgeBody(if (day in s.days) s.metadata?.START_TIMES.orEmpty().filter { it.value in s.times }.joinToString(", ") { it.label }
                else "No availability set for this day.")
        }
        ProfileSummary(s)
        TextButton(onClick = vm::edit) { Text("Edit trainer profile", fontWeight = FontWeight.Bold) }
        ForgeSection("Upcoming sessions")
        ForgeEmptyState(ForgeIcon.CALENDAR, "No sessions to show", "Your session schedule will appear here when available.")
    }
}
