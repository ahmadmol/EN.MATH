package com.ahmadmol.enmath.l3.sec.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.core.Ctx
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.Cmp
import com.ahmadmol.enmath.l3.ui.EmptyState
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.Ring
import com.ahmadmol.enmath.l3.ui.ScrBody
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.SegC
import com.ahmadmol.enmath.l3.ui.SegItem
import com.ahmadmol.enmath.l3.ui.Skel
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/* EN.MATH L3 · Home: G9 path ("مختبر الاكتشاف") and BAC readiness ("غرفة الاستعداد"), station sheet, units sheet,
   path as list, daily tasks, the skill mosaic and skill detail. SCR-HOME-01..07, PRG-03. */

fun registerHome() {
    EM.reg(ScreenDef("home", "home", "الرئيسية", "Home", tab = "home", nav = true, states = listOf("default", "loading", "error"), ownLoading = true, ownError = true) { _, c -> HomeScreen(c) })
    EM.reg(ScreenDef("station", "home", "تفاصيل المحطة", "Station details", overlay = true, base = "home", states = listOf("default", "locked")) { p, c -> StationSheet(p, c) })
    EM.reg(ScreenDef("units", "home", "اختيار الوحدة", "Choose a unit", overlay = true, base = "home") { _, _ -> UnitsSheet() })
    EM.reg(ScreenDef("path-list", "home", "المسار كقائمة", "Path as a list", tab = "home") { _, _ -> PathListScreen() })
    EM.reg(ScreenDef("tasks", "home", "مهام اليوم", "Today's quests", tab = "home", states = listOf("default", "success")) { _, c -> TasksScreen(c) })
    EM.reg(ScreenDef("skillmap", "progress", "خريطة المهارات", "Skill map", tab = "me", states = listOf("default", "empty")) { _, c -> SkillMapScreen(c) })
    EM.reg(ScreenDef("skill", "progress", "تفاصيل مهارة", "Skill detail", overlay = true, base = "skillmap") { p, _ -> SkillSheet(p) })
    EM.reg(ScreenDef("readiness-info", "home", "كيف تُحسب الجاهزية", "How readiness works", overlay = true, base = "home") { p, _ -> InfoSheet(p) })
}

/* ════════ HOME ════════ */

@Composable
private fun HomeScreen(c: Ctx) {
    when (c.state) {
        "loading" -> Column(Modifier.fillMaxSize()) {
            Spacer(Modifier.height(LocalInsets.current.top))
            ScrBody(Modifier.weight(1f)) { Skel("home") }
        }
        "error" -> Column(Modifier.fillMaxSize()) {
            Spacer(Modifier.height(LocalInsets.current.top))
            ScrBody(Modifier.weight(1f)) {
                EmptyState(
                    EM.t("تعذّر تحميل مسارك", "Your path could not load"),
                    EM.t("تقدّمك محفوظ على الجهاز ولم يتغير. أعد المحاولة، أو افتح المنهج مباشرة.", "Your progress is saved on this device. Try again, or open the curriculum directly."),
                    cmp = false, icon = "alert", tile = "bad", btn = EM.t("أعد المحاولة", "Try again"), btnIcon = "refresh", onBtn = { EM.retry() },
                    btn2 = EM.t("افتح المنهج", "Open curriculum"), onBtn2 = { EM.tab("learn") },
                )
            }
        }
        else -> HomeBody(c.bac)
    }
}

/** the scroll body of Home with the path's controller (the mount of the prototype) */
@Composable
private fun HomeBody(bac: Boolean) {
    val stage = if (bac) "bac" else "g9"
    val ctl = remember(stage) { PathCtl(stage) }
    val scr = rememberScrollState()
    ctl.scr = scr
    LaunchedEffect(EM.progress?.today) { if (EM.progress != null) { delay(700); if (EM.cur().id == "home") EM.greetBirthday() } }
    Box(Modifier.fillMaxSize().closesPop(ctl)) {
        Column(Modifier.fillMaxSize()) {
            HomeHead(bac)
            ScrBody(Modifier.weight(1f).onPlaced { ctl.body = it; ctl.ver++ }, scr = scr) {
                if (bac) HomeBac(ctl) else HomeG9(ctl)
            }
        }
        JumpBtn(ctl)
    }
}

/* ── the header: greeting, name, counters (G9) / avatar, greeting, rhythm, gems (BAC) ── */

@Composable
private fun HomeHead(bac: Boolean) {
    val c = L3.c
    val me = EM.me()
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = LocalInsets.current.top + 10.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        if (bac && EM.st.presence["bac"] != "hidden") {
            val sh = CircleShape
            Box(
                Modifier.size(44.dp).press(scale = .92f, label = EM.t("شخصيتي", "My character")) { EM.go("profile") }
                    .elev(1, sh, c).clip(sh)
                    .drawBehind { drawRect(farRadial(size, .35f, .3f, 0f to c.surface, 1f to c.priSoft)) }
                    .innerShadow(sh, Shadow(radius = 0.dp, spread = 1.5.dp, color = mix(c.pri, .3f))),
                contentAlignment = Alignment.Center,
            ) { Cmp("idle", 42.dp, "bust", modifier = Modifier.offset(y = 2.dp)) }
        }
        Column(Modifier.weight(1f)) {
            Tx(greet(), style = ts(13f, 500, 1.55f), color = c.ink2)
            Tx(EM.name(), style = ts(20f, 600, 1.25f, L3.f.display), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (bac) HCounter("calendar", ltr("${me["rhythm"][0].int}/${me["rhythm"][1].int}"), EM.t("الإيقاع الأسبوعي", "Weekly rhythm")) { EM.go("streak") }
        else HCounter("flame", me["streak"].int.toString(), me["streak"].int.let { EM.t("السلسلة: $it أيام", "Streak: $it days") }) { EM.go("streak") }
        HCounter("gem", (EM.st.gems[if (bac) "bac" else "g9"] ?: 0).toString(), EM.t("الجواهر", "Gems")) { EM.go("gems") }
    }
}

/** header counter with a 3D reward (.counter.hm-cnt) */
@Composable
private fun HCounter(art: String, v: String, label: String, onClick: () -> Unit) {
    val c = L3.c
    Row(
        Modifier.press(label = label, onClick = onClick).height(36.dp).elev(1, Pill, c).hl(Pill, c).clip(Pill).background(c.surface).border(1.dp, c.line, Pill)
            .padding(start = 6.dp, end = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ill(art, 26.dp)
        Tx(v, style = L3.t.num(13f, 600, 1f), color = c.ink)
    }
}

/* ── G9: hero, daily quests, unit gate, journey ── */

@Composable
private fun HomeG9(ctl: PathCtl) {
    val c = L3.c
    val me = EM.me()
    val s = curStation()
    val tg = stationTarget(s)
    val q = D["quests"]["g9"].list
    val qd = q.count { it["done"].int >= it["of"].int }
    val u = pathUnit("g9")
    val showCmp = EM.st.presence["g9"] != "hidden"
    val uArt = unitArt("g9", u.bookId, u.n)
    val rt = rtl()
    // fade-up 480 ms
    val fa = remember { Animatable(if (Mo.still) 1f else 0f) }
    LaunchedEffect(Unit) { fa.animateTo(1f, tween(Mo.xl, easing = Mo.dec)) }
    val sh = r(24.dp)
    Box(
        Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp).fillMaxWidth()
            .graphicsLayer { alpha = fa.value; translationY = 10.dp.toPx() * (1f - fa.value) }
            .dropShadow(sh, Shadow(radius = 40.dp, spread = (-22).dp, offset = DpOffset(0.dp, 22.dp), color = mix(c.pri, .85f))),
    ) {
        // .hm-hero-bg
        Box(Modifier.matchParentSize().clip(sh).drawBehind {
            drawRect(cssLinear(if (rt) 205f else 155f, size, 0f to mix(c.pri, .92f, Color.White), .46f to c.pri, 1f to mix(c.pri, .82f, Color.Black)))
            ellipseGlow(Offset(size.width * (if (rt) .88f else .12f), 0f), size.width * .7f, size.height * .9f, 0f to Color.White.copy(alpha = .14f), .6f to Color.Transparent)
            starLattice(.09f)
            val rr = 110.dp.toPx()
            val cx = if (rt) -40.dp.toPx() + rr else size.width + 40.dp.toPx() - rr
            drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color.White.copy(alpha = .28f), Color.Transparent), Offset(cx, -30.dp.toPx() + rr), rr), rr, Offset(cx, -30.dp.toPx() + rr))
        })
        Column(Modifier.fillMaxWidth()) {
            // .hm-hero-top
            Box(Modifier.fillMaxWidth().heightIn(min = 150.dp)) {
                Column(Modifier.padding(start = 20.dp, top = 20.dp, bottom = 16.dp, end = 132.dp)) {
                    Ovl(EM.t("تابع من حيث توقفت", "Pick up where you left off"), color = mix(c.onPri, .78f))
                    Tx(s.title, Modifier.padding(top = 2.dp), style = ts(24f, 600, 1.25f, L3.f.display), color = c.onPri)
                    Tx("${EM.t("بحث", "Lesson")}: ${EM.T(s.sec)}", Modifier.padding(top = 2.dp), style = L3.t.bodyS, color = mix(c.onPri, .84f))
                    FlowRow(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        HeroChip(n(s.min), EM.t("دقائق", "min")) { Ic("clock", size = 16.dp, color = c.onPri) }
                        val (xp, gem) = if (EM.progress == null) 10 to 10 else com.ahmadmol.enmath.l3.core.stationReward(s.kind)
                        if (xp != null) HeroChip(sgn(xp, " XP")) { Ill("star", 20.dp) }
                        if (gem != null) HeroChip(sgn(gem)) { Ill("gem", 20.dp) }
                    }
                }
                // .hm-hero-art (bottom 0, inline-end -6, 150 wide; the character rises above the hero)
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(x = 6.dp).width(150.dp).overflowUp(),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    if (showCmp) Shadowed(10.dp, 12.dp, .18f, Modifier.wrapContentWidth(unbounded = true)) { Cmp("study", 171.dp, "half") }
                    else Ill(uArt, 110.dp, Modifier.padding(bottom = 14.dp))
                }
            }
            // .hm-desk
            val dsh = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            Box(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().clip(dsh)
                        .drawBehind {
                            drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(mix(c.pri, if (c.dark) .80f else .74f, Color.Black), mix(c.pri, if (c.dark) .72f else .66f, Color.Black))))
                            drawRect(Color.Black.copy(alpha = .08f), size = androidx.compose.ui.geometry.Size(size.width, 3.dp.toPx()))
                            drawRect(Color.White.copy(alpha = .22f), size = androidx.compose.ui.geometry.Size(size.width, 1.dp.toPx()))
                        }
                        .padding(start = 20.dp, top = 14.dp, bottom = 16.dp, end = if (showCmp) 96.dp else 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    PBtn(EM.t("تابع", "Continue"), h = 56.dp, icon = "play", size = 16f, hero = true) { EM.go(tg.first, tg.second) }
                    Column(Modifier.weight(1f)) {
                        HBar(s.progress ?: 0f, h = 6.dp, track = mix(c.onPri, .24f), fill = c.acc, hl = true)
                        Tx("${pct(((s.progress ?: 0f) * 100).roundToInt())} ${EM.t("من المحطة", "of the station")}", Modifier.padding(top = 6.dp), style = L3.t.micro, color = mix(c.onPri, .86f))
                    }
                }
                // .hm-obj (absolute: it does not size the desk)
                if (showCmp) Box(Modifier.matchParentSize()) {
                    Box(Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 24.dp).size(72.dp), contentAlignment = Alignment.Center) {
                        Shadowed(8.dp, 8.dp, .22f) { Ill(uArt, 70.dp) }
                    }
                }
            }
        }
    }
    // daily quests strip
    val dsh = r(16.dp)
    Row(
        Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp).fillMaxWidth().press(scale = .985f) { EM.go("tasks") }
            .elev(1, dsh, c).hl(dsh, c).clip(dsh).background(c.surface).border(1.dp, c.line, dsh)
            .padding(start = 17.dp, end = 13.dp, top = 13.dp, bottom = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        val dd = me["dailyDone"].int; val dg = me["dailyGoal"].int
        Ring(dd.toFloat() / dg, 46.dp, 5.dp, "acc") { Tx(ltr("$dd/$dg"), style = L3.t.num(13f, 700, 1f)) }
        Column(Modifier.weight(1f)) {
            // an inline <b> in a block: the line box is the 16 px / 1.55 strut
            Tx(EM.t("مهام اليوم", "Today's quests"), style = L3.t.label.copy(lineHeight = (24.8f / 15f).em))
            Tx(EM.t("أنجزت $qd من 3 · السلسلة تبقى بمحطة واحدة", "$qd of 3 done · one station keeps the streak"), style = L3.t.micro, color = c.ink2)
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                q.forEach { x -> Box(Modifier.weight(1f).height(6.dp).clip(r(3.dp)).background(if (x["done"].int >= x["of"].int) c.acc else c.surface3)) }
            }
        }
        Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) { Ill("gift", 50.dp) }
    }
    UnitBanner("g9")
    Journey("g9", ctl)
}

/** lets a child overflow its box upward: it is measured freely and reports no height (absolute art) */
private fun Modifier.overflowUp(): Modifier = layout { m, cs ->
    val pl = m.measure(Constraints(minWidth = cs.minWidth, maxWidth = cs.maxWidth))
    layout(pl.width, 0) { pl.place(0, -pl.height) }
}

/** .hm-chip: the meta chips on the coloured heroes */
@Composable
private fun HeroChip(vararg parts: String, lead: @Composable () -> Unit) {
    val c = L3.c
    ArtPill(28.dp, mix(c.onPri, .15f), 6.dp, 10.dp, 4.dp, parts.toList(), ts(12f, 600, 1f), c.onPri, lead = lead)
}

/* ── the unit header above the path: the journey's gate (opens the units sheet) ── */

@Composable
private fun UnitBanner(stage: String) {
    val c = L3.c
    val bac = stage == "bac"
    val u = pathUnit(stage)
    val secs = D["path"][stage]["sections"].list
    val curSi = maxOf(0, secs.indexOfFirst { s -> s["stations"].list.any { it["state"].str == "CURRENT" } })
    val zc = zoneColor(stage, 0)
    val rt = rtl()
    Row(
        Modifier.fillMaxWidth().padding(top = 24.dp).padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        val sh = r(24.dp)
        Row(
            Modifier.weight(1f).press(scale = .985f, label = EM.t("اختيار الوحدة", "Choose a unit")) { EM.open("units") }
                .elev(1, sh, c).hl(sh, c).clip(sh)
                .drawBehind { drawRect(cssLinear(if (rt) 240f else 120f, size, 0f to mix(zc, .13f, c.surface), .62f to c.surface)) }
                .border(1.dp, mix(zc, .22f, c.line), sh)
                .padding(start = 11.dp, end = 13.dp, top = 13.dp, bottom = 13.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            val ash = r(20.dp)
            Box(
                Modifier.size(68.dp)
                    .dropShadow(ash, Shadow(radius = 16.dp, spread = (-12).dp, offset = DpOffset(0.dp, 8.dp), color = mix(zc, .8f)))
                    .clip(ash).drawBehind { drawRect(farRadial(size, .4f, .3f, 0f to c.surface, 1f to mix(zc, .24f, c.surface))) }
                    .innerShadow(ash, Shadow(radius = 0.dp, spread = 1.dp, color = mix(zc, .2f))),
                contentAlignment = Alignment.Center,
            ) { Ill(unitArt(stage, u.bookId, u.n), 62.dp) }
            Column(Modifier.weight(1f)) {
                Ovl("${EM.t("الوحدة", "Unit")} ${n(u.n)}${if (u.book.has("ar")) " · ${EM.T(u.book)}" else ""}", line = STRUT)
                Tx(u.name, style = ts(14f, 600, 1.35f), maxLines = 1, overflow = TextOverflow.Ellipsis, softWrap = false)
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    HBar(u.p, Modifier.weight(1f), h = 6.dp)
                    // `font: 600 12px Inter` resets the line height to normal (Inter: 1.21)
                    Tx(ltr("${(u.p * 100).roundToInt()}%"), style = ts(12f, 600, 1.21f, L3.f.latin), color = c.ink2)
                }
                FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    UChip(listOf(EM.t("البحث", "Lesson"), n(curSi + 1), EM.t("من", "of"), n(secs.size)), mix(c.surface2, .8f), c.ink2)
                    if (bac && u.w != 0) UChip(listOf(EM.t("وزن تقديري", "est. weight"), n(u.w)), c.accCont, c.onAccCont, "balance")
                }
            }
            Ic("chevD", size = 20.dp, color = c.ink3)
        }
        Box(
            Modifier.press(scale = .92f, label = EM.t("المسار كقائمة", "Path as a list")) { EM.go("path-list") }
                .size(48.dp).elev(1, CircleShape, c).hl(CircleShape, c).clip(CircleShape).background(c.surface).border(1.dp, c.line, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Ic("tasks", size = 24.dp, color = c.ink) }
    }
}

@Composable
private fun UChip(parts: List<String>, bg: Color, fg: Color, icon: String? = null) {
    Row(
        Modifier.height(24.dp).clip(Pill).background(bg).padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Ic(icon, size = 14.dp, color = fg)
        parts.forEach { Tx(it, style = ts(12f, 600, 1f), color = fg, maxLines = 1, softWrap = false) }
    }
}

/* ── BAC: readiness, next step, quick three, path / map / plan ── */

@Composable
private fun HomeBac(ctl: PathCtl) {
    val c = L3.c
    val me = EM.me()
    val s = curStation()
    val tg = stationTarget(s)
    // observable: a tab swaps only the content under the tabs (EM.refresh() rebuilt the whole home, which faded out and back in)
    var view by remember { mutableStateOf((EM.st.extra["homeView"] as? String) ?: "path") }
    val u = pathUnit("bac")
    val rt = rtl()
    // .hm-ready
    val sh = r(24.dp)
    Row(
        Modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh)
            .drawBehind {
                val rr = 90.dp.toPx()
                val cx = if (rt) size.width + 50.dp.toPx() - rr else -50.dp.toPx() + rr
                val cy = -60.dp.toPx() + rr
                drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(listOf(mix(c.pri, .12f), Color.Transparent), Offset(cx, cy), rr), rr, Offset(cx, cy))
            }
            .padding(horizontal = 21.dp, vertical = 17.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        val rd = me["readiness"].int
        Box(
            Modifier.size(112.dp).press(scale = .97f, label = "${EM.t("الجاهزية", "Readiness")} $rd%") { EM.open("readiness-info") }
                .dropShadow(CircleShape, Shadow(radius = 22.dp, spread = (-14).dp, offset = DpOffset(0.dp, 10.dp), color = if (c.dark) Color.Black.copy(alpha = .8f) else Color(16, 20, 30).copy(alpha = .45f)))
                .clip(CircleShape).drawBehind { drawRect(farRadial(size, .38f, .3f, 0f to c.surface, .7f to c.surface2, 1f to c.surface2)) }
                .then(
                    if (c.dark) Modifier.innerShadow(CircleShape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = .06f)))
                    else Modifier.innerShadow(CircleShape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 2.dp), color = Color.White.copy(alpha = .6f)))
                        .innerShadow(CircleShape, Shadow(radius = 6.dp, offset = DpOffset(0.dp, (-3).dp), color = Color.Black.copy(alpha = .06f))),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Ring(rd / 100f, 96.dp, 8.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Tx("$rd", Modifier.alignByBaseline().lineBox(L3.t.sz(26f)), style = ts(26f, 600, 1f, L3.f.display, tnum = true).copy(fontSize = 26.sp))
                        Tx("%", Modifier.alignByBaseline(), style = ts(13f, 600, 1f, L3.f.display).copy(fontSize = 13.sp))
                    }
                    Tx(EM.t("جاهزية", "ready"), Modifier.padding(top = 3.dp), style = ts(12f, 600, 1.55f), color = c.ink2)
                }
            }
        }
        Box(Modifier.weight(1f)) {
            Column(Modifier.fillMaxWidth()) {
                Ovl(EM.t("على الامتحان", "Until the exam"), line = STRUT)
                Row(Modifier.padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Tx(me["examDays"].int.toString(), Modifier.alignByBaseline().lineBox(L3.t.sz(40f)), style = ts(40f, 600, 1f, L3.f.display, tnum = true).copy(letterSpacing = (-.01).em))
                    Tx(EM.t("يومًا", "days"), Modifier.alignByBaseline(), style = ts(13f, 600, 1.55f), color = c.ink2)
                }
                Tx(EM.T(me["examDate"]), Modifier.padding(top = 2.dp), style = ts(12f, 500, 1.55f), color = c.ink3)
                Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Tag("${sgn(me["readinessDelta"].int, "%")} ${EM.t("هذا الأسبوع", "this week")}", "ok", "trendup")
                    IBtn("info", size = 36.dp, iconSize = 18.dp, color = c.ink3, label = EM.t("كيف تُحسب الجاهزية؟", "How is readiness computed?")) { EM.open("readiness-info") }
                }
            }
            Box(Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-4).dp).size(40.dp).graphicsLayer { alpha = .95f }) { Ill("hourglass", 40.dp) }
        }
    }
    // .hm-nb
    val nsh = r(24.dp)
    Box(
        Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp).fillMaxWidth()
            .dropShadow(nsh, Shadow(radius = 34.dp, spread = (-20).dp, offset = DpOffset(0.dp, 18.dp), color = mix(c.pri, .9f)))
            .clip(nsh)
            .drawBehind {
                drawRect(cssLinear(if (rt) 200f else 160f, size, 0f to mix(c.pri, .88f, Color.White), .5f to c.pri, 1f to mix(c.pri, .78f, Color.Black)))
                ellipseGlow(Offset(if (rt) 0f else size.width, 0f), size.width * .6f, size.height * .8f, 0f to Color.White.copy(alpha = .16f), .6f to Color.Transparent)
                starLattice(.09f)
            },
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, top = 20.dp, bottom = 20.dp, end = 112.dp)) {
            Ovl(EM.t("الخطوة التالية", "Next step"), color = mix(c.onPri, .76f))
            Tx(s.title, Modifier.padding(top = 2.dp), style = ts(20f, 600, 1.3f, L3.f.display), color = c.onPri)
            Tx(EM.T(s.sec), Modifier.padding(top = 2.dp), style = L3.t.bodyS, color = mix(c.onPri, .82f))
            FlowRow(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                HeroChip(n(s.min), EM.t("دقائق", "min")) { Ic("clock", size = 16.dp, color = c.onPri) }
                if (s.gain != 0) HeroChip(sgn(s.gain, "%"), EM.t("جاهزية", "readiness")) { Ic("trendup", size = 16.dp, color = c.onPri) }
            }
            Row(Modifier.padding(top = 16.dp)) { PBtn(EM.t("ابدأ", "Start"), h = 56.dp, icon = "play", size = 16f, hero = true) { EM.go(tg.first, tg.second) } }
        }
        Box(Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 12.dp).size(96.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(84.dp).background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color.White.copy(alpha = .3f), Color.Transparent)), CircleShape))
            Shadowed(10.dp, 10.dp, .25f) { Ill(unitArt("bac", u.bookId, u.n), 88.dp) }
        }
    }
    // .hm-q3
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 16.dp).height(androidx.compose.foundation.layout.IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val ex = EM.progress?.exams
        Q3("exams", "exam", ex?.size ?: 2, if (ex == null) EM.t("امتحانان تجريبيان · آخر علامة 141", "2 mock exams · last 141") else EM.t("امتحانات تجريبية", "mock exams") + (ex.lastOrNull()?.score?.let { EM.t(" · آخر علامة $it", " · last $it") } ?: ""))
        Q3("smart-review", "calendar", EM.progress?.due?.size ?: 12, EM.t("مراجعة مستحقة اليوم", "reviews due today"))
        Q3("mistakes", "notebook", EM.progress?.open?.size ?: 3, EM.t("أخطاء لم تُصلح", "unfixed mistakes"))
    }
    SegC(
        listOf(SegItem("path", EM.t("المسار", "Path")), SegItem("map", EM.t("الخريطة", "Map")), SegItem("plan", EM.t("الخطة", "Plan"))), view,
        Modifier.padding(horizontal = 20.dp).padding(top = 24.dp),
    ) { v ->
        EM.st.extra["homeView"] = v; view = v
        if (v == "path") PathMem.landNext = true else ctl.jump = false  // "go to your station" belongs to the path only
    }
    UnitBanner("bac")
    when (view) {
        "path" -> Journey("bac", ctl)
        "map" -> {
            Box(Modifier.padding(horizontal = 20.dp).padding(top = 16.dp)) { PrioCard() }
            Mosaic("bac")
            Box(Modifier.padding(horizontal = 20.dp).padding(top = 16.dp)) {
                Btn(EM.t("خريطة المهارات كاملة", "Full skill map"), kind = "out", block = true, icon = "mosaic") { EM.go("skillmap") }
            }
        }
        "plan" -> PlanMini()
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Q3(go: String, art: String, v: Int, label: String) {
    val c = L3.c
    val sh = r(16.dp)
    Column(
        Modifier.weight(1f).fillMaxSize().press(scale = .97f) { EM.go(go) }.heightIn(min = 112.dp)
            .elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.padding(bottom = 2.dp).size(38.dp), contentAlignment = Alignment.Center) { Ill(art, 38.dp) }
        Tx(n(v), Modifier.lineBox(L3.t.sz(20f)), style = ts(20f, 600, 1f, L3.f.display, tnum = true))
        Tx(label, style = ts(12f, 500, 1.3f), color = c.ink2)
    }
}

/** the week's priority (tint card) */
@Composable
internal fun PrioCard() {
    val c = L3.c
    Card(Modifier.fillMaxWidth(), kind = "tint") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) { Ill("target", 54.dp) }
            Column(Modifier.weight(1f)) {
                Tx(EM.t("أولوية هذا الأسبوع: الاشتقاق", "This week: derivatives"), style = L3.t.label)
                // the derivatives unit (part 1, unit 3): what is left of it
                val left = if (EM.progress == null) 69 else D["curriculum"]["bac"].list.first { it["id"].str == "p1" }["units"].list.first { it["n"].int == 3 }["p"].dbl.let { ((1 - it) * 100).roundToInt() }
                Tx(
                    EM.t("أعلى وزن في الامتحان (18 درجة تقديرية) وما زال $left% منه غير متقن. اللوغاريتم والتكامل بعده لأنهما يعتمدان عليه.", "The heaviest exam weight (≈18) and $left% not yet mastered. Logarithm and integration come after, because they build on it."),
                    Modifier.padding(top = 4.dp), style = L3.t.bodyS, color = c.ink2,
                )
            }
        }
    }
}

@Composable
private fun PlanMini() {
    val c = L3.c
    class It(val ic: String, val ar: String, val en: String, val m: Int, val done: Boolean, val open: () -> Unit = { EM.go("lesson", p("sid" to "b5")) })
    val mine = EM.week()?.firstOrNull { it.today }?.items?.map { x -> It(x.icon, x.title.first, x.title.second, x.min, x.ok) { EM.go(x.go, x.p) } }
    val items = mine ?: listOf(
        It("book", "إزالة عدم التعيين 0/0", "Removing 0/0", 10, false),
        It("refresh", "مراجعة: 12 بطاقة مستحقة", "Review: 12 due cards", 8, false),
        It("wrench", "إصلاح: إشارة المشتق", "Fix: sign of the derivative", 6, true),
    )
    Sec(if (mine == null) EM.t("اليوم · 3 مهام · 24 دقيقة", "Today · 3 tasks · 24 min") else items.sumOf { it.m }.let { EM.t("اليوم · $it دقيقة", "Today · $it min") }, EM.t("الخطة كاملة", "Full plan")) { EM.go("plan") }
    BList {
        items.forEach { x ->
            Li(
                if (x.done) "{c3|${EM.t(x.ar, x.en)}}" else EM.t(x.ar, x.en),
                sub = "${n(x.m)} ${EM.t("دقائق", "min")}", icon = x.ic, tile = if (x.done) "ok" else "",
                titleStyle = if (x.done) L3.t.bodyS.copy(fontWeight = FontWeight.W600, lineHeight = 1.4.em, textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough) else null,
                end = if (x.done) ({ Ic("check", size = 24.dp, color = c.ok) }) else null, chev = !x.done,
                onClick = if (x.done) null else x.open,
            )
        }
    }
    Box(Modifier.padding(horizontal = 20.dp).padding(top = 16.dp)) {
        Card(Modifier.fillMaxWidth(), pad = CardPad) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Tx(EM.t("هذا الأسبوع", "This week"), Modifier.weight(1f), style = L3.t.label)
                Tx(EM.me()["rhythm"].let { EM.t("${it[0].int} من ${it[1].int} أيام", "${it[0].int} of ${it[1].int} days") }, style = L3.t.micro, color = c.ink2)
            }
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val today = D["week"]["today"].int
                D["week"]["days"].list.forEachIndexed { i, d ->
                    val on = EM.progress?.let { it.weekStart + i in it.studyDays } ?: (i < 3)
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val cs = CircleShape
                        Box(
                            Modifier.size(30.dp)
                                .then(if (i == today) Modifier.dropShadow(cs, Shadow(radius = 0.dp, spread = 2.dp, color = c.ink)) else Modifier)
                                .clip(cs)
                                .background(if (on) c.acc else if (i == 6) Color.Transparent else c.surface2)
                                .then(if (on) Modifier.innerShadow(cs, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = Color.Black.copy(alpha = .14f))) else Modifier)
                                .then(if (i == 6) Modifier.dashedCircle(c.line2) else Modifier),
                            contentAlignment = Alignment.Center,
                        ) { if (on) Ic("check", size = 16.dp, color = c.onAcc) }
                        Tx(EM.T(d), style = ts(12f, 600, 1.55f), color = c.ink3)
                    }
                }
            }
        }
    }
}

private fun Modifier.dashedCircle(col: Color): Modifier = drawBehind {
    val w = 1.5.dp.toPx()
    drawCircle(col, size.minDimension / 2 - w / 2, style = androidx.compose.ui.graphics.drawscope.Stroke(w, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(3 * w, 3 * w))))
}
