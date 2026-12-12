# EN.MATH Level 2: Benchmark research brief

Scope: Arabic-first (RTL) Android app (Jetpack Compose) for Syrian Grade 9 and Scientific Baccalaureate students, ages ~14 to 18.
Research date: December 2026. All text is summarised; vendor claims are marked as vendor claims.

---

## 1. Learning paths and gamification

### Duolingo (path, nodes, streak, leagues, characters)
- **Best mechanics.** One linear path replaced the skill tree: the home screen is a path of nodes grouped into units and sections. Practice is built into the path, and tapping a finished node opens a short review of the same material. Each unit ends in an optional "Legendary" challenge (harder, no hints) that turns the unit gold ([blog: new home screen](https://blog.duolingo.com/new-duolingo-home-screen-design), [blog: reviewing](https://blog.duolingo.com/how-to-review-lessons-on-duolingo)). Intermediate learners get shorter "mini-units" ([blog](https://blog.duolingo.com/intermediate-mini-units)).
- **Streak.** Daily streak plus up to two equipped Streak Freezes. A tested change that separated "daily goal" from "streak" raised the share of new learners on a streak by 19%. Streak Wager (bet gems on keeping it) raised return visits ([blog: improving the streak](https://blog.duolingo.com/improving-the-streak), [making.duolingo](https://making.duolingo.com/how-streaks-keep-duolingo-learners-committed-to-their-language-goals)). Every feature, leagues included, ships as an A/B test ([blog](https://blog.duolingo.com/improving-duolingo-one-experiment-at-a-time)).
- **Hearts to Energy (2025).** Hearts (lose one per mistake) were replaced by an energy pool. Duolingo's stated reason was that punishing mistakes is bad pedagogy. The paywall framing drew heavy backlash and petitions ([blog](https://blog.duolingo.com/duolingo-energy/), [Android Authority](https://www.androidauthority.com/quitting-duolingo-energy-system-3599842/)).
- **Duolingo Math.** Exercises are generated from code: one class yields thousands of variants. A shared grid view powers interactive tasks such as building quadrilaterals. Number-line placement covers fractions, negatives and irrationals. Rive inputs let designers own animation logic ([blog: developing math](https://blog.duolingo.com/developing-math), [8th grade](https://blog.duolingo.com/8th-grade-math/)).
- **Characters.** A cast of characters with distinct ages and personalities. Lily is deadpan and sarcastic, a tone that reads older than the green owl. Rive state machines drive visemes (mouth shapes), timed from audio data, plus expressions and camera moves ([blog: visemes](https://blog.duolingo.com/world-character-visemes), [Rive: Lily](https://rive.app/blog/duolingo-s-ai-powered-video-call-brings-lily-to-life), [blog: characters](https://blog.duolingo.com/duolingo-female-character-origin-stories)).
- **What transfers.** A single path per subject, with review nodes and an optional hard "mastery check" per unit. Separate daily goal from streak. A streak freeze framed as "rest day". Code-generated item families. One older-sounding character voice.
- **Avoid.** Guilt notifications, energy or hearts that block study (the target users are preparing for a national exam), and public leagues by default (they shame low performers).

### Brilliant
- **Best mechanics.** Each lesson opens with a problem just past what the learner knows. Interactive visuals come before formal notation. Feedback arrives while the reasoning is fresh, so the learner can revise instead of just being marked wrong. All AI-generated items get several rounds of human review ([blog: solving equations](https://blog.brilliant.org/solving-equations/), [how Brilliant teaches math](https://brilliant.org/resources/choosing-brilliant/how-brilliant-teaches-math/), [blog: hand-crafted](https://blog.brilliant.org/hand-crafted-machine-made/)).
- **Transfers.** Short screens with one manipulable idea each. "Try again with a nudge" before revealing the answer.
- **Avoid.** Long exploratory lessons with no link to the exam format.

### Khan Academy / Khanmigo
- **Mastery levels.** Attempted, Familiar, Proficient, Mastered. Practice gets a skill to Familiar. All-correct answers move it to Proficient. Only a unit test or course challenge moves it to Mastered, and levels can drop ([support](https://support.khanacademy.org/hc/en-us/articles/115002552631)).
- **Khanmigo.** The tutor is prompted to be Socratic and never give the answer. In a large study students mostly ignored it, went off-topic or fished for answers, and gains matched plain practice ([Chalkbeat 2026](https://www.chalkbeat.org/2026/08/25/ai-tutoring-students-khanmigo-khan-academy-engagement-study/), [Hechinger](https://hechingerreport.org/proof-points-khanmigo-math-ai-tutor/)).
- **Transfers.** A visible four-level skill state that can decay, and "Mastered" only through mixed tests.
- **Avoid.** An open chat tutor as the main help channel. Structured hints work better.

### DragonBox Algebra
- **Best mechanics.** The equation is a two-sided board, and the player isolates a "box" (x) by applying the same card move to both sides. Symbols morph gradually from pictures to letters. Stars reward fewer moves and simplified answers ([Common Sense](https://www.commonsensemedia.org/app-reviews/kahoot-algebra-by-dragonbox), [App Store](https://apps.apple.com/us/app/-/id1550574178)).
- **Transfers.** A balance-board interaction for linear equations, where a drag applies to both sides with an animated "balance" check.
- **Avoid.** Never bridging back to paper. Research notes weak transfer without classroom wrap-around ([Montclair](https://researchwith.montclair.edu/en/publications/a-design-based-approach-to-playful-algebra-learning-with-dragonbo/)).

### Polypad (Mathigon/Amplify), Matific, Prodigy, Synthesis, Photomath
- **Polypad.** A free manipulatives canvas with algebra tiles that interact with a balance scale, plus number lines and coordinate planes. Good for factorising and completing the square ([mathigon.org/polypad](https://mathigon.org/polypad)).
- **Matific.** Placement test, then the algorithm picks the next "episode". Hints are based on the specific wrong answer ([Matific](https://www.matific.com/us/en-us/home/product-features/)).
- **Prodigy.** RPG battles gated by math questions. An FTC complaint alleged 16 membership ads against 4 math problems in 19 minutes, plus visible paid status among classmates ([EdWeek](https://www.edweek.org/technology/popular-interactive-math-game-prodigy-is-target-of-complaint-to-federal-trade-commission/2021/02)). This is the anti-pattern.
- **Synthesis Tutor.** Real-time adaptive pacing, with accessibility options for voice speed and a dyslexia font. Content is shallow for advanced learners ([Neil Squire](https://www.neilsquire.ca/synthesis-tutor-an-intelligent-math-tutoring-app/)).
- **Photomath.** See section 2.

### Synthesised activity ladder (from the products above)
| Stage | Interaction | Reference |
|---|---|---|
| 1. Discovery | Drag a slider or point and watch the result change; no scoring | Brilliant, Desmos |
| 2. Easy check | One tap, true/false, or "which is bigger" | Duolingo Math |
| 3. Multiple choice | 3 to 4 options with distractors built from known misconceptions | Khan, Matific |
| 4. Fill-in | Short numeric or expression input on a math keypad | Khan, Desmos |
| 5. Drag and drop / order | Order the steps of a solution; match a graph to its equation (card sort) | Desmos card sort |
| 6. Manipulate | Balance board, algebra tiles, move a parabola vertex, construct in geometry | DragonBox, Polypad, GeoGebra |
| 7. Composite | Multi-part exam-style problem with partial credit per part | Khan unit test |
| 8. Full test | Timed mixed test that is the only route to "Mastered" | Khan course challenge |

---

## 2. Math tools

- **Desmos.** The graphing calculator offers sliders, auto-generated from any free parameter, plus tables linked to plots and point dragging. Activity Builder supports card sort, Marbleslides (write functions that steer marbles through stars) and Computation Layer for feedback between components ([Desmos blog: CL](https://blog.desmos.com/articles/computation-layer-resources/), [K20 guide](https://k20center.ou.edu/externalapps/types-of-desmos-activities)). The keypad has three tabs: main, abc, func. Everything on it can also be typed. Desmos's own WCAG report flags keys too close together on small phones and the darkest keys missing contrast ([user guide](https://help.desmos.com/hc/en-us/articles/47067799244941-Desmos-Scientific-Calculator-User-Guide), [ACR](https://desmos.com/acr)).
  - **Transfer.** Auto-sliders for every parameter in a function lesson, and Marbleslides-style "make the graph pass these points" tasks.
- **GeoGebra.** Construction tools (point, line, circle, perpendicular and so on) with a dependency graph, so dragging a point keeps relationships. It also offers CAS, 3D and an embeddable JS API. The licence is non-commercial: commercial use, including API integration, needs a separate agreement ([license](https://geogebra.org/license)).
  - **Transfer.** Build native constructions for the curriculum's geometry; do not embed GeoGebra.
- **Photomath (now Google).** Camera or keypad input leads to a solution with collapsible steps. Each step can expand into "why" (rule and definition), and "Animated Steps" show the transformation itself. Full animated tutorials are paywalled ([App Store](https://apps.apple.com/gb/app/photomath/id919087726)).
  - **Transfer.** Two-depth steps (what, then why) and an animated term-move between lines.
- **Microsoft Math Solver.** Retired on 7 July 2025 ([Wikipedia](https://en.wikipedia.org/wiki/Microsoft_Math_Solver)). Do not benchmark against it.
- **Symbolab and Wolfram.** Step-by-step answers are mostly paywalled. Their strength is breadth of CAS, not pedagogy.
- **Math keyboard patterns.** Tabs by topic (123 / f(x) / trig / abc). Templates insert a structure with placeholders (fraction, power, root), and the cursor moves between slots. Arrow keys for navigation are essential. Number keys follow the phone-pad layout.
  - **RTL rule.** Mathematical expressions stay LTR inside RTL text: W3C's Arabic-math note and the MathML `dir` attribute exist, but mainstream renderers (KaTeX) do not do RTL math. Syrian textbooks use Latin-script math notation in Arabic prose, so keep formulas LTR-isolated and mirror only the UI chrome ([W3C Arabic math](https://www.w3.org/TR/arabic-math/), [MDN dir](https://developer.mozilla.org/en-US/docs/Web/MathML/Reference/Global_attributes/dir)).
  - **Digits.** Offer an Eastern Arabic (٠١٢) or Western digit toggle in the keypad.

---

## 3. Design systems and visual trends 2025 to 2026

### Material 3 Expressive (M3E)
- **What is new versus M3.**
  - Spring-based motion tokens: spatial springs for movement and effects springs for colour and opacity.
  - 35 new decorative shapes with built-in morphing.
  - New components: button groups (neighbours squish on press), split buttons, a morphing loading indicator, FAB menu, toolbars.
  - Emphasised (heavier, larger) type styles and richer colour.
  - Sources: [9to5Google](https://9to5google.com/2025/05/13/android-16-material-3-expressive-redesign/), [Wear OS blog](https://android-developers.googleblog.com/2025/08/introducing-material-3-expressive-for-wear-os.html).
- **Evidence.** Google reports 46 studies with 18,000+ participants. Key elements were found up to 4x faster, and the age gap in spotting elements disappeared ([design.google](https://design.google/library/expressive-material-design-google-research), [Dezeen](https://dezeen.com/2025/05/28/google-ushers-in-age-of-expressive-interfaces-with-material-design-update/)).
- **Compose feasibility.** These are first-party in `androidx.compose.material3` (shipped through 1.4.x/1.5 alphas): `MaterialShapes`, `toShape()`, `Morph`, `LoadingIndicator`, `ButtonGroup`, `MotionScheme`. Androidify is the reference app ([Android Dev blog](https://android-developers.googleblog.com/2025/05/androidify-building-delightful-ui-with-compose.html)). Performance cost is low because everything is vector and the GPU path is native. Check the current API status before locking in.
- **For EN.MATH.** Use M3E as the base system. Use shape morph as the "correct answer" and "node unlocked" signal. Emphasised type is for numbers and results only.

### Apple Liquid Glass (iOS 26) and glassmorphism
- **What it is.** A translucent material that refracts and reflects the content behind it, with real-time specular highlights. It adapts between light and dark and floats over content as controls ([Apple Newsroom](https://www.apple.com/newsroom/2025/06/apple-introduces-a-delightful-and-elegant-new-software-design/)).
- **Controversy.** Legibility and contrast complaints led Apple to tone it down in beta 3. Users are pointed to Reduce Transparency and Increase Contrast ([MacRumors](https://www.macrumors.com/2025/09/17/ios-26-liquid-glass-critiques/), [TechRepublic](https://www.techrepublic.com/article/news-apple-ios-26-beta-3-liquid-glass/), [Infinum](https://infinum.com/blog/apples-ios-26-liquid-glass-sleek-shiny-and-questionably-accessible/)).
- **Android feasibility.**
  - Blur needs Android 12+ (`RenderEffect`), and refraction needs AGSL on Android 13+.
  - Libraries: Haze (Apache-2.0, [docs](https://chrisbanes.github.io/haze)), Kyant Backdrop/AndroidLiquidGlass (Apache-2.0, [GitHub](https://github.com/Kyant0/AndroidLiquidGlass)).
  - Many Syrian students use low-end and older Android devices, where blur is costly or unsupported.
- **For EN.MATH.** At most one glass surface (for example the floating bottom bar over the path). It needs a solid fallback below API 31 and when the system's reduce-transparency or high-contrast settings are on. Never put formulas or answer text on glass. Contrast must be at least 4.5:1 against the worst-case backdrop.

### Samsung One UI 7/8 and Apple HIG
- **One UI.** Content sits low in the reachable area (headers top, interaction bottom), and one-handed mode shrinks the screen. Critics note recent versions drifted back toward top-heavy controls ([Android Authority](https://www.androidauthority.com/one-ui-8-5-samsung-losing-focus-what-made-it-special-3630695)).
  - **Transfer.** Put Check/Continue, keypad and choices in the bottom 40% of the screen. RTL thumb reach favours the right edge for primary actions.
- **HIG themes worth keeping.** Content first; controls defer to content; respect accessibility settings (Dynamic Type equals Android font scale).

### Educational brand identities
- **Duolingo.** One saturated primary colour plus a character cast and chunky shapes ([Apple: Behind the Design](https://developer.apple.com/news/?id=jhkvppla)).
- **Brilliant.** Calm neutrals with vivid diagram colours.
- **Khan Academy.** Sober and trust-first.
- **Lesson for teens.** Diagram colours carry the "fun"; the chrome stays mature.

---

## 4. Characters and companions

- **Trends.**
  - Expressive 2D vector with a rich face rig (Duolingo, Finch).
  - Stylised toy or clay 3D, mostly as pre-rendered stills or video.
  - Interactive state-machine mascots (Rive) that react to taps, answers and audio.
- **Examples.**
  - **Finch.** Users hatch, name and colour a bird and pick its pronouns. Self-care tasks feed its growth, so it is a companion and not a coach ([Internet Matters](https://www.internetmatters.org/advice/apps-and-platforms/wellbeing/finch/)).
  - **Duolingo Lily.** A deadpan teen tone, which shows that understatement reads as age-appropriate.
  - **Khanmigo.** Mostly a text persona.
  - **Headspace and Forest.** Abstract or blob characters with low facial detail, plus a calm growth metaphor (a tree grows while focused).
- **Teen-appropriate (not childish) cues.**
  - Restrained reactions (nod, smirk, raised eyebrow) instead of jumping and confetti.
  - Dry humour and short lines.
  - The character never talks down and never shames.
  - It can be muted or minimised.
  - Proportions closer to "stylised human or creature" than "baby".
  - Customisation is about identity (colour, outfit, accessory, name), not childish dress-up.
  - For this audience: avoid romance or gendered tropes, and offer modest outfit options.
- **Runtime cost on Android.**
  - **Rive.** Interactive state machines and tiny `.riv` files. The native lib adds roughly 12 MB across four ABIs, about 3 MB per ABI after app-bundle splitting ([Wikimedia eval](https://phabricator.wikimedia.org/T433250), [Rive runtime sizes](https://rive.app/docs/runtimes/runtime-sizes.md)). The runtime idles when nothing is animating. Licence: MIT runtime.
  - **Lottie.** Small library (Apache-2.0) with linear JSON animations. Interactivity exists only through dotLottie state machines, a separate runtime that is still v0.x on Android ([LottieFiles docs](https://developers.lottiefiles.com/docs/dotlottie-player/dotlottie-android/usage/interactivity)). Fine for confetti and badges, weak for a reactive character.
  - **Sprites / WebP frames.** Cheapest CPU, but large APK for many states and no blending.
  - **Real-time 3D (Filament/SceneView).** Heaviest on GPU, battery and APK. Use pre-rendered 3D stills only.
  - **Recommendation.** One Rive character file with roughly 8 to 12 states (idle, think, correct, wrong-encourage, streak, sleep, wave, point-at-hint), plus Lottie or Compose animation for UI micro-moments.

---

## 5. Adaptive learning without looking childish

- **Mastery-based pacing.** Use Khan-style levels per skill, with decay and re-check. Unit "mastery checks" are optional and harder, like Duolingo Legendary.
- **Placement test.** A short diagnostic at start (Matific) that unlocks later path sections so strong students skip ahead.
- **Hint ladder.** Nudge, then the relevant rule ("why"), then a worked first step, then a full worked solution (Photomath depth). Using hints lowers mastery credit but never locks the learner out.
- **Difficulty dial.** A user-visible "pace" choice (steady / standard / exam sprint) changes item count, time pressure and mix. It is framed as a study plan, not as "easy mode".
- **Spaced repetition.** FSRS (MIT; [open-spaced-repetition](https://github.com/open-spaced-repetition)) schedules review nodes per skill. Errors feed a "mistakes" review deck.
- **Misconception-aware feedback.** Distractors map to known errors, and each wrong choice gets its own targeted feedback (Matific, Brilliant).
- **Age and speed.** Grade 9 and Baccalaureate tracks share components but differ in tone density. Optional timers only appear in test mode. Support font scale, a dyslexia-friendly font and read-aloud (Synthesis).

---

## 6. Open-source to use or study

| Area | Project | Licence | Note |
|---|---|---|---|
| Math input | [MathLive](https://github.com/arnog/mathlive) | MIT | Best web mathfield and virtual keyboard. No official RTL; an Arabic fork exists ([Nagwa](https://www.npmjs.com/package/@nagwa-limited/mathlive)). WebView only on Android. |
| Rendering | KaTeX | MIT | Fast, no RTL math; force LTR on formulas ([OpenAI thread](https://community.openai.com/t/request-to-fix-katex-rendering-issues-for-rtl-languages/1117054)) |
| Rendering | MathJax | Apache-2.0 | Arabic extension exists but only for v2.7 ([arabic-mathjax](https://www.github.com/OmarIthawi/arabic-mathjax)) |
| Native Android render | JLaTeXMath ports (AndroidLaTeXMath, noties jlatexmath-android) | Upstream GPL-2+ (linking exception claimed; verify) / port licences vary | Check each LICENSE before shipping ([repo](https://github.com/tranleduy2000/AndroidLaTeXMath)) |
| CAS | SymPy | BSD-3 | Server-side or offline content generation |
| CAS | math.js | Apache-2.0 | Expression parsing and equivalence checks (JS) |
| CAS | Giac/Xcas | GPL-3 | Powers GeoGebra CAS; copyleft risk in a closed app |
| Graphing | function-plot | MIT | Simple d3 plots |
| Graphing | JSXGraph | LGPL-3 / MIT dual | Interactive geometry in WebView |
| Graphing | GeoGebra / Desmos API | Proprietary | Commercial use needs agreement ([GeoGebra license](https://geogebra.org/license)) |
| Animation | rive-android | MIT | State machines |
| Animation | lottie-android / dotlottie-android | Apache-2.0 / MIT | Linear and light interactivity |
| Glass/blur | Haze, Kyant Backdrop | Apache-2.0 | API 31+ with fallback |
| Scheduling | FSRS | MIT | Spaced review |

Recommendation: native Compose for the keypad and answer checking (Kotlin parser plus an equivalence check), and native Canvas for graphs and constructions. A WebView with KaTeX or MathLive is acceptable only for read-only rich formulas. Avoid GPL code in the app binary.

---

## Top 15 ideas to adopt in EN.MATH

1. A single path per subject, with units, review nodes and an optional hard "mastery check" per unit (Duolingo path and Legendary).
2. Four-level skill mastery that can decay; "Mastered" is earned only through mixed tests (Khan Academy).
3. Separate the daily goal from the streak, and add a "rest day" freeze (Duolingo, +19% on-streak result).
4. The eight-stage activity ladder from discovery to full test, applied inside every unit (synthesised: Brilliant, Desmos, Khan).
5. A balance-board interaction for equations, where a move applies to both sides (DragonBox).
6. Auto-sliders on every parameter in function lessons, and "make the graph pass the stars" tasks (Desmos, Marbleslides).
7. Matching cards: graph to equation, step to justification (Desmos card sort).
8. Two-depth solution steps (what, then why) with animated term moves (Photomath Animated Steps).
9. A four-rung hint ladder that lowers credit but never blocks (Photomath and Khan, synthesised).
10. Misconception-coded distractors with targeted feedback per wrong answer (Matific, Brilliant).
11. Code-generated item families: one template, many variants (Duolingo Math).
12. FSRS-scheduled review nodes and a "my mistakes" deck (open-spaced-repetition).
13. M3 Expressive as the base: spring motion tokens, shape morph for "correct" and "unlock", emphasised type for results (Material 3 Expressive).
14. One reactive Rive companion with a dry, teen-appropriate voice, customised through identity items (Duolingo Lily, Finch).
15. A bottom-anchored action zone with an RTL-aware thumb reach; the keypad has tabs and an Eastern/Western digit toggle (One UI, Desmos keypad).

## Top 5 traps to avoid

1. **Glass on content.** Liquid-Glass-style translucency behind formulas or answers. Apple itself had to roll it back for legibility, and low-end Android cannot afford the blur.
2. **Punitive or paywalled study limits.** Hearts or energy that stop practice, as in the Duolingo Energy backlash and Prodigy's pay-to-win FTC complaint.
3. **Open-chat AI tutor as the primary help.** Students ignored it or gamed it for answers, with no gain over plain practice (Khanmigo study, 2026).
4. **Childish mascot behaviour for 14 to 18 year olds.** Bouncing, baby proportions, guilt-trip notifications and confetti on every tap.
5. **RTL-mirroring the math.** Flipping formulas, graphs or number lines with the UI. Keep math LTR-isolated, and do not ship GPL (Giac, JLaTeXMath) or non-commercial (GeoGebra) code without clearing the licence.
