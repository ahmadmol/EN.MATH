package com.ahmadmol.enmath.l3.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.ScreenDef
import kotlin.test.Test

/** renders a sampler of the UI kit (build/renders/kit__g9.png) */
class KitSmoke {
    @Test fun render() {
        EM.reg(ScreenDef("kit", "me", "الأدوات", nav = true, tab = "me") { _, _ ->
            Page(EM.t("الإعدادات", "Settings"), acts = { IBtn("gear") {} }, foot = { Btn(EM.t("تابع", "Continue"), block = true, icon = "play") {} }) {
                Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Counter("gem", "120"); Counter("streak", "5"); Tag("جديد", "pri", "star"); Tag("صحيح", "ok")
                }
                Sec("المنهج", link = "الكل")
                LiList {
                    Li("الأعداد والكسور", sub = "الوحدة 1 · `55%`", icon = "book")
                    Li("قوى الأعداد", sub = "مقفلة", icon = "lock", tile = "mute", locked = true)
                    Li("المحاكي", icon = "game", tile = "gem", end = { Badge("3") })
                }
                Gap(16.dp)
                Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Tile("COMPLETED"); Tile("CURRENT", progress = .4f); Tile("MASTERED"); Tile("LOCKED")
                }
                Gap(16.dp)
                Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Ring(.66f, 56.dp) { Tx("`2/3`") }; Mg(0); Mg(2); Mg(3); Mg(4); Cmp("cheer", 64.dp); Ill("trophy", 64.dp)
                }
                Gap(16.dp)
                Card(Modifier.padding(horizontal = 20.dp)) { Tx("حلّ المعادلة $2x+3=7$ ثم **تحقّق** {cp b|بسرعة}"); Gap(8.dp); Bar(.55f) }
                Gap(12.dp)
                Banner("info", "تقدّمك محفوظ على هذا الجهاز فقط.", Modifier.padding(horizontal = 20.dp), cls = "hint")
                Gap(12.dp)
                SegC(listOf(SegItem("l", "فاتح"), SegItem("d", "داكن")), "l", Modifier.padding(horizontal = 20.dp)) {}
                Gap(12.dp)
                Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) { Btn("ثانوي", kind = "ton"); Btn("حدود", kind = "out"); Switch(true) {} }
            }
        })
        L3Render.render("kit", "g9"); L3Render.render("kit", "bac", "dark")
    }
}
