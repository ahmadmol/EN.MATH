# 04 — الاختبارات والبناء

JDK المستخدم: Temurin 17.0.20.1. JBR الخاص بـ Android Studio هو Java 25 وGradle 8.11.1 لا يعمل عليه.

## الأوامر

| الأمر | النتيجة | الوقت |
|---|---|---|
| `:app:testDebugUnitTest --tests G9FourHourInspectionTest` | BUILD SUCCESSFUL، 6/6 | 5 د 12 ث مع تنزيل Gradle الأول |
| `:app:testDebugUnitTest :app:testReleaseUnitTest :app:assembleDebug :app:assembleRelease :app:lintDebug :app:lintRelease` | BUILD SUCCESSFUL | 10 د 12 ث |
| `:app:assembleDebug` بعد تعديل نص الكاميرا | BUILD SUCCESSFUL | نحو 21 ث |
| `adb devices -l` أولًا | فارغ | — |
| `adb devices -l` لاحقًا | `23129RAA4G device` | — |
| `adb install -r -t app-debug.apk` | Success مرتين | — |

## الأعداد

- Debug: 54 صنفًا، **482 اختبارًا، 0 فشل، 0 تخطٍ**.
- Release unit: **482 الاختبار نفسها**، 0 فشل. لا تُجمع مع Debug فتصبح 964.
- قبل هذه الجولة كان السجل 476. الزيادة 6 اختبارات في `G9FourHourInspectionTest`:
  - `numberClassesDistinguishIntegerRationalIrrationalZeroAndNegatives`
  - `equivalenceAcceptsAlternateFractionWhileSimplificationRequiresLowestTerms`
  - `wrongFractionExposesCorrectionAndASavedAttemptDoesNotMintGemsOrDuplicates`
  - `prototypeGamesAdvanceOnlyOnTheMathematicalAnswer`
  - `approvalMatrixAndRuntimeCatalogDoNotPublishUnreviewedStations`
  - `releaseSourceSetsDoNotPackageTheDraftQuestionBank`

## الحزم

- `app/build/outputs/apk/debug/app-debug.apk` (2026-11-14 10:15 تقريبًا بعد آخر بناء). تحتوي أصلي المسودة لأن المصدر Debug. التوقيع debug مطابق للنسخة المثبتة.
- `app/build/outputs/apk/release/app-release-unsigned.apk`. **0** مدخلات لملفي المسودة. غير موقعة، فلم تُثبَّت.

## Lint

- debug: Fatal 0، Error 0، Warning 87.
- release: Fatal 0، Error 0، Warning 88.
- لا تحذيرات Lint على الملفات التي عُدلت في هذه الجولة. التحذيرات الأقدم (أيقونات AutoMirrored وغيرها) لم تُمس.

`AppFlowTest.scanLimitMethodsAndTeacherResponse` حُدّث ليتوقع شاشة الكاميرا غير المتاحة، ولم يُشغَّل لأنه اختبار أجهزة ولم تُمسَح بيانات الهاتف لتشغيله.
