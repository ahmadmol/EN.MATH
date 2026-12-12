# تغييرات Section 01 ونتائج التحقق

**الإصدار المقصود** EN.MATH 1.1.1/8 على الشجرة الموثّقة في [خط الأساس](BASELINE_AUDIT.md). يعتمد التسليم حالات [FND-01 إلى FND-36](FND_01_36_ACCEPTANCE_MATRIX.md).

## التغييرات

| الملفات | العمل المنفّذ |
|---|---|
| `core/data/StudentSession.kt`، `LocalDemoRepository.kt`، `StudentCatalog.kt`، `core/AppViewModel.kt` | تثبيت نطاق الطالب والتذكرة من لقطة واحدة وإعادة التحقق عند اعتماد الكتابة. يقفل فحص الملكية النهائي مع تفعيل الملف والخروج. التخزين المقيّد يرفض أمرًا غيّر الجيل أو تعديلًا ينسب تسليمًا جديدًا إلى طالب آخر. |
| `core/data/PlannerRepository.kt`، `SourceWorkspaceRepository.kt`، `FocusSessionRepository.kt`، `ModernStudentRepository.kt`، `Grade9StudyRepository.kt`، `NaturePracticeRepository.kt` | استخدام قيد اعتماد الكتابة لنفس UUID والمرحلة والجيل. إبقاء المخرجات المتخصصة عند تبدّل المالك أو فشل التخزين. حماية مدخل كتابة التجارب في مخازن G9. |
| `core/data/StudentContentManifest.kt`، `LearningRepository.kt` | تحديد بوابة الأنشطة، وقنوات التجارب وحالة البناء من Android. تجربة BAC المتاحة داخليًا منفصلة عن فهرس الكتب. حفظ قراءة محاولة مالكها من النسخة المحفوظة بعد إغلاق الإتاحة. |
| `core/localgems/LocalGemsCoordinator.kt` | إعادة تسليم حدث عالق تحت قواعد المحتوى التي كانت سارية عند حفظه. مفاتيح السجل وحساب المكافأة محفوظان. |
| `core/navigation/ENMathApp.kt`، `ProductGraphs.kt` | بوابة فعلية بعد الانتقال لمسارات QA والألعاب وG9 والمحتوى التجريبي ووجهات المصادقة. إرجاع طلبات معرف/مرحلة غير مسموحة إلى المنهج. تعريف مداخل المعلّم التجريبية داخل القنوات الممكّنة. |
| `features/courses/BacSourceScreens.kt`، `SourceCurriculumScreens.kt`، `features/search/SourceSearchScreen.kt` | إتاحة فهرس المرحلتين والمرجع في Release، وإظهار حالة «مرجع مفهرس». عرض مدخل BAC التجريبي والعناصر المرتبطة في القناة الداخلية. |
| `features/student/ModernJourneyHome.kt`، `ModernStudentScreens.kt`، `Grade9Experience.kt`، `DualStageExperience.kt`، `Grade9LearningScreens.kt`، `NaturePracticeScreens.kt` | ربط التسميات وإجراءات البدء والاستئناف والإعادة بالبوابة. إبقاء النتائج التاريخية المملوكة قابلة للقراءة، وتجنب نجاح مرئي عند طلب نتيجة غير موجودة. |
| `FoundationContractsTest.kt`، `FoundationRouteHostTest.kt`، `NaturePracticeReleaseHostTest.kt` | حالات UUID والضيف والتبديل وتأخر الحفظ والنتائج المملوكة، ومدقق مراجع Manifest، ومسارات بدء QA، وفحص إتاحة البناء من حزمة موارد Release. |
| `StudentLearningProgressHostTest.kt` | تعديل عينة Release لتستخدم قيد البناء الحقيقي، وتوقع المرجع المفهرس عند اختيار درس الكسور المعلق اعتماده. كان الاختبار السابق يتوقع بدء اللاعب من Release. |
| ملفات `docs/ENMATH_EXECUTION/01_FOUNDATION/` الخمسة | خط الأساس والمصفوفة والعقود والأدلة وتسليم المرحلة التالية. |

لا توجد عملية ترحيل ضمن هذا التعديل. مفاتيح المخازن و`applicationId` ونسخة التطبيق وUUIDs وقواعد الجواهر مستقرة. التغييرات في الشاشات مرتبطة بإتاحة القائمة/الأهلية والنتائج. مكونات التصميم وأصول المنهج الأصلية خارج تعديل Section 01.

## خط الأساس قبل تعديل التطبيق

- بيئة التنفيذ `JAVA_HOME=C:\Users\molha\.jdks\jbr-21.0.11`. فشل أول اكتشاف للمهام على 25.0.4 قبل الدخول إلى البناء.
- أمر الاكتشاف `gradlew.bat :app:tasks --all --offline --console=plain` أعطى مهام Debug وRelease وw1Qa، و`signingReport`.
- أمر الأساس `gradlew.bat --offline --console=plain :app:testDebugUnitTest :app:testReleaseUnitTest :app:lintDebug :app:lintRelease :app:assembleDebug :app:assembleRelease :app:signingReport -PnatureHostQa=true`.
- `testDebugUnitTest` **FAIL**. نفّذ 537 اختبارًا مع 13 إخفاقًا. `assembleDebug` وصل إلى UP-TO-DATE، و`signingReport` طبع التوقيعات. توقف أمر الأساس عند فشل Debug، لذا بقية فحوص الأساس غير المكتملة لا تحتسب كنجاح.

| إخفاقات Debug قبل العمل | الاختبارات |
|---|---|
| `ModernStudentHostTest` ×6 | `allTenToolsOpenRealDestinations`، `unitScreenStartsWithLessonsAndKeepsPlanActionSecondary`، `everyRootHasAReadableSelectedStateAt200PercentInBothLanguages`، `sixQuestionQaFlowSavesWrongTextHintsAndTeacherReviewWithoutRewards`، `avatarSelectionPersistsAcrossHomeProfileAndASecondAccount`، `grade9LocalCreateCompanionLogoutAndReturnToSavedProfile` |
| `NaturePracticeHostRuntimeTest` ×4 | `light150Runtime`، `light200Runtime`، `dark150Runtime`، `dark200Runtime` |
| `StudentLearningProgressTest` ×1 | `noFakeUnitPercentageTruthfulAvailablePracticeFraction` |
| `StudentPolishHostTest` ×2 | `g9ProgressCopyWrapsCompletelyAt200Percent`، `bacTabletDark200KeepsReadableWidth` |

## التحقق بعد التغيير

```powershell
$env:JAVA_HOME = 'C:\Users\molha\.jdks\jbr-21.0.11'
.\gradlew.bat --no-daemon --max-workers=1 --continue --offline --console=plain `
  '-Dorg.gradle.jvmargs=-Xmx3200m -Dfile.encoding=UTF-8' `
  '-Pkotlin.compiler.execution.strategy=in-process' '-PnatureHostQa=true' `
  :app:assembleDebug :app:assembleRelease :app:assembleW1Qa `
  :app:testDebugUnitTest :app:testReleaseUnitTest :app:lintDebug :app:lintRelease
```

صُحح خطآ ترجمة أثناء التنفيذ في ربط حالة الإتاحة بشاشة المنهج وفي صياغة تعبير Kotlin. محاولة البناء بثلاثة مترجمات متوازية استنفدت الذاكرة. أمر التحقق أعلاه يشغّل مترجمًا واحدًا داخل Gradle من دون تغيير إعدادات المستودع.

<!-- RESULTS -->

## فحص قاعدة الجواهر الاصطناعي

**PASS**. استُخدم `sqlite3 -bail :memory:` مع المخطط الفعلي `app/src/main/assets/local_gems/schema.sql`. أُنشئ مالكان اصطناعيان، وكُتب مفتاح المكافأة مرتين للمالك الأول باستخدام `INSERT OR IGNORE`، ثم كُتب للمالك الثاني. اختُبرت معاملة عدّلت الرصيد ثم `ROLLBACK`. طابقت المخرجات المتوقعة حرفيًا.

```text
synthetic-a|20|1
synthetic-b|15|1
ok
```

آخر سطر ناتج `PRAGMA integrity_check`. هذا فحص مستقل لقواعد SQL، إضافة إلى اختبارات سياسة الجواهر ومنسقها على JVM.

## التوقيع والجهاز والترقية

- الجهاز الفعلي 23129RAA4G بنظام Android 15. الحزمة المثبّتة `com.ahmadmol.enmath`، الإصدار 1.1.1/8، قابلة للتصحيح.
- قراءة شهادة APK المثبّت عبر ADB و`apksigner verify --print-certs` أعطت SHA-256 ‏`870a93498b597d9d32abd030b433f924184d1c384f0e940f6f9da85c20700f63`. تطابق شهادة Debug في `signingReport`. إعداد توقيع Release يخرج `Config: null`. w1Qa بنفس إعداد توقيع Debug وله هوية مستقلة.
- ترقية Release ‏**BLOCKED** ‏`BLOCKED_SIGNING_MATCH`. لم يحدث تحديث فوق الحزمة القائمة. اختبار معادلة ملفات وترقية حقيقية باستخدام كامل عينة Q01 يتطلب نسخة موقّعة ومسار اختبار اصطناعي.
- الاختبارات على المضيف تستخدم بيانات اصطناعية. فحص الهاتف اقتصر على بيانات النظام والحزمة وشهادتها أثناء التحقيق. لا يعادل جهاز المضيف اختبار وضع الطيران، توافق URI بعد تحديث، قتل العملية، أو دورة معلّم من البداية إلى النهاية.

## فحص محتويات الحزم

فُحصت الحزم الناتجة باستخدام `aapt dump badging` وفتح فهرس ZIP، ثم `apkanalyzer dex packages --defined-only` على Release.

| الحزمة | الهوية والنسخة | أصول `assets/content` |
|---|---|---|
| Debug | `com.ahmadmol.enmath`، 1.1.1/8، debuggable | `g9/nature_numbers_pilot.json` و`g9_original_draft_v1.json` |
| Release | `com.ahmadmol.enmath`، 1.1.1/8، بدون debuggable | لا أصول تحت هذا المسار |
| w1Qa | `com.ahmadmol.enmath.w1qa`، 1.1.1-w1qa/2، debuggable | `g9/nature_numbers_pilot.json` |

غياب أصول بنوك JSON ‏**PASS** في الفحص المباشر. فحص DEX أظهر `Grade9Pilot` و`Grade9NatureLesson` و`DemoContent` و`BaseDemoContent` و`NaturePracticeGrader` و`OriginalDraftBank` ضمن حزمة Release. حراسة الوصول للتجارب مطبّقة، لكن معيار FND-31 المتعلق باستبعاد مادة QA/DRAFT من الحزمة ككل يبقى **FAIL**. إخراج تعريفات النشاط مع إبقاء قارئ النتائج المثبتة بنسختها يحتاج معالجة فصل المحتوى لدى Script 06، مع حالات توافق تاريخية.
