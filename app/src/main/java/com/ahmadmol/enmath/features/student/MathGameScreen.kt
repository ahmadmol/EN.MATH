package com.ahmadmol.enmath.features.student

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.design.LocalReducedMotion
import com.ahmadmol.enmath.core.design.StudentAvatar
import com.ahmadmol.enmath.core.design.text
import com.ahmadmol.enmath.core.design.tr
import kotlinx.coroutines.delay
import java.util.UUID

private const val SEP = "\n"
private fun String.ids(): Set<String> = split(SEP).filter(String::isNotBlank).toSet()
private fun String.plusId(id: String): String = if (id in ids()) this else if (isEmpty()) id else this + SEP + id

/**
 * A 10-round game on generated items. The student types the answer (or taps a gate to fill it in); only the engine
 * marks it. Score = rounds right on the first try without a hint. The finished game is saved once per session id
 * in this profile's own store, which also makes it a learning day.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathGameScreen(
    state: LearningState,
    repository: ModernStudentRepository?,
    game: MathGame,
    title: String,
    intro: String,
    onBack: () -> Unit,
    scene: @Composable (progress: Float, gates: Int) -> Unit
) {
    val scope = StudentCatalog.scope(state)
    val reading = rememberModernStudent(state, repository)
    val data = (reading as? ModernRead.Ready)?.data
    val reduce = LocalReducedMotion.current

    var sessionId by rememberSaveable(scope?.ownerId) { mutableStateOf(UUID.randomUUID().toString()) }
    val rounds = remember(sessionId) { MathGames.rounds(game, UUID.fromString(sessionId).leastSignificantBits) }
    var timed by rememberSaveable { mutableStateOf(false) }
    var startedAt by rememberSaveable(sessionId) { mutableLongStateOf(0L) }
    var index by rememberSaveable(sessionId) { mutableIntStateOf(0) }
    var input by rememberSaveable(sessionId, index) { mutableStateOf("") }
    var checkedInput by rememberSaveable(sessionId, index) { mutableStateOf<String?>(null) }
    var wrongTries by rememberSaveable(sessionId, index) { mutableIntStateOf(0) }
    var firstTry by rememberSaveable(sessionId) { mutableStateOf("") }
    var hinted by rememberSaveable(sessionId) { mutableStateOf("") }
    var finished by rememberSaveable(sessionId) { mutableStateOf(false) }
    var saved by remember(sessionId) { mutableStateOf<ModernWrite?>(null) }
    var elapsed by remember(sessionId) { mutableIntStateOf(0) }

    val round = rounds.getOrNull(index)
    val check = remember(round?.id, checkedInput) { if (round != null) checkedInput?.let { MathGames.check(round, it) } else null }
    val correct = check?.correct == true
    val score = firstTry.ids().size
    val best = data?.games?.let { MathGames.best(it, game) }

    LaunchedEffect(sessionId, timed, startedAt, finished) {
        if (!timed || startedAt == 0L || finished) return@LaunchedEffect
        while (true) { elapsed = ((System.currentTimeMillis() - startedAt) / 1000).toInt(); delay(1000) }
    }

    fun submit() {
        val r = round ?: return
        if (input.isBlank() || correct) return
        val result = MathGames.check(r, input)
        if (checkedInput == null && wrongTries == 0 && result.correct && r.id !in hinted.ids()) firstTry = firstTry.plusId(r.id)
        if (!result.correct) wrongTries++
        checkedInput = input
    }

    fun finish() {
        finished = true
        val now = System.currentTimeMillis()
        if (scope != null && repository != null) {
            saved = repository.finishGame(scope, GameResult(sessionId, game.id, rounds.map { it.id }, firstTry.ids(),
                startedAt.coerceAtMost(now), now, timed))
            repository.refreshLearningDays(scope, now)
        }
    }

    val progress by animateFloatAsState(if (finished) 1f else index / rounds.size.toFloat(),
        tween(if (reduce) 0 else 600), label = "gameProgress")

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("screen-${game.id}"),
        topBar = {
            TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("${game.id}-back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = tr("Back", "رجوع"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            scene(progress, rounds.size)
            if (startedAt == 0L) {
                GameCard {
                    Text(intro, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                    Text(tr("${rounds.size} rounds · type the answer or tap a gate · the maths engine checks it",
                        "${rounds.size} جولات · اكتب الإجابة أو اختر بوابة · يتحقق محرك الرياضيات منها"),
                        style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(tr("Your score is the rounds right on the first try without a hint. +${LearningRewards.XP_PER_CORRECT} XP each.",
                        "نتيجتك هي الجولات الصحيحة من أول محاولة دون تلميح. +${LearningRewards.XP_PER_CORRECT} نقطة خبرة لكل منها."),
                        style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    if (best != null) Text(tr("Your best: $best / ${rounds.size}", "أفضل نتيجة لك: $best / ${rounds.size}"),
                        style = MaterialTheme.typography.titleSmall, modifier = Modifier.testTag("${game.id}-best"))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("Timer", "المؤقت"), style = MaterialTheme.typography.titleSmall)
                            Text(if (timed) tr("A clock is shown. No time limit.", "تظهر ساعة. لا حدّ للوقت.")
                                else tr("Calm mode: no clock.", "الوضع الهادئ: دون ساعة."),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(timed, { timed = it }, Modifier.testTag("${game.id}-timer"))
                    }
                    Button({ startedAt = System.currentTimeMillis() }, Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("${game.id}-start")) {
                        Text(tr("Start", "ابدأ"))
                    }
                }
                return@Column
            }
            if (finished || round == null) {
                GameCard {
                    StudentAvatar(data?.selectedAvatarId, AvatarPose.CELEBRATING, 72.dp, motionEnabled = !reduce)
                    Text(tr("Finished!", "أحسنت، وصلت!"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(tr("$score / ${rounds.size} right on the first try", "$score / ${rounds.size} صحيحة من أول محاولة"),
                        style = MaterialTheme.typography.headlineSmall, modifier = Modifier.testTag("${game.id}-score"))
                    Text(tr("+${score * LearningRewards.XP_PER_CORRECT} XP", "+${score * LearningRewards.XP_PER_CORRECT} نقطة خبرة"),
                        style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    if (score * 100 >= rounds.size * 80) Text(tr("80% or more: gems are added to your wallet.", "80% أو أكثر: تُضاف جواهر إلى محفظتك."),
                        style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    val shownBest = maxOf(best ?: 0, score)
                    Text(tr("Best: $shownBest / ${rounds.size}", "أفضل نتيجة: $shownBest / ${rounds.size}"), style = MaterialTheme.typography.bodyMedium)
                    if (timed) Text(tr("Time: ${elapsed / 60}:${"%02d".format(elapsed % 60)}", "الوقت: ${elapsed / 60}:${"%02d".format(elapsed % 60)}"))
                    if (saved != null && saved !in setOf(ModernWrite.SAVED, ModernWrite.ALREADY_SAVED))
                        Text(tr("The result could not be saved. Your previous records are preserved.", "تعذّر حفظ النتيجة. سجلاتك السابقة محفوظة."),
                            color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                    Button({ sessionId = UUID.randomUUID().toString() }, Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("${game.id}-again")) {
                        Text(tr("Play again", "العب مجددًا"))
                    }
                    OutlinedButton(onBack, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(tr("Back", "رجوع")) }
                }
                return@Column
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudentAvatar(data?.selectedAvatarId, when {
                    correct -> AvatarPose.CORRECT
                    check != null -> AvatarPose.ENCOURAGING
                    round.id in hinted.ids() -> AvatarPose.THINKING
                    else -> AvatarPose.IDLE
                }, 48.dp, motionEnabled = !reduce)
                Text(tr("Round ${index + 1} of ${rounds.size}", "الجولة ${index + 1} من ${rounds.size}"),
                    Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary)
                Text(tr("Score $score", "النتيجة $score"), style = MaterialTheme.typography.labelLarge)
                if (timed) {
                    Icon(Icons.Rounded.Timer, null, Modifier.size(16.dp))
                    Text("${elapsed / 60}:${"%02d".format(elapsed % 60)}", style = MaterialTheme.typography.labelLarge)
                }
            }
            GameCard {
                Text(round.prompt.text(), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.fillMaxWidth()) {
                    Text(round.display, Modifier.padding(16.dp).testTag("${game.id}-item"),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, textDirection = TextDirection.Ltr),
                        textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.primary)
                }
                OutlinedTextField(input, { if (!correct) input = it.take(64) }, Modifier.fillMaxWidth().testTag("${game.id}-answer"),
                    label = { Text(tr("Your answer", "إجابتك")) }, singleLine = true, readOnly = correct,
                    textStyle = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Ltr),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }))
                round.gates.withIndex().chunked(2).forEach { pair -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { (gateIndex, gate) ->
                        OutlinedButton({ if (!correct) input = gate }, Modifier.weight(1f).heightIn(min = 48.dp).testTag("${game.id}-gate-$gateIndex"),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            border = BorderStroke(if (input == gate) 2.dp else 1.dp,
                                if (input == gate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)) {
                            Text(gate, style = MaterialTheme.typography.titleSmall.copy(textDirection = TextDirection.Ltr), maxLines = 1)
                        }
                    }
                } }
                if (round.id in hinted.ids() || wrongTries > 0) Surface(shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Lightbulb, null, tint = MaterialTheme.colorScheme.primary)
                        Text(round.hint.text(), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                check?.let { result ->
                    Surface(shape = RoundedCornerShape(14.dp),
                        color = if (result.correct) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }.testTag("${game.id}-feedback")) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(if (result.correct) tr("Correct!", "إجابة صحيحة!") else tr("Not yet. Read the hint and try again.", "ليس بعد. اقرأ التلميح وحاول مجددًا."),
                                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (!result.correct) Text(result.feedback.text(), style = MaterialTheme.typography.bodyMedium)
                            if (!result.correct && wrongTries >= 2) Text(tr("Answer: ${round.answer}", "الإجابة: ${round.answer}"),
                                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr))
                        }
                    }
                }
                if (!correct) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton({ hinted = hinted.plusId(round.id) }, Modifier.weight(1f).heightIn(min = 48.dp).testTag("${game.id}-hint"),
                            enabled = round.id !in hinted.ids() && wrongTries == 0) {
                            Icon(Icons.Rounded.Lightbulb, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text(tr("Hint", "تلميح"))
                        }
                        Button({ submit() }, Modifier.weight(1f).heightIn(min = 48.dp).testTag("${game.id}-check"), enabled = input.isNotBlank()) {
                            Text(tr("Check", "تحقق"))
                        }
                    }
                } else {
                    Button({ if (index < rounds.size - 1) index++ else finish() }, Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("${game.id}-next")) {
                        Text(if (index < rounds.size - 1) tr("Next round", "الجولة التالية") else tr("Finish", "إنهاء"))
                    }
                }
            }
        }
    }
}

@Composable private fun GameCard(content: @Composable ColumnScope.() -> Unit) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally, content = content)
    }
}
