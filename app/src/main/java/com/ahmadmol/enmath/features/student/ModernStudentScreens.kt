package com.ahmadmol.enmath.features.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.design.*
import com.ahmadmol.enmath.core.localgems.*
import com.ahmadmol.enmath.core.model.*
import com.ahmadmol.enmath.core.navigation.Routes
import com.ahmadmol.enmath.features.planner.planDate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Level 03 list tile: surface card, tonal icon square, title + detail, chevron; spring press. */
@Composable internal fun StudyAction(title: String, detail: String, icon: ImageVector, tag: String, action: () -> Unit) {
    val p = L3.c
    val interaction = remember { MutableInteractionSource() }
    Surface(onClick = action, modifier = Modifier.fillMaxWidth().l3Press(interaction).testTag(tag), shape = L3.rMd,
        color = p.surface, border = BorderStroke(1.dp, p.line), shadowElevation = if (p.dark) 0.dp else 1.dp,
        interactionSource = interaction) {
        Row(Modifier.heightIn(min = 56.dp).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(38.dp).clip(L3.rSm).background(p.priSoft), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(20.dp), tint = p.pri)
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = p.ink)
                if (detail.isNotBlank()) Text(detail, style = MaterialTheme.typography.bodySmall, color = p.ink2)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(18.dp), tint = p.ink3)
        }
    }
}

/** Level 03 tool card: clay octagon icon, title, one-line detail. */
@Composable private fun ToolCard(title: String, detail: String, icon: ImageVector, color: Color, tag: String, modifier: Modifier = Modifier, action: () -> Unit) {
    val p = L3.c
    L3Card(modifier.testTag(tag), onClick = action, padding = PaddingValues(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            L3Tile(44.dp, color) { Icon(icon, null, Modifier.size(22.dp), tint = Color.White) }
            Text(title, style = MaterialTheme.typography.titleMedium, color = p.ink)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = p.ink2, minLines = 2)
        }
    }
}

@Composable fun ModernToolsScreen(state: LearningState, open: (String) -> Unit) {
    val p = L3.c
    Grade9Scaffold("screen-tools", spacing = 12.dp) {
        item("title") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tr("Study tools", "أدوات الدراسة"), style = MaterialTheme.typography.headlineMedium, color = p.ink)
                Text(tr("Solve, graph, focus and keep your references close.", "حلّ وارسم وركّز، ومراجعك قريبة منك."),
                    style = MaterialTheme.typography.bodyMedium, color = p.ink2)
            }
        }
        item("hero-tools") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ToolCard(tr("Math solver", "الحل المباشر"), tr("Open the solution pad", "افتح لوحة الحل"), Icons.Rounded.Calculate, p.pri, "tools-solver", Modifier.weight(1f).fillMaxHeight()) { open(Routes.Solver) }
                    ToolCard(tr("Graph lab", "الرسم"), tr("Open the graph canvas", "افتح لوحة الرسم"), Icons.Rounded.AutoGraph, p.hint, "tools-graph", Modifier.weight(1f).fillMaxHeight()) { open("explore") }
                }
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ToolCard(tr("Focus session", "التركيز"), tr("A quiet study timer", "مؤقت دراسة هادئ"), Icons.Rounded.Timer, p.acc, "tools-focus", Modifier.weight(1f).fillMaxHeight()) { open(Routes.Focus) }
                    ToolCard(tr("Library", "المكتبة"), tr("References and notes", "المراجع والملاحظات"), Icons.Rounded.LocalLibrary, p.gem, "tools-library", Modifier.weight(1f).fillMaxHeight()) { open("library") }
                }
            }
        }
    }
}

/** Level 03 character picker: the stage's two characters, their states, then save. Saved ids stay valid. */
@Composable fun AvatarSelectionScreen(state: LearningState, repository: ModernStudentRepository?, done: () -> Unit) {
    val scope = StudentCatalog.scope(state)
    val reading = rememberModernStudent(state, repository)
    val data = (reading as? ModernRead.Ready)?.data
    var choice by rememberSaveable(scope?.ownerId, data?.selectedAvatarId) { mutableStateOf(data?.selectedAvatarId) }
    var error by remember(scope) { mutableStateOf(false) }
    val p = L3.c
    val stage = state.user?.studyStage
    // A saved legacy id keeps its own card (girl: lama/sara, boy: waseem/omar/muadh); new picks save lama / waseem.
    val girlId = if (choice == "sara") "sara" else "lama"
    val boyId = choice?.takeIf { it == "omar" || it == "muadh" } ?: "waseem"
    val current = choice
    val shown = L3Characters.kindFor(current ?: girlId, stage)

    Box(Modifier.fillMaxSize().background(p.bg), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxSize().testTag("screen-avatar-selection")) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(tr("Choose your character", "اختر شخصيتك"), style = MaterialTheme.typography.headlineMedium, color = p.ink)
                    Text(tr("Your character walks the path with you, cheers when you are right and helps when you slip.",
                        "ترافقك في المسار، تشجّعك عند الصواب وتساعدك عند الخطأ."),
                        style = MaterialTheme.typography.bodyMedium, color = p.ink2)
                }
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(girlId, boyId).forEach { id ->
                        val selected = current != null && L3Characters.isGirl(current) == L3Characters.isGirl(id)
                        CompanionChoiceCard(id, stage, selected, Modifier.weight(1f).fillMaxHeight().testTag("avatar-choice-$id")) { choice = id }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(tr("Their states", if (shown == L3Kind.G9F || shown == L3Kind.BacF) "حالاتها" else "حالاته"),
                        style = MaterialTheme.typography.titleLarge, color = p.ink)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf(
                            L3Mood.Correct to tr("Correct answer", "إجابة صحيحة"),
                            L3Mood.Think to tr("Thinking", "التفكير"),
                            L3Mood.Retry to tr("Try again", "المحاولة مجددًا"),
                            L3Mood.Celebrate to tr("Celebrating", "الاحتفال"),
                        ).forEach { (mood, label) ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                L3Character(shown, mood, 72.dp, animate = false)
                                Text(label, style = MaterialTheme.typography.labelSmall, color = p.ink2, textAlign = TextAlign.Center, maxLines = 2)
                            }
                        }
                    }
                }
                if (reading == ModernRead.StorageError || error) {
                    Text(
                        tr("The choice was not saved. Your previous data is preserved; restart before retrying.", "لم يُحفظ الاختيار. بياناتك السابقة محفوظة؛ أعد التشغيل قبل المحاولة."),
                        color = p.bad, style = MaterialTheme.typography.bodySmall
                    )
                }
                // Actions stay inside the scroll so they are reachable at any text size.
                PrimaryButton(
                    tr("Save my character", "احفظ شخصيتي"),
                    {
                        val id = choice
                        val result = if (scope != null && id != null) repository?.selectAvatar(scope, id) else ModernWrite.INVALID
                        if (result in setOf(ModernWrite.SAVED, ModernWrite.ALREADY_SAVED)) done() else error = true
                    },
                    Modifier.testTag("avatar-save"),
                    enabled = choice != null && data != null
                )
                TextButton(done, Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("avatar-later")) {
                    Text(tr("Choose later", "سأختار لاحقًا"), color = p.ink2)
                }
            }
        }
    }
}

@Composable private fun CompanionChoiceCard(id: String, stage: StudyStage?, selected: Boolean, modifier: Modifier, onSelect: () -> Unit) {
    val p = L3.c
    val kind = L3Characters.kindFor(id, stage)
    val border by androidx.compose.animation.animateColorAsState(if (selected) p.pri else p.line, label = "choice-border")
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .l3Press(interaction)
            .l3Elevation(if (selected) 2 else 1, L3.rLg, p)
            .clip(L3.rLg)
            .background(p.surface)
            .border(if (selected) 2.dp else 1.dp, border, L3.rLg)
            .selectable(selected, interactionSource = interaction, indication = ripple(), role = Role.RadioButton, onClick = onSelect)
    ) {
        Column(Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().height(170.dp), contentAlignment = Alignment.BottomCenter) {
                Box(Modifier.fillMaxWidth(1.3f).height(64.dp).offset(y = 28.dp).clip(CircleShape)
                    .background(if (selected) p.priCont else p.surface2))
                L3Character(kind, if (selected) L3Mood.Welcome else L3Mood.Idle, 150.dp)
            }
            Text(tr(L3Characters.nameEn(kind), L3Characters.nameAr(kind)), style = MaterialTheme.typography.titleLarge, color = p.ink,
                modifier = Modifier.padding(top = 8.dp))
            Text(avatarSubtitle(id), style = MaterialTheme.typography.labelMedium, color = p.ink2, textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 10.dp))
        }
        if (selected) Box(Modifier.align(Alignment.TopEnd).padding(10.dp).size(28.dp).clip(CircleShape).background(p.pri), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Check, null, Modifier.size(18.dp), tint = p.onPri)
        }
    }
}

@Composable
fun ProfileSuccessScreen(
    state: LearningState,
    repository: ModernStudentRepository?,
    onContinue: () -> Unit,
    onChangeCompanion: () -> Unit
) {
    val reading = rememberModernStudent(state, repository)
    val data = (reading as? ModernRead.Ready)?.data
    val companionId = data?.selectedAvatarId
    val studentName = studentFacingName(state.user)
    val compName = companionId?.let { avatarName(it) } ?: tr("Your character", "شخصيتك")
    val p = L3.c
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(p.priSoft, p.bg))), contentAlignment = Alignment.Center) {
        Column(
            Modifier.widthIn(max = 520.dp).fillMaxSize().testTag("screen-profile-success").padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(8.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.size(width = 220.dp, height = 70.dp).offset(y = 24.dp).clip(CircleShape).background(p.priCont))
                    StudentAvatar(id = companionId, pose = AvatarPose.WELCOME, size = 180.dp, motionEnabled = true)
                    Box(Modifier.align(Alignment.TopEnd).size(44.dp).clip(CircleShape).background(p.ok), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Check, null, Modifier.size(26.dp), tint = Color.White)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(tr("Profile Created Successfully!", "تم إنشاء ملفك بنجاح!"), style = MaterialTheme.typography.headlineMedium,
                    color = p.ink, textAlign = TextAlign.Center)
                Text(
                    tr("Welcome to EN.MATH, $studentName! Your profile and companion $compName are ready for your learning journey.",
                        "أهلاً بك في EN.MATH يا $studentName! ملفك المحلي جاهز، ورفيقك $compName مستعد لمرافقتك في رحلتك التعليمية."),
                    style = MaterialTheme.typography.bodyLarge, color = p.ink2, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
            Column(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                L3Button(tr("Go to Home", "الانتقال إلى الرئيسية"), onContinue, Modifier.fillMaxWidth().testTag("profile-success-continue"))
                L3Button(tr("Change companion", "تغيير رفيق الرحلة"), onChangeCompanion, Modifier.fillMaxWidth().testTag("profile-success-change-avatar"), kind = L3ButtonKind.Quiet)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Suppress("UNUSED_PARAMETER")
@Composable fun ModernProfileScreen(state: LearningState, repository: LocalDemoRepository?, gems: LocalGemsUiState,
    open: (String) -> Unit, logout: () -> Unit, language: (Language) -> Unit, theme: (ThemeMode) -> Unit) {
    val reading = rememberModernStudent(state, repository?.studentExperience)
    val data = (reading as? ModernRead.Ready)?.data
    val scope = StudentCatalog.scope(state)
    var confirm by remember { mutableStateOf(false) }
    var error by remember(scope) { mutableStateOf(false) }
    Grade9Scaffold("screen-profile", spacing = 6.dp) {
        item("identity") {
            val p = L3.c
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // "My character" room: soft light, a floor, the character greeting.
                Box(Modifier.fillMaxWidth().height(220.dp).clip(L3.rLg)
                    .background(Brush.radialGradient(listOf(p.priCont.copy(alpha = if (p.dark) .55f else .9f), p.surface), radius = 900f)),
                    contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.fillMaxWidth(1.2f).height(80.dp).offset(y = 40.dp).clip(CircleShape)
                        .background(lerpColor(p.priCont, p.surface, .35f)))
                    StudentAvatar(data?.selectedAvatarId, AvatarPose.WELCOME, 190.dp)
                    L3Tag(studentStageLabel(state.user?.studyStage), L3Tone.Primary, Modifier.align(Alignment.TopStart).padding(12.dp))
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(studentFacingName(state.user), style = MaterialTheme.typography.headlineMedium, color = p.ink)
                        Text(tr("Local profile", "ملف محلي"), style = MaterialTheme.typography.bodySmall, color = p.ink2)
                    }
                    L3Button(if (data?.selectedAvatarId == null) tr("Choose a companion", "اختر رفيقًا") else tr("Change companion", "تغيير الرفيق"),
                        { open(Routes.Avatar) }, Modifier.heightIn(min = 48.dp).testTag("profile-change-avatar"), kind = L3ButtonKind.Tonal)
                }
            }
        }
        item { StudyAction(tr("Notifications", "الإشعارات"), "", Icons.Rounded.Notifications, "profile-notifications") { open("notifications") } }
        item { StudyAction(tr("More settings", "إعدادات إضافية"), "", Icons.Rounded.Settings, "profile-settings") { open("settings") } }
        item("preferences") {
            val p = L3.c
            L3Card(Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(tr("Preferences", "تفضيلاتي"), style = MaterialTheme.typography.titleMedium, color = p.ink)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("Language", "اللغة"), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = p.ink)
                        TextButton({ language(if (state.language == Language.Arabic) Language.English else Language.Arabic) },
                            Modifier.heightIn(min = 48.dp).testTag("profile-language")) { Text(tr("العربية", "English"), color = p.pri) }
                    }
                    Text(tr("Theme", "المظهر"), style = MaterialTheme.typography.bodyLarge, color = p.ink)
                    Row(Modifier.fillMaxWidth().clip(L3.rMd).background(p.surface2).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            val on = state.theme == mode
                            FilterChip(on, onClick = { theme(mode) }, modifier = Modifier.weight(1f).heightIn(min = 44.dp), shape = L3.rSm, border = null,
                                colors = FilterChipDefaults.filterChipColors(containerColor = Color.Transparent, labelColor = p.ink2,
                                    selectedContainerColor = p.surface, selectedLabelColor = p.ink),
                                label = { Text(when (mode) { ThemeMode.System -> tr("Device", "الجهاز"); ThemeMode.Light -> tr("Light", "فاتح"); ThemeMode.Dark -> tr("Dark", "داكن") },
                                    Modifier.fillMaxWidth(), textAlign = TextAlign.Center) })
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("Reduce motion", "تقليل الحركة"), color = p.ink)
                            Text(tr("Limits character and effect movement", "تقليل حركة الشخصيات والمؤثرات"),
                                style = MaterialTheme.typography.bodySmall, color = p.ink2)
                        }
                        Switch(data?.reducedMotion == true, onCheckedChange = { value -> if (scope != null) {
                            val result = repository?.studentExperience?.reducedMotion(scope, value)
                            error = result !in setOf(ModernWrite.SAVED, ModernWrite.ALREADY_SAVED)
                        } }, enabled = data != null, modifier = Modifier.testTag("profile-reduced-motion"),
                            colors = SwitchDefaults.colors(checkedTrackColor = p.pri, checkedThumbColor = p.onPri, uncheckedTrackColor = p.surface3, uncheckedBorderColor = p.line2))
                    }
                }
            }
        }
        item { StudyAction(tr("Switch profile or sign out", "تبديل الملف أو الخروج"), "", Icons.Rounded.ManageAccounts, "profile-switch-file") { confirm = true } }
        item { StudyAction(tr("Privacy", "الخصوصية"), "", Icons.Rounded.PrivacyTip, "profile-privacy") { open("student/privacy") } }
        item { StudyAction(tr("Help", "المساعدة"), "", Icons.AutoMirrored.Rounded.HelpOutline, "profile-help") { open("student/help") } }
        if (error || reading == ModernRead.StorageError) item { Text(tr("Saved preferences need attention. Restart before retrying.", "تحتاج التفضيلات المحفوظة مراجعة. أعد التشغيل قبل المحاولة."), color = MaterialTheme.colorScheme.error) }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text(tr("Switch local profile?", "تبديل الملف المحلي؟")) },
        text = { Text(tr("Your learning and character stay saved for this profile.", "يبقى تعلّمك وشخصيتك محفوظين لهذا الملف.")) },
        confirmButton = { TextButton({ confirm = false; logout() }, Modifier.testTag("profile-confirm-logout")) { Text(tr("Continue", "متابعة")) } },
        dismissButton = { TextButton({ confirm = false }) { Text(tr("Cancel", "إلغاء")) } })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable fun ModernStreakScreen(state: LearningState, repository: LocalDemoRepository?, open: (String) -> Unit) {
    val scope = StudentCatalog.scope(state)
    val reading = rememberModernStudent(state, repository?.studentExperience)
    val data = (reading as? ModernRead.Ready)?.data
    var clockWarning by remember(scope) { mutableStateOf(false) }
    var selectedDay by remember(scope) { mutableStateOf<Long?>(null) }
    LaunchedEffect(scope) { if (scope != null) clockWarning = repository?.studentExperience?.refreshLearningDays(scope) == ModernWrite.CLOCK_REVIEW }
    LearningPage(Modifier.testTag("screen-streak"), scope?.ownerId) {
        Text(tr("A little learning, every day", "قليل من التعلم، كل يوم"), style = MaterialTheme.typography.headlineMedium)
        StudentAvatar(data?.selectedAvatarId, AvatarPose.STREAK, 88.dp)
        if (data == null) { Text(tr("Saved learning days are unavailable. Your records are preserved.", "تعذرت قراءة أيام التعلم. سجلاتك محفوظة.")); return@LearningPage }
        val p = L3.c
        Row(Modifier.fillMaxWidth().clip(L3.rLg).background(p.accCont).padding(18.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(56.dp).clip(CircleShape).background(p.acc), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.LocalFireDepartment, null, Modifier.size(32.dp), tint = p.onAcc)
            }
            Text("${LearningStreak.current(data.events, System.currentTimeMillis(), data.zone)} " + tr("consecutive days", "أيام متتالية"),
                style = MaterialTheme.typography.headlineMedium, color = p.onAccCont)
        }
        Text(tr("Completed saved practice creates an active day. Browsing, opening the app and internal QA drafts do not.", "إتمام تدريب محفوظ يُسجّل يومًا نشطًا. التصفح وفتح التطبيق ومسودات الاختبار الداخلي لا تُحتسب."))
        Text(tr("Calendar timezone: ${data.zone}", "منطقة التقويم: ${data.zone}"))
        val today = LearningStreak.day(System.currentTimeMillis(), data.zone)
        val active = data.events.map { it.day }.toSet()
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            (today - 6..today).forEach { day ->
                val label = SimpleDateFormat("MM-dd", Locale.ROOT).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(day * 86_400_000L))
                FilterChip(selected = selectedDay == day, onClick = { selectedDay = day }, label = { Text(label + if (day in active) " ✓" else " ·") },
                    modifier = Modifier.testTag("streak-day-$day"), shape = L3.rFull,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = if (day in active) L3.c.okCont else L3.c.surface, labelColor = if (day in active) L3.c.onOkCont else L3.c.ink2,
                        selectedContainerColor = L3.c.priCont, selectedLabelColor = L3.c.onPriCont),
                    border = FilterChipDefaults.filterChipBorder(true, selectedDay == day, borderColor = L3.c.line, selectedBorderColor = L3.c.pri))
            }
        }
        selectedDay?.let { day -> Text(tr("${data.events.count { it.day == day }} saved practice sessions on this day", "${data.events.count { it.day == day }} جلسات تدريب محفوظة في هذا اليوم")) }
        Text(tr("Every fresh start is welcome. Your previous active days stay saved.", "كل بداية جديدة مرحّب بها. أيام نشاطك السابقة تبقى محفوظة."))
        if (clockWarning) Text(tr("The device clock changed. New days need a clock check.", "تغيّرت ساعة الجهاز. يحتاج تسجيل أيام جديدة مراجعة الوقت."), color = MaterialTheme.colorScheme.error)
        StudentPanel {
            Text(tr("Unlimited energy · ∞", "طاقة غير محدودة · ∞"), style = MaterialTheme.typography.titleLarge)
            Text(tr("Learn and retry as often as you like.", "تعلّم وأعد المحاولة كلما أحببت."))
        }
        active.sortedDescending().forEach { day -> Text(SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(day * 86_400_000L))) }
        OutlinedButton({ open("training") }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(tr("Available practice", "التدريبات المتاحة")) }
    }
}

@Composable fun ModernProgressScreen(state: LearningState, repository: LocalDemoRepository?, open: (String) -> Unit, activity: Boolean = false) {
    val reading = rememberModernStudent(state, repository?.studentExperience)
    val data = (reading as? ModernRead.Ready)?.data
    val g9 = rememberG9Study(state, repository?.grade9Study)
    val g9Data = (g9 as? G9StudyRead.Ready)?.data
    val attempts = StudentCatalog.attempts(state)
    val tag = if (activity) "screen-learning-activity" else if (state.user?.studyStage == StudyStage.G9) "screen-progress-g9" else "screen-progress"
    Grade9Scaffold(tag, spacing = 6.dp) {
        item {
            Text(if (activity) tr("Achievements and activity", "إنجازاتي ونشاطي") else tr("My learning progress", "تقدمي في التعلم"),
                style = MaterialTheme.typography.titleLarge)
        }
        item("l3-summary") {
            val p = L3.c
            val streak = data?.let { LearningStreak.current(it.events, System.currentTimeMillis(), it.zone) } ?: 0
            val saved = if (state.user?.studyStage == StudyStage.G9) g9Data?.attempts?.size ?: 0 else attempts.size
            Box(Modifier.fillMaxWidth().clip(L3.rLg).background(Brush.linearGradient(listOf(p.pri, p.pri2))).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(tr("Keep going — every saved practice counts.", "استمر، كل تدريب محفوظ يُحتسب."),
                            style = MaterialTheme.typography.titleMedium, color = p.onPri)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(
                                streak.toString() to tr("days", "أيام"),
                                saved.toString() to tr("attempts", "محاولات"),
                            ).forEach { (v, l) ->
                                Column(Modifier.clip(L3.rMd).background(p.onPri.copy(alpha = .14f)).padding(horizontal = 14.dp, vertical = 8.dp)) {
                                    Text(v, style = MaterialTheme.typography.headlineMedium, color = p.onPri)
                                    Text(l, style = MaterialTheme.typography.labelMedium, color = p.onPri.copy(alpha = .85f))
                                }
                            }
                        }
                    }
                    StudentAvatar(data?.selectedAvatarId, AvatarPose.STREAK, 110.dp)
                }
            }
        }
        item { StudyAction(tr("Learning days", "أيام التعلم"), "", Icons.Rounded.LocalFireDepartment, "progress-streak") { open(Routes.Streak) } }
        item {
            com.ahmadmol.enmath.features.focus.FocusProgressSummaryCard(state, repository?.focusSessions, open)
        }
        if (state.user?.studyStage == StudyStage.G9) {
            item { Grade9EvidenceSection(state, repository?.grade9Study, open, compact = !activity) }
            item { Grade9NatureEvidenceSection(state, repository?.naturePractice, open, compact = !activity) }
            if (activity) g9Data?.attempts?.asReversed()?.forEach { attempt -> item("pilot:${attempt.record.commandId}") {
                StudyAction(tr("Fractions practice", "تدريب الكسور"), planDate(attempt.record.timestamp) + " · ${attempt.record.correct}/${attempt.record.total}", Icons.Rounded.TaskAlt, "activity-${attempt.record.commandId}") { open("g9/result/${attempt.record.commandId}") }
            } }
        } else {
            item {
                Column(Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(tr("Saved attempts: ${attempts.size}", "المحاولات المحفوظة: ${attempts.size}"), style = MaterialTheme.typography.titleSmall)
                    Text(tr("Demo lessons completed: ${StudentCatalog.completed(state).size}", "الدروس التجريبية المكتملة: ${StudentCatalog.completed(state).size}"),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            attempts.asReversed().forEach { attempt -> item("attempt:${attempt.commandId}") {
                StudyAction(StudentCatalog.catalog(StudyStage.BAC).sets.find { it.id == attempt.setId }?.title?.text().orEmpty(), "${attempt.correct}/${attempt.total} · ${planDate(attempt.timestamp)}", Icons.Rounded.TaskAlt, "activity-${attempt.commandId}") { open("practice/${attempt.setId}/result?attempt=${attempt.commandId}") }
            } }
        }
        if (StudentContentManifest.allowsInternal(state, StudyStage.G9)) data?.results?.asReversed()?.forEach { result -> item("qa:${result.id}") {
            StudyAction(tr("Saved attempt", "محاولة محفوظة"), SourceCurricula.forStage(StudyStage.G9).research(result.lessonId)?.title.orEmpty(), Icons.Rounded.Science, "activity-qa-${result.id}") { open("qa/result/${result.id}") }
        } }
        item { StudyAction(tr("Mistake review", "مراجعة الأخطاء"), "", Icons.Rounded.History, "progress-review") { open("review") } }
        item { StudyAction(tr("Wallet and rewards", "المحفظة والمكافآت"), "", Icons.Rounded.Diamond, "progress-gems") { open("gems/wallet") } }
        if (reading == ModernRead.StorageError) item { Text(tr("Activity storage is unavailable. Your previous records are preserved.", "تعذرت قراءة سجل النشاط. سجلاتك السابقة محفوظة."), color = MaterialTheme.colorScheme.error) }
    }
}

@Composable fun ModernTrainingHub(state: LearningState, open: (String) -> Unit) {
    Grade9Scaffold("screen-training") {
        item { Text(tr("Practice and review", "تدريب ومراجعة"), style = MaterialTheme.typography.headlineMedium) }
        if (state.user?.studyStage == StudyStage.G9) {
            if (StudentContentManifest.allowsGrade9Activity(state, Grade9Pilot.lessonId)) {
                item { StudyAction(tr("Reduced fractions", "الكسور المختزلة"), tr("Practice available", "تدريب متاح"), Icons.Rounded.EditNote, "training-fractions") { open("g9/practice") } }
            }
            item { Text(tr("Other practice is not available yet.", "بقية التدريبات غير متاحة بعد.")) }
        } else state.practiceSets.forEach { set -> item(set.id) {
            val questions = BacDemoExerciseSource(state).forSet(set.id)
            StudyAction(set.title.text(), tr("${questions.size} preserved demo questions", "${questions.size} أسئلة تجريبية محفوظة"), Icons.Rounded.EditNote, "training-${set.id}") { open("practice/${set.id}") }
        } }
        item { StudyAction(tr("Review my mistakes", "مراجعة أخطائي"), "", Icons.Rounded.History, "training-review") { open("review") } }
    }
}

@Composable fun StudentInformationScreen(state: LearningState, kind: String, open: (String) -> Unit) {
    LearningPage(Modifier.testTag("screen-student-$kind")) {
        when (kind) {
            "privacy" -> {
                Text(tr("Your privacy", "خصوصيتك"), style = MaterialTheme.typography.headlineMedium)
                Text(tr("Profiles, learning, character choices and rewards are stored on this device. Cloud sync is not connected. No Firebase login or advertising is enabled.", "الملفات والتعلم واختيار الشخصية والمكافآت محفوظة على هذا الجهاز. المزامنة السحابية غير متصلة. تسجيل Firebase والإعلانات غير مفعّلين."))
                Text(tr("Switching profiles preserves each profile's records. Do not clear app data to solve storage errors.", "تبديل الملفات يحفظ سجلات كل ملف. لا تمسح بيانات التطبيق لمعالجة خطأ تخزين."))
            }
            "help" -> {
                Text(tr("How to study", "كيف أتعلم؟"), style = MaterialTheme.typography.headlineMedium)
                Text(tr("Open Sections and units on Home, then tap a station. Tools open the solver, graph, focus timer and library.", "من الرئيسية افتح «الأقسام والوحدات»، ثم اضغط المحطة. الأدوات تفتح الحل والرسم ومؤقت التركيز والمكتبة."))
                Text(tr("Checking off a study goal does not award gems and does not prove mastery. Gems follow saved practice rules only.", "تعليم الهدف في خطتك لا يمنح جواهر ولا يثبت الإتقان. الجواهر تتبع قواعد التدريب المحفوظ فقط."))
                Text(tr("Practice saves your answers before showing success. If a save fails, restart before retrying; your previous records remain preserved.", "يحفظ التدريب إجاباتك قبل تأكيد النجاح. إذا فشل الحفظ فأعد التشغيل قبل المحاولة؛ السجلات السابقة محفوظة."))
            }
            else -> {
                val catalog = SourceCurricula.forState(state)
                Text(tr("Content status", "حالة المحتوى"), style = MaterialTheme.typography.headlineMedium)
                Text(tr("${catalog?.units?.size ?: 0} indexed units · ${catalog?.researches?.size ?: 0} lesson references", "${catalog?.units?.size ?: 0} وحدات مفهرسة · ${catalog?.researches?.size ?: 0} مراجع دروس"))
                Text(tr("Textbook explanations and exercises require mathematical, edition and publication-rights review. Source browsing is not completed learning.", "تحتاج شروحات الكتاب وتدريباته اعتماد الرياضيات والطبعة وحقوق النشر. تصفح المصدر ليس تعلّمًا مكتملًا."))
                if (state.user?.studyStage == StudyStage.G9) Text(tr("192 original questions remain drafts; six were already integrated. Only internal Debug QA includes the draft bank. Release contains no draft bank.", "192 سؤالًا أصليًا ما زالت مسودات؛ ستة منها كانت مدمجة سابقًا. يحتوي Debug الداخلي فقط على البنك التجريبي. لا يتضمن Release بنك المسودات."))
                else Text(tr("2 books · 14 units · 63 lessons. The 27 activity/exercise sections are an index, not extracted questions. The ${DemoContent.preservedLessonCount} existing demo lessons remain separate.", "كتابان · 14 وحدة · 63 درسًا. أقسام الأنشطة والتمارين الـ27 فهرس وليست أسئلة مستخرجة. الدروس التجريبية الـ${DemoContent.preservedLessonCount} مستقلة."))
            }
        }
        OutlinedButton({ open(Routes.Tools) }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(tr("My study tools", "أدوات دراستي")) }
    }
}
