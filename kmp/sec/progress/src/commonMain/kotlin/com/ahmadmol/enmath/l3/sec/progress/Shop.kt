package com.ahmadmol.enmath.l3.sec.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.DlgAction
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Colors
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.core.str
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.ChipItem
import com.ahmadmol.enmath.l3.ui.Chips
import com.ahmadmol.enmath.l3.ui.Chars
import com.ahmadmol.enmath.l3.ui.Cmp
import com.ahmadmol.enmath.l3.ui.Counter
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.Overline
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.octPath
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/* ═══════════ gems (SCR-PRG-07) ═══════════ */

@Composable
internal fun GemsScreen() {
    val c = L3.c
    val g = PS.gems
    val earn = listOf(
        Triple("book", EM.t("إنهاء محطة", "Finish a station"), 10), Triple("star", EM.t("إتقان مهارة", "Master a skill"), 20),
        Triple("refresh", EM.t("مراجعة في وقتها", "Review on time"), 5), Triple("tasks", EM.t("مهام اليوم الثلاث", "All three daily quests"), 15),
    )
    val clk = rememberClock(1200)
    Page(EM.t("الجواهر", "Gems")) {
        val sh = r(24.dp)
        Column(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh)
                .background(cssLinear(150f, 0f to c.gemCont, .85f to c.surface)).border(1.dp, c.line, sh).padding(21.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    InlineOverline(EM.t("رصيدك", "Your balance"))
                    Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Ic("gem", size = 34.dp, color = c.gem)
                        BasicText("${countUp(g, id = "wallet")}", Modifier.lineBox(L3.t.sz(48f)), style = L3.t.display.copy(fontSize = L3.t.sz(48f), lineHeight = 1.em, fontFeatureSettings = "tnum", color = c.ink))
                    }
                }
                // .pile: margin-block -10px -14px; margin-inline-end -8px
                Box(Modifier.layoutMargin(-10f, -14f, -8f)) { Ill("gems", 112.dp) }
            }
            Row(Modifier.padding(top = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                val day = EM.progress?.gemsToday ?: 30
                val week = EM.progress?.gemsWeek ?: 85
                val dayLeft = minOf(40 - day, 120 - week)
                val weekLeft = 120 - week
                Cap(Modifier.weight(1f), EM.t("اليوم", "Today"), "$day/40", day / 40f, EM.t("يمكن كسب $dayLeft أخرى اليوم", "$dayLeft more can be earned today"), clk)
                Cap(Modifier.weight(1f), EM.t("هذا الأسبوع", "This week"), "$week/120", week / 120f, EM.t("و$weekLeft أخرى هذا الأسبوع", "$weekLeft more this week"), clk)
            }
            val dash = mix(c.gem, .30f, c.line)
            Row(
                Modifier.padding(top = 16.dp).fillMaxWidth().drawBehind {
                    drawLine(dash, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())))
                }.padding(top = 13.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top,
            ) {
                Ic("info", Modifier.padding(top = 1.dp), size = 16.dp, color = c.gem)
                Tx(EM.t("الحد 40 جوهرة في اليوم و120 في الأسبوع، حتى لا تصبح الجواهر هدفًا بحد ذاتها.", "Capped at 40 a day and 120 a week, so gems never become the goal."), Modifier.weight(1f), style = L3.t.micro.copy(lineHeight = 1.5.em), color = c.ink2)
            }
        }
        Banner("info", EM.t("الجواهر للتزيين فقط: إطارات الصورة وخلفيات الغرفة ومظاهر المسار والشارات. لا تشتري تلميحات ولا محتوى، ولا تُشترى بالمال.", "Gems are cosmetic only: picture frames, room backgrounds, path looks and badges. They never buy hints or content, and are never sold for money."), Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp), cls = "hint")
        Btn(EM.t("افتح المتجر", "Open the shop"), Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp), block = true, icon = "bag") { EM.go("shop") }
        val moves = EM.progress?.let(::earned) ?: D["ledger"].list
        if (moves.isNotEmpty()) Sec(EM.t("آخر الحركات", "Recent activity"))
        if (moves.isNotEmpty()) PList {
            moves.forEach { x ->
                val v = x["v"].int
                Li(T(x), sub = T(x["when"]), icon = if (v > 0) "plus" else "bag", tile = if (v > 0) "gem" else "mute", sm = true, chev = false, end = {
                    Tx(sg(v), style = L3.t.num(15f, 700), color = if (v > 0) c.gem else c.ink2)
                })
            }
        }
        Sec(EM.t("كيف تكسبها", "How to earn"))
        PList {
            earn.forEach { (i, s, v) -> Li(s, icon = i, sm = true, chev = false, end = { Tx(sg(v), style = L3.t.num(13f, 400), color = c.gem) }) }
        }
    }
}

/** the last gems the student earned and spent, newest first */
private fun earned(pr: com.ahmadmol.enmath.l3.core.Progress): List<J> = pr.sessions.filter { it.gems != 0 }.takeLast(6).reversed().map { s ->
    val st = D["path"][EM.st.stage]["sections"].list.flatMap { it["stations"].list }.firstOrNull { it["id"].str == s.sid }
    val name = if (s.kind == "buy") byId(s.item).let { (it?.ar ?: "المتجر") to (it?.en ?: "Shop") } else if (st != null) st["ar"].str to st["en"].str else when (s.kind) {
        "quiz" -> "اختبار قصير" to "Quiz"; "unit" -> "اختبار الوحدة" to "Unit test"; "testout" -> "اختبار التخطي" to "Test out"
        "quests" -> "مهام اليوم" to "Daily quests"; "review" -> "مراجعة ذكية" to "Smart review"; "game" -> "لعبة" to "Game"; "hunt" -> "صيّاد الأخطاء" to "Error hunter"; else -> "محطة" to "Station"
    }
    val ago = com.ahmadmol.enmath.l3.core.ago(pr.today - s.day)
    J.of(mapOf("ar" to name.first, "en" to name.second, "v" to s.gems, "when" to ago))
}

/** one cap of the wallet: label and count, the gem bar (grows in), a note */
@Composable
private fun Cap(m: Modifier, label: String, v: String, pct: Float, note: String, clk: androidx.compose.runtime.State<Float>) {
    val c = L3.c
    Column(m) {
        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Tx(label, style = L3.t.micro.copy(fontWeight = FontWeight.W600, lineHeight = 1.55.em, letterSpacing = 0.em), color = c.ink2)
            Tx(v, style = L3.t.num(12f, 600, 1.55f), color = c.ink2)
        }
        val g0 = mix(c.gem, .7f, Color.White)
        PBar(pct, h = 10.dp, brush = { x0, x1 -> Brush.horizontalGradient(listOf(g0, c.gem), startX = x0, endX = x1) }, clock = clk, delay = 200, dur = 1000)
        Tx(note, Modifier.padding(top = 6.dp), style = L3.t.micro.copy(lineHeight = 1.35.em, fontWeight = FontWeight.W400), color = c.ink3)
    }
}

/** an .overline span inside a block: it sits in a line box of the block's own font (16 px × 1.55), on its baseline */
@Composable
internal fun InlineOverline(s: String) = Overline(s, Modifier.inlineBox())

/** negative margins (CSS margin-block / margin-inline-end) through layout */
private fun Modifier.layoutMargin(top: Float, bottom: Float, end: Float): Modifier = this.then(
    Modifier.layout { m, cons ->
        val pl = m.measure(cons)
        val w = (pl.width + end.dp.roundToPx()).coerceAtLeast(0)
        val h = (pl.height + (top + bottom).dp.roundToPx()).coerceAtLeast(0)
        layout(w, h) { pl.placeRelative(0, top.dp.roundToPx()) }
    },
)

/* ═══════════ shop (SCR-PRG-08): cosmetics for the human characters ═══════════ */

internal class Item(val id: String, val cat: String, val ar: String, val en: String, val price: Int, val ill: String? = null, val icon: String? = null, val sw: List<Color> = emptyList()) {
    val name get() = EM.t(ar, en)
}

private val LOOKS = listOf(
    Item("fr-none", "frame", "إطار بسيط", "Simple frame", 0),
    Item("fr-jade", "frame", "حلقة اليشم", "Jade ring", 50),
    Item("fr-sky", "frame", "نقاط السماء", "Sky dots", 50),
    Item("fr-octa", "frame", "النجمة الثمانية", "Eight-point star", 90),
    Item("fr-gold", "frame", "إكليل ذهبي", "Gold laurel", 120),
    Item("rm-plain", "room", "الاستوديو", "Studio", 0),
    Item("rm-dawn", "room", "فجر الزعفران", "Saffron dawn", 80),
    Item("rm-board", "room", "سبورة الصف", "Classroom board", 80),
    Item("rm-library", "room", "المكتبة", "Library", 100),
    Item("rm-garden", "room", "حديقة الزيتون", "Olive garden", 100),
    Item("rm-night", "room", "ليلة النجوم", "Starry night", 120),
    Item("pin", "badge", "شارة النجمة", "Star pin", 40, ill = "star", icon = "star"),
    Item("bd-bulb", "badge", "فكرة لامعة", "Bright idea", 60, ill = "lightbulb", icon = "bulb"),
    Item("bd-geo", "badge", "طقم الهندسة", "Geometry set", 70, ill = "geoset", icon = "compass"),
    Item("bd-rocket", "badge", "الصاروخ", "Rocket", 80, ill = "rocket", icon = "trendup"),
    Item("bd-crown", "badge", "التاج", "Crown", 120, ill = "crown", icon = "crown"),
)

private fun shopItems(): List<Item> = LOOKS + D["shop"].list.filter { it["cat"].str == "theme" || it["cat"].str == "util" }.map {
    Item(it["id"].str, it["cat"].str, it["ar"].str, it["en"].str, it["price"].int, sw = if (it.has("sw")) it["sw"].list.map { s -> hex(s.str) } else emptyList())
}

private fun cats(): List<Pair<String, String>> = listOf(
    "frame" to EM.t("الإطارات", "Frames"), "room" to EM.t("الغرفة", "Room"), "theme" to EM.t("المسار", "Path"), "badge" to EM.t("الشارات", "Badges"),
) + if (EM.isBac) emptyList() else listOf("util" to EM.t("أدوات", "Utility"))

internal fun byId(id: String?): Item? = shopItems().firstOrNull { it.id == id }
private fun owned(it: Item) = it.price == 0 || it.id in PS.owned()
private fun equipped(it: Item): Boolean {
    val l = PS.look()
    return when (it.cat) { "frame" -> l.frame == it.id; "room" -> l.room == it.id; "badge" -> l.badge == it.id; "theme" -> PS.pathTheme() == it.id; else -> false }
}

@Composable
internal fun ShopScreen(p: P) {
    val c = L3.c
    // the prototype rewrites cur.p.cat; the category is kept per stack entry
    val entry = EM.stack.lastOrNull { it.id == "shop" && it.p === p }
    val ck = "shop.cat.${entry?.key ?: 0}"
    val want = EM.st.extra[ck] as? String ?: p.str("cat")
    val cat = if (cats().any { it.first == want }) want else "frame"
    val g = PS.gems
    val l = PS.look()
    val ch = Chars.all[EM.st.avatar[EM.st.stage]]
    val items = shopItems().filter { it.cat == cat }
    val stag = rememberClock(600, cat)
    Page(EM.t("المتجر", "Shop"), acts = { Counter("gem", "$g", label = EM.t("الجواهر", "Gems")) { EM.go("gems") } }) {
        val sh = r(24.dp)
        Row(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh)
                .background(cssLinear(150f, 0f to c.priSoft, .8f to c.surface)).border(1.dp, c.line, sh).padding(17.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Portrait(l, 92.dp)
            Column(Modifier.weight(1f)) {
                InlineOverline(EM.t("شخصيتك", "Your character"))
                Tx(if (EM.st.lang == "ar") ch?.ar ?: "" else ch?.en ?: "", style = L3.t.h2)
                Tx(EM.t("كل ما هنا للتزيين فقط.", "Everything here is cosmetic."), Modifier.padding(top = 4.dp), style = L3.t.micro, color = c.ink2)
                FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Tag(byId(l.frame)?.name ?: "", "line")
                    Tag(byId(l.room)?.name ?: "", "line")
                }
            }
        }
        Chips(cats().map { ChipItem(it.first, it.second) }, cat, Modifier.padding(top = 16.dp)) { EM.st.extra[ck] = it }
        Column(Modifier.padding(top = 12.dp).padding(horizontal = 20.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items.chunked(2).forEachIndexed { ri, row ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEachIndexed { ci, it -> ShopItem(it, Modifier.weight(1f).fillMaxHeight().fadeUp(stag, staggerDelay(ri * 2 + ci))) }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Tx(EM.t("لا يمكن شراء الجواهر بالمال. تُكسب بالتعلم فقط.", "Gems cannot be bought with money. They are earned by learning only."), Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp), style = L3.t.micro, color = c.ink3)
    }
}

@Composable
private fun ShopItem(it: Item, modifier: Modifier) {
    val c = L3.c
    val o = owned(it); val e = equipped(it); val shield = it.cat == "util"
    val sh = r(24.dp)
    Column(
        modifier.press(scale = .97f) { act(it) }.elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface)
            .border(if (e) 2.dp else 1.dp, if (e) c.pri else c.line, sh).padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(104.dp)) {
            Preview(it, Modifier.matchParentSize())
            if (!shield && (e || !o)) {
                Box(
                    Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 8.dp).size(24.dp).elev(1, CircleShape, c).clip(CircleShape)
                        .background(if (e) c.pri else mix(c.surface, .88f)),
                    contentAlignment = Alignment.Center,
                ) { Ic(if (e) "check" else "lock", size = 13.dp, color = if (e) c.onPri else c.ink2) }
            }
        }
        Tx(it.name, style = L3.t.labelS.copy(fontWeight = FontWeight.W600, lineHeight = 1.55.em))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            when {
                // n(shields) + "/3" are two items of the .state column: the count above "/3"
                shield -> { Price(it.price); StateTx("/3", null, c.ink3, num = "${PS.shields()}") }
                e -> StateTx(EM.t("مستخدم", "In use"), "check", c.pri)
                o -> StateTx(EM.t("مملوك", "Owned"), null, c.ink3)
                else -> Price(it.price)
            }
        }
    }
}

/** .price: a gem pill (padding 3 9 3 7, physical) */
@Composable
private fun Price(v: Int) {
    val c = L3.c
    Row(
        Modifier.clip(CircleShape).background(c.gemCont).absolutePadding(left = 7.dp, right = 9.dp, top = 3.dp, bottom = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ic("gem", size = 16.dp, color = c.gem)
        Tx("$v", style = L3.t.num(13f, 600, 1.21f), color = c.gem)
    }
}

/** .state: micro 600; a column (the app's .state rule), icon above the text */
@Composable
private fun StateTx(s: String, icon: String?, col: Color, num: String? = null) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        if (icon != null) Ic(icon, size = 16.dp, color = col)
        if (num != null) Tx(num, style = L3.t.num(12f, 600, 1.55f), color = col)
        Tx(s, style = L3.t.micro.copy(fontWeight = FontWeight.W600, lineHeight = 1.55.em), color = col)
    }
}

/** the shop's tap: equip what is owned; buy (dialog) what is not; shields stack to 3 */
private fun act(it: Item) {
    fun equip() {
        val l = PS.look()
        when (it.cat) {
            "frame" -> PS.setLook(PS.Look(it.id, l.room, l.badge))
            "room" -> PS.setLook(PS.Look(l.frame, it.id, l.badge))
            "theme" -> PS.setPathTheme(it.id)
            "badge" -> PS.setLook(PS.Look(l.frame, l.room, if (l.badge == it.id) null else it.id))
        }
    }
    fun lack() = EM.dialog(
        EM.t("الجواهر لا تكفي بعد", "Not enough gems yet"),
        EM.t("تحتاج ${it.price - PS.gems} جوهرة أخرى. محطتان أو مراجعتان تكفيان.", "You need ${it.price - PS.gems} more. Two stations or reviews will do."),
        icon = "gem", tone = "gem", actions = listOf(DlgAction(EM.t("حسنًا", "OK"), "pri")),
    )
    if (it.cat == "util") {
        if (PS.shields() >= 3) { EM.toast(EM.t("لديك 3 دروع، وهو الحد.", "You have 3 shields, the maximum."), "info"); return }
        if (PS.gems < it.price) { lack(); return }
        EM.dialog(
            EM.t("اشترِ درع السلسلة؟", "Buy a streak shield?"), EM.t("${it.price} جوهرة. يحمي يومًا تفوته تلقائيًا.", "${it.price} gems. It protects one missed day automatically."), icon = "shield",
            actions = listOf(DlgAction(EM.t("ليس الآن", "Not now")), DlgAction(EM.t("اشترِ", "Buy"), "pri", act = {
                PS.buyShield(it.price); EM.toast(EM.t("أُضيف درع", "Shield added"), "check")
            })),
        )
        return
    }
    if (owned(it)) {
        val off = it.cat == "badge" && equipped(it)
        equip(); EM.toast(if (off) EM.t("نُزع", "Removed") else EM.t("يُستخدم الآن", "Now in use"), "check"); return
    }
    if (PS.gems < it.price) { lack(); return }
    val left = PS.gems - it.price
    EM.dialog(
        EM.t("اشترِ «${it.name}»؟", "Buy \"${it.name}\"?"), icon = "gem", tone = "gem",
        actions = listOf(DlgAction(EM.t("ليس الآن", "Not now")), DlgAction(EM.t("اشترِ واستخدم", "Buy & use"), "pri", act = {
            EM.buy(it.id, it.price); PS.own(it.id); equip(); EM.toast(EM.t("أصبح لك", "It is yours"), "check")
        })),
        extra = {
            Column(Modifier.fillMaxWidth()) {
                Box(Modifier.padding(top = 8.dp, bottom = 4.dp).fillMaxWidth().height(112.dp)) { Preview(it, Modifier.matchParentSize()) }
                Tx(EM.t("${it.price} جوهرة · يبقى $left", "${it.price} gems · $left left"), Modifier.padding(top = 8.dp), style = L3.t.bodyS, color = L3.c.ink2)
            }
        },
    )
}

/** the .pv of a shop item: the frame on a small portrait, the room behind the character, the badge, the path look, the shield */
@Composable
internal fun Preview(it: Item, modifier: Modifier) {
    val c = L3.c
    Box(modifier.clip(r(16.dp)).background(c.surface2), contentAlignment = Alignment.Center) {
        when (it.cat) {
            "frame" -> Portrait(PS.Look(it.id, PS.look().room, null), 70.dp, "idle", noPin = true, inShop = true)
            "room" -> {
                Room(it.id, Modifier.matchParentSize())
                Box(Modifier.align(Alignment.BottomCenter).offset(y = 4.dp)) { Cmp("idle", 76.dp, "bust", force = true) }
            }
            "badge" -> Box(Modifier.size(74.dp).drawBehind { radialBox(0f, 0f, size.width, size.height, 0f to c.goldCont, 1f to c.goldCont.clear) }, contentAlignment = Alignment.Center) {
                Ill(it.ill ?: "star", 60.dp)
            }
            "theme" -> PathPreview(it.sw, Modifier.matchParentSize())
            else -> Ill("shield", 72.dp)
        }
    }
}

private val OCT = octPath()
private val PATH_D = PathParser().parsePathString("M30 80 C 30 55, 110 60, 110 40 S 50 20, 60 6").toPath()

/** .pr-path-pv: the path look on its paper (viewBox 140 × 92, meet) */
@Composable
private fun PathPreview(sw: List<Color>, modifier: Modifier) {
    val bg = sw.getOrElse(0) { L3.c.surface2 }; val fg = sw.getOrElse(1) { L3.c.pri }
    Canvas(modifier.background(bg)) {
        val k = minOf(size.width / 140f, size.height / 92f)
        val ox = (size.width - 140f * k) / 2; val oy = (size.height - 92f * k) / 2
        withTransform({ translate(ox, oy); scale(k, k, Offset.Zero) }) {
            drawPath(PATH_D, fg, alpha = .6f, style = Stroke(3f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 7f))))
            listOf(30f to 78f, 108f to 42f, 60f to 10f).forEachIndexed { i, (x, y) ->
                withTransform({ translate(x - 11f, y - 11f); scale(.22f, .22f, Offset.Zero) }) {
                    if (i == 1) drawPath(OCT, fg)
                    drawPath(OCT, fg, style = Stroke(7f))
                }
            }
        }
    }
}

/* ── the portrait: room, character, frame, badge ── */

/**
 * portrait(look, size, mood, {noPin}) of progress.js: the character's bust in a round room, the frame drawn 118 % around it,
 * the badge pinned at the lower inline-end. [inShop]: the shop's .pv .who rule (a box half the width, moved by −50 %).
 */
@Composable
internal fun Portrait(l: PS.Look, size: Dp, mood: String = "welcome", noPin: Boolean = false, inShop: Boolean = false) {
    val rtl = rtl()
    val s = size.value
    Box(Modifier.size(size), contentAlignment = AbsoluteAlignment.TopLeft) {
        Box(Modifier.matchParentSize().clip(CircleShape).background(L3.c.surface2), contentAlignment = AbsoluteAlignment.TopLeft) {
            Room(l.room, Modifier.matchParentSize())
            val cs = (s * .94f).roundToInt().toFloat()
            val x = if (inShop) (if (rtl) s * .75f - cs else s * .25f) else (s - cs) / 2
            val bottom = if (inShop) s + 4f else s * 1.06f
            Box(Modifier.absoluteOffset(x.dp, (bottom - cs).dp).requiredSize(cs.dp)) { Cmp(mood, cs.dp, "bust", force = true) }
        }
        Frame(l.frame, Modifier.matchParentSize())
        val b = l.badge?.let { byId(it) }
        if (b != null && !noPin) {
            val ps = (s * .36f).roundToInt().toFloat()
            val px = if (rtl) -s * .06f else s * 1.06f - ps
            val py = s * 1.04f - ps
            Box(Modifier.absoluteOffset(px.dp, py.dp).size(ps.dp)) {
                // filter: drop-shadow(0 3px 4px rgb(0 0 0 / .2))
                Box(Modifier.absoluteOffset(0.dp, 3.dp).blur(2.dp).filtered(SHADOW_CM)) { Ill(b.ill ?: "star", ps.dp) }
                Ill(b.ill ?: "star", ps.dp)
            }
        }
    }
}

private val SHADOW_CM = ColorMatrix(floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, .2f, 0f))

/** the clay palette of the art (EMA.P): light, base, shade, deep */
private object Pal {
    private fun p(vararg s: String) = s.map { hex(it) }
    val jade = p("#6FDCC0", "#17A889", "#0C7360", "#085244")
    val mint = p("#C9F3E7", "#8EDDC8", "#56B79E", "#2F8A73")
    val saffron = p("#FFE19A", "#F6AE2D", "#C9790C", "#94560A")
    val coral = p("#FFB5A3", "#F47657", "#C24A31", "#8E3120")
    val rose = p("#FFC1D8", "#EE7FAF", "#BF4C80", "#8A2F5A")
    val indigo = p("#A9B4FF", "#5A69E0", "#3640A6", "#232B75")
    val plum = p("#C7A3D6", "#8A5DA0", "#613D74", "#41274F")
    val navy = p("#6377A3", "#33456F", "#1F2C4C", "#141D33")
    val sky = p("#B5E2FF", "#5BB4F0", "#2E7FC0", "#1D5A8C")
    val brass = p("#FFEBB0", "#E4BA55", "#AE8227", "#7A5A17")
    val camel = p("#F1D6A6", "#CFA466", "#9E7640", "#6E5029")
    val cream = p("#FFFFFF", "#F6EFE0", "#DCCDAE", "#B8A682")
    val green = p("#A8EBB0", "#3DBB5E", "#24863F", "#165A29")
    val byName = mapOf("jade" to jade, "mint" to mint, "saffron" to saffron, "coral" to coral, "rose" to rose, "indigo" to indigo, "plum" to plum, "navy" to navy, "sky" to sky, "brass" to brass, "camel" to camel, "cream" to cream, "green" to green)
}

private fun path(d: String) = PathParser().parsePathString(d).toPath()
private val DAWN1 = path("M0 86Q40 62 84 82T160 74V120H0Z")
private val DAWN2 = path("M0 98Q52 80 104 96T160 92V120H0Z")
private val CHALK1 = path("M36 34q4-6 8 0t8 0M58 30v8M54 34h8M68 31h8M68 35h8M82 34q3-5 7 0")
private val CHALK2 = path("M38 52l12-10 14 12")
private val CHALK3 = path("M110 34v20M100 44h20")
private val HILL = path("M0 84Q50 66 100 80T160 76V120H0Z")
private val JADE_ARC = path("M14 28A44 44 0 0 1 40 8")

/** room(id): a 160 × 120 clay scene behind the character (preserveAspectRatio slice) */
@Composable
internal fun Room(id: String, modifier: Modifier) {
    val c = L3.c
    Canvas(modifier) {
        val k = maxOf(size.width / 160f, size.height / 120f)
        val ox = (size.width - 160f * k) / 2; val oy = (size.height - 120f * k) / 2
        withTransform({ translate(ox, oy); scale(k, k, Offset.Zero) }) { drawRoom(id, c) }
    }
}

private fun DrawScope.floor(col: Color) = drawOval(col, Offset(80f - 110f, 132f - 38f), Size(220f, 76f))

private fun DrawScope.drawRoom(id: String, c: L3Colors) {
    val P = Pal
    val full = Size(160f, 120f)
    when (id) {
        "rm-dawn" -> {
            drawRect(Brush.verticalGradient(0f to P.saffron[0], .7f to P.coral[0], startY = 0f, endY = 120f), size = full)
            drawCircle(P.saffron[1], 18f, Offset(118f, 44f))
            drawCircle(P.saffron[0], 26f, Offset(118f, 44f), alpha = .45f)
            drawPath(DAWN1, P.coral[1], alpha = .55f)
            drawPath(DAWN2, P.coral[2], alpha = .6f)
            floor(P.camel[1])
        }
        "rm-night" -> {
            drawRect(Brush.verticalGradient(listOf(P.navy[3], P.indigo[2]), startY = 0f, endY = 120f), size = full)
            listOf(floatArrayOf(20f, 18f, 1.4f), floatArrayOf(44f, 34f, 1f), floatArrayOf(70f, 14f, 1.2f), floatArrayOf(100f, 28f, .9f), floatArrayOf(138f, 16f, 1.4f), floatArrayOf(30f, 52f, .8f), floatArrayOf(124f, 54f, 1f), floatArrayOf(150f, 40f, .8f), floatArrayOf(86f, 44f, .7f))
                .forEach { (x, y, rr) -> drawCircle(Color.White, rr, Offset(x, y), alpha = .85f) }
            drawCircle(P.brass[0], 12f, Offset(122f, 30f))
            drawCircle(P.navy[3], 11f, Offset(128f, 26f), alpha = .95f)
            floor(P.navy[1])
        }
        "rm-board" -> {
            drawRect(P.camel[0], size = full)
            drawRoundRect(P.camel[2], Offset(22f, 14f), Size(116f, 62f), CornerRadius(5f))
            drawRoundRect(hex("#24493F"), Offset(26f, 18f), Size(108f, 54f), CornerRadius(3f))
            val chalk = hex("#EAF2EE")
            val st = Stroke(1.6f, cap = StrokeCap.Round)
            drawPath(CHALK1, chalk, alpha = .8f, style = st)
            drawPath(CHALK2, chalk, alpha = .8f, style = st)
            drawCircle(chalk, 10f, Offset(110f, 44f), alpha = .8f, style = st)
            drawPath(CHALK3, chalk, alpha = .8f, style = st)
            drawRoundRect(P.camel[3], Offset(40f, 72f), Size(80f, 4f), CornerRadius(2f))
            floor(P.camel[1])
        }
        "rm-library" -> {
            drawRect(P.cream[1], size = full)
            val books = listOf(Triple("indigo", 10f, 24f), Triple("jade", 18f, 20f), Triple("coral", 25f, 26f), Triple("saffron", 33f, 22f), Triple("plum", 40f, 25f), Triple("sky", 104f, 23f), Triple("rose", 112f, 26f), Triple("navy", 120f, 21f), Triple("mint", 127f, 24f), Triple("brass", 135f, 22f))
            for (y in listOf(18f, 52f)) {
                drawRoundRect(P.camel[2], Offset(10f, y + 28f), Size(140f, 4f), CornerRadius(2f))
                books.forEach { (m, x, h) -> drawRoundRect(P.byName.getValue(m)[1], Offset(x + if (y == 52f) 4f else 0f, y + 28f - h), Size(6.5f, h), CornerRadius(1.5f)) }
            }
            floor(P.camel[1])
        }
        "rm-garden" -> {
            drawRect(Brush.verticalGradient(listOf(P.sky[0], P.mint[0]), startY = 0f, endY = 120f), size = full)
            drawPath(HILL, P.green[0])
            drawRoundRect(P.camel[3], Offset(128f, 50f), Size(5f, 36f), CornerRadius(2f))
            drawCircle(P.green[2], 15f, Offset(130f, 44f))
            drawCircle(P.green[1], 10f, Offset(121f, 50f))
            drawCircle(P.green[1], 10f, Offset(140f, 50f))
            listOf(124f to 42f, 136f to 46f, 130f to 54f).forEach { (x, y) -> drawOval(P.plum[2], Offset(x - 2f, y - 1.4f), Size(4f, 2.8f)) }
            drawRoundRect(P.camel[3], Offset(22f, 58f), Size(4f, 26f), CornerRadius(2f))
            drawCircle(P.green[2], 10f, Offset(24f, 54f))
            floor(P.green[1])
        }
        else -> {
            drawRect(c.surface2, size = full)
            drawCircle(mix(c.pri, .12f), 56f, Offset(80f, 60f))
            floor(mix(c.pri, .18f, c.surface))
        }
    }
}

/** frame(id): drawn in the portrait's 0..100 space, reaching 9 % beyond it */
@Composable
internal fun Frame(id: String, modifier: Modifier) {
    val c = L3.c
    Canvas(modifier) {
        val k = size.width / 100f
        withTransform({ scale(k, k, Offset.Zero) }) { drawFrame(id, c) }
    }
}

/** the ad-* gradients of the art: light → base → shade along (.1, 0) → (.9, 1) of the shape's box */
private fun ad(p: List<Color>, l: Float, t: Float, w: Float, h: Float) =
    Brush.linearGradient(0f to p[0], .5f to p[1], 1f to p[2], start = Offset(l + .1f * w, t), end = Offset(l + .9f * w, t + h))

private fun DrawScope.drawFrame(id: String, c: L3Colors) {
    val P = Pal
    val ctr = Offset(50f, 50f)
    when (id) {
        "fr-jade" -> {
            drawCircle(P.jade[2], 50f, ctr, style = Stroke(7f))
            drawCircle(ad(P.jade, 0f, 0f, 100f, 100f), 50f, ctr, style = Stroke(6f))
            drawPath(JADE_ARC, Color.White, alpha = .6f, style = Stroke(2f, cap = StrokeCap.Round))
        }
        "fr-sky" -> {
            drawCircle(P.sky[1], 50f, ctr, alpha = .5f, style = Stroke(3f))
            var d = 0f
            val circ = (2 * PI * 50).toFloat()
            while (d < circ - 1f) {
                val a = d / 50f
                drawCircle(P.sky[2], 3f, Offset(50f + 50f * cos(a), 50f + 50f * sin(a)))
                d += 10.47f
            }
        }
        "fr-octa" -> {
            val st = Stroke(4f, join = StrokeJoin.Round)
            drawRoundRect(P.indigo[2], Offset(6f, 6f), Size(88f, 88f), CornerRadius(8f), style = st)
            rotate(45f, ctr) { drawRoundRect(P.indigo[1], Offset(6f, 6f), Size(88f, 88f), CornerRadius(8f), style = st) }
            drawCircle(P.indigo[0], 50f, ctr, style = Stroke(2.5f))
        }
        "fr-gold" -> {
            drawCircle(P.brass[2], 50f, ctr, style = Stroke(6f))
            drawCircle(ad(P.brass, 0f, 0f, 100f, 100f), 50f, ctr, style = Stroke(5f))
            fun leaf(a: Double, side: Int) {
                val x = (50 + 52 * cos(a)).toFloat(); val y = (50 + 52 * sin(a)).toFloat()
                val deg = (a * 180 / PI + 90 * side + 30 * side).roundToInt().toFloat()
                rotate(deg, Offset(x, y)) {
                    drawOval(P.brass[1], Offset(x - 6f, y - 2.6f), Size(12f, 5.2f))
                    drawOval(P.brass[2], Offset(x - 6f, y - 2.6f), Size(12f, 5.2f), style = Stroke(.6f))
                }
            }
            for (k in 0 until 6) { leaf(PI * (.62 + k * .1), 1); leaf(PI * (.38 - k * .1), -1) }
            drawCircle(P.brass[1], 4f, Offset(50f, 104f))
            drawCircle(P.brass[2], 4f, Offset(50f, 104f), style = Stroke(.8f))
        }
        else -> drawCircle(c.line2, 50f, ctr, style = Stroke(2.5f))
    }
}
