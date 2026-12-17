# L3.12 · Character animation bug fix: QA evidence (2026-12-16)

The owner's two recordings showed two bodies for one character, mostly on Karim and Salma.

**Cause, found in the running page:**
- The still under a clip was hidden with a plain `opacity:0`. A state's own keyframe animation overrides a plain
  declaration. For the BAC characters, `.ch3.photo.calm.m-welcome img` (opacity 0→1, fill both) is also more
  specific than the rule that removed animations. So the still stayed fully visible under the playing video.
- The return to idle crossfaded two different bodies (180/220 ms).
- Motion Track poses faded over each other for 2 frames, and their layers were stacked before their animation
  started.
- The pose hit on stills overlapped two poses for about 0.1 s.
- Ten clips of Leen, Karim and Salma carried the end of the previous gesture or the start of the next one. Salma's
  and Karim's wave ended on the point's raised finger; clap, thumbs and time started on the gesture before.

**Fix (only `js/art-char.js` and `tools/char_clips.py`, plus the 10 re-cut clips):**
- One body per figure: the still is hidden with `visibility` plus `!important`.
- A numbered playback per figure; timers and events of an older playback are ignored.
- A new clip replaces the old one only once it has its first frame, as a direct cut with no crossfade.
- Poses switch in one frame.
- The clips were re-cut from the original video frames with a `trim` per clip. Yazan's library is unchanged.

**Tests** (headless Chrome rendering for real, checked on every frame by an in-page monitor, run twice):
- Scenarios:
  - cast welcome and back to idle;
  - 52 states;
  - 16 library motions × 4 characters, one after another;
  - comparison of 16 motions × 4 characters together (64);
  - replay pressed 12 times fast; pause, play, replay; play all pressed 8 times; pause all;
  - character switched mid-motion; leaving for an app screen and coming back;
  - light and dark; Reduced Motion;
  - 8 real app screens × 4 characters.
- Results, final run: 830,008 figure checks on 34,948 frames, 41 pages.
  - double bodies 0; two clips in one figure 0; duplicated effects 0; broken images 0.
  - Reduced Motion: 0 clips, 0 tracks, 0 videos.
  - Console errors: none.
- Not defects:
  - "faint" = the existing 0.32 s entry fade of a figure that scrolls into view (one body).
  - "blank" = a looping video rewinding (`readyState` 1). A pixel check of the recorded frames shows the figure never
    disappears.

**Files:**
- `qa_playback_recording.mp4`: the whole final run, 11 min, with the live QA counters bottom-left.
- `qa_highlights_2min.mp4`: cast, states, library, comparison, stress, dark, screens.

The QA scripts are test-only and outside the site.

**L3.13, hijab colour (fixed the same day, with the owner's approval):** Salma's filmed hijab was cream, her stills
mauve-pink. Her 11 clips were rebuilt with a hijab-only Lab shift (`tools/hijab_tone.py`, called from
`tools/char_clips.py`). It is one constant shift, the same on every frame, applied only inside a hijab mask.
- Measured in real playback, light and dark:
  - hijab tone steady through every clip (frame-to-frame sd at most 0.5 level);
  - the jump at the cut to idle fell from about 12 to about 1 level (b-g, 0-255);
  - double bodies 0, broken images 0.
- Backups: RC2 = before the change, RC3 = after.
