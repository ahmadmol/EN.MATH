# Actual QA results - 2026-11-10

| Check | Actual result |
|---|---|
| Pre-activation baseline | 468 Debug + 428 Release passed |
| Final Debug JVM and Compose host | 518 passed, zero failures/errors/skips |
| Final Release JVM + actual Release-resource gate | 468 passed, zero failures/errors/skips |
| Python content/source/SQLite/Gems | 34 passed |
| Total final successful executions | 1020 |
| Host configuration matrix | 72 distinct configurations; 360/393/800dp, both stages/languages/themes, 1/1.5/2 font |
| Android instrumentation compilation | PASS |
| Instrumented/device execution | NOT_RUN; no emulator, ADB or phone |
| Lint Debug / Release | PASS; zero Error/Fatal; 81 / 81 warnings |
| Debug / Release APK assembly | PASS |
| Debug signature | Existing local debug key; verified separately |
| Release signing | UNSIGNED |
| Draft asset boundary | Debug present / Release absent, for both the 192 bank and old Nature asset |
| Backup restore | PASS; bundle clone + fsck, baseline 3f22440 recovered |
| Raster rendering | PASS_GENERATED_SAMPLED_REVIEW; 144 current fixture renders, 12 contact sheets (2 reviewed), 2 full-resolution samples reviewed |
| Live Firebase Auth/Firestore/security rules | NOT_RUN; no configured project or transport |

Final command: gradlew :app:testDebugUnitTest :app:testReleaseUnitTest :app:compileDebugAndroidTestKotlin :app:lintDebug :app:lintRelease :app:assembleDebug :app:assembleRelease -PnatureHostQa=true -PqaBuildDir=D:/ENMATH/EN.MATH/app/build-modern-qa --offline --max-workers=2 --console=plain . JBR 21 and the existing Gradle 8.11.1 / AGP 8.9.2 / Kotlin 2.1.20 / Compose BOM were retained.

New domain regressions cover content mapping/fields/grading, avatar owner isolation, storage failures/corruption, session epochs, saved viewport, timezone/DST/clock replay, QA persistence and multiline fields, duplicate checking, real practice days, unchanged Gems and cloud contract fakes. Updated old UI assertions follow the explicitly requested single journey and new five tabs. All unchanged regression suites still run.

Earlier failed attempts remain in evidence and are not counted as successful final tests. They found superseded navigation assumptions, a large-font wrapping bug, partially hidden sheet actions, stale no-longer-existing entry tags and a test-only missing wallet graph. Sheet actions are now visibly composed and exercised through accessibility semantics because Robolectric native modal touch dispatch still did not navigate. Actual platform gestures remain unverified.

Host geometry proves measured overlap/touch targets and text bounds, not rendered focus artifacts, pixels, IME, real Activity/process death, TalkBack, FPS or physical upgrade retention. Current rendering succeeded without any Windows security-policy change; earlier blocked reports are historical. Windows protection was not bypassed. 
