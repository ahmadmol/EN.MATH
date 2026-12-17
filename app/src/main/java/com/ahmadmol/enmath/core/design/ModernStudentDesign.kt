package com.ahmadmol.enmath.core.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.R
import com.ahmadmol.enmath.core.data.AvatarPose
import com.ahmadmol.enmath.core.data.StudentAvatars
import com.ahmadmol.enmath.core.model.AccountType
import com.ahmadmol.enmath.core.model.User
import com.ahmadmol.enmath.features.reference.CleanNavItem

object StudentExperienceTokens {
    val panel = RoundedCornerShape(28.dp)
    val compact = RoundedCornerShape(18.dp)
    val contentWidth = 640.dp
    val touch = 48.dp
}
val LocalStudentAvatarId = staticCompositionLocalOf<String?> { null }

/** Level 03: saved companion ids map to the stage's girl or boy character (Leen / Yazan in G9, Salma / Karim in BAC). */
@Composable fun avatarName(id: String?): String {
    if (id == null || id !in com.ahmadmol.enmath.core.data.StudentAvatars.ids) return tr("Choose your companion", "اختر رفيق رحلتك")
    val kind = L3Characters.kindFor(id, LocalStudyStage.current)
    return tr(L3Characters.nameEn(kind), L3Characters.nameAr(kind))
}

@Composable fun studentFacingName(user: User?): String {
    val raw = user?.name?.trim().orEmpty()
    val guestAlias = user?.type == AccountType.Guest && (raw.isEmpty() || raw.equals("Guest", ignoreCase = true))
    if (guestAlias) return tr("Guest", "زائر")
    return raw.ifBlank { tr("Student", "طالب") }
}

@Composable fun avatarSubtitle(id: String?): String {
    if (id == null || id !in com.ahmadmol.enmath.core.data.StudentAvatars.ids) return ""
    return when (L3Characters.kindFor(id, LocalStudyStage.current)) {
        L3Kind.G9F -> tr("Grade 9, bright and upbeat", "طالبة في التاسع، نشيطة ومتفائلة")
        L3Kind.G9M -> tr("Grade 9, curious and playful", "طالب في التاسع، فضولي ومرح")
        L3Kind.BacM -> tr("BAC, calm and organised", "طالب بكالوريا، هادئ ومنظّم")
        L3Kind.BacF -> tr("BAC, focused and confident", "طالبة بكالوريا، مركّزة وواثقة")
    }
}

/** Saved poses → Level 03 moods. */
fun l3MoodFor(pose: AvatarPose): L3Mood = when (pose) {
    AvatarPose.IDLE -> L3Mood.Idle
    AvatarPose.WELCOME -> L3Mood.Welcome
    AvatarPose.THINKING -> L3Mood.Think
    AvatarPose.CORRECT -> L3Mood.Correct
    AvatarPose.TRY_AGAIN -> L3Mood.Retry
    AvatarPose.COMPLETED -> L3Mood.Success
    AvatarPose.CELEBRATING -> L3Mood.Celebrate
    AvatarPose.ENCOURAGING -> L3Mood.Cheer
    AvatarPose.STREAK -> L3Mood.Achieve
}

private fun companionDrawable(owner: String?, pose: AvatarPose): Int? {
    if (owner == null || owner !in StudentAvatars.ids) return null
    return StudentAvatars.artwork(owner, pose)
}

/**
 * Illustrations follow the saved companion. Pose-specific artwork is used when present;
 * otherwise the idle portrait receives brief Compose motion. Respects reduced motion,
 * lifecycle, and [motionEnabled] so off-screen path rows can stay still.
 */
@Composable fun StudentAvatar(
    id: String? = LocalStudentAvatarId.current,
    pose: AvatarPose = AvatarPose.IDLE,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
    motionEnabled: Boolean = true,
) {
    val owner = StudentAvatars.poseOwner(id, pose)
    if (owner != null && LocalStudentExperience.current) {
        // Level 03: the rendered 3D character for the student's stage, with its own motion (see L3Character).
        val kind = L3Characters.kindFor(owner, LocalStudyStage.current)
        val lifecycleOwner = LocalLifecycleOwner.current.lifecycle
        val resumed by lifecycleOwner.currentStateFlow.collectAsState()
        val label = avatarName(owner)
        L3Character(
            kind = kind,
            mood = l3MoodFor(pose),
            size = size,
            bust = size < 72.dp,
            animate = motionEnabled && resumed == Lifecycle.State.RESUMED,
            modifier = modifier.testTag("student-avatar-$owner"),
            contentDescription = label,
        )
        return
    }
    val artwork = companionDrawable(owner, pose)
    val hasPoseArt = owner != null && artwork != null && artwork != StudentAvatars.idleArtwork(owner)
    val reduce = LocalReducedMotion.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val lifecycleState by lifecycle.currentStateFlow.collectAsState()
    val active = motionEnabled && lifecycleState == Lifecycle.State.RESUMED && !reduce && artwork != null
    val motion = remember(owner, pose) { Animatable(0f) }
    var played by remember(owner, pose) { mutableStateOf(false) }
    val idle = if (active && pose == AvatarPose.IDLE && !hasPoseArt) {
        rememberInfiniteTransition(label = "companion idle").animateFloat(
            0f, 1f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "breathing"
        )
    } else null
    LaunchedEffect(owner, pose, active, hasPoseArt) {
        motion.snapTo(0f)
        if (active && pose != AvatarPose.IDLE && !played) {
            played = true
            // Pose art already carries expression; keep a short gentle settle only.
            val peak = if (hasPoseArt) .45f else 1f
            motion.animateTo(peak, tween(if (hasPoseArt) 180 else 240))
            if (pose == AvatarPose.CELEBRATING && !hasPoseArt) {
                motion.animateTo(.3f, tween(130))
                motion.animateTo(1f, tween(170))
            }
            motion.animateTo(if (hasPoseArt) .12f else 0f, tween(260))
        }
    }
    val name = avatarName(owner)
    Box(modifier.size(size).testTag("student-avatar-${owner ?: "neutral"}")
        .semantics { contentDescription = name }, contentAlignment = Alignment.Center) {
        if (artwork == null) {
            NeutralCompanionMark(size)
        } else {
            val painter = painterResource(artwork)
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    val progress = if (active) idle?.value ?: motion.value else if (hasPoseArt) .12f else 0f
                    val lift = when {
                        hasPoseArt -> 3f
                        pose == AvatarPose.CELEBRATING -> 12f
                        pose == AvatarPose.CORRECT || pose == AvatarPose.COMPLETED -> 8f
                        pose == AvatarPose.ENCOURAGING || pose == AvatarPose.WELCOME -> 4f
                        else -> 2f
                    }
                    translationY = (-lift * progress).dp.toPx()
                    rotationZ = if (hasPoseArt) 0f else when (pose) {
                        AvatarPose.WELCOME, AvatarPose.CELEBRATING -> -8f
                        AvatarPose.THINKING, AvatarPose.TRY_AGAIN -> 7f
                        else -> 0f
                    } * progress
                    val scale = 1f + progress * if (pose == AvatarPose.IDLE) .02f else if (hasPoseArt) .02f else .05f
                    scaleX = scale
                    scaleY = scale
                },
                contentScale = ContentScale.Fit,
            )
        }
    }
}

/** Original geometric mark used until the student picks a saved companion. */
@Composable private fun NeutralCompanionMark(size: Dp) {
    val primary = MaterialTheme.colorScheme.primary
    val ink = MaterialTheme.colorScheme.surface
    Canvas(Modifier.size(size)) {
        val d = this.size.minDimension
        drawCircle(primary.copy(alpha = .16f), radius = d / 2f)
        drawCircle(primary, radius = d * .28f, center = Offset(d / 2f, d * .38f))
        drawArc(
            color = primary.copy(alpha = .88f),
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = true,
            topLeft = Offset(d * .18f, d * .52f),
            size = androidx.compose.ui.geometry.Size(d * .64f, d * .42f),
        )
        drawCircle(ink, radius = d * .028f, center = Offset(d * .43f, d * .36f))
        drawCircle(ink, radius = d * .028f, center = Offset(d * .57f, d * .36f))
    }
}

@Composable fun StudentPanel(modifier: Modifier = Modifier, emphasized: Boolean = false,
    content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth(), shape = StudentExperienceTokens.panel,
        color = colors.surface, border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = .7f)),
        tonalElevation = if (emphasized) 2.dp else 0.dp) {
        Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(
            if (emphasized) colors.primaryContainer.copy(alpha = .6f) else colors.surface,
            colors.surface))).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

/** Level 03 bottom navigation: quiet surface with a hairline, the active tab gets a tonal pill and a spring pop. */
@Composable fun ModernStudentBottomBar(items: List<CleanNavItem>, selected: String?, tagPrefix: String, open: (String) -> Unit) {
    val p = L3.c
    val reduce = LocalReducedMotion.current
    val style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 15.sp)
    Surface(Modifier.fillMaxWidth().testTag("student-nav-surface"), color = p.surface) {
        Column {
            HorizontalDivider(color = p.line)
            Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(top = 4.dp).selectableGroup(), verticalAlignment = Alignment.CenterVertically) {
                items.forEach { item ->
                    val active = item.route == selected
                    val pill by androidx.compose.animation.animateColorAsState(if (active) p.priCont else Color.Transparent, tween(if (reduce) 0 else L3.dMd), label = "nav-pill")
                    val tint by androidx.compose.animation.animateColorAsState(if (active) p.onPriCont else p.ink3, tween(if (reduce) 0 else L3.dMd), label = "nav-tint")
                    val pop by androidx.compose.animation.core.animateFloatAsState(
                        if (active && !reduce) 1f else 0.94f,
                        androidx.compose.animation.core.spring(dampingRatio = 0.5f, stiffness = androidx.compose.animation.core.Spring.StiffnessMedium),
                        label = "nav-pop",
                    )
                    Column(Modifier.weight(1f).heightIn(min = 60.dp)
                        .selectable(active, onClick = { open(item.route) }, role = Role.Tab)
                        .testTag(tagPrefix + item.route).semantics { contentDescription = item.accessibilityTitle }
                        .padding(horizontal = 2.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)) {
                        Box(Modifier.size(width = 58.dp, height = 30.dp).clip(L3.rFull).background(pill), contentAlignment = Alignment.Center) {
                            Icon(item.icon, null, Modifier.size(22.dp).graphicsLayer { scaleX = pop; scaleY = pop }, tint = tint)
                        }
                        Text(item.title, Modifier.fillMaxWidth(), color = if (active) p.ink else p.ink3, style = style,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}
