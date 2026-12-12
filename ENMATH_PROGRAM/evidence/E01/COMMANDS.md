# E01: Commands

Set `JAVA_HOME` to JBR 21 (`%USERPROFILE%\.jdks\jbr-21.0.11`), then run `gradlew.bat`.

The build cache, parallel execution and the configuration cache are on (`gradle.properties`), so repeat runs are incremental.

## Everyday (each change)
| Command | What it checks | Last result |
|---|---|---|
| `:app:testDebugUnitTest` | Unit and Robolectric host tests, legacy-v1 characterization, Roborazzi verify of 9 screen baselines | pass (~90 s warm) |
| `:app:compileReleaseKotlin` | The release source set compiles; no R8 | pass |
| `ktlintCheck` | Style, strict with no baseline, on core/*, feature/* and macrobenchmark. Legacy `:app` is exempt until E02 moves its code into modules | pass |
| `:app:lintDebug` | Android/Compose lint | 0 errors, 34 warnings |
| `checkModuleBoundaries` | `feature` modules never depend on each other or on `app` (AC-E01-02) | pass |

## Checkpoints only (phase close, before a gate)
| Command | What it adds |
|---|---|
| `ciCheck` | All of the above, plus every module's `check` (incl. release unit tests), `lintRelease`, the build-logic tests, a compile of the device tests and macrobenchmark, and `:app:assembleRelease` (R8). This is the local gate for AC-G-01 and QA_STRATEGY section 5. |
| `:macrobenchmark:connectedBenchmarkAndroidTest` with `-Pandroid.testInstrumentationRunnerArguments.class=…BaselineProfileGenerator` | Collects the Baseline Profile on the USB phone (`.benchmark` app id only) |
| `:macrobenchmark:connectedBenchmarkAndroidTest` with `…class=…StartupBenchmark` | Cold start with the profile vs `CompilationMode.None` |

## Recording screenshots
Only after an approved visual change:

`:app:testDebugUnitTest --tests "*CurrentScreensBaselineTest" -Proborazzi.test.record=true -Proborazzi.test.verify=false`

## Not yet in `ciCheck`
`verifyContent` and `verifyReleaseContent` arrive with the content pipeline (E03). The nightly SymPy oracle is also outside it.

CI platform: decision D-020 is still OPEN, so there is no workflow file yet.
