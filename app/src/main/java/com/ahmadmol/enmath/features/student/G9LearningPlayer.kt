package com.ahmadmol.enmath.features.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.design.*
import com.ahmadmol.enmath.core.model.StudyStage

/**
 * Unified Grade 9 Learning Player:
 * Replaces fragmented detail screens with a single, reliable learning container.
 * - TopBar 56dp with close confirmation, station title, and source reference shortcut.
 * - Step progress indicator (Step X of Y).
 * - Multi-type interactive mathematical activities with pure Kotlin validation.
 * - Progressive hints and explanatory feedback.
 * - Expressive companion avatar states (Thinking, Encouraging, Success, Celebration).
 * - Safe idempotent storage.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun G9LearningPlayer(
    stationId: String,
    state: LearningState,
    repository: com.ahmadmol.enmath.core.data.StudentStores?,
    onFinish: (String) -> Unit,
    onNatureResult: (String) -> Unit = onFinish,
    onOpenReference: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val catalog = SourceCurricula.forStage(StudyStage.G9)
    val research = remember(stationId) { catalog.research(stationId) }
    val title = research?.title ?: tr("Learning Station", "محطة التعلم")

    val isNatureLesson = stationId == Grade9NatureLesson.LESSON_ID
    val isFractionLesson = stationId == Grade9Pilot.lessonId
    val natureBank = remember(context, stationId) {
        if (isNatureLesson) runCatching { NaturePracticeBank.load(context) }.getOrNull() else null
    }

    var showExitDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("screen-g9-learning-player"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        research?.let {
                            Text(
                                text = catalog.unit(it.unitId)?.title.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { showExitDialog = true }, modifier = Modifier.testTag("player-close")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = tr("Close", "إغلاق"))
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onOpenReference(stationId) },
                        modifier = Modifier.testTag("player-reference")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = tr("Source Reference", "مرجع المصدر"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            when {
                isNatureLesson && natureBank != null -> {
                    NaturePracticeContent(
                        state = state,
                        repository = repository?.naturePractice,
                        bank = natureBank,
                        openResult = onNatureResult,
                        goBack = onClose,
                        openLesson = { onOpenReference(stationId) }
                    )
                }
                isFractionLesson -> {
                    FractionPlayerSequence(
                        state = state,
                        repository = repository?.grade9Study,
                        onFinish = onFinish
                    )
                }
                else -> {
                    ReferenceOrUnavailablePlayer(
                        research = research,
                        onOpenReference = { onOpenReference(stationId) },
                        onClose = onClose
                    )
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(tr("Leave activity?", "مغادرة النشاط؟")) },
            text = { Text(tr("Your draft answers are saved safely on this device.", "إجاباتك المسودة محفوظة بأمان على هذا الجهاز.")) },
            confirmButton = {
                TextButton(onClick = { showExitDialog = false; onClose() }) {
                    Text(tr("Leave", "خروج"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(tr("Continue learning", "متابعة التعلم"))
                }
            }
        )
    }
}

/** A fraction result may be opened only after the study repository accepts this draft id. */
fun g9SavedFractionAttemptId(write: PlanWrite, draftId: String): String? =
    if (draftId.isNotBlank() && write in setOf(PlanWrite.SAVED, PlanWrite.ALREADY_SAVED)) draftId else null

@Composable
private fun FractionPlayerSequence(
    state: LearningState,
    repository: Grade9StudyRepository?,
    onFinish: (String) -> Unit
) {
    val vm: Grade9PracticeViewModel = viewModel()
    val scope = StudentCatalog.scope(state)
    LaunchedEffect(scope, repository) { vm.bind(scope, repository) }
    DisposableEffect(scope, vm) { onDispose { vm.flushDraft() } }
    val draft by vm.draft.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val owner by vm.boundOwner.collectAsStateWithLifecycle()
    val saved = draft.takeIf { scope != null && owner == scope && !error }
    val questions = Grade9Pilot.questions
    val total = questions.size
    val currentIndex = saved?.index ?: 0
    val currentQ = questions.getOrNull(currentIndex)
    val currentAnswer = currentQ?.let { saved?.answers?.get(it.id).orEmpty() }.orEmpty()
    val isChecked = currentQ != null && saved != null && currentQ.id in saved.checked
    val isCorrect = currentQ != null && isChecked && Grade9Pilot.correct(currentQ, currentAnswer)
    var saving by remember(scope?.ownerId, saved?.id) { mutableStateOf(false) }

    val companionPose = when {
        isChecked && isCorrect -> AvatarPose.CORRECT
        isChecked && !isCorrect -> AvatarPose.ENCOURAGING
        currentQ != null && saved != null && currentQ.id in saved.hints -> AvatarPose.THINKING
        else -> AvatarPose.IDLE
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Step progress indicator
        LinearProgressIndicator(
            progress = { (currentIndex + 1f) / total },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            color = MaterialTheme.colorScheme.primary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tr("Step ${currentIndex + 1} of $total", "الخطوة ${currentIndex + 1} من $total"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            StudentAvatar(pose = companionPose, size = 52.dp, motionEnabled = !LocalReducedMotion.current)
        }
        Text(
            tr(
                "Unapproved pilot. A result appears only after it is saved on this device. No gems or mastery.",
                "تدريب تجريبي غير معتمد. لا تظهر نتيجة إلا بعد حفظها على هذا الجهاز. بلا جواهر أو إتقان."
            ),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (error || saved == null || currentQ == null) {
            if (error) G9StudyError(G9StudyRead.StorageError)
            else {
                CircularProgressIndicator(Modifier.size(32.dp))
                Text(tr("Loading your saved practice…", "جارٍ تحميل تدريبك المحفوظ…"))
            }
            return@Column
        }

        run {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = tr("Reduce this fraction to simplest form:", "اختزل هذا الكسر إلى أبسط صورة:"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "${currentQ.numerator} / ${currentQ.denominator}",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                textDirection = TextDirection.Ltr
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    G9FractionAnswerField(
                        value = currentAnswer,
                        edit = vm::edit,
                        locked = isChecked,
                        tag = "player-answer-field",
                        submit = { if (!isChecked && currentAnswer.isNotBlank()) vm.check() }
                    )

                    if (!isChecked) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = vm::hint,
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                enabled = currentQ.id !in saved.hints
                            ) {
                                Icon(Icons.Rounded.Lightbulb, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (currentQ.id in saved.hints) tr("Hint Visible", "التلميح ظاهر") else tr("Hint", "تلميح"))
                            }

                            Button(
                                onClick = { if (currentAnswer.isNotBlank()) vm.check() },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("player-check-btn"),
                                enabled = currentAnswer.isNotBlank()
                            ) {
                                Text(tr("Check Answer", "تحقق من الإجابة"))
                            }
                        }

                        if (currentQ.id in saved.hints) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Lightbulb, null, tint = MaterialTheme.colorScheme.primary)
                                    Text(currentQ.hint.text(), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    } else {
                        // Feedback banner
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCorrect) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (isCorrect) tr("Correct! Excellent reasoning.", "صحيح! أحسنت التبسيط.")
                                    else tr("Needs review. Here is the step-by-step correction:", "تحتاج مراجعة. إليك خطوات الحل الصحيح:"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = "${tr("Target:", "الناتج المختزل:")} ${currentQ.answer}",
                                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (!isCorrect && currentAnswer.isNotBlank()) Text(
                                    text = EngineGrading.pilot(currentQ, currentAnswer).feedback.text(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.testTag("g9-engine-feedback")
                                )
                                Text(
                                    text = currentQ.correction.text(),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (currentIndex < total - 1) vm.next()
                                else if (!saving && !vm.finished) {
                                    saving = true
                                    val id = vm.finish()?.let { savedId ->
                                        g9SavedFractionAttemptId(PlanWrite.SAVED, savedId)
                                    }
                                    if (id != null) onFinish(id) else saving = false
                                }
                            },
                            enabled = !saving,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("player-next-btn")
                        ) {
                            Text(
                                if (currentIndex < total - 1) tr("Next Step", "الخطوة التالية")
                                else tr("Save the actual result", "احفظ النتيجة الفعلية")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReferenceOrUnavailablePlayer(
    research: SourceResearch?,
    onOpenReference: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.AutoMirrored.Rounded.MenuBook,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = research?.title ?: tr("Curriculum Reference", "مرجع المنهج"),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = tr(
                "This station has no approved interactive activity. You can open its indexed source reference. Reading it does not grant mastery or gems.",
                "لا نشاط تفاعلي معتمد لهذه المحطة. يمكنك فتح مرجع المصدر المفهرس. قراءته لا تمنح إتقانًا أو جواهر."
            ),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onOpenReference,
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.MenuBook, null)
            Spacer(Modifier.width(8.dp))
            Text(tr("Open source reference", "فتح مرجع المصدر"))
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
        ) {
            Text(tr("Back to Journey", "العودة إلى مسار التعلم"))
        }
    }
}
