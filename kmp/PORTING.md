# Porting the Level 03 prototype to Compose Multiplatform

Goal: each screen of `UI_UX_DESIGNER/level_03_professional_redesign/js/screens/*.js` is rebuilt natively, and it must look and behave like the site. The site is the reference: the `app.html` screens and their simulation (fake data, flows, timers, demo states). Port everything in a screen: content, layout, every state in `states`, every action and navigation, and the motion.

## Project
- `kmp/` is a separate Gradle build. Kotlin 2.5, Compose Multiplatform 1.13, AGP 9.4. The targets are Android and `desktop` (JVM), used only for renders.
- Modules:
  - `:core`: runtime, theme, kit and art. **Do not edit it.** If something is missing, write a private helper in your own module.
  - `:math`: TeX, plot, sign table, number line, keypad and math field.
  - `:ex`: the 18 question types (`QT`) and `Items`.
  - `:sec:<name>`: one module per screen file.
  - `:shared`: the app (`L3App`), which is the aggregator.
- Touch only your own module. Never touch the legacy `app/`.
- Package: `com.ahmadmol.enmath.l3.sec.<name>`. Entry point: `fun register<Name>()` registers every screen of that JS file, in the same order.

## Build and visual QA (machine has little RAM; builds are serialized)
```
cd /d/ENMATH/EN.MATH/kmp && export JAVA_HOME="$(cygpath -w ~/.jdks/jbr-21.0.11)"
until mkdir /d/ENMATH/.l3build.lock 2>/dev/null; do sleep 15; done
./gradlew.bat :sec:home:compileKotlinDesktop --offline -q        # compile your module
./gradlew.bat :sec:home:desktopTest --offline -q -Pl3only=home,station   # render (ids optional)
rmdir /d/ENMATH/.l3build.lock                                    # ALWAYS release, also after failures
python tools/compare.py home__                                   # → build/cmp/<id>__<stage>.png (left site, right app)
```
- Always hold the lock around gradlew, and release it.
- Never use `--stop`. Never kill java or gradle processes. Never build an APK (`assemble*`). Never use a phone or emulator.
- Fix compile errors before rendering. Rendering covers every screen of your section in both stages (`-Pl3dark=1` also renders dark). Output goes to `kmp/build/renders/<id>__<stage>.png`.
- Reference screenshots of the site are at `kmp/build/ref/<id>__<stage>.png` (393×852 @2x, light, Arabic, static).
  - To capture a state or a dark one: `python tools/capture.py <id>`. Or use headless Edge as in `tools/capture.py`, with `&state=` / `&theme=dark` in the URL.
- Compare every screen once, fix what differs, and compare again only where you changed something. Do not loop.

## Mapping JS → Kotlin (see core/…/ui/Kit.kt, Text.kt, Art.kt, core/EM.kt)
| JS | Kotlin |
|---|---|
| `EM.reg({id, sec, ar, en, stages, states, nav, tab, modal, overlay, base, alt, dark, cls, render, mount, acts})` | `EM.reg(ScreenDef(id, sec, ar, en, stages, states, nav, tab, modal, overlay, base, alt, dark = { … }, cls) { p, c -> … })` |
| `c.state`, `c.bac`, `p.x` | `c.state`, `c.bac`, `p.str("x")` / `p.int("x")` |
| `EM.t(ar,en)`, `EM.T(o)`, `EM.by(g9,bac)`, `EM.me()`, `EM.isBac()` | same names on `EM` (`EM.T(J)`, `EM.me(): J`) |
| `EM.data.x.y` | `D["x"]["y"]` (a `J` tree: `.str .int .dbl .bool .list .keys .entries`, `EM.T(j)` for `{ar,en}`) |
| `EM.st.*` | `EM.st.*` (state-backed; Compose recomposes). Screen-local values the JS keeps on `EM.st` → `EM.st.extra[...]` |
| `EM.go(id,p)`, `EM.back()`, `EM.tab(k)`, `EM.reset(id)`, `EM.open(id,p)`, `EM.closeTop()` | same |
| `EM.sheet(html)`, `EM.dialog({...})`, `EM.toast(msg,{icon,action})`, `EM.acts.soon`, `ui.confetti()`, `EM.buzz` | `EM.sheet { … }`, `EM.dialog(title, body, icon, tone, actions = listOf(DlgAction(...)))`, `EM.toast(...)`, `EM.soon()`, `EM.confetti()`, `EM.buzz()` |
| `ui.page({title, back, close, acts, large, sub, foot, footSep})` | `Page(title, back, close, onBack, acts = { IBtn(…) }, large, sub, foot = { … }, footSep) { body }` |
| own layouts (no ui.page) | `Column(Modifier.fillMaxSize()) { TopBar(…) / ScrBody(top = true) { … } / Foot { … } }` |
| `ui.btn ibtn backBtn sec li list ring bar seg chips sw counter tag stat3 banner tile mg cmp mark empty error skel` | `Btn IBtn BackBtn Sec Li LiList Ring Bar SegC Chips Switch Counter Tag Stat3 Banner Tile Mg Cmp Mark EmptyState ErrorState Skel` |
| `.card` variants, `.itile`, `.badge`, `.seg` progress, `.radio/.check`, `.field`, `.stepper`, `.cmp-bubble`, `.overline`, `.hr` | `Card(kind=…)`, `ITile`, `Badge`, `SegBar`, `Radio/Check`, `Field`, `Stepper`, `Bubble`, `Overline`, `Hr` |
| `ic(name, cls)` | `Ic(name, size = 20.dp, color = …)`; screen-registered icons: `IcReg.add(name, listOf(IcPart("M…")))` (convert circles/rects to paths) |
| `EMA.ill(name,{size})`, `EMA.char(kind,mood,{size,crop})`, `ui.cmp(mood,{size})` | `Ill(name, size)`, `Char(kind, mood, size, crop)`, `Cmp(mood, size)` (clip → motion plan → still, `CharPlayers.kt`; data from `tools/gen_char_motion.py`) |
| `EM.M(tex)`, `EM.MB(tex)`, text with `${M(..)}`, `EM.n(v)`, `<b>`, `<b class="cp">` | `M(tex)`, `MB(tex)`; in running text use `Tx("… $tex$ … **bold** `12` {cp b|text}")` |
| `EMM.plot / signTable / numberLine`, `ui.keypad` + `EM.mfield`, `EM.equiv` | `:math` → `Plot(map)`, `SignTable(map)`, `NumberLine(map)`, `MField`, `MFieldView`, `Keypad`, `equiv` |
| `EM.QT[type]`, `EM.items[stage][key]` | `:ex` → `QT[type]!!.Render(q, s)` / `.check(q, s)` with `QSt(q)`; `Items.get(stage, key)` |
| type classes `.t-h1 .t-body-s .c2 .num …` | `L3.t.h1`, `L3.t.bodyS`, `color = L3.c.ink2`, `L3.t.num(size)` |
| colours `var(--pri)` / `color-mix(in srgb, var(--pri) 22%, transparent)` | `L3.c.pri` / `mix(L3.c.pri, .22f)` |
| `mount()` timers, listeners, local state | `remember { mutableStateOf }`, `LaunchedEffect`. In `EM.st.static` (renders) keep the first frame: no timers, no randomness |
| `EM.css(...)` styles of a screen file | Compose modifiers in your module, exact values (px = dp, rem = `L3.t.sz(16f*rem)`) |

- Units: px = dp. Text in rem uses `L3.t.sz(px)` so that it follows the app's text-size setting.
- Gutter is 20.
- Layout is RTL in Arabic. The host provides `LocalLayoutDirection`, so start/end behave like CSS logical properties. Physical left/right in CSS stays absolute (`absolutePadding`).
- Elevation: `Modifier.elev(1|2|3, shape, L3.c)` plus `.hl(shape, L3.c)`.
- Press: `Modifier.press { }`.
- The host draws the bottom nav for `nav = true` screens, plus overlays, toasts and confetti.
- `loading` / `error` states fall back to the standard skeleton and error pages. Set `ownLoading` / `ownError` when the JS renders its own.
