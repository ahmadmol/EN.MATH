# E01 — StrictMode (debuggable builds)

**Setup:** `ENMathApplication.onCreate` enables a thread policy (disk reads and writes) and a VM policy (leaked closables and SQLite). The penalty is a log entry, never a crash. Only debuggable builds (`debug`, `w1Qa`) are affected; release builds are not.

**Measured on:** Redmi Note 13, `w1Qa` build (`com.ahmadmol.enmath.w1qa`), 2026-12-09. Journey J01 on a fresh install: Grade 9 → new local profile → companion → home → first practice step. The log was grouped by store and call site.

**Result: 69 main-thread violations, no leaks.** Removing them is E02 work (AC-E02-06: StrictMode clean in J01 and J08).

| # | Pattern | Where (store ← caller) | Count | Main-thread time |
|---|---|---|---|---|
| 1 | Synchronous `SharedPreferences.commit()` on every write | `StudentSession.commit` ← `Grade9PracticeViewModel.save`, `ModernJourneyHome`, `AvatarSelectionScreen` | 38 | ~0.35 s |
| 2 | Same, for app state | `LocalDemoRepository.update` ← `ENMathApp` | 10 | **~1.9 s** |
| 3 | Same, for profiles | `LocalLearnerStore.commit/save` ← `ENMathApp` | 9 | ~0.18 s |
| 4 | First read of each store happens inside composition | `Grade9Study`, `NaturePractice`, `SourceWorkspace` ← `ModernJourneyHome`; `ModernStudent` ← `rememberModernStudent`; `FocusSession` ← `FocusMiniBar` | 12 | **~2.4 s** on first home frame |

**Fixes planned for E02:**
- Writes (rows 1–3) go through one repository coroutine on `Dispatchers.IO`, with `apply()` or DataStore.
- Reads (row 4) load into `StateFlow`s before the first frame, so composables never touch storage.
- The 572dp tablet gutter is unrelated; see `TABLET_WIDTH_572.md`.

**Not yet measured:** J08 (switching profiles mid-session). The run stopped when another ADB client took over the same phone (11:20:26). It will be rerun at the E01 close.
