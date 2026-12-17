package com.ahmadmol.enmath.features.courses.interactive

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.design.*
import com.ahmadmol.enmath.core.design.components.common.*
import com.ahmadmol.enmath.core.design.components.student.*
import com.ahmadmol.enmath.core.model.Copy
import com.ahmadmol.enmath.core.model.Question

@Composable
fun InteractiveLimitsScreen(
    state: LearningState,
    vm: InteractiveLessonViewModel,
    onComplete: () -> Unit,
    onPractice: () -> Unit,
) {
    InteractiveLessonScreen(
        state.lesson(LimitsLessonSequence.lessonId)?.title?.text().orEmpty(),
        LimitsLessonSequence.blocks(state),
        LimitsLessonSequence.lessonId in state.completed,
        vm,
        onComplete,
        onPractice,
        ::limitsExplanation,
        visualContent = {
            val x by vm.explorationX.collectAsStateWithLifecycle()
            LimitApproachVisual(x, vm::exploreX)
        },
    )
}

/** Reusable block renderer; lesson content, visuals and question explanations are supplied. */
@Composable
fun InteractiveLessonScreen(
    title: String,
    blocks: List<LessonBlock>,
    completed: Boolean,
    vm: InteractiveLessonViewModel,
    onComplete: () -> Unit,
    onPractice: () -> Unit,
    explain: (Question) -> Copy,
    visualContent: @Composable (LessonBlock.Visual) -> Unit,
) {
    val index by vm.step.collectAsStateWithLifecycle()
    val answers by vm.answers.collectAsStateWithLifecycle()
    val checked by vm.checked.collectAsStateWithLifecycle()
    LaunchedEffect(vm) { vm.restoreLegacyReview(blocks) }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val block = blocks.getOrNull(index)
    key(index) {
        val q = block?.question()
        val value = q?.let { answers[it.id] }.orEmpty()
        val correct = q?.let(vm::correct) == true
        var hintOpen by rememberSaveable(block?.id.orEmpty()) { mutableStateOf(false) }
        val hint = q?.hint?.text().orEmpty()

        val previous: @Composable ColumnScope.() -> Unit = {
            if (index > 0) {
                TextButton(
                    { vm.move(index - 1, blocks) },
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("lesson-previous"),
                    colors = ButtonDefaults.textButtonColors(contentColor = L3.c.pri),
                ) { Text(tr("Previous idea", "الفكرة السابقة"), style = MaterialTheme.typography.labelLarge) }
            }
        }
        val continueAction: @Composable ColumnScope.() -> Unit = {
            LessonAction(
                tr("Continue", "متابعة"),
                {
                    focus.clearFocus()
                    keyboard?.hide()
                    vm.move(index + 1, blocks)
                },
                q == null || (checked && correct), "lesson-continue",
            )
        }
        val questionActions: @Composable ColumnScope.() -> Unit = {
            if (q != null) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(L3.s2)) {
                if (hint.isNotBlank()) LessonHintToggle(hintOpen, { hintOpen = !hintOpen }, "lesson-hint")
                LessonAction(
                    tr("Verify my answer", "تحقّق من إجابتي"),
                    {
                        focus.clearFocus()
                        keyboard?.hide()
                        vm.check(q)
                    },
                    value.isNotBlank() && !checked, "lesson-check", verify = true, modifier = Modifier.weight(1f),
                )
            }
            continueAction()
            previous()
        }

        LessonPage(
            "screen-interactive-lesson",
            answers = if (q != null) ({
                LessonQuestionAnswers(q, value, { vm.answer(q.id, it) }, checked, correct,
                    !(checked && correct), "lesson-option-", "lesson-answer")
                if (hintOpen) LessonHintCard(hint)
            }) else null,
            dock = when {
                block == null -> null
                q != null -> ({
                    if (checked) LessonFeedback(correct, explain(q).text(), docked = true, actions = questionActions)
                    else LearnFooter { questionActions() }
                })
                block is LessonBlock.Completion -> if (index > 0) ({ LearnFooter { previous() } }) else null
                else -> ({ LearnFooter { continueAction(); previous() } })
            },
        ) {
            LearnNotice(tr("Demo lesson · independent learning evidence", "درس تجريبي · أدلة تعلّم مستقلة"))
            LessonProgressCard(
                "$title · ${tr("Guided practice", "تدريب موجّه")}",
                if (blocks.isEmpty()) 0 else index + 1, blocks.size,
            )
            if (block == null) {
                EmptyState(
                    tr("Lesson unavailable", "الدرس غير متاح"),
                    tr("Return to the curriculum.", "عد إلى المنهج."),
                )
                return@LessonPage
            }
            val p = L3.c
            Column(
                Modifier.testTag("block-${block.id}"),
                verticalArrangement = Arrangement.spacedBy(L3.s4),
            ) {
                when (block) {
                    is LessonBlock.Explanation -> {
                        LearnStepHead(Icons.Outlined.Lightbulb, tr("The idea", "الفكرة"), title = block.title.text())
                        L3Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(if (learnBac) 18.dp else 22.dp), padding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 16.dp)) {
                            Text(block.body.text(), style = MaterialTheme.typography.bodyLarge, color = p.ink)
                        }
                    }
                    is LessonBlock.Visual -> {
                        LearnStepHead(Icons.Outlined.TouchApp, tr("Explore", "استكشف"), title = tr("Explore the idea", "استكشف الفكرة"))
                        MathProse(block.caption.text(), MaterialTheme.typography.bodyLarge.copy(color = p.ink2))
                        visualContent(block)
                    }
                    is LessonBlock.Equation -> {
                        LearnStepHead(Icons.Outlined.Functions, tr("Rule", "قاعدة"), title = tr("A rule you can use", "قاعدة يمكنك استخدامها"))
                        LearnKeyIdea(block.expression) {
                            Text(block.reason.text(), style = MaterialTheme.typography.bodyMedium, color = p.ink)
                        }
                    }
                    is LessonBlock.WorkedExample -> {
                        LearnStepHead(Icons.Outlined.Draw, tr("Worked example", "مثال محلول"))
                        LearnQuestionCard { LearnMathLine(block.expression, fontSize = if (learnBac) 22.sp else 24.sp, startAligned = false) }
                        LearnSteps {
                            block.steps.forEachIndexed { i, (equation, reason) ->
                                LearnStep(i + 1, tr("Step ${i + 1}", "الخطوة ${i + 1}"), equation, reason.text(), latest = i == block.steps.lastIndex)
                            }
                        }
                    }
                    is LessonBlock.Hint -> {
                        LearnStepHead(Icons.Outlined.Lightbulb, tr("Before the checkpoint", "قبل نقطة التحقق"), tone = L3Tone.Hint)
                        LessonHint(block.body.text(), block.id, "lesson-hint")
                        Text(
                            tr(
                                "Use this reminder before the final checkpoint.",
                                "استعن بهذا التذكير قبل نقطة التحقق الأخيرة.",
                            ),
                            style = MaterialTheme.typography.bodyMedium, color = p.ink2,
                        )
                    }
                    is LessonBlock.Completion -> {
                        LearnCelebration(AvatarPose.COMPLETED)
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(L3.s2)) {
                            Text(block.title.text(), style = MaterialTheme.typography.headlineMedium, color = p.ink, textAlign = TextAlign.Center)
                            MathProse(block.body.text(), MaterialTheme.typography.bodyMedium.copy(color = p.ink2, textAlign = TextAlign.Center))
                        }
                        if (!completed)
                            PrimaryButton(
                                tr("Complete lesson", "إكمال الدرس"),
                                { if (vm.claimCompletion(blocks)) onComplete() },
                                Modifier.testTag("complete-lesson"),
                            )
                        else {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                                L3Tag(label(TextKey.t_ac2e05afaf), L3Tone.Ok, leading = { Icon(Icons.Outlined.AutoAwesome, null, Modifier.size(14.dp)) })
                            }
                            PrimaryButton(
                                tr("Practice the idea", "تدرّب على الفكرة"),
                                onPractice,
                                Modifier.testTag("lesson-practice"),
                            )
                        }
                    }
                    else -> if (q != null) LessonQuestionPrompt(q)
                }
            }
        }
    }
}

