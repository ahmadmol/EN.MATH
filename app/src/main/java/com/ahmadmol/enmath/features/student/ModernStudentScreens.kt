package com.ahmadmol.enmath.features.student

import androidx.compose.foundation.layout.*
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

@Composable internal fun StudyAction(title: String, detail: String, icon: ImageVector, tag: String, action: () -> Unit) {
    Surface(onClick = action, modifier = Modifier.fillMaxWidth().testTag(tag), shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                if (detail.isNotBlank()) Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable fun ModernToolsScreen(state: LearningState, open: (String) -> Unit) {
    Grade9Scaffold("screen-tools", spacing = 8.dp) {
        item("title") {
            Text(tr("Study tools", "أدوات الدراسة"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        item("hero-tools") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StudyAction(tr("Math solver", "الحل المباشر"), tr("Open the solution pad", "افتح لوحة الحل"), Icons.Rounded.Calculate, "tools-solver") { open(Routes.Solver) }
                StudyAction(tr("Calculator", "الحاسبة"), tr("Exact answers: fractions, roots, π", "نتائج دقيقة: كسور وجذور وπ"), Icons.Rounded.Functions, "tools-calculator") { open(Routes.Calculator) }
                StudyAction(tr("Check my solution", "تحقق من حلّي"), tr("Line-by-line check of your working", "تحقق من خطوات حلّك سطرًا سطرًا"), Icons.Rounded.TaskAlt, "tools-check") { open(Routes.CheckSolution) }
                StudyAction(tr("Graph lab", "الرسم"), tr("Plot functions and study them", "ارسم الدوال وادرس تغيراتها"), Icons.Rounded.AutoGraph, "tools-graph") { open("explore") }
                StudyAction(tr("Focus session", "التركيز"), tr("A quiet study timer", "مؤقت دراسة هادئ"), Icons.Rounded.Timer, "tools-focus") { open(Routes.Focus) }
                StudyAction(tr("Library", "المكتبة"), tr("References and notes", "المراجع والملاحظات"), Icons.Rounded.LocalLibrary, "tools-library") { open("library") }
            }
        }
        if (MathGames.available(state)) item("games") {
            Column(Modifier.testTag("tools-games"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Games", "الألعاب"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StudyAction(tr("Algebra race", "سباق الجبر"), tr("10 equations · type x or pick a gate", "10 معادلات · اكتب x أو اختر بوابة"), Icons.Rounded.SportsScore, "tools-game-algebra") { open(Routes.AlgebraRace) }
                StudyAction(tr("Fraction ship", "سفينة الكسور"), tr("Reduce, build and compare fractions", "اختزل الكسور وكوّنها وقارن بينها"), Icons.Rounded.Sailing, "tools-game-fractions") { open(Routes.FractionShip) }
            }
        }
    }
}

@Composable fun AvatarSelectionScreen(state: LearningState, repository: ModernStudentRepository?, done: () -> Unit) {
    val scope = StudentCatalog.scope(state)
    val reading = rememberModernStudent(state, repository)
    val data = (reading as? ModernRead.Ready)?.data
    var choice by rememberSaveable(scope?.ownerId, data?.selectedAvatarId) { mutableStateOf(data?.selectedAvatarId) }
    var error by remember(scope) { mutableStateOf(false) }

    EntryBackdrop(com.ahmadmol.enmath.R.drawable.bg_companion_select) {
        Column(
            Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .testTag("screen-avatar-selection")
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = tr("Choose your companion", "اختر رفيق رحلتك"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tr(
                        "Pick your favorite character to encourage you across your learning journey",
                        "اختر شخصيتك المفضلة لترافقك وتشاركك رحلة التعلم وتشجعك عند كل إنجاز"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // 2x2 Grid of the 4 characters: Sara, Lama, Omar, Waseem
            val grid = listOf(
                listOf("sara", "lama"),
                listOf("omar", "waseem")
            )

            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                grid.forEach { rowIds ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowIds.forEach { id ->
                            val selected = choice == id
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                else MaterialTheme.colorScheme.surface.copy(alpha = 0.80f),
                                border = androidx.compose.foundation.BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                ),
                                tonalElevation = if (selected) 4.dp else 1.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(0.5f)
                                    .selectable(selected, onClick = { choice = id }, role = Role.RadioButton)
                                    .testTag("avatar-choice-$id")
                            ) {
                                Column(
                                    Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        Modifier.weight(1f).fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        StudentAvatar(
                                            id = id,
                                            pose = if (selected) AvatarPose.WELCOME else AvatarPose.IDLE,
                                            size = 90.dp,
                                            motionEnabled = true
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = avatarName(id),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = avatarSubtitle(id),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    RadioButton(
                                        selected = selected,
                                        onClick = null,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // If user currently has legacy muadh selected, provide visible selection card
                if (choice == "muadh" || data?.selectedAvatarId == "muadh") {
                    val selected = choice == "muadh"
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().selectable(selected, onClick = { choice = "muadh" }, role = Role.RadioButton).testTag("avatar-choice-muadh")
                    ) {
                        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StudentAvatar("muadh", AvatarPose.IDLE, 44.dp)
                            Column(Modifier.weight(1f)) {
                                Text(avatarName("muadh"), style = MaterialTheme.typography.titleSmall)
                                Text(tr("Legacy Companion Preserved", "رفيق محفوظ من النسخة السابقة"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            RadioButton(selected, onClick = null)
                        }
                    }
                }
            }

            if (reading == ModernRead.StorageError || error) {
                Text(
                    tr("The choice was not saved. Your previous data is preserved; restart before retrying.", "لم يُحفظ الاختيار. بياناتك السابقة محفوظة؛ أعد التشغيل قبل المحاولة."),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Column(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PrimaryButton(
                    tr("Save my companion", "احفظ رفيق الرحلة"),
                    {
                        val id = choice
                        val result = if (scope != null && id != null) repository?.selectAvatar(scope, id) else ModernWrite.INVALID
                        if (result in setOf(ModernWrite.SAVED, ModernWrite.ALREADY_SAVED)) done() else error = true
                    },
                    Modifier.testTag("avatar-save"),
                    enabled = choice != null && data != null
                )
                TextButton(
                    done,
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("avatar-later")
                ) {
                    Text(
                        tr("Choose later", "سأختار لاحقًا"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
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
    val compName = companionId?.let { avatarName(it) } ?: tr("Your companion", "رفيقك")

    EntryBackdrop(com.ahmadmol.enmath.R.drawable.bg_success) {
        Column(
            Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .testTag("screen-profile-success")
                .align(Alignment.Center)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(16.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = androidx.compose.ui.graphics.Color(0xFF12D5C7).copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(2.dp, androidx.compose.ui.graphics.Color(0xFF12D5C7)),
                    modifier = Modifier.size(76.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = androidx.compose.ui.graphics.Color(0xFF12D5C7),
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }

                StudentAvatar(
                    id = companionId,
                    pose = AvatarPose.WELCOME,
                    size = 140.dp,
                    motionEnabled = true
                )

                Text(
                    text = tr("Profile Created Successfully!", "تم إنشاء ملفك بنجاح!"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color(0xFFF7F8FF),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = tr(
                        "Welcome to EN.MATH, $studentName! Your profile and companion $compName are ready for your learning journey.",
                        "أهلاً بك في EN.MATH يا $studentName! ملفك المحلي جاهز، ورفيقك $compName مستعد لمرافقتك في رحلتك التعليمية."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = androidx.compose.ui.graphics.Color(0xFFB4C2D8),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }

            Column(
                Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("profile-success-continue"),
                    shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF12D5C7))
                ) {
                    Text(
                        tr("Go to Home", "الانتقال إلى الرئيسية"),
                        color = androidx.compose.ui.graphics.Color(0xFF090F24),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onChangeCompanion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("profile-success-change-avatar"),
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFB4C2D8).copy(alpha = 0.5f))
                ) {
                    Text(
                        tr("Change companion", "تغيير رفيق الرحلة"),
                        color = androidx.compose.ui.graphics.Color(0xFFF7F8FF)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Suppress("UNUSED_PARAMETER")
@Composable fun ModernProfileScreen(state: LearningState, repository: com.ahmadmol.enmath.core.data.StudentStores?, gems: LocalGemsUiState,
    open: (String) -> Unit, logout: () -> Unit, language: (Language) -> Unit, theme: (ThemeMode) -> Unit) {
    val reading = rememberModernStudent(state, repository?.studentExperience)
    val data = (reading as? ModernRead.Ready)?.data
    val scope = StudentCatalog.scope(state)
    var confirm by remember { mutableStateOf(false) }
    var error by remember(scope) { mutableStateOf(false) }
    Grade9Scaffold("screen-profile", spacing = 6.dp) {
        item("identity") {
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StudentAvatar(data?.selectedAvatarId, AvatarPose.WELCOME, 68.dp)
                Column(Modifier.weight(1f)) {
                    Text(studentFacingName(state.user), style = MaterialTheme.typography.titleLarge)
                    Text(studentStageLabel(state.user?.studyStage), style = MaterialTheme.typography.bodySmall)
                    Text(tr("Local profile", "ملف محلي"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton({ open(Routes.Avatar) }, Modifier.heightIn(min = 48.dp).testTag("profile-change-avatar"),
                        contentPadding = PaddingValues(0.dp)) {
                        Text(if (data?.selectedAvatarId == null) tr("Choose a companion", "اختر رفيقًا") else tr("Change companion", "تغيير الرفيق"))
                    }
                }
            }
        }
        item { StudyAction(tr("Notifications", "الإشعارات"), "", Icons.Rounded.Notifications, "profile-notifications") { open("notifications") } }
        item { StudyAction(tr("More settings", "إعدادات إضافية"), "", Icons.Rounded.Settings, "profile-settings") { open("settings") } }
        item("preferences") { Column(Modifier.padding(vertical = 6.dp)) {
            Text(tr("Preferences", "تفضيلاتي"), style = MaterialTheme.typography.titleMedium)
            TextButton({ language(if (state.language == Language.Arabic) Language.English else Language.Arabic) }, Modifier.heightIn(min = 48.dp).testTag("profile-language")) { Text(tr("العربية", "English")) }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(state.theme == mode, onClick = { theme(mode) }, label = {
                        Text(when (mode) { ThemeMode.System -> tr("Device", "الجهاز"); ThemeMode.Light -> tr("Light", "فاتح"); ThemeMode.Dark -> tr("Dark", "داكن") })
                    })
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Reduce motion", "تقليل الحركة"))
                    Text(tr("Limits character and effect movement", "تقليل حركة الشخصيات والمؤثرات"),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(data?.reducedMotion == true, onCheckedChange = { value -> if (scope != null) {
                    val result = repository?.studentExperience?.reducedMotion(scope, value)
                    error = result !in setOf(ModernWrite.SAVED, ModernWrite.ALREADY_SAVED)
                } }, enabled = data != null, modifier = Modifier.testTag("profile-reduced-motion"))
            }
        } }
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
@Composable fun ModernStreakScreen(state: LearningState, repository: com.ahmadmol.enmath.core.data.StudentStores?, open: (String) -> Unit) {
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
        Text("${LearningStreak.current(data.events, System.currentTimeMillis(), data.zone)} " + tr("consecutive days", "أيام متتالية"), style = MaterialTheme.typography.headlineSmall)
        Text(tr("Completed saved practice creates an active day. Browsing, opening the app and internal QA drafts do not.", "إتمام تدريب محفوظ يُسجّل يومًا نشطًا. التصفح وفتح التطبيق ومسودات الاختبار الداخلي لا تُحتسب."))
        Text(tr("Calendar timezone: ${data.zone}", "منطقة التقويم: ${data.zone}"))
        val today = LearningStreak.day(System.currentTimeMillis(), data.zone)
        val active = data.events.map { it.day }.toSet()
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            (today - 6..today).forEach { day ->
                val label = SimpleDateFormat("MM-dd", Locale.ROOT).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(day * 86_400_000L))
                FilterChip(selected = selectedDay == day, onClick = { selectedDay = day }, label = { Text(label + if (day in active) " ✓" else " ·") }, modifier = Modifier.testTag("streak-day-$day"))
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

@Composable fun ModernProgressScreen(state: LearningState, repository: com.ahmadmol.enmath.core.data.StudentStores?, open: (String) -> Unit, activity: Boolean = false,
    gems: LocalGemsUiState? = null) {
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
        if (data != null) item("rewards") { RewardsSection(state, data, g9Data, repository?.naturePractice, gems) }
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

/** XP, gems, streak and achievements: all real numbers derived from this profile's saved sessions. */
@OptIn(ExperimentalLayoutApi::class)
@Composable private fun RewardsSection(state: LearningState, data: ModernStudentData, g9: G9StudyData?, nature: NaturePracticeRepository?, gems: LocalGemsUiState?) {
    val scope = StudentCatalog.scope(state)
    val natureData = remember(scope, nature?.changes?.collectAsState()?.value) {
        scope?.let { (nature?.read(it) as? NatureRead.Ready)?.data }
    }
    val summary = remember(state, data, g9, natureData) {
        LearningRewards.summary(LearningRewards.sessions(state, data, g9, natureData), data.events, System.currentTimeMillis(), data.zone)
    }
    val owner = LocalGemsPolicy.owner(state.user)
    val balance = gems?.account?.takeIf { owner != null && it.owner == owner && gems.owner == owner }?.balance
    Column(Modifier.fillMaxWidth().testTag("progress-rewards"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            RewardStat(tr("XP", "نقاط الخبرة"), "${summary.xp}", Icons.Rounded.Bolt, "progress-xp")
            RewardStat(tr("Gems", "الجواهر"), balance?.toString() ?: "—", Icons.Rounded.Diamond, "progress-gem-balance")
            RewardStat(tr("Streak", "أيام متتالية"), "${summary.streak}", Icons.Rounded.LocalFireDepartment, "progress-streak-count")
            RewardStat(tr("Achievements", "الإنجازات"), "${summary.earned}/${summary.achievements.size}", Icons.Rounded.EmojiEvents, "progress-achievement-count")
        }
        Text(tr("Achievements", "الإنجازات"), style = MaterialTheme.typography.titleSmall)
        summary.achievements.forEach { a ->
            Row(Modifier.fillMaxWidth().heightIn(min = 40.dp).testTag("achievement-${a.id.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(if (a.earned) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock, null, Modifier.size(20.dp),
                    tint = if (a.earned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                Text(a.id.title.text(), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
                    color = if (a.earned) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                Text(if (a.earned) tr("Earned", "مُنجز") else "${minOf(a.progress, a.id.target)}/${a.id.target}",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable private fun RewardStat(label: String, value: String, icon: ImageVector, tag: String) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.testTag(tag)) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Column {
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
