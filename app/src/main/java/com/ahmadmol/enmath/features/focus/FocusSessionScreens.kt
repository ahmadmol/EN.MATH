package com.ahmadmol.enmath.features.focus

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import com.ahmadmol.enmath.features.student.studentStageLabel
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.design.*
import java.util.concurrent.TimeUnit

@Composable fun rememberFocusStore(state: LearningState, repository: FocusSessionRepository?): FocusRead? {
    val scope = StudentCatalog.scope(state)
    val changed = repository?.changes?.collectAsStateWithLifecycle()?.value
    return remember(scope, changed) { scope?.let { repository?.read(it) } }
}

@Composable fun FocusSessionRouter(
    state: LearningState,
    ui: FocusUiState,
    vm: FocusSessionViewModel,
    open: (String) -> Unit,
    initialLessonId: String? = null,
    avatarId: String? = null,
    reducedMotion: Boolean = LocalReducedMotion.current,
    summarySessionId: String? = null,
    onSummarySession: (String?) -> Unit = {},
) {
    val active = ui.store.active
    val summary = summarySessionId?.let { id -> ui.store.history.find { it.id == id } }
        ?: ui.store.history.lastOrNull {
            it.status == FocusSessionStatus.FINISHED && it.outcome == null
        }
    when {
        active?.status == FocusSessionStatus.RUNNING || active?.status == FocusSessionStatus.PAUSED ->
            FocusTimerScreen(state, ui, vm, open, avatarId, reducedMotion) { id ->
                onSummarySession(id)
            }
        summary != null && active == null ->
            FocusSummaryScreen(state, summary, ui, vm, open, avatarId, reducedMotion) {
                onSummarySession(null)
            }
        else ->
            FocusSetupScreen(state, ui, vm, open, initialLessonId, avatarId, reducedMotion)
    }
}

@Composable fun FocusSessionEntry(
    state: LearningState,
    repository: FocusSessionRepository?,
    modern: ModernStudentRepository?,
    open: (String) -> Unit,
    initialLessonId: String? = null,
) {
    if (repository == null) {
        LearningPage(Modifier.testTag("screen-focus-unavailable")) {
            Text(tr("Focus sessions need a local student profile.", "جلسات الإنجاز تحتاج ملف طالب محليًا."))
        }
        return
    }
    val scope = StudentCatalog.scope(state)
    val vm: FocusSessionViewModel = viewModel(
        key = "focus-${scope?.ownerId.orEmpty()}-${scope?.generation ?: 0}",
        factory = FocusSessionViewModel.factory(repository),
    )
    LaunchedEffect(scope?.ownerId, scope?.generation) { vm.bind(scope) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    var summarySessionId by rememberSaveable(scope?.ownerId, scope?.generation) { mutableStateOf<String?>(null) }
    // Keep the summary visible after finish even once an outcome is saved.
    LaunchedEffect(ui.store.active?.id, ui.store.history.lastOrNull()?.id) {
        val active = ui.store.active
        if (active == null) {
            val pending = ui.store.history.lastOrNull {
                it.status == FocusSessionStatus.FINISHED && (it.outcome == null || it.id == summarySessionId)
            }
            if (pending != null && summarySessionId == null) summarySessionId = pending.id
        }
    }
    val modernChanged = modern?.changes?.collectAsStateWithLifecycle()?.value
    val modernRead = remember(scope, modernChanged) { scope?.let { modern?.read(it) } }
    val data = (modernRead as? ModernRead.Ready)?.data
    CompositionLocalProvider(LocalStudentAvatarId provides data?.selectedAvatarId) {
        FocusSessionRouter(
            state, ui, vm, open, initialLessonId,
            avatarId = data?.selectedAvatarId,
            reducedMotion = LocalReducedMotion.current || data?.reducedMotion == true,
            summarySessionId = summarySessionId,
            onSummarySession = { summarySessionId = it },
        )
    }
}

private fun formatMs(ms: Long): String {
    val total = TimeUnit.MILLISECONDS.toSeconds(ms).coerceAtLeast(0L)
    val m = total / 60
    val s = total % 60
    return "%d:%02d".format(m, s)
}

@Composable private fun FocusBloom(growth: Float, modifier: Modifier = Modifier) {
    val stem = MaterialTheme.colorScheme.primary
    val petal = MaterialTheme.colorScheme.tertiary
    val g = growth.coerceIn(0f, 1f)
    Canvas(modifier.testTag("focus-bloom")) {
        val w = size.width
        val h = size.height
        val stemHeight = h * (0.28f + 0.42f * g)
        val base = Offset(w / 2f, h * 0.92f)
        val top = Offset(w / 2f, base.y - stemHeight)
        drawLine(stem, base, top, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
        val petalR = (7f + 12f * g).dp.toPx()
        drawCircle(petal.copy(alpha = .9f), petalR, top)
        if (g > 0.2f) {
            drawCircle(petal.copy(alpha = .7f), petalR * .75f, Offset(top.x - petalR, top.y + petalR * .15f))
            drawCircle(petal.copy(alpha = .7f), petalR * .75f, Offset(top.x + petalR, top.y + petalR * .15f))
        }
        drawCircle(stem, petalR * .28f, top)
    }
}

@Composable private fun FocusRing(progress: Float, label: String, large: Boolean, reduce: Boolean, bloom: Float? = null) {
    val colors = MaterialTheme.colorScheme
    val sweep = (progress.coerceIn(0f, 1f) * 360f)
    Box(Modifier.size(if (large) 220.dp else 160.dp).testTag("focus-timer-ring"), contentAlignment = Alignment.Center) {
        if (bloom != null) FocusBloom(bloom, Modifier.align(Alignment.BottomCenter).size(if (large) 96.dp else 64.dp).padding(bottom = 8.dp))
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(width = if (large) 10.dp.toPx() else 8.dp.toPx(), cap = StrokeCap.Round)
            drawArc(colors.outlineVariant.copy(alpha = .35f), -90f, 360f, false, style = stroke,
                size = Size(size.minDimension, size.minDimension),
                topLeft = Offset((size.width - size.minDimension) / 2f, (size.height - size.minDimension) / 2f))
            drawArc(colors.primary, -90f, sweep, false, style = stroke,
                size = Size(size.minDimension, size.minDimension),
                topLeft = Offset((size.width - size.minDimension) / 2f, (size.height - size.minDimension) / 2f))
        }
        Text(label, style = if (large) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
            modifier = Modifier.testTag("focus-timer-label"))
        if (!reduce) {
            // Subtle static ring only; motion lives on the companion, not the digits.
        }
    }
}

@Composable fun FocusSetupScreen(
    state: LearningState,
    ui: FocusUiState,
    vm: FocusSessionViewModel,
    open: (String) -> Unit,
    initialLessonId: String? = null,
    avatarId: String? = null,
    reducedMotion: Boolean = false,
) {
    val stage = state.user?.studyStage
    val seeded = remember(scopeKey(ui.scope), initialLessonId) {
        initialLessonId?.let { id -> stage?.let { FocusSessionEngine.goalFromLesson(it, id) } }
            ?: FocusSessionEngine.defaultGoal(stage)
    }
    var goalTitle by rememberSaveable(scopeKey(ui.scope), seeded.title) { mutableStateOf(seeded.title) }
    var personal by rememberSaveable(scopeKey(ui.scope)) { mutableStateOf(seeded.type == FocusGoalType.PERSONAL) }
    var duration by rememberSaveable(scopeKey(ui.scope)) { mutableStateOf(FocusDefaults.FOCUS_25_MS) }
    var breakOn by rememberSaveable(scopeKey(ui.scope)) { mutableStateOf(true) }
    var lessonId by rememberSaveable(scopeKey(ui.scope), seeded.lessonId) { mutableStateOf(seeded.lessonId) }
    var showPicker by rememberSaveable(scopeKey(ui.scope)) { mutableStateOf(false) }
    val catalog = stage?.let { SourceCurricula.forStage(it) }
    val selectedGoal = if (personal) {
        FocusSessionGoal(goalTitle.trim().ifBlank { seeded.title }, FocusGoalType.PERSONAL)
    } else {
        lessonId?.let { id -> stage?.let { FocusSessionEngine.goalFromLesson(it, id) } } ?: seeded.copy(title = goalTitle.trim().ifBlank { seeded.title })
    }
    LearningPage(Modifier.testTag("screen-focus-setup"), scopeKey(ui.scope)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StudentAvatar(avatarId, if (!reducedMotion) AvatarPose.WELCOME else AvatarPose.IDLE, 56.dp)
            Column(Modifier.weight(1f)) {
                Text(studentStageLabel(stage), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(selectedGoal.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("focus-goal-title"))
            }
        }
        StudentPanel(emphasized = true) {
            Text(tr("Study goal", "هدف الدراسة"), style = MaterialTheme.typography.labelLarge)
            listOfNotNull(selectedGoal.bookTitle, selectedGoal.unitTitle).takeIf { it.isNotEmpty() }?.let {
                Text(it.joinToString(" · "), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.testTag("focus-goal-source"))
            }
            if (!selectedGoal.approvedPractice && selectedGoal.lessonId != null) {
                Text(tr("Book study task — not an in-app completed lesson.", "مهمة دراسة من الكتاب — ليست درسًا مكتملًا داخل التطبيق."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        FocusRing(0f, formatMs(duration), large = true, reduce = reducedMotion, bloom = 0.18f)
        Text(tr("The flower grows only with the session timer. It is not mastery or gems.",
            "الزهرة تكبر مع وقت الجلسة فقط، وليست إتقانًا أو جواهر."),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center)
        Text(tr("Focus duration", "مدة التركيز"), style = MaterialTheme.typography.titleSmall)
        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FocusDefaults.durationOptions.forEach { ms ->
                val minutes = (ms / 60_000L).toInt()
                FilterChip(
                    selected = duration == ms,
                    onClick = { duration = ms },
                    label = { Text(tr("$minutes min", "$minutes د")) },
                    modifier = Modifier.testTag("focus-duration-$minutes"),
                )
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Optional break · 5 min", "استراحة اختيارية · 5 دقائق"), Modifier.weight(1f))
            Switch(breakOn, onCheckedChange = { breakOn = it }, modifier = Modifier.testTag("focus-break-toggle"))
        }
        OutlinedButton({ showPicker = true }, Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("focus-pick-goal")) {
            Text(tr("Choose another curriculum goal", "اختر هدفًا آخر من المنهج"))
        }
        OutlinedTextField(
            value = if (personal) goalTitle else selectedGoal.title,
            onValueChange = { if (it.length <= 200) { personal = true; lessonId = null; goalTitle = it } },
            modifier = Modifier.fillMaxWidth().testTag("focus-personal-goal"),
            label = { Text(tr("Or write a personal goal", "أو اكتب هدفًا شخصيًا")) },
            singleLine = true,
        )
        if (ui.error != null) Text(tr("Could not prepare the session. Previous data is preserved.",
            "تعذّر إعداد الجلسة. البيانات السابقة محفوظة."), color = MaterialTheme.colorScheme.error)
        ui.store.active?.takeIf { it.status == FocusSessionStatus.READY || it.status == FocusSessionStatus.PAUSED }?.let {
            Text(tr("A session is ready to continue.", "توجد جلسة جاهزة للمتابعة."), style = MaterialTheme.typography.bodySmall)
            PrimaryButton(tr("Resume focus", "تابع التركيز"), {
                if (it.status == FocusSessionStatus.READY) vm.start() else vm.resume()
            }, Modifier.testTag("focus-resume-existing"))
        }
        PrimaryButton(tr("Start focusing", "ابدأ التركيز"), {
            val write = vm.prepare(selectedGoal, duration, if (breakOn) FocusDefaults.BREAK_MS else 0L)
            if (write == FocusWrite.SAVED || write == FocusWrite.ALREADY_SAVED) vm.start()
        }, Modifier.testTag("focus-start"))
    }
    if (showPicker && catalog != null) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text(tr("Curriculum goals", "أهداف المنهج")) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    catalog.researches.take(40).forEach { research ->
                        TextButton({
                            personal = false
                            lessonId = research.id
                            goalTitle = if (research.id == Grade9Pilot.lessonId) "مراجعة الكسور المختزلة" else research.title
                            showPicker = false
                        }, Modifier.fillMaxWidth().testTag("focus-goal-${research.id}")) {
                            Text(research.title, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            },
            confirmButton = { TextButton({ showPicker = false }) { Text(tr("Close", "إغلاق")) } },
        )
    }
}

@Composable fun FocusTimerScreen(
    state: LearningState,
    ui: FocusUiState,
    vm: FocusSessionViewModel,
    open: (String) -> Unit,
    avatarId: String? = null,
    reducedMotion: Boolean = false,
    onFinished: (String) -> Unit = {},
) {
    val session = ui.store.active ?: return
    var confirmEnd by rememberSaveable(session.id) { mutableStateOf(false) }
    val onBreak = session.phase == FocusSessionPhase.BREAK
    val pose = when {
        session.timerCompletedNaturally && session.phase == FocusSessionPhase.FOCUS &&
            session.status == FocusSessionStatus.PAUSED -> AvatarPose.ENCOURAGING
        session.status == FocusSessionStatus.RUNNING -> AvatarPose.IDLE
        else -> AvatarPose.THINKING
    }
    val breath = if (!reducedMotion && session.status == FocusSessionStatus.RUNNING) {
        rememberInfiniteTransition(label = "focus-breath").animateFloat(
            0.98f, 1.02f, infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
            label = "breath-scale",
        )
    } else null
    LearningPage(Modifier.testTag("screen-focus-timer"), session.id) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudentAvatar(
                avatarId, pose, 56.dp,
                modifier = Modifier.graphicsLayer {
                    val s = breath?.value ?: 1f
                    scaleX = s; scaleY = s
                },
                motionEnabled = !reducedMotion,
            )
            Text(session.goal.title, style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f).testTag("focus-active-goal"))
        }
        if (onBreak) Text(tr("Break", "استراحة"), style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary, modifier = Modifier.testTag("focus-break-indicator"))
        FocusRing(ui.progress, formatMs(ui.remainingMs), large = true, reduce = reducedMotion, bloom = ui.progress)
        if (session.status == FocusSessionStatus.PAUSED &&
            ((session.phase == FocusSessionPhase.FOCUS && session.timerCompletedNaturally) ||
                (session.phase == FocusSessionPhase.BREAK && session.breakTimerCompleted))
        ) {
            Text(tr("Time is up. Take a calm breath — your goal stays yours to confirm.",
                "انتهى الوقت. خذ نفسًا هادئًا — يبقى الهدف لك لتأكيده."),
                textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag("focus-time-up"))
            if (session.phase == FocusSessionPhase.FOCUS && session.plannedBreakMs > 0L && !session.breakTimerCompleted) {
                OutlinedButton({ vm.beginBreak() }, Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("focus-start-break")) {
                    Text(tr("Start break", "ابدأ الاستراحة"))
                }
            }
            PrimaryButton(tr("Go to summary", "الانتقال إلى الملخص"), {
                val id = session.id
                if (vm.finish(cancel = false) in setOf(FocusWrite.SAVED, FocusWrite.ALREADY_SAVED)) onFinished(id)
            }, Modifier.testTag("focus-to-summary"))
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (session.status == FocusSessionStatus.RUNNING) {
                    OutlinedButton({ vm.pause() }, Modifier.weight(1f).heightIn(min = 48.dp).testTag("focus-pause")) {
                        Icon(Icons.Rounded.Pause, null)
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Pause", "إيقاف مؤقت"))
                    }
                } else {
                    OutlinedButton({ vm.resume() }, Modifier.weight(1f).heightIn(min = 48.dp).testTag("focus-resume")) {
                        Icon(Icons.Rounded.PlayArrow, null)
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Resume", "استئناف"))
                    }
                }
                OutlinedButton({ confirmEnd = true }, Modifier.weight(1f).heightIn(min = 48.dp).testTag("focus-end")) {
                    Text(tr("End session", "إنهاء الجلسة"))
                }
            }
        }
    }
    if (confirmEnd) {
        AlertDialog(
            onDismissRequest = { confirmEnd = false },
            title = { Text(tr("End this focus session?", "إنهاء جلسة التركيز؟")) },
            text = { Text(tr("Actual focus time so far will be saved. Paused time is not counted.",
                "يُحفظ وقت التركيز الفعلي حتى الآن. مدة التوقف لا تُحتسب.")) },
            confirmButton = {
                TextButton({
                    confirmEnd = false
                    val id = session.id
                    if (vm.finish(cancel = false) in setOf(FocusWrite.SAVED, FocusWrite.ALREADY_SAVED)) onFinished(id)
                }, Modifier.testTag("focus-end-confirm")) { Text(tr("Save and end", "حفظ وإنهاء")) }
            },
            dismissButton = { TextButton({ confirmEnd = false }) { Text(tr("Keep focusing", "متابعة التركيز")) } },
        )
    }
}

@Composable fun FocusSummaryScreen(
    state: LearningState,
    session: FocusSession,
    ui: FocusUiState,
    vm: FocusSessionViewModel,
    open: (String) -> Unit,
    avatarId: String? = null,
    reducedMotion: Boolean = false,
    onLeaveSummary: () -> Unit = {},
) {
    var outcome by rememberSaveable(session.id) { mutableStateOf(session.outcome) }
    var savedNote by rememberSaveable(session.id) { mutableStateOf(session.outcome != null) }
    val focusMin = (session.accumulatedFocusMs / 60_000L).toInt()
    val breakMin = (session.accumulatedBreakMs / 60_000L).toInt()
    val statusLabel = if (session.timerCompletedNaturally)
        tr("Timed complete", "مكتملة زمنيًا")
    else tr("Ended early", "منتهية مبكرًا")
    LearningPage(Modifier.testTag("screen-focus-summary"), session.id) {
        Text(tr("Well done! Focus session finished", "أحسنت! انتهت جلسة التركيز"),
            style = MaterialTheme.typography.headlineSmall, modifier = Modifier.testTag("focus-summary-title"))
        StudentAvatar(avatarId,
            if (savedNote && !reducedMotion) AvatarPose.CELEBRATING else AvatarPose.ENCOURAGING, 88.dp)
        StudentPanel {
            Text(session.goal.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("focus-summary-goal"))
            Text(tr("Focus minutes: $focusMin", "دقائق التركيز: $focusMin"), modifier = Modifier.testTag("focus-summary-minutes"))
            if (breakMin > 0) Text(tr("Break minutes: $breakMin", "دقائق الاستراحة: $breakMin"),
                modifier = Modifier.testTag("focus-summary-break"))
            Text(statusLabel, modifier = Modifier.testTag("focus-summary-status"))
            session.linkedPracticeCommandId?.let {
                Text(tr("Linked saved practice: $it", "تدريب محفوظ مرتبط: $it"),
                    style = MaterialTheme.typography.bodySmall)
            } ?: if (session.goal.approvedPractice) {
                Text(tr("No linked practice result in this session.", "لا توجد نتيجة تدريب مرتبطة في هذه الجلسة."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else Unit
        }
        if (!savedNote) {
            Text(tr("How was your progress?", "كيف كان إنجازك؟"), style = MaterialTheme.typography.titleMedium)
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                outcomeRow(tr("I finished my goal", "أنجزت هدفي"), FocusOutcome.COMPLETED, outcome) { outcome = it }
                outcomeRow(tr("I finished part of it", "أنجزت جزءًا منه"), FocusOutcome.PARTIAL, outcome) { outcome = it }
                outcomeRow(tr("I need more time", "أحتاج وقتًا إضافيًا"), FocusOutcome.NEED_MORE, outcome) { outcome = it }
            }
            Text(tr("This is your own acknowledgement — it does not mark lesson mastery or change rewards.",
                "هذا إقرارك الشخصي — لا يُعتبر إتقانًا للدرس ولا يغيّر المكافآت."),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            PrimaryButton(tr("Save progress", "حفظ الإنجاز"), {
                val choice = outcome ?: return@PrimaryButton
                val write = vm.recordOutcome(choice, session.id)
                if (write == FocusWrite.SAVED || write == FocusWrite.ALREADY_SAVED) savedNote = true
            }, Modifier.testTag("focus-save-outcome"), enabled = outcome != null)
        } else {
            Text(
                when (outcome ?: session.outcome) {
                    FocusOutcome.COMPLETED -> tr("Nice steady work. Your focus time is saved.", "عمل ثابت وجميل. وقت تركيزك محفوظ.")
                    FocusOutcome.PARTIAL -> tr("A solid step. You can continue whenever you like.", "خطوة جيدة. يمكنك المتابعة متى شئت.")
                    FocusOutcome.NEED_MORE -> tr("More time is fine. Your progress so far stays with you.", "الوقت الإضافي جيد. ما أنجزته حتى الآن باقٍ معك.")
                    null -> tr("Saved.", "تم الحفظ.")
                },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.testTag("focus-outcome-message"),
            )
        }
        PrimaryButton(tr("Continue studying", "متابعة الدراسة"), {
            onLeaveSummary()
            open(session.goal.lessonId?.let { "lesson/$it" } ?: "training")
        }, Modifier.testTag("focus-continue-study"))
        OutlinedButton({
            onLeaveSummary()
            open(com.ahmadmol.enmath.core.navigation.Routes.Home)
        }, Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("focus-home")) {
            Text(tr("Back to home", "العودة إلى الرئيسية"))
        }
    }
}

@Composable private fun outcomeRow(label: String, value: FocusOutcome, selected: FocusOutcome?, onSelect: (FocusOutcome) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .selectable(selected == value, onClick = { onSelect(value) }, role = Role.RadioButton)
            .testTag("focus-outcome-${value.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected == value, onClick = null)
        Text(label, Modifier.padding(start = 8.dp))
    }
}

private fun scopeKey(scope: StudentScope?) = "${scope?.ownerId.orEmpty()}:${scope?.generation ?: 0}"

/** In-app chip while a real focus session is running away from the timer screen. Display only. */
@Composable fun FocusMiniBar(state: LearningState, repository: FocusSessionRepository?, openFocus: () -> Unit) {
    val scope = StudentCatalog.scope(state)
    if (repository == null || scope == null) return
    val changed = repository.changes.collectAsStateWithLifecycle().value
    var tick by remember { mutableIntStateOf(0) }
    val read = remember(scope.ownerId, scope.generation, changed, tick) { repository.read(scope) }
    val session = (read as? FocusRead.Ready)?.store?.active ?: return
    if (session.status != FocusSessionStatus.RUNNING && session.status != FocusSessionStatus.PAUSED) return
    LaunchedEffect(session.id, session.status) {
        while (true) {
            kotlinx.coroutines.delay(1_000)
            tick++
        }
    }
    val remaining = FocusSessionEngine.remainingMs(session)
    Surface(
        onClick = openFocus,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("focus-mini-timer"),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(formatMs(remaining), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(session.goal.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, modifier = Modifier.weight(1f))
        }
    }
}

@Composable fun FocusProgressSummaryCard(
    state: LearningState,
    repository: FocusSessionRepository?,
    open: (String) -> Unit,
) {
    val read = rememberFocusStore(state, repository)
    val store = (read as? FocusRead.Ready)?.store
    val (minutes, tasks) = store?.let { repository?.summaryMinutes(it) } ?: (0 to 0)
    val detail = when {
        store?.active != null -> tr("Session in progress", "جلسة جارية")
        minutes > 0 || tasks > 0 -> tr("$minutes min · $tasks goals logged", "$minutes د · $tasks مهام مسجّلة")
        else -> tr("Start a quiet study session", "ابدأ جلسة دراسة هادئة")
    }
    com.ahmadmol.enmath.features.student.StudyAction(
        tr("Focus time", "وقت التركيز"),
        detail,
        Icons.Rounded.Timer,
        "progress-focus-summary",
    ) { open(com.ahmadmol.enmath.core.navigation.Routes.Focus) }
}
