# legacy-v1 storage fixtures (S00 baseline)

These fixtures freeze the on-device storage format of EN.MATH **before** the Room migration.
They are byte-for-byte what the current production code writes, captured on a Robolectric
(API 34) app data dir with the debug flag set (the debug-build storage path).

> **Location:** the program plan puts these under `core/testing/fixtures/legacy-v1/`. That module
> does not exist yet, so they live here. **E01 will move them to `core/testing/fixtures/legacy-v1/`.**

**All data is synthetic.** Every profile name, e-mail address and file reference is made up
("Test Student A", `legacy.student@example.test`, `content://com.example.s00.fake.documents/...`).
The classroom rows inside `product_v1` (classes, assignments, ids such as `student-1`) are the app's
own bundled `ProductSeed` demo data, not real people.

## Layout

Each scenario mirrors the Android data dir:

```
<scenario>/shared_prefs/<name>.xml        -> /data/data/com.ahmadmol.enmath/shared_prefs/
<scenario>/databases/enmath_local_gems_v1.db -> /data/data/com.ahmadmol.enmath/databases/
```

`LegacyV1.install(context, scenario)` (test helper) copies a scenario into a fresh app data dir.

## How they are produced

`app/src/test/java/com/ahmadmol/enmath/characterization/LegacyV1FixtureGenerator.kt` drives only the
current production APIs (`LocalDemoRepository` and its planner / focus / Grade 9 study / nature /
source workspace / student experience repositories, `AppViewModel`, `LocalGemsCoordinator` +
`SQLiteLocalGems`). It is opt-in and skipped on normal runs (read-only). To regenerate:

```powershell
$env:JAVA_HOME="$env:USERPROFILE\.jdks\jbr-21.0.11"
$env:ENMATH_REGEN_FIXTURES='true'
& D:\ENMATH\EN.MATH\gradlew.bat -p D:\ENMATH\EN.MATH :app:testDebugUnitTest --tests 'com.ahmadmol.enmath.characterization.LegacyV1FixtureGenerator' --rerun
Remove-Item Env:ENMATH_REGEN_FIXTURES
```

(`-Denmath.regenFixtures=true` also works when the property reaches the test JVM, e.g. from an IDE.)
Robolectric runs without merged app assets, so the generator creates the gems schema from
`app/src/main/assets/local_gems/schema.sql` (same statements, same split, `user_version = 1`) before
`SQLiteLocalGems` opens the file; the WAL is checkpointed before the `.db` is copied.

The characterization tests in the same package never hard-code UUIDs or wall-clock times that vary,
so they pass against any regeneration.

## Scenario `multi-profile`

Four local profiles in the W1 registry; active profile = Test Student A; device-wide theme Dark,
language English, onboarded; Grade 9 guest notice acknowledged.

| Profile | Stage | Data |
|---|---|---|
| Test Student A | G9 | Grade 9 pilot: subject ALGEBRA, section 2, checkpoint `3/5`, one finished attempt (`s00-a-g9-attempt-1`, 4/4, one hint), in-progress draft `s00-a-g9-draft-2`, one SAF file reference (fake `content://` URI, classified to G9-ALG / G9-ALG-U01 / G9-ALG-U01-L01, favourite, page 3). Nature-of-numbers practice finished (one miss + hint on Q02). Two source bookmarks + last visit. Planner HYBRID weekly goal `s00-a-goal-1` (3 items / 60 min, progress 1 / 25 min). Focus: one FINISHED 15-min session (outcome PARTIAL) in history + one RUNNING 25-min session with 10 min accumulated. Avatar `lama`, reduced motion on. |
| Test Student B | G9 | Nature practice draft at position 1 (Q01 missed once, hinted, then correct). Grade 9 pilot draft `s00-b-g9-draft-1`. |
| Test Guest | G9 (guest) | Planner daily TIME goal `s00-guest-goal-1` (30 min); pilot section 1. No gems owner. |
| Test Student Bac | BAC | Verified + completed lesson `limits-practice`, practice attempt on `limits-practice-set` (6/6, command `s00-bac-practice-1`), bookmark, planner goal linked to the lesson, PAUSED 45-min focus session (5 min). Gems: 15 (LESSON 10 + PRACTICE 5), all pending gem events acknowledged. |

| File | Produced by | Content |
|---|---|---|
| `enmath_demo.xml` | `LocalDemoRepository` | `theme`, `language`, `onboarded`, `w1_guest_uuid` |
| `enmath_local_identities_v1.xml` | `LocalLearnerStore` | key `registry`: JSON v1 `{profiles, journals, active, guestNotices}` |
| `enmath_learner_<uuid>.xml` (x4) | `LocalLearnerStore` | key `snapshot`: JSON v1 `{owner, completed, last, product(ProductCodec)}` |
| `enmath_plan_v1_<uuid>_<STAGE>.xml` (x3: A, guest, Bac) | `PlannerRepository` | key `plan`: JSON v1 `{owner, stage, timezone, revision, tasks, receipts, history}` |
| `enmath_focus_v1_<uuid>.xml` (x2: A, Bac) | `FocusSessionRepository` | key `document`: JSON v1 `{owner, active, history}` |
| `enmath_g9_study_v1_<uuid>.xml` (x3: A, B, guest) | `Grade9StudyRepository` | key `study`: JSON v1 incl. `attempts`, `draft`, `files` (SAF refs) |
| `enmath_g9_nature_pilot_v1_<uuid>.xml` (x2: A, B) | `NaturePracticeRepository` | key `practice`: JSON v1 `{draft, attempts}` |
| `enmath_source_workspace_v1_<uuid>_G9.xml` (A) | `SourceWorkspaceRepository` | key `workspace`: JSON v1 `{saved, visited, visitedByBook}` |
| `enmath_student_experience_v1_<uuid>.xml` (A) | `ModernStudentRepository` | key `document`: JSON v1 (avatar, zone, reducedMotion, ...) |
| `databases/enmath_local_gems_v1.db` | `SQLiteLocalGems` (schema v1) | tables `gem_accounts`, `gem_exclusions`, `gem_rewards`, `gem_unlocks`, `gem_lessons`, `gem_assessments`; one account (Bac owner) |

## Scenario `legacy-demo-account`

Pre-W1 data: a demo **Student** account signed in through `LocalDemoRepository.signIn`
(debug build only), with unscoped progress (`limits-practice` completed and bookmarked), language English.
No local profiles exist; the account surfaces as a confirmable `legacyCandidates` entry.

| File | Produced by | Content |
|---|---|---|
| `enmath_demo.xml` | `LocalDemoRepository` / `ProductCodec` | `name`, `email`, `role`, `theme`, `language`, `onboarded`, `w1_guest_uuid`, `product_v1` (+ `product_v1_recovery` copy), `student_snapshot_files` (string set) |
| `enmath_personal_<sha256("student:legacy.student@example.test")>.xml` | `LocalDemoRepository` | `record_owner`, `completed` (string set), `last`, `product_v1`, `product_v1_recovery` |

## Fields that vary between regenerations

Fixed: every injectable clock (`FocusClock`, gems coordinator clock = 2026-01-01T00:00Z), the
Grade 9 pilot draft/attempt times, planner task `start`, focus session ids, command ids, file ids,
the default time zone (forced to `Asia/Damascus`, which is stored in the student-experience `zone`).

Varying (generated internally with `UUID.randomUUID()` / `System.currentTimeMillis()`):

- **Profile UUIDs** -> registry `id`/`active`, every `owner` field and every per-profile **file name**.
- `enmath_demo/w1_guest_uuid`.
- Snapshot `product`: `activity[].id`, `activity[].time`, `attempts[].time`; `command_receipts`
  digests (they hash the owner UUID).
- Planner `history[].at`.
- Nature practice draft/attempt `id`, `startedAt`, `finishedAt`.
- Gems DB: `owner` (profile UUID), `gem_rewards.occurred/day/week`; `gem_accounts.activated` is fixed.
- Legacy scenario: `ProductSeed` relative dates inside `product_v1` (`due`, `time`).
- SQLite page layout of the `.db` (binary), not its logical content.
