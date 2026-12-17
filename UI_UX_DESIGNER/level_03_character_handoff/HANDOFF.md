# EN.MATH · Level 3 characters: handoff to Kotlin Compose (L3.13-RC3)

Status: final candidate, frozen by the owner on 2026-12-16. Nothing in the site, the characters or the screens
changes from here. No Kotlin has been written for the motion: this document is the plan to be approved first.
L3.12 (same day, bug fix only): the still could show under the clip (two bodies), the return to idle crossfaded two
bodies, and ten clips of Leen, Karim and Salma carried the end of the gesture before or the start of the next one
(trimmed at the source frames). Fixed; the rules below are the fixed ones.
L3.13 (same day, colour only): Salma's filmed hijab was cream, her approved stills mauve-pink, so the colour changed
at the cut to idle. Her 11 clips now carry a hijab-only correction (one constant Lab shift, the same on every frame,
masked to the hijab: face, hands, shirt, coat, pen and book untouched; frames, timing and alpha unchanged). Measured
in real playback: the jump at the cut fell from about 12 to about 1 level (b-g, 0-255). No other character changed.

Reference site (permanent backup, verified file by file): `UI_UX_DESIGNER/level_03_FINAL_RC3_2026-12-16_site/`
(checksums: `level_03_FINAL_RC3_2026-12-16_site.md5`). Open `art.html` there for the gallery, `app.html` for the screens.

## 1. What is in this package

| Folder | Content | Count |
|---|---|---|
| `stills/` | `char_<kind>_<state>.webp`, 720×720, the approved still of each of the 13 states of the 4 characters. Byte-identical to what `kmp/core/.../composeResources/drawable/` already has. | 52 |
| `full/` | `full_<kind>_<state>.webp`, 720 wide, full-body cut of the same approved poses (Leen, Karim, Salma: idle, celebrate, step), used by the walk/jump plans. | 9 |
| `clips_android/` | `clip_<kind>_<file>.webp`, animated WebP with alpha, 480 px wide, 24 fps, made from the site's WebM (the Android format, see §4). | 49 |
| `data/characters_motion.json` | Everything the controller needs: characters, states, motions, clips, status, state → motion map, plans, tracks, fallbacks. Generated from the site's `js/art-char.js` by `tools/export_data.py`, never typed by hand. | 1 |
| `tools/` | `export_data.py` (the JSON), the clip conversion is described in §4. | |

Kinds: `g9f` Leen, `g9m` Yazan, `bacm` Karim, `bacf` Salma. States (13): idle, welcome, study, think, focus, cheer,
correct, wrong, retry, success, celebrate, achieve, rest. Motions (16): idle, wave, point, explain, thumbs, clap,
reassure, listen, read, write, think, eureka, stretch, walk, jump, time.

Status of the 64 motions (from the JSON, same as the gallery):

| Character | Complete real | Partial real | Animated pose | Substitute | Not available |
|---|---|---|---|---|---|
| Yazan | 14 | 1 | 0 | 1 | 0 |
| Leen | 8 | 2 | 2 | 4 | 0 |
| Karim | 11 | 1 | 1 | 3 | 0 |
| Salma | 10 | 1 | 2 | 3 | 0 |

## 2. The data (`characters_motion.json`)

- `stateToMotion[kind][state]`: the motion a state plays. A list = variants taken in turn (one counter per kind+state).
- `clips[kind][motion]`: `file`, `ms`, `peakMs` (the moment the gesture lands: the state's light effect starts
  there), `end` (`back` = return to idle when it ends, `hold` = stay on the last frame, `loop` = loop seamlessly),
  `tallTop` (the jump rises above the square: the clip is drawn `tallTop × width` taller, upwards), `partial`, `note`.
- `status[kind][motion]` + `statusLabels`: what the gallery shows (full / partial / track|tnear = animated pose / sub / none).
- No clip for a motion → `plans[motion]` (the L3.10 motion plan): Yazan's filmed body motion `tracks[plan.track ?: motion]`
  (per frame at 24 fps: `x`, `y` in % of the box, `r` lean in degrees) played on the character's approved stills;
  `plans[].keys` = which approved pose shows from which frame (`planRoles[kind][role]` → state still; named keys
  `pre/on/peak/off/up/land` are frame numbers in the track, `cpeak` = Yazan's clip peak), `damp` scales the motion,
  `full` = use the `full/` cuts, `track: 'idle'` = only the idle breathing.
- `poseHitFallback`: the L3.6 two-pose sequence (lead pose → state pose) used when neither a clip nor a plan plays.
- `rules`: thresholds and timings below.

## 3. The Character Animation Controller as it works in the site

Entry: `EMA.char(kind, state, { size, clip?, anim?, crop? })`, one figure. Decision, in order:

1. **Clip** if the motion (`clip` option, else `stateToMotion`) has a clip for this kind, and size ≥ 72, not a bust,
   `anim !== false`, Reduced Motion off.
2. **Plan** (motion track on the approved stills) if the motion has a plan, same conditions.
3. **Still** of the state, with the L3.6 pose hit when the figure is ≥ 72 and animated; just the still otherwise.

Clip lifecycle (one media element per figure, a new state replaces the figure, so motions and effects never stack):
- One body at a time (L3.12 fix): a figure shows its clip OR its still, never both. The still is hidden with
  `visibility` (no state animation can bring it back) and shown only if the clip has not loaded after 2.5 s.
- Load: the clip's bytes are fetched once and kept (a blob URL). Each playback has a number; starting a new one
  (a replay, a new state) cancels the timers of the one before, and late events of an old playback are ignored.
  A new clip replaces the old one only once it has its first frame, in one step (the old one keeps showing until
  then: never a blank figure, never two).
- Play only while on screen and not paused by the user; off screen it pauses (IntersectionObserver) and resumes.
- End: `back` → a direct cut to idle once idle has its first frame: to the idle clip if the character has one
  (Yazan, Karim), else to the approved idle still (Leen, Salma), which then breathes. No crossfade: two different
  bodies at half opacity read as a double figure. The idle clip replays after a random 4–8 s.
  `hold` → stays on the last frame (breathing). `loop` → loops.
- Effects (sparkles, glow) appear at `peakMs` and fade out when the figure returns to idle.
- Preload: only the idle clip of a character shown on screen; every other clip loads at first play.

Plan lifecycle: the whole figure moves by the track (translate + lean, nothing deformed), the approved poses switch
at their key frames, one replacing the other in the same frame (never two figures at once), then back to idle with Yazan's idle breathing after 4–8 s.

## 4. Android: how to play transparent motion efficiently

Decision: **animated WebP with alpha, decoded by `ImageDecoder` into `AnimatedImageDrawable` (API 28+).**

| Option | Verdict |
|---|---|
| Animated WebP → `AnimatedImageDrawable` | **Chosen.** Real alpha, decoded frame by frame on a system thread, only ~2 frame buffers alive (480×480 ARGB ≈ 0.9 MB each), start/stop/repeat and an end callback built in, no extra library. |
| WebM VP9 + alpha (the site's format) in Media3/ExoPlayer | Rejected: Android's video decoders drop the WebM alpha plane, the figure would show on a black box. |
| "Packed alpha" MP4 (colour + alpha side by side, H.264) + GL shader | Kept in reserve: hardware decoding, lowest CPU, but a GL surface per figure and more code. Only if the phone tests (§7) show the WebP decoder costs too much CPU or battery. |
| PNG frame sequences | Rejected: 20–40 full bitmaps per clip in memory. |
| Lottie / vector | Not possible: the characters are rendered art, not vectors. |

The 49 clips here were made from the site's WebM (480 px) with the libvpx-vp9 decoder (it keeps the alpha plane),
re-encoded as animated WebP 480 px, 24 fps (42/42/41 ms), quality 80, alpha 85; `loop` = 0 for `write`, else play once.

minSdk is 24 in `app/` and `kmp/`: on API 24–27 there is no `AnimatedImageDrawable`; those phones get the still
with the L3.6 pose hit (exactly the site's Reduced Motion / small-size path), which is already approved.

## 5. Port to Compose (proposal, not started)

Placement in `kmp/` (the native L3 app): stills already in `core/src/commonMain/composeResources/drawable/`
(identical); clips → `core/src/commonMain/composeResources/files/clips/` (read as bytes: animated images must not go
through the drawable pipeline, which keeps only the first frame); full-body cuts → `drawable/`; the JSON →
`files/characters_motion.json`, parsed once with kotlinx.serialization.

| Site (JS) | Compose |
|---|---|
| `EMA.char(kind, state, {size, clip})` | `Char(kind, state, size, motion = null)` (extends today's `Char(kind, mood, size, crop)`) |
| decision clip → plan → still | `remember(kind, state, motion, size, reducedMotion) { decide(...) }` |
| clip element + still underneath | `ClipPlayer` (expect/actual): Android = `AnimatedImageDrawable` drawn in a `Canvas` via `drawIntoCanvas { d.draw(it.nativeCanvas) }`, invalidated by its `Drawable.Callback`; desktop = Skia `Codec` frames (or the still) |
| `ended` → cut to idle | `AnimatedImageDrawable.registerAnimationCallback(onAnimationEnd)` → swap the drawable to the idle clip / idle still once it is decoded, in the same frame (no `Crossfade`, never two bodies drawn); ignore callbacks of a drawable that is no longer current |
| off-screen pause (IntersectionObserver) | stop the drawable when the composable leaves composition, on `Lifecycle.ON_STOP`, and when it scrolls out of a lazy list |
| plan / track (WAAPI) | one `Animatable` frame index at 24 fps → `Modifier.graphicsLayer { translationX/Y, rotationZ; transformOrigin = (0.5, 0.92) }`; poses = stacked `Image`s with alpha per the keys |
| `tall` clips | draw `tallTop × width` above the box (no clipping on that side), as the site does |
| effects at `peakMs` | the existing effect composables, started after `peakMs`, faded on return to idle |
| blob cache | `LruCache` of clip bytes (a few MB), decoders created per playing figure only |
| Reduced Motion | the app's own motion setting, and `Settings.Global.ANIMATOR_DURATION_SCALE == 0` → still |

Offline: every asset is bundled; nothing is fetched. Quality: draw at the clip's own pixels (`nodpi`, `ContentScale.Fit`),
never upscale past 480 px; on screens the figures are at most ~185 dp.

## 6. What must not change in the port

Same scale and pivot as the stills (the clips are already placed that way), the 13 states and their events, one
clip per figure, the return to idle, the honest status labels, Yazan's library as filmed, no new effects.

## 7. Tests to run later on a real phone (none run yet)

Devices: one low-end (2–3 GB RAM, API 28–30), one mid/high (API 34+), and one API 24–27 for the fallback.

| Test | How | Pass |
|---|---|---|
| Memory while playing | Android Studio Memory Profiler + `adb shell dumpsys meminfo <pkg>`: companion screen (2 large figures), gallery-like list, 10 min loop | Java+Native growth ≤ 10 MB over idle; no growth over 10 min (no leak) |
| Decoder release | navigate in/out of the companion screen 50× | memory back to baseline; drawables stopped and released |
| Frame timing | Macrobenchmark `FrameTimingMetric` on the companion and station-summary screens | P90 frame ≤ 16 ms, P99 ≤ 33 ms, no dropped clip frames visible |
| CPU / battery | Profiler CPU + `dumpsys batterystats` for 10 min of idle replays | decoder thread < 10 % of one core on average; if higher, switch to packed-alpha MP4 (§4) |
| First play latency | time from state change to first clip frame (cold, warm) | ≤ 150 ms warm; still shown meanwhile, never blank |
| Transitions | record screen at 60 fps: gesture → idle cut, plan pose switches, fast repeated replays | no flash, no double figure, no jump in size or position |
| Off screen / background | scroll away, lock the phone, rotate | playback stops and resumes, state kept |
| Reduced Motion | system animator scale 0 and the app setting | stills only, no motion |
| Offline | airplane mode, fresh install | every clip and still shows |
| API 24–27 | the fallback phone | still + pose hit, no crash |
| APK size | `apkanalyzer` before/after | the 49 clips are 28 MB as delivered here (Yazan 16 MB, the three others 12 MB); if too large: re-encode at quality 70 (same frames, measured visually first), or Play Asset Delivery |
| Visual | side by side with the site gallery, light and dark, RTL and LTR | same figures, sizes and timing |

## 8. Known limits (as approved)

Leen, Karim and Salma's videos are one continuous take: a gesture starts and ends with a direct cut from and to
idle (the frames where the previous gesture ends or the next begins are trimmed out), and they are fast (0.5–1.4 s, the filmed timing). Not filmed for any of them: reassurance, listening, reading, stretching
(and Leen's thumbs-up, Leen's and Salma's idle): these use the motion plan on the approved poses, labelled as such.
Leen walks slightly towards the camera (she grows a little while walking), as filmed.
