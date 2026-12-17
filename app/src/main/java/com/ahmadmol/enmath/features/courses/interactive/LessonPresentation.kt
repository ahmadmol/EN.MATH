package com.ahmadmol.enmath.features.courses.interactive

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.core.data.AvatarPose
import com.ahmadmol.enmath.core.data.StudentAvatars
import com.ahmadmol.enmath.core.design.*
import com.ahmadmol.enmath.core.design.components.common.ExperiencePage
import com.ahmadmol.enmath.core.design.components.student.NumericAnswer
import com.ahmadmol.enmath.core.design.components.student.MathExpressionAnswer
import com.ahmadmol.enmath.core.model.Question
import com.ahmadmol.enmath.core.model.QuestionKind
import com.ahmadmol.enmath.core.model.StudyStage
import kotlinx.coroutines.delay

/* ═══════════════════════ Level 03 learning kit ═══════════════════════
 * Shared by the G9 station player, the nature lesson / practice / result, demo lessons and quizzes.
 * Prototype: UI_UX_DESIGNER/level_03_professional_redesign/js/screens/player.js (pl-*), js/exercises.js (q-area .opt).
 * Presentation only: callers keep their state, tags, semantics, grading and actions.
 */

/** BAC is calmer and denser than G9 (smaller radii, quieter companion, static rays). */
internal val learnBac: Boolean @Composable get() = LocalStudyStage.current == StudyStage.BAC

/**
 * A learning screen: the scrolling content on top, the answer area anchored near the thumb and an optional
 * edge-to-edge dock (footer actions or the feedback sheet). Everything stays in one scroll container.
 */
@Composable
fun LearnPage(
    modifier: Modifier = Modifier,
    scrollKey: Any? = null,
    answers: (@Composable ColumnScope.() -> Unit)? = null,
    dock: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = L3.c
    val gap = if (learnBac) L3.s3 else L3.s4
    val scroll = key(scrollKey) { rememberScrollState() }
    BoxWithConstraints(Modifier.fillMaxSize().background(p.bg), contentAlignment = Alignment.TopCenter) {
        val minHeight = if (constraints.hasBoundedHeight) maxHeight else 0.dp
        Column(
            modifier.widthIn(max = Space.readingMax).fillMaxWidth().fillMaxHeight()
                .imePadding().verticalScroll(scroll).heightIn(min = minHeight),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(start = L3.gutter, end = L3.gutter, top = L3.s3),
                verticalArrangement = Arrangement.spacedBy(gap), content = content,
            )
            Spacer(Modifier.height(L3.s5))
            Spacer(Modifier.weight(1f))
            if (answers != null) Column(
                Modifier.fillMaxWidth().padding(horizontal = L3.gutter),
                verticalArrangement = Arrangement.spacedBy(if (learnBac) 8.dp else 10.dp), content = answers,
            )
            if (dock != null) Column(Modifier.fillMaxWidth().padding(top = gap), content = dock)
            else Spacer(Modifier.height(L3.s6))
        }
    }
}

/** Footer actions when no feedback sheet is up. */
@Composable
fun LearnFooter(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().navigationBarsPadding().padding(start = L3.gutter, end = L3.gutter, bottom = L3.s6),
        verticalArrangement = Arrangement.spacedBy(L3.s2), content = content,
    )
}

/** Segmented progress: done segments in the primary colour, the current one shimmers, the rest are quiet. */
@Composable
fun LearnSegments(
    total: Int,
    current: Int,
    modifier: Modifier = Modifier,
    value: Float = if (total > 0) (current + 1f) / total else 0f,
    done: (Int) -> Boolean = { it < current },
) {
    if (total <= 0) return
    val p = L3.c
    val reduce = LocalReducedMotion.current
    val shimmer = if (!reduce) rememberInfiniteTransition(label = "segments").animateFloat(
        -0.6f, 1.6f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing)), label = "shimmer",
    ) else null
    val doneBrush = Brush.verticalGradient(listOf(lerpColor(p.pri, Color.White, 0.28f), p.pri))
    val nowColor = lerpColor(p.surface3, p.pri, 0.34f)
    Row(
        modifier.fillMaxWidth().progressSemantics(value.coerceIn(0f, 1f)),
        horizontalArrangement = Arrangement.spacedBy(if (total > 10) 3.dp else 5.dp),
    ) {
        for (k in 0 until total) {
            val isDone = done(k)
            val now = !isDone && k == current
            Box(
                Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(6.dp))
                    .background(if (isDone) doneBrush else SolidColor(if (now) nowColor else p.surface3))
                    .then(
                        if (now && shimmer != null) Modifier.drawWithContent {
                            drawContent()
                            val x = shimmer.value * size.width
                            drawRect(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color.White.copy(alpha = if (p.dark) 0.18f else 0.6f), Color.Transparent),
                                    startX = x - size.width * 0.5f, endX = x + size.width * 0.5f,
                                ),
                            )
                        } else Modifier,
                    ),
            )
        }
    }
}

/** The small kind pill above a step or a question ("Multiple choice", "Worked example"...). */
@Composable
fun LearnPill(text: String, icon: ImageVector, modifier: Modifier = Modifier, tone: L3Tone = L3Tone.Neutral) {
    val p = L3.c
    val (bg, fg, tint) = when (tone) {
        L3Tone.Accent -> Triple(p.accCont, p.onAccCont, p.acc)
        L3Tone.Gold -> Triple(p.goldCont, p.ink, p.gold)
        L3Tone.Hint -> Triple(p.hintCont, p.onHintCont, p.hint)
        L3Tone.Primary -> Triple(p.priSoft, p.onPriCont, p.pri)
        L3Tone.Ok -> Triple(p.okCont, p.onOkCont, p.ok)
        else -> Triple(p.surface2, p.ink2, p.pri)
    }
    Row(
        modifier.clip(L3.rFull).background(bg).padding(start = 8.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, null, Modifier.size(16.dp), tint = tint)
        Text(text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = fg)
    }
}

/** The prompt card: raised surface with an accent strip on the start edge. */
@Composable
fun LearnQuestionCard(modifier: Modifier = Modifier, accent: Color = L3.c.pri, content: @Composable ColumnScope.() -> Unit) {
    val p = L3.c
    val bac = learnBac
    val shape = RoundedCornerShape(if (bac) 18.dp else 22.dp)
    Column(
        modifier.fillMaxWidth()
            .l3Elevation(1, shape, p)
            .clip(shape)
            .background(p.surface)
            .border(1.dp, p.line, shape)
            .drawBehind {
                val w = 4.dp.toPx()
                val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
                drawRect(Brush.verticalGradient(listOf(accent.copy(alpha = 0.8f), accent.copy(alpha = 0.12f))), Offset(x, 0f), Size(w, size.height))
            }
            .padding(start = L3.s4, end = L3.s4, top = if (bac) L3.s3 else L3.s4, bottom = L3.s3),
        verticalArrangement = Arrangement.spacedBy(if (bac) 8.dp else 10.dp),
        content = content,
    )
}

/** The question's maths on its own line under a dashed rule: 26 sp (24 on BAC), scrolls sideways when long. */
@Composable
fun LearnQuestionMath(expression: String, modifier: Modifier = Modifier) {
    val p = L3.c
    val mathSize = if (learnBac) 24.sp else 26.sp
    Box(
        modifier.fillMaxWidth().drawBehind {
            val ext = 16.dp.toPx()
            drawLine(
                p.line2, Offset(-ext, 0f), Offset(size.width + ext, 0f), 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
            )
        }.padding(top = 10.dp),
    ) {
        MathRender(
            expression, L3MathStyle.copy(fontSize = mathSize, lineHeight = mathSize * 1.3f, color = p.mathInk),
            Color.Transparent, contentPadding = PaddingValues(vertical = 6.dp),
        )
    }
}

enum class LearnVerdict { None, Ok, Bad }
enum class LearnPick { Button, Radio, Check }

/**
 * An answer option: a raised card with a letter badge. Selected = primary border on the soft primary fill;
 * after checking, right = ok with a check badge, wrong = bad with a cross badge (never colour alone).
 * [pick] keeps the caller's original semantics (plain button, radio or check box).
 */
@Composable
fun LearnOption(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    pick: LearnPick = LearnPick.Radio,
    badge: String? = null,
    verdict: LearnVerdict = LearnVerdict.None,
    checkBadge: Boolean = false,
    badgeVisible: Boolean = true,
    minHeight: Dp = 58.dp,
    contentAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable RowScope.() -> Unit,
) {
    val p = L3.c
    val reduce = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val radius = if (learnBac) 16.dp else 18.dp
    val shape = RoundedCornerShape(radius)
    val stroke: Color; val fill: Color; val badgeBg: Color; val badgeFg: Color; val edge: Color
    when {
        verdict == LearnVerdict.Ok -> { stroke = p.ok; fill = p.okCont; badgeBg = p.ok; badgeFg = p.surface; edge = p.ok.copy(alpha = 0.55f) }
        verdict == LearnVerdict.Bad -> { stroke = p.bad; fill = p.badCont; badgeBg = p.bad; badgeFg = p.surface; edge = p.bad.copy(alpha = 0.55f) }
        selected -> { stroke = p.pri; fill = p.priSoft; badgeBg = p.pri; badgeFg = p.onPri; edge = p.pri.copy(alpha = 0.5f) }
        else -> { stroke = p.line2; fill = p.surface; badgeBg = p.surface2; badgeFg = p.ink2; edge = if (p.dark) Color.Black.copy(alpha = 0.35f) else p.line2.copy(alpha = 0.85f) }
    }
    val marked = verdict != LearnVerdict.None || selected
    val settle = remember { Animatable(1f) }
    LaunchedEffect(verdict) {
        if (verdict != LearnVerdict.None && !reduce) { settle.snapTo(0.97f); settle.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 500f)) }
    }
    val click = when (pick) {
        LearnPick.Button -> Modifier.clickable(interaction, ripple(), enabled = enabled, role = Role.Button, onClick = onClick)
        LearnPick.Radio -> Modifier.selectable(selected, interaction, ripple(), enabled = enabled, role = Role.RadioButton, onClick = onClick)
        LearnPick.Check -> Modifier.selectable(selected, interaction, ripple(), enabled = enabled, role = Role.Checkbox, onClick = onClick)
    }
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .graphicsLayer { scaleX = settle.value; scaleY = settle.value; alpha = if (enabled || marked) 1f else 0.6f }
            .l3Press(interaction)
            .drawBehind { drawRoundRect(edge, topLeft = Offset(0f, 2.dp.toPx()), size = size, cornerRadius = CornerRadius(radius.toPx())) }
            .clip(shape)
            .background(fill)
            .border(if (marked) 2.dp else 1.5.dp, stroke, shape)
            .then(click)
            .padding(horizontal = L3.s4, vertical = L3.s3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(L3.s3, contentAlignment),
    ) {
        if (badgeVisible && (badge != null || checkBadge || verdict != LearnVerdict.None)) {
            val pop by animateFloatAsState(if (marked && !reduce) 1.08f else 1f, spring(dampingRatio = 0.5f), label = "badge")
            Box(
                Modifier.size(30.dp).graphicsLayer { scaleX = pop; scaleY = pop }
                    .clip(RoundedCornerShape(if (checkBadge) 8.dp else 10.dp)).background(badgeBg)
                    .then(if (checkBadge && !marked) Modifier.border(1.5.dp, p.line2, RoundedCornerShape(8.dp)) else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    verdict == LearnVerdict.Ok -> Icon(Icons.Rounded.Check, null, Modifier.size(18.dp), tint = badgeFg)
                    verdict == LearnVerdict.Bad -> Icon(Icons.Rounded.Close, null, Modifier.size(18.dp), tint = badgeFg)
                    checkBadge -> if (selected) Icon(Icons.Rounded.Check, null, Modifier.size(18.dp), tint = badgeFg)
                    badge != null -> Text(badge, style = TextStyle(fontFamily = L3Fonts.latin, fontWeight = FontWeight.SemiBold, fontSize = 13.sp), color = badgeFg)
                }
            }
        }
        CompositionLocalProvider(LocalContentColor provides p.ink) { content() }
    }
}

enum class LearnTone { Ok, Bad, Hint }

/**
 * The feedback sheet: rounded 24 top, tinted ok / bad / hint with a marked header; the companion's head
 * peeks above the edge (G9 always, BAC smaller and only when it is not a plain "correct").
 * [docked] runs it to the screen edges at the bottom; otherwise it is a rounded in-flow card.
 */
@Composable
fun LearnFeedback(
    tone: LearnTone,
    title: String,
    modifier: Modifier = Modifier,
    docked: Boolean = false,
    companion: AvatarPose? = null,
    companionId: String? = LocalStudentAvatarId.current,
    body: @Composable ColumnScope.() -> Unit = {},
    actions: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val p = L3.c
    val bac = learnBac
    val reduce = LocalReducedMotion.current
    val bg: Color; val fg: Color; val mark: Color; val icon: ImageVector
    when (tone) {
        LearnTone.Ok -> { bg = p.okCont; fg = p.onOkCont; mark = p.ok; icon = Icons.Rounded.Check }
        LearnTone.Bad -> { bg = p.badCont; fg = p.onBadCont; mark = p.bad; icon = Icons.Rounded.Close }
        LearnTone.Hint -> { bg = p.hintCont; fg = p.onHintCont; mark = p.hint; icon = Icons.Rounded.PriorityHigh }
    }
    val owner = companion?.let { StudentAvatars.poseOwner(companionId, it) }
    val charSize = if (bac) 104.dp else 140.dp
    val peek = if (owner != null && (!bac || tone != LearnTone.Ok)) charSize * 0.5f else 0.dp
    val shape = if (docked) RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp) else RoundedCornerShape(24.dp)
    val markIn = remember(tone, title) { Animatable(if (reduce) 1f else 0.6f) }
    LaunchedEffect(tone, title, reduce) { if (!reduce) markIn.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 420f)) else markIn.snapTo(1f) }
    Box(modifier.fillMaxWidth()) {
        if (peek > 0.dp && companion != null) {
            val rise = remember(tone, title) { Animatable(if (reduce) 0f else 1f) }
            LaunchedEffect(tone, title, reduce) { if (!reduce) rise.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = 260f)) else rise.snapTo(0f) }
            StudentAvatar(
                companionId, companion, charSize,
                Modifier.align(Alignment.TopEnd).padding(end = if (docked) 18.dp else 8.dp)
                    .graphicsLayer { translationY = rise.value * 46.dp.toPx() },
                motionEnabled = !reduce,
            )
        }
        Column(
            Modifier.padding(top = peek).fillMaxWidth()
                .shadow(
                    if (docked) 18.dp else 6.dp, shape,
                    ambientColor = Color.Black.copy(alpha = 0.16f), spotColor = Color.Black.copy(alpha = if (p.dark) 0.6f else 0.28f),
                )
                .clip(shape)
                .background(bg)
                .drawBehind {
                    drawRect(
                        Brush.radialGradient(
                            listOf(Color.White.copy(alpha = if (p.dark) 0.05f else 0.35f), Color.Transparent),
                            center = Offset(size.width / 2f, 0f), radius = size.width * 0.62f,
                        ),
                    )
                }
                .then(if (docked) Modifier.navigationBarsPadding() else Modifier)
                .padding(start = L3.gutter, end = L3.gutter, top = L3.s5, bottom = if (docked) L3.s6 else L3.s5),
            verticalArrangement = Arrangement.spacedBy(L3.s3),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(L3.s3)) {
                Box(
                    Modifier.size(40.dp).graphicsLayer { scaleX = markIn.value; scaleY = markIn.value }.clip(CircleShape).background(mark),
                    contentAlignment = Alignment.Center,
                ) { Icon(icon, null, Modifier.size(22.dp), tint = p.surface) }
                Text(
                    title, Modifier.weight(1f),
                    style = if (bac) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge, color = fg,
                )
            }
            CompositionLocalProvider(LocalContentColor provides fg) { body() }
            if (actions != null) Column(
                Modifier.fillMaxWidth().padding(top = L3.s1),
                verticalArrangement = Arrangement.spacedBy(L3.s2), content = actions,
            )
        }
    }
}

/** A quiet "Why?" pill inside a feedback sheet; it opens the explanation in place. */
@Composable
fun LearnWhy(explanation: String, modifier: Modifier = Modifier, explanationTag: String? = null) {
    var open by rememberSaveable(explanation) { mutableStateOf(false) }
    val fg = LocalContentColor.current
    if (!open) {
        Row(
            modifier.minimumInteractiveComponentSize().heightIn(min = 40.dp).clip(L3.rFull)
                .background(fg.copy(alpha = 0.09f))
                .clickable(role = Role.Button) { open = true }
                .padding(start = 14.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(tr("Why?", "لماذا؟"), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = fg)
            Icon(Icons.Rounded.ExpandMore, null, Modifier.size(16.dp), tint = fg.copy(alpha = 0.8f))
        }
    } else Box(modifier.then(explanationTag?.let { Modifier.testTag(it) } ?: Modifier)) {
        MathProse(explanation, MaterialTheme.typography.bodyMedium.copy(color = fg))
    }
}

/** The tonal hint control ("lightbulb" pill). */
@Composable
fun LearnHintButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, tall: Boolean = true) {
    val p = L3.c
    val interaction = remember { MutableInteractionSource() }
    val bg = if (enabled) p.hintCont else p.surface2
    val fg = if (enabled) p.onHintCont else p.ink3
    Row(
        modifier.heightIn(min = if (tall) 56.dp else 48.dp).l3Press(interaction)
            .then(
                if (enabled) Modifier.drawBehind {
                    drawRoundRect(p.hint.copy(alpha = 0.26f), Offset(0f, 2.dp.toPx()), size, CornerRadius(size.height / 2f))
                } else Modifier,
            )
            .clip(L3.rFull).background(bg)
            .clickable(interaction, ripple(color = p.hint), enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        Icon(Icons.Outlined.Lightbulb, null, Modifier.size(20.dp), tint = if (enabled) p.hint else p.ink3)
        Text(text, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}

/** A revealed hint. */
@Composable
fun LearnHintCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val p = L3.c
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier.fillMaxWidth().clip(shape).background(p.hintCont).border(1.dp, p.hint.copy(alpha = 0.22f), shape).padding(L3.s4),
        horizontalArrangement = Arrangement.spacedBy(L3.s3),
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(p.hint.copy(alpha = if (p.dark) 0.25f else 0.14f)),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Outlined.Lightbulb, null, Modifier.size(20.dp), tint = p.hint) }
        CompositionLocalProvider(LocalContentColor provides p.onHintCont) {
            Column(Modifier.weight(1f).padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp), content = content)
        }
    }
}

/** A calm note (draft status, demo content…). */
@Composable
fun LearnNotice(text: String, modifier: Modifier = Modifier, title: String? = null, icon: ImageVector = Icons.Outlined.Info) {
    val p = L3.c
    Row(
        modifier.fillMaxWidth().clip(L3.rSm).background(p.surface2).padding(horizontal = L3.s3, vertical = 10.dp),
        verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, null, Modifier.padding(top = 1.dp).size(18.dp), tint = p.ink3)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            title?.let { Text(it, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = p.ink2) }
            Text(text, style = MaterialTheme.typography.bodySmall, color = p.ink2)
        }
    }
}

/** A top-row pill (back to the path, open the lesson…). */
@Composable
fun LearnTopPill(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, tonal: Boolean = false, enabled: Boolean = true) {
    val p = L3.c
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier.heightIn(min = 48.dp).l3Press(interaction).clip(L3.rFull)
            .background(if (tonal) p.priSoft else p.surface)
            .border(1.dp, if (tonal) p.pri.copy(alpha = 0.2f) else p.line, L3.rFull)
            .clickable(interaction, ripple(), enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(start = 12.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, null, Modifier.size(20.dp), tint = if (tonal) p.pri else p.ink2)
        Text(text, style = MaterialTheme.typography.labelLarge, color = if (tonal) p.onPriCont else p.ink)
    }
}

/** A 48-dp round icon button on the soft surface (close, reference). */
@Composable
fun LearnIconButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = L3.c
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier.size(48.dp).l3Press(interaction).clip(CircleShape).background(p.surface2)
            .clickable(interaction, ripple(), role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, contentDescription, Modifier.size(22.dp), tint = p.ink2) }
}

/** A section head: a soft art tile with an icon, the kind pill and an optional title. */
@Composable
fun LearnStepHead(icon: ImageVector, pill: String, modifier: Modifier = Modifier, title: String? = null, titleModifier: Modifier = Modifier, tone: L3Tone = L3Tone.Neutral) {
    val p = L3.c
    val tile = if (learnBac) 48.dp else 56.dp
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(L3.s3)) {
        Box(
            Modifier.size(tile).l3Elevation(1, RoundedCornerShape(18.dp), p).clip(RoundedCornerShape(18.dp))
                .background(Brush.radialGradient(listOf(p.surface, p.priSoft)))
                .border(1.dp, p.pri.copy(alpha = 0.12f), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, Modifier.size(if (learnBac) 24.dp else 28.dp), tint = if (tone == L3Tone.Gold) p.gold else p.pri) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LearnPill(pill, icon, tone = tone)
            title?.let {
                Text(it, titleModifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, color = p.ink)
            }
        }
    }
}

/** One maths line in the maths font, LTR, scrolling sideways when long; [highlight] marks what changed. */
@Composable
fun LearnMathLine(
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    underline: Boolean = false,
    fontSize: TextUnit = 20.sp,
    startAligned: Boolean = true,
) {
    val p = L3.c
    val reduce = LocalReducedMotion.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val wash = remember(value, highlight) { Animatable(if (highlight && !reduce) 0f else 1f) }
    LaunchedEffect(value, highlight, reduce) {
        if (highlight && !reduce) { delay(250); wash.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) } else wash.snapTo(1f)
    }
    val align = if (!startAligned) Alignment.Center else if (rtl) Alignment.CenterEnd else Alignment.CenterStart
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier.fillMaxWidth().semantics { contentDescription = value }, contentAlignment = align) {
            Text(
                nativeMathAnnotated(value),
                Modifier.horizontalScroll(rememberScrollState())
                    .drawBehind {
                        if (highlight) drawRoundRect(p.accCont.copy(alpha = wash.value), cornerRadius = CornerRadius(6.dp.toPx()))
                        if (underline) drawLine(
                            p.acc.copy(alpha = 0.55f), Offset(0f, size.height - 1.dp.toPx()),
                            Offset(size.width, size.height - 1.dp.toPx()), 2.dp.toPx(),
                        )
                    }
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                style = L3MathStyle.copy(
                    fontSize = fontSize, lineHeight = fontSize * 1.4f, textDirection = TextDirection.Ltr,
                    color = if (highlight) lerpColor(p.mathInk, p.onAccCont, wash.value) else p.mathInk,
                ),
                softWrap = false,
            )
        }
    }
}

/** A formula on a grid-paper plate. [flat] drops the frame when it sits inside a key-idea panel. */
@Composable
fun LearnFormula(value: String, modifier: Modifier = Modifier, flat: Boolean = false) {
    val p = L3.c
    val shape = RoundedCornerShape(if (flat) 0.dp else 18.dp)
    Box(
        modifier.fillMaxWidth()
            .then(if (!flat) Modifier.l3Elevation(1, shape, p) else Modifier)
            .clip(shape).background(p.surface)
            .drawBehind {
                val step = 18.dp.toPx()
                val sw = 1.dp.toPx()
                var x = (size.width % step) / 2f
                while (x < size.width) { drawLine(p.grid, Offset(x, 0f), Offset(x, size.height), sw); x += step }
                var y = (size.height % step) / 2f
                while (y < size.height) { drawLine(p.grid, Offset(0f, y), Offset(size.width, y), sw); y += step }
            }
            .then(if (!flat) Modifier.border(1.dp, p.line, shape) else Modifier)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) { LearnMathLine(value, fontSize = if (learnBac) 20.sp else 22.sp, startAligned = false) }
}

/** The key idea as one unit: the rule in words on the soft primary panel, then the same rule in symbols. */
@Composable
fun LearnKeyIdea(
    formula: String?,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.AutoAwesome,
    iconTint: Color = L3.c.pri,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = L3.c
    val shape = RoundedCornerShape(20.dp)
    Column(modifier.fillMaxWidth().clip(shape).background(p.priSoft).border(1.dp, p.pri.copy(alpha = 0.16f), shape)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = L3.s4, vertical = L3.s3), horizontalArrangement = Arrangement.spacedBy(L3.s3)) {
            Icon(icon, null, Modifier.padding(top = 2.dp).size(20.dp), tint = iconTint)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
        }
        if (!formula.isNullOrBlank()) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(p.pri.copy(alpha = 0.16f)))
            LearnFormula(formula, flat = true)
            if (formula.length > 30) Text(
                tr("Swipe the formula horizontally if needed", "اسحب الصيغة أفقيًا عند الحاجة"),
                Modifier.fillMaxWidth().background(p.surface).padding(horizontal = L3.s4, vertical = 6.dp),
                style = MaterialTheme.typography.labelSmall, color = p.ink3, textAlign = TextAlign.Center,
            )
        }
    }
}

/** Worked-example steps on a timeline. */
@Composable
fun LearnSteps(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val p = L3.c
    Column(
        modifier.fillMaxWidth().drawBehind {
            val x = if (layoutDirection == LayoutDirection.Rtl) size.width - 18.dp.toPx() else 18.dp.toPx()
            drawLine(
                Brush.verticalGradient(listOf(p.pri.copy(alpha = 0.6f), p.line)),
                Offset(x, 18.dp.toPx()), Offset(x, size.height - 18.dp.toPx()), 2.dp.toPx(),
            )
        },
        verticalArrangement = Arrangement.spacedBy(10.dp), content = content,
    )
}

/** One revealed step: what we do, the line with what changed marked, and a one-line why under it. */
@Composable
fun LearnStep(number: Int, title: String?, formula: String?, why: String?, latest: Boolean, modifier: Modifier = Modifier, titleModifier: Modifier = Modifier) {
    val p = L3.c
    val shape = RoundedCornerShape(if (learnBac) 14.dp else 16.dp)
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.padding(top = 6.dp).size(36.dp).clip(CircleShape).background(p.bg), contentAlignment = Alignment.Center) {
            Box(Modifier.size(28.dp).clip(CircleShape).background(if (latest) p.pri else p.priCont), contentAlignment = Alignment.Center) {
                Text("$number", style = TextStyle(fontFamily = L3Fonts.latin, fontWeight = FontWeight.SemiBold, fontSize = 13.sp), color = if (latest) p.onPri else p.onPriCont)
            }
        }
        Column(
            Modifier.weight(1f).l3Elevation(1, shape, p).clip(shape).background(p.surface).border(1.dp, if (latest) p.pri.copy(alpha = 0.35f) else p.line, shape)
                .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            title?.let { Text(it, titleModifier, style = MaterialTheme.typography.labelLarge, color = p.ink2) }
            if (!formula.isNullOrBlank()) LearnMathLine(formula, highlight = latest, underline = !latest)
            if (!why.isNullOrBlank()) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.padding(top = 9.dp).size(6.dp).clip(CircleShape).background(p.acc))
                Box(Modifier.weight(1f)) {
                    MathProse(why, MaterialTheme.typography.bodyMedium.copy(color = if (latest) p.ink2 else p.ink3))
                }
            }
        }
    }
}

/** The next step as a dashed placeholder; tapping it reveals the step when [onClick] is set. */
@Composable
fun LearnGhostStep(number: Int, text: String, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    val p = L3.c
    val radius = if (learnBac) 14.dp else 16.dp
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(p.bg), contentAlignment = Alignment.Center) {
            Box(Modifier.size(28.dp).clip(CircleShape).background(p.bg).border(1.5.dp, p.line2, CircleShape), contentAlignment = Alignment.Center) {
                Text("$number", style = TextStyle(fontFamily = L3Fonts.latin, fontWeight = FontWeight.SemiBold, fontSize = 13.sp), color = p.ink3)
            }
        }
        Row(
            modifier.weight(1f).heightIn(min = 52.dp).clip(RoundedCornerShape(radius))
                .drawBehind {
                    drawRoundRect(
                        p.line2, cornerRadius = CornerRadius(radius.toPx()),
                        style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx()))),
                    )
                }
                .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Outlined.Visibility, null, Modifier.size(18.dp), tint = if (onClick != null) p.pri else p.ink3)
            Text(text, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, color = if (onClick != null) p.pri else p.ink3)
        }
    }
}

/** Summary stage: the companion with soft gold rays behind (still on BAC and with reduced motion). */
@Composable
fun LearnCelebration(pose: AvatarPose, modifier: Modifier = Modifier, rays: Boolean = true, companionId: String? = LocalStudentAvatarId.current) {
    val p = L3.c
    val bac = learnBac
    val reduce = LocalReducedMotion.current
    val spin = if (rays && !bac && !reduce) rememberInfiniteTransition(label = "rays").animateFloat(
        0f, 360f, infiniteRepeatable(tween(60_000, easing = LinearEasing)), label = "spin",
    ) else null
    val charSize = if (bac) 156.dp else 184.dp
    Box(modifier.fillMaxWidth().height(charSize + 12.dp), contentAlignment = Alignment.BottomCenter) {
        if (rays) Canvas(
            Modifier.align(Alignment.Center).requiredSize(if (bac) 300.dp else 340.dp)
                .graphicsLayer { rotationZ = spin?.value ?: 0f; alpha = if (bac) 0.5f else 1f },
        ) {
            val r = size.minDimension / 2f
            val brush = Brush.radialGradient(
                0f to p.gold.copy(alpha = 0.34f), 0.3f to p.gold.copy(alpha = 0.24f), 0.72f to Color.Transparent,
                center = center, radius = r,
            )
            for (i in 0 until 16) drawArc(brush, startAngle = i * 22.5f, sweepAngle = 8f, useCenter = true)
        }
        Box(
            Modifier.align(Alignment.Center).size(charSize * 0.92f)
                .background(Brush.radialGradient(listOf(p.pri.copy(alpha = 0.16f), Color.Transparent))),
        )
        StudentAvatar(companionId, pose, charSize, motionEnabled = !reduce)
    }
}

@Immutable
data class LearnStat(val icon: ImageVector, val tone: L3Tone, val value: String, val label: String, val tag: String? = null)

/** Three stat cards (correct, first try…); they stack as rows with large text. */
@Composable
fun LearnStats(stats: List<LearnStat>, modifier: Modifier = Modifier) {
    val stacked = LocalDensity.current.fontScale >= 1.4f
    if (stacked) Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(L3.s2)) {
        stats.forEachIndexed { i, s -> LearnStatCard(s, i, true, Modifier.fillMaxWidth()) }
    } else Row(modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(L3.s2)) {
        stats.forEachIndexed { i, s -> LearnStatCard(s, i, false, Modifier.weight(1f).fillMaxHeight()) }
    }
}

@Composable
private fun LearnStatCard(stat: LearnStat, index: Int, wide: Boolean, modifier: Modifier) {
    val p = L3.c
    val (bg, fg) = when (stat.tone) {
        L3Tone.Ok -> p.okCont to p.ok
        L3Tone.Accent -> p.accCont to p.acc
        L3Tone.Gold -> p.goldCont to p.gold
        L3Tone.Hint -> p.hintCont to p.hint
        L3Tone.Bad -> p.badCont to p.bad
        L3Tone.Gem -> p.gemCont to p.gem
        else -> p.priSoft to p.pri
    }
    val shape = RoundedCornerShape(20.dp)
    val base = modifier.learnRise(index).l3Elevation(1, shape, p).clip(shape).background(p.surface).border(1.dp, p.line, shape)
        .then(stat.tag?.let { Modifier.testTag(it) } ?: Modifier)
        .semantics(mergeDescendants = true) {}
    val tile: @Composable () -> Unit = {
        Box(Modifier.size(44.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
            Icon(stat.icon, null, Modifier.size(24.dp), tint = fg)
        }
    }
    val value: @Composable () -> Unit = {
        Text(stat.value, style = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Ltr), color = p.ink)
    }
    if (wide) Row(base.padding(horizontal = L3.s4, vertical = L3.s3), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(L3.s3)) {
        tile()
        Column(Modifier.weight(1f)) {
            value()
            Text(stat.label, style = MaterialTheme.typography.labelMedium, color = p.ink2)
        }
    } else Column(
        base.padding(horizontal = L3.s1, vertical = L3.s3),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tile()
        value()
        Text(stat.label, style = MaterialTheme.typography.labelSmall, color = p.ink2, textAlign = TextAlign.Center)
    }
}

/** Entry motion for reward cards: rise and settle with a stagger; still with reduced motion. */
@Composable
fun Modifier.learnRise(index: Int = 0): Modifier {
    val reduce = LocalReducedMotion.current
    val a = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(reduce) {
        if (!reduce) { delay(200L + index * 120L); a.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 320f)) } else a.snapTo(1f)
    }
    return graphicsLayer {
        alpha = a.value.coerceIn(0f, 1f)
        translationY = (1f - a.value) * 16.dp.toPx()
        val s = 0.9f + 0.1f * a.value
        scaleX = s; scaleY = s
    }
}

/** A Level 03 primary-or-quiet action with the shared look (used where a screen had its own buttons). */
@Composable
fun LearnSecondaryAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: ImageVector? = null) {
    L3Button(
        text, onClick, modifier.fillMaxWidth(), kind = L3ButtonKind.Quiet, enabled = enabled,
        leading = icon?.let { { Icon(it, null, Modifier.size(20.dp)) } },
    )
}

/* ═══════════════════════ Lesson presentation (demo lessons, quizzes) ═══════════════════════ */

/** Uses the same premium palette and native equation renderer as the curriculum. */
@Composable
fun LessonPage(
    tag: String,
    answers: (@Composable ColumnScope.() -> Unit)? = null,
    dock: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (LocalStudentExperience.current) {
        LearnPage(Modifier.testTag(tag), answers = answers, dock = dock, content = content)
        return
    }
    PremiumLearningTheme {
        val dark = MaterialTheme.colorScheme.background.luminance() < .5f
        MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(
            primary = if (dark) Color(0xFF85B7FF) else Color(0xFF0868ED),
            onPrimary = if (dark) Color(0xFF08254B) else Color.White,
            surfaceVariant = if (dark) Color(0xFF1A304D) else Color(0xFFEDF4FF),
        )) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
                ExperiencePage(tag) {
                    content()
                    answers?.invoke(this)
                    dock?.invoke(this)
                }
            }
        }
        }
    }
}

@Composable
fun LessonProgressCard(title: String, position: Int, total: Int, tag: String = "lesson-block-progress") {
    val progress = if (total > 0) (position.toFloat() / total).coerceIn(0f, 1f) else 0f
    if (LocalStudentExperience.current) {
        val p = L3.c
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(L3.s3)) {
                Text(title, Modifier.weight(1f).testTag(tag), style = MaterialTheme.typography.titleMedium, color = p.ink)
                Text(
                    tr("$position of $total", "$position من $total"),
                    style = MaterialTheme.typography.labelMedium.copy(textDirection = TextDirection.Content), color = p.ink3,
                )
            }
            LearnSegments(total, position - 1, value = progress)
        }
        return
    }
    RefHeroCard(
        title = title,
        subtitle = tr("Your lesson journey", "رحلتك في الدرس"),
        modifier = Modifier.testTag(tag),
        artwork = { QuestionHeroArtwork() }
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, RefColors.CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Space.lg, vertical = Space.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.md)
        ) {
            Text(
                text = tr("$position of $total", "$position من $total"),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = RefColors.PrimaryBlue
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(RefColors.CardBorder.copy(alpha = 0.5f))
                    .progressSemantics(progress)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(RefColors.PrimaryBlue)
                )
            }
        }
    }
}

@Composable
fun MathematicalQuestionCard(expression: String) {
    if (LocalStudentExperience.current) {
        LearnQuestionCard { LearnQuestionMath(expression) }
        return
    }
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
        Box(Modifier.heightIn(min = 112.dp).padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            MathRender(expression, MaterialTheme.typography.headlineLarge, Color.Transparent)
        }
    }
}

@Composable
private fun questionKindLabel(kind: QuestionKind) = when (kind) {
    QuestionKind.Choice -> tr("Multiple choice", "اختيار من متعدد")
    QuestionKind.TrueFalse -> tr("True or false", "صح أم خطأ")
    QuestionKind.Numeric -> tr("Numeric answer", "إجابة عددية")
    QuestionKind.Expression -> tr("Math expression", "تعبير رياضي")
}

@Composable
fun LessonQuestion(q: Question, value: String, onAnswer: (String) -> Unit,
    checked: Boolean, correct: Boolean, enabled: Boolean, prefix: String = "answer-", answerTag: String = "quiz-answer") {
    LessonQuestionPrompt(q)
    LessonQuestionAnswers(q, value, onAnswer, checked, correct, enabled, prefix, answerTag)
}

/** The prompt card of a catalogue question: kind pill, prompt and the maths on its own line. */
@Composable
fun LessonQuestionPrompt(q: Question) {
    val heading = if (q.kind == QuestionKind.Choice) tr("Choose the correct result", "اختر النتيجة الصحيحة") else q.prompt.text()
    // Keep any additional instructions supplied by the question catalog.
    val extra = q.kind == QuestionKind.Choice && q.prompt.text() != tr("Choose the correct result", "اختر النتيجة الصحيحة")
    if (!LocalStudentExperience.current) {
        Text(heading, style = MaterialTheme.typography.titleLarge)
        if (extra) MathProse(q.prompt.text())
        MathematicalQuestionCard(q.expression)
        return
    }
    val p = L3.c
    LearnQuestionCard {
        LearnPill(questionKindLabel(q.kind), Icons.Outlined.Edit)
        Text(heading, style = MaterialTheme.typography.titleMedium, color = p.ink)
        if (extra) MathProse(q.prompt.text(), MaterialTheme.typography.bodyMedium.copy(color = p.ink2))
        LearnQuestionMath(q.expression)
    }
}

/** The answer area of a catalogue question (options or the maths field). */
@Composable
fun LessonQuestionAnswers(q: Question, value: String, onAnswer: (String) -> Unit,
    checked: Boolean, correct: Boolean, enabled: Boolean, prefix: String = "answer-", answerTag: String = "quiz-answer") {
    when (q.kind) {
        QuestionKind.Choice, QuestionKind.TrueFalse -> {
            val pair = LocalStudentExperience.current && q.kind == QuestionKind.TrueFalse && q.options.size == 2
            if (pair) Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                q.options.forEachIndexed { index, option -> key(q.id, option) {
                    AnswerOptionCard(option, index, value == option, enabled, checked && value == option, correct,
                        "$prefix$option", Modifier.weight(1f)) { onAnswer(option) }
                } }
            } else Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                q.options.forEachIndexed { index, option -> key(q.id, option) {
                    AnswerOptionCard(option, index, value == option, enabled, checked && value == option, correct,
                        "$prefix$option") { onAnswer(option) }
                } }
            }
        }
        QuestionKind.Numeric -> NumericAnswer(value, onAnswer, answerTag, enabled)
        QuestionKind.Expression -> MathExpressionAnswer(value, onAnswer, answerTag, enabled)
    }
}

@Composable
private fun AnswerOptionCard(option: String, index: Int, selected: Boolean, enabled: Boolean,
    verified: Boolean, correct: Boolean, tag: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val state = if (verified) { if (correct) tr("Correct answer", "إجابة صحيحة") else tr("Incorrect answer", "إجابة غير صحيحة") }
        else if (selected) tr("Selected", "محدد") else tr("Not selected", "غير محدد")
    if (!LocalStudentExperience.current) {
        LegacyAnswerOptionCard(option, selected, enabled, verified, correct, tag, state, onClick)
        return
    }
    val p = L3.c
    val truth = option == "true" || option == "false"
    val verdict = if (verified) (if (correct) LearnVerdict.Ok else LearnVerdict.Bad) else LearnVerdict.None
    LearnOption(
        selected = selected, onClick = onClick,
        modifier = modifier.testTag(tag).semantics { stateDescription = state },
        enabled = enabled, pick = LearnPick.Radio,
        badge = if (truth) null else ('A' + index).toString(), verdict = verdict, badgeVisible = !truth,
        minHeight = if (truth) 68.dp else 60.dp,
        contentAlignment = if (truth) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        if (truth) {
            val yes = option == "true"
            val (bg, fg) = when {
                verdict == LearnVerdict.Ok -> p.ok to p.surface
                verdict == LearnVerdict.Bad -> p.bad to p.surface
                selected -> p.pri to p.onPri
                yes -> p.okCont to p.ok
                else -> p.badCont to p.bad
            }
            Box(Modifier.size(34.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
                Icon(
                    when (verdict) { LearnVerdict.Ok -> Icons.Rounded.Check; LearnVerdict.Bad -> Icons.Rounded.Close; else -> if (yes) Icons.Rounded.Check else Icons.Rounded.Close },
                    null, Modifier.size(20.dp), tint = fg,
                )
            }
            Text(if (yes) tr("True", "صحيح") else tr("False", "غير صحيح"), style = MaterialTheme.typography.titleSmall)
        } else Box(Modifier.weight(1f)) {
            MathRender(option, L3MathStyle.copy(fontSize = 20.sp, lineHeight = 28.sp, color = p.mathInk), Color.Transparent,
                if (LocalLayoutDirection.current == LayoutDirection.Rtl) Alignment.CenterEnd else Alignment.CenterStart, PaddingValues(0.dp))
        }
    }
}

@Composable
private fun LegacyAnswerOptionCard(option: String, selected: Boolean, enabled: Boolean,
    verified: Boolean, correct: Boolean, tag: String, state: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val accent = if (verified) { if (correct) colors.secondary else colors.error } else colors.primary
    Surface(Modifier.fillMaxWidth().testTag(tag)
        .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
        .semantics { stateDescription = state },
        shape = RoundedCornerShape(22.dp), shadowElevation = if (selected) 0.dp else 2.dp,
        border = if (selected) BorderStroke(1.5.dp, accent) else null,
        color = if (selected) accent.copy(alpha = .10f).compositeOver(colors.surface) else colors.surface) {
        Row(Modifier.heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            if (verified) Icon(if (correct) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel, null,
                Modifier.size(28.dp), tint = accent)
            else RadioButton(selected, onClick = null, enabled = enabled,
                colors = RadioButtonDefaults.colors(selectedColor = accent))
            Box(Modifier.weight(1f)) {
                if (option == "true" || option == "false") Text(if (option == "true") tr("True", "صحيح") else tr("False", "غير صحيح"))
                else MathRender(option, MaterialTheme.typography.titleLarge, Color.Transparent,
                    if (LocalLayoutDirection.current == LayoutDirection.Rtl) Alignment.CenterEnd else Alignment.CenterStart, PaddingValues(0.dp))
            }
        }
    }
}

@Composable
fun LessonHint(hint: String, id: String, tag: String = "hint") {
    var expanded by rememberSaveable(id) { mutableStateOf(false) }
    LessonHint(hint, expanded, { expanded = !expanded }, tag)
}

@Composable
fun LessonHint(hint: String, expanded: Boolean, onToggle: () -> Unit, tag: String = "hint") {
    if (hint.isBlank()) return
    if (LocalStudentExperience.current) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(L3.s2)) {
            LessonHintToggle(expanded, onToggle, tag, tall = false)
            if (expanded) LessonHintCard(hint)
        }
        return
    }
    Column(Modifier.fillMaxWidth()) {
        TextButton(onToggle, Modifier.heightIn(min = 48.dp).testTag(tag)
            .semantics { stateDescription = if (expanded) "expanded" else "collapsed" }) {
            Icon(Icons.Outlined.Lightbulb, null)
            Spacer(Modifier.width(8.dp))
            Text(if (expanded) tr("Hide hint", "إخفاء التلميح") else tr("I need a hint", "أحتاج تلميحًا"))
        }
        if (expanded) Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Box(Modifier.fillMaxWidth().padding(16.dp)) { MathProse(hint) }
        }
    }
}

/** The hint toggle alone (footer placement); same tag and state description as [LessonHint]. */
@Composable
fun LessonHintToggle(expanded: Boolean, onToggle: () -> Unit, tag: String = "hint", modifier: Modifier = Modifier, tall: Boolean = true) {
    LearnHintButton(
        if (expanded) tr("Hide hint", "إخفاء التلميح") else tr("I need a hint", "أحتاج تلميحًا"), onToggle,
        modifier.testTag(tag).semantics { stateDescription = if (expanded) "expanded" else "collapsed" }, tall = tall,
    )
}

/** The revealed hint alone. */
@Composable
fun LessonHintCard(hint: String) {
    if (hint.isBlank()) return
    if (!LocalStudentExperience.current) {
        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Box(Modifier.fillMaxWidth().padding(16.dp)) { MathProse(hint) }
        }
        return
    }
    LearnHintCard { MathProse(hint, MaterialTheme.typography.bodyMedium.copy(color = L3.c.onHintCont)) }
}

/**
 * Answer feedback. In the student app it is the Level 03 feedback sheet; [docked] runs it to the screen edges
 * and [actions] puts the screen's buttons inside it. The tag and live region are unchanged.
 */
@Composable
fun LessonFeedback(
    correct: Boolean,
    explanation: String,
    docked: Boolean = false,
    extra: (@Composable ColumnScope.() -> Unit)? = null,
    actions: (@Composable ColumnScope.() -> Unit)? = null,
) {
    if (LocalStudentExperience.current) {
        LearnFeedback(
            tone = if (correct) LearnTone.Ok else LearnTone.Bad,
            title = if (correct) tr("Correct answer!", "إجابة صحيحة!") else tr("Understand the next step", "حاول فهم الخطوة التالية"),
            modifier = Modifier.testTag("answer-feedback").semantics { liveRegion = LiveRegionMode.Polite },
            docked = docked,
            companion = if (correct) AvatarPose.CORRECT else AvatarPose.TRY_AGAIN,
            body = {
                if (explanation.isNotBlank()) {
                    if (correct) LearnWhy(explanation)
                    else MathProse(explanation, MaterialTheme.typography.bodyMedium.copy(color = LocalContentColor.current))
                }
                extra?.invoke(this)
            },
            actions = actions,
        )
        return
    }
    val color = if (correct) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(Modifier.fillMaxWidth().testTag("answer-feedback").semantics { liveRegion = LiveRegionMode.Polite },
            shape = RoundedCornerShape(20.dp), color = color.copy(alpha = .10f).compositeOver(MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, color.copy(alpha = .4f))) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (correct) Icons.Outlined.CheckCircle else Icons.Outlined.Info, null, tint = color)
                    Text(if (correct) tr("Correct answer!", "إجابة صحيحة!") else tr("Understand the next step", "حاول فهم الخطوة التالية"),
                        style = MaterialTheme.typography.titleMedium)
                }
                if (explanation.isNotBlank()) MathProse(explanation)
            }
        }
        extra?.invoke(this)
        actions?.invoke(this)
    }
}

@Composable
fun LessonAction(text: String, onClick: () -> Unit, enabled: Boolean, tag: String, verify: Boolean = false, modifier: Modifier = Modifier) {
    if (LocalStudentExperience.current) {
        val p = L3.c
        val shape = L3.rMd
        val interaction = remember { MutableInteractionSource() }
        Surface(
            onClick = onClick, enabled = enabled, shape = shape,
            modifier = modifier.fillMaxWidth().testTag(tag).l3Press(interaction)
                .then(if (enabled) Modifier.shadow(if (p.dark) 6.dp else 10.dp, shape, ambientColor = p.pri.copy(alpha = 0.35f), spotColor = p.pri.copy(alpha = if (p.dark) 0.5f else 0.55f)) else Modifier),
            color = if (enabled) p.pri else p.surface3, contentColor = if (enabled) p.onPri else p.ink3,
            interactionSource = interaction,
        ) {
            Row(
                Modifier
                    .then(
                        if (enabled) Modifier.background(Brush.verticalGradient(listOf(lerpColor(p.pri, Color.White, 0.10f), p.pri, lerpColor(p.pri, Color.Black, 0.06f))))
                            .l3TopHighlight() else Modifier,
                    )
                    .heightIn(min = 56.dp).padding(horizontal = L3.s5, vertical = L3.s3),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            ) {
                Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                Icon(if (verify) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(20.dp))
            }
        }
        return
    }
    val colors = MaterialTheme.colorScheme
    Surface(onClick = onClick, enabled = enabled, shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth().testTag(tag),
        color = if (enabled) colors.primary else colors.onSurface.copy(alpha = .12f),
        contentColor = if (enabled) colors.onPrimary else colors.onSurface.copy(alpha = .5f)) {
        Row(Modifier.background(if (enabled) Brush.horizontalGradient(listOf(colors.primary, colors.primary.copy(alpha = .8f)))
            else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent)))
            .heightIn(min = 58.dp).padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)) {
            Icon(if (verify) Icons.Outlined.CheckCircle else Icons.AutoMirrored.Outlined.ArrowForward, null)
            Text(text, style = MaterialTheme.typography.titleMedium)
        }
    }
}
