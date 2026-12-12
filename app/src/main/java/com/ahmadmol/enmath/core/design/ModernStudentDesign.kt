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

@Composable fun avatarName(id: String?) = when (id) {
    "muadh" -> tr("Muadh", "معاذ")
    "waseem" -> tr("Waseem", "وسيم")
    "lama" -> tr("Lama", "لمى")
    "sara" -> tr("Sara", "سارة")
    "omar" -> tr("Omar", "عمر")
    else -> tr("Choose your companion", "اختر رفيق رحلتك")
}

@Composable fun studentFacingName(user: User?): String {
    val raw = user?.name?.trim().orEmpty()
    val guestAlias = user?.type == AccountType.Guest && (raw.isEmpty() || raw.equals("Guest", ignoreCase = true))
    if (guestAlias) return tr("Guest", "زائر")
    return raw.ifBlank { tr("Student", "طالب") }
}

@Composable fun avatarSubtitle(id: String?) = when (id) {
    "sara" -> tr("Inspiring & Organized", "الملهمة والمنظمة")
    "lama" -> tr("Persistent & Cheerful", "المثابرة والمرحة")
    "omar" -> tr("Thinker & Analytical", "المفكر والمحلل")
    "waseem" -> tr("Energetic & Confident", "النشيط والواثق")
    "muadh" -> tr("Supportive Companion", "المشجع الوفي")
    else -> ""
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

@Composable fun ModernStudentBottomBar(items: List<CleanNavItem>, selected: String?, tagPrefix: String, open: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 15.sp)
    Surface(Modifier.fillMaxWidth().testTag("student-nav-surface"), color = colors.surface) {
        Column {
            HorizontalDivider(color = colors.outlineVariant)
            Row(Modifier.fillMaxWidth().navigationBarsPadding().selectableGroup(), verticalAlignment = Alignment.CenterVertically) {
                items.forEach { item ->
                    val active = item.route == selected
                    val tint = if (active) colors.primary else colors.onSurfaceVariant
                    Column(Modifier.weight(1f).heightIn(min = 56.dp)
                        .selectable(active, onClick = { open(item.route) }, role = Role.Tab)
                        .testTag(tagPrefix + item.route).semantics { contentDescription = item.accessibilityTitle }
                        .padding(horizontal = 2.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)) {
                        Icon(item.icon, null, Modifier.size(22.dp), tint = tint)
                        Text(item.title, Modifier.fillMaxWidth(), color = tint, style = style,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}
