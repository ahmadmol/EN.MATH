# S00 — خط الأساس (2026-12-07)

**القاعدة:** `679a83c` مع العمل غير الملتزم الذي حُفظ في Commits الفرع `program/s00-baseline-snapshot` (آخرها `d525dee`). القياس قبل أي إصلاح.

## 1. البناء والاختبارات على المضيف

| الأمر | النتيجة | الزمن |
|---|---|---|
| `:app:testDebugUnitTest :app:testReleaseUnitTest :app:lintDebug :app:lintRelease :app:assembleDebug :app:assembleRelease` | **BUILD SUCCESSFUL** | 8m58s (بارد) |
| `testDebugUnitTest` (العادي) | 56 صنفًا، **491 اختبارًا، 0 فشل** | — |
| `testReleaseUnitTest` (العادي) | 56 صنفًا، **491 اختبارًا، 0 فشل** | — |
| `-PnatureHostQa=true testDebugUnitTest` | 65 صنفًا، 546 اختبارًا، **12 فشلًا** | 1m13s |
| `-PnatureHostQa=true testReleaseUnitTest` | 57 صنفًا، **493 اختبارًا، 0 فشل** | — |
| `python -m unittest discover -s tools` | **لم يُشغَّل**: لا يوجد Python على الجهاز (فقط اختصار Microsoft Store) | — |

### تصنيف الاختبارات الـ 12 الفاشلة
كلها في اختبارات واجهة المضيف (`hostQa`)، وكلها **انجراف بين الاختبار والواجهة الحالية**. لا يوجد بينها فشل في منطق أو بيانات.

| الصنف | الاختبارات | السبب | التصنيف | يُعالج في |
|---|---|---|---|---|
| `NaturePracticeHostRuntimeTest` | `light150Runtime`، `light200Runtime`، `dark150Runtime`، `dark200Runtime` | الوسم `journey-qa-practice` لم يعد موجودًا: مدخل الممارسة الداخلي أُزيل من الرحلة | تغيّر متطلب | E01 (حذف أو إعادة كتابة) |
| `ModernStudentHostTest` | `allTenToolsOpenRealDestinations` | `tools-planner` غير موجود في حاوية الأدوات | تغيّر متطلب | E01 |
| `ModernStudentHostTest` | `unitScreenStartsWithLessonsAndKeepsPlanActionSecondary` | `source-qa-practice` غير موجود | تغيّر متطلب | E01 |
| `ModernStudentHostTest` | `sixQuestionQaFlowSavesWrongTextHintsAndTeacherReviewWithoutRewards` | وصف الحالة تغيّر | اختبار هش (يعتمد على نص) | E01 |
| `ModernStudentHostTest` | `avatarSelectionPersistsAcrossHomeProfileAndASecondAccount`، `grade9LocalCreateCompanionLogoutAndReturnToSavedProfile` | الحاوية لم تعد قابلة للتمرير دلاليًا (`performScrollTo`) | اختبار هش أو تغيّر تخطيط | E01 |
| `ModernStudentHostTest` | `everyRootHasAReadableSelectedStateAt200PercentInBothLanguages` | عُقدتان بالنص نفسه عند 200% | اختبار هش | E01 |
| `StudentPolishHostTest` | `g9ProgressCopyWrapsCompletelyAt200Percent` | النص المتوقع تغيّر | تغيّر متطلب | E01 |
| `StudentPolishHostTest` | `bacTabletDark200KeepsReadableWidth` | عرض القراءة على اللوحي 572dp، والمتوقع 640dp | **عيب محتمل في التخطيط** | يُراجع بصريًا في D01، ويُصلح في I-scripts |

## 2. Lint

| النوع | Error | Warning | أبرز التحذيرات |
|---|---|---|---|
| Debug | **0** | 84 | — |
| Release | **0** | 85 | `UnusedResources` 59، `UseKtx` 8، `GradleDependency` 6، `StaticFieldLeak` 2، `IconDuplicates` 2، `AutoboxingStateCreation` 2، `OldTargetApi`، `DataExtractionRules` |

## 3. حجم APK

| النوع | الحجم |
|---|---|
| Release (غير موقّع، R8 مع تقليص الموارد) | **9,121,868 بايت (8.70 MiB)** |
| Benchmark | 9,113,951 بايت |
| Debug | 39,746,747 بايت (37.9 MiB) |

## 4. الهاتف
Redmi Note 13 (Snapdragon 685، Android 15). **البدء البارد بالوسيط 449 ms** على 10 قياسات، والأقصى 696 ms. التفاصيل ولقطات «قبل» في `DEVICE.md`.

## 6. بعد إصلاحات S00 (للتحقق من عدم الانحدار)
| الأمر | النتيجة |
|---|---|
| `testDebugUnitTest` | 62 صنفًا، **535 اختبارًا** (491 قديم + 4 إصلاحات عاجلة + 38 توصيف + 2 مولّد متخطى عمدًا)، **0 فشل** |
| `testReleaseUnitTest` | 535، **0 فشل** |
| `lintRelease` | 0 Error، 86 Warning |
| Release APK | 9,121,868 بايت (دون تغيير) |

## 5. البيئة
- **JDK:** JBR 21.0.11، ويجب ضبط `JAVA_HOME` يدويًا.
- **Gradle:** 8.11.1. **AGP:** 8.9.2. **Kotlin:** 2.1.20.
- **غياب Python وNode:**
  - أداة الرندر السابقة (Playwright) لا تعمل، والبديل Chrome headless (مثبت).
  - **وحي SymPy في E03 سيحتاج Python.** هذا قرار تثبيت يُطلب في حينه.
