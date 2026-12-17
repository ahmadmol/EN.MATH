package com.ahmadmol.enmath.core.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.R
import com.ahmadmol.enmath.core.model.StudyStage

val EntryTeal = Color(0xFF12D5C7)
val EntryIndigo = Color(0xFF414BC6)
@Composable fun entryInk() = L3.c.ink

/** Level 03 entry ground: warm paper with a soft primary wash at the top (the old wave art is no longer drawn). */
@Suppress("UNUSED_PARAMETER")
@Composable fun EntryBackdrop(background: Int = R.drawable.bg_dark_base, content: @Composable BoxScope.() -> Unit) {
    val p = L3.c
    Surface(Modifier.fillMaxSize(), color = p.bg) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to p.priSoft, .42f to p.bg))) {
            Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding(), content = content)
        }
    }
}

@Composable fun EntryBrand(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Image(painterResource(R.drawable.ic_enmath), null, Modifier.size(36.dp).clip(L3.rSm))
        Text("EN.MATH", color = L3.c.ink, fontFamily = L3Fonts.latin, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, letterSpacing = .6.sp)
    }
}

/** The arch window of Level 03: tinted light, a ring, the stage's two characters standing on its sill. */
@Composable fun L3EntryScene(stage: StudyStage, height: androidx.compose.ui.unit.Dp = 240.dp, girlMood: L3Mood = L3Mood.Welcome,
    boyMood: L3Mood = L3Mood.Idle, single: L3Kind? = null, tone: Color? = null) {
    val sp = L3Palettes.of(stage, L3.c.dark)
    val t = tone ?: sp.pri
    Box(Modifier.fillMaxWidth().height(height), contentAlignment = Alignment.BottomCenter) {
        Box(Modifier.fillMaxWidth(.74f).fillMaxHeight()
            .clip(RoundedCornerShape(topStart = 999.dp, topEnd = 999.dp, bottomStart = 30.dp, bottomEnd = 30.dp))
            .background(Brush.verticalGradient(listOf(lerpColor(sp.surface, t, .28f), lerpColor(sp.surface, t, .10f)))))
        Box(Modifier.fillMaxWidth(.74f).height(height * .26f).clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
            .background(t.copy(alpha = .12f)))
        if (single != null) L3Character(single, girlMood, height * .92f)
        else {
            val g9 = stage == StudyStage.G9
            L3Character(if (g9) L3Kind.G9M else L3Kind.BacM, boyMood, height * .82f, Modifier.offset(x = -(height * .2f)))
            L3Character(if (g9) L3Kind.G9F else L3Kind.BacF, girlMood, height * .82f, Modifier.offset(x = height * .2f))
        }
    }
}

@Composable fun EntryTitle(text: String) {
    Text(text, Modifier.fillMaxWidth(), color = L3.c.ink, style = MaterialTheme.typography.headlineMedium)
}

/** Level 03 stage choice: two identity cards, each with its own stage colour and pair of characters. */
@Composable fun StagePicker(onStage: (StudyStage) -> Unit) {
    val p = L3.c
    EntryBrand(Modifier.fillMaxWidth().wrapContentWidth(Alignment.Start))
    Spacer(Modifier.height(12.dp))
    EntryTitle(entryText(R.string.entry_copy_0))
    Text(entryText(R.string.entry_copy_1), Modifier.fillMaxWidth(), color = p.ink2, style = MaterialTheme.typography.bodyMedium)
    StudyStage.entries.forEach { stage ->
        val g9 = stage == StudyStage.G9
        val sp = L3Palettes.of(stage, p.dark)
        val interaction = remember { MutableInteractionSource() }
        Column(
            Modifier.fillMaxWidth().padding(top = 14.dp).l3Press(interaction).l3Elevation(2, L3.rLg, p).clip(L3.rLg)
                .background(p.surface).border(1.5.dp, p.line, L3.rLg)
                .clickable(interaction, ripple()) { onStage(stage) }.testTag("local-stage-${stage.name}")
        ) {
            Box(Modifier.fillMaxWidth().height(150.dp).clipToBounds().background(Brush.linearGradient(listOf(lerpColor(sp.surface, sp.pri, if (g9) .26f else .20f),
                lerpColor(sp.surface, if (g9) sp.acc else sp.pri, if (g9) .18f else .06f)))), contentAlignment = Alignment.BottomCenter) {
                Box(Modifier.size(320.dp, 150.dp).offset(y = 78.dp).clip(CircleShape).background(sp.pri.copy(alpha = .14f)))
                L3Character(if (g9) L3Kind.G9M else L3Kind.BacM, L3Mood.Idle, 140.dp, Modifier.offset(x = (-46).dp))
                L3Character(if (g9) L3Kind.G9F else L3Kind.BacF, L3Mood.Welcome, 140.dp, Modifier.offset(x = 46.dp))
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(entryText(if (g9) R.string.entry_copy_2 else R.string.entry_copy_3), color = sp.pri, style = MaterialTheme.typography.titleLarge)
                    Text(entryText(if (g9) R.string.entry_copy_4 else R.string.entry_copy_5), color = p.ink2, style = MaterialTheme.typography.labelMedium)
                }
                Box(Modifier.size(48.dp).clip(CircleShape).background(sp.pri), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(22.dp), tint = sp.onPri)
                }
            }
        }
    }
}

@Composable fun EntryHero(stage: StudyStage) {
    L3EntryScene(stage)
}

@Composable fun EntryAction(title: String, detail: String, icon: Int, modifier: Modifier = Modifier,
    primary: Boolean = false, stage: StudyStage = StudyStage.G9, enabled: Boolean = true, click: () -> Unit) {
    val p = L3.c
    val sp = L3Palettes.of(stage, p.dark)
    val interaction = remember { MutableInteractionSource() }
    Surface(onClick = click, enabled = enabled, modifier = modifier.fillMaxWidth().l3Press(interaction), shape = L3.rLg,
        color = if (primary) sp.pri else p.surface, border = if (primary) null else BorderStroke(1.dp, p.line),
        shadowElevation = if (primary) 4.dp else if (p.dark) 0.dp else 1.dp, interactionSource = interaction) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp).heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(46.dp).clip(L3.rMd).background(if (primary) Color.White.copy(alpha = .92f) else sp.priSoft), contentAlignment = Alignment.Center) {
                Image(painterResource(icon), null, Modifier.size(26.dp), contentScale = ContentScale.Fit)
            }
            Column(Modifier.weight(1f)) {
                Text(title, color = if (primary) sp.onPri else p.ink, style = MaterialTheme.typography.titleMedium)
                Text(detail, color = if (primary) sp.onPri.copy(alpha = .86f) else p.ink2, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(20.dp), tint = if (primary) sp.onPri else p.ink3)
        }
    }
}

@Composable fun CurriculumTile(title: String, detail: String, modifier: Modifier = Modifier, indigo: Boolean = false, click: () -> Unit) {
    val accent = if(indigo) EntryIndigo else EntryTeal
    Card(onClick=click, modifier=modifier.fillMaxWidth(), shape=RoundedCornerShape(22.dp),
        colors=CardDefaults.cardColors(containerColor=accent.copy(alpha=.10f))) {
        Row(Modifier.padding(20.dp), horizontalArrangement=Arrangement.spacedBy(16.dp), verticalAlignment=Alignment.CenterVertically) {
            Image(painterResource(R.drawable.entry_ic_book_open), null, Modifier.size(52.dp))
            Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text(title, color=entryInk(), style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.Bold)
                Text(detail, color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}




@Composable fun entryText(@androidx.annotation.StringRes id: Int): String {
    val configuration = android.content.res.Configuration(androidx.compose.ui.platform.LocalConfiguration.current)
    configuration.setLocale(java.util.Locale(if(LocalLanguage.current == com.ahmadmol.enmath.core.model.Language.Arabic) "ar" else "en"))
    return androidx.compose.ui.platform.LocalContext.current.createConfigurationContext(configuration).resources.getString(id)
}

@Composable fun StageEntryContent(stage: StudyStage, busy: Boolean = false, back: () -> Unit,
    guest: () -> Unit, create: () -> Unit, saved: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically) {
        EntryBrand()
        TextButton(back) { Text(entryText(R.string.entry_copy_19)) }
    }
    EntryHero(stage)
    EntryTitle(entryText(if(stage==StudyStage.G9) R.string.entry_copy_20 else R.string.entry_copy_21))
    Text(entryText(R.string.entry_copy_22), Modifier.fillMaxWidth(), textAlign=TextAlign.Center)
    EntryAction(entryText(R.string.entry_copy_23), entryText(R.string.entry_copy_24), R.drawable.entry_ic_play,
        Modifier.testTag("local-open-guest"), primary=true, stage=stage, enabled=!busy, click=guest)
    EntryAction(entryText(R.string.entry_copy_25), entryText(R.string.entry_copy_26), R.drawable.entry_ic_user,
        modifier=Modifier.testTag("local-create-profile"), stage=stage, enabled=!busy, click=create)
    EntryAction(entryText(R.string.entry_copy_27), entryText(R.string.entry_copy_28), R.drawable.entry_ic_folder,
        modifier=Modifier.testTag("local-select-profile"), stage=stage, enabled=!busy, click=saved)
    EducationalInfoBanner(entryText(R.string.entry_copy_29))
}
