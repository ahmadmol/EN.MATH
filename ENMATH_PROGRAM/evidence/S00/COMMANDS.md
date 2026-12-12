# S00 — الأوامر المستخدمة (قابلة للإعادة)

## البيئة
- **JDK:** `$env:USERPROFILE\.jdks\jbr-21.0.11`. لا يوجد `java` في PATH، فيجب ضبط `JAVA_HOME` قبل كل أمر Gradle.
- **Python:** غير مثبت؛ الموجود فقط اختصار Microsoft Store. لذلك لم تُشغّل اختبارات `tools/*.py`. التفاصيل في `BASELINE.md`.
- **adb:** موجود في PATH. الهاتف: `ac190123`.

## الحفظ
```bash
git checkout -b program/s00-baseline-snapshot
git add -- app/src/main settings.gradle.kts app/build.gradle.kts macrobenchmark ':(exclude)tools/process_companions.exe' ':(exclude)sites/enmath-showcase'
# … 6 commits: a287c47, ca43efa, 637591a, d5a8c4e, fc0b0b7, d525dee
git bundle create D:/ENMATH/delivery/S00/enmath-snapshot.bundle --all
git bundle verify D:/ENMATH/delivery/S00/enmath-snapshot.bundle
tar --exclude=node_modules -czf D:/ENMATH/delivery/S00/untracked-extras.tgz tools/process_companions.exe sites/enmath-showcase
```

## خط الأساس على المضيف
```powershell
$env:JAVA_HOME="$env:USERPROFILE\.jdks\jbr-21.0.11"
.\gradlew.bat :app:testDebugUnitTest :app:testReleaseUnitTest :app:lintDebug :app:lintRelease :app:assembleDebug :app:assembleRelease --continue
.\gradlew.bat -PnatureHostQa=true :app:testDebugUnitTest :app:testReleaseUnitTest --continue
```
