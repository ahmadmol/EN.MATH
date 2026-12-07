# خط الأساس قبل تعديل شيفرة التطبيق

- المهمة `SCRIPT_EXECUTION`، Section 01 / Script 01. ضوابط Section 12 تُستخدم في تدقيق الأساس وسلامة البيانات والبناء.
- الشجرة `D:/ENMATH/EN.MATH`، الفرع `codex/avatar-ui-polish-2026-11-07`، وHEAD `679a83c` بتاريخ 2026-11-15 (دمشق). القياس على HEAD مع تعديلات العمل أدناه.
- `AGENTS.md` غير موجود في الجذر أو في الملفات المفهرسة أو قواعد المجلد الأب المكتشفة. لم تُعثر على مهارة `enmath-grade9` مثبتة. قُرئت المرفقات الخمسة، ومنها `AGENTS_rules.txt` و`SKILL_instructions.txt` كمراجع، وملفات 00 و01 و12 كمواصفات. طلب المستخدم يحكم نطاق التنفيذ وحالات التقرير.
- Android SDK في `C:/android_sdk`. فشلت محاولة اكتشاف مهام Gradle باستخدام JBR 25.0.4، ونجحت بإعادة التشغيل على JBR 21.0.11. عُثر على هاتف 23129RAA4G ‏(Android 15) بالإصدار 1.1.1/8 القابل للتصحيح. قُيّد ADB بالجهاز الفعلي.
- القيم من Gradle هي `com.ahmadmol.enmath` و1.1.1/8 وminSdk 24 وcompile/target 35. Debug هوية الحزمة الأصلية، وRelease بلا signing config، وw1Qa يستخدم debug مع اللاحقة `.w1qa` وversionCode افتراضي 2.
- البنية الموجودة `MainActivity → ENMathApp → studentGraph/teacherGraph → Compose + ViewModels → repositories`. يربط `StudentScope` مالكًا ومرحلة وإصدارًا وجيل جلسة. يخزن `LocalLearnerStore` ملفًا نشطًا وضيفًا لكل مرحلة ولقطة مستقلة لكل UUID. الأسماء الثابتة للمخازن وسجل الجواهر والعقود موثقة في التقرير المرافق.
- فجوة FND-21 قبل الإصلاح. فحص الجيل ومزامنة الحفظ في المستودعات الفرعية منفصلان عن قفل تبديل الملف. بعض تحويلات `LocalDemoRepository` تستدعي transform قبل الحفظ بدون إعادة فحص النطاق بعد التحويل. `AppViewModel` يتحقق من التذكرة ثم يحصل على نطاق من قراءة StateFlow أخرى.
- فجوة FND-18/FND-32 قبل الإصلاح. كلا الدرسين التجريبيين G9 يمران من `lesson/{id}` في Release، وكسور `g9/practice` والمشغّل والألعاب تملك حراسة غير متناسقة. مصفوفة المحتوى تسجل L01/L03 ‏`PENDING_REVIEW/PENDING_RIGHTS` وجميع الصفوف `release_ready=false`. تطبيق البكالوريا يعرض الدروس التجريبية مستقلة عن فهرس الكتب، مع وجود مسارات مباشرة للدرس والتدريب.
- فجوة FND-13 قبل الإصلاح. شاشات مصادقة demo مسجلة في الجذر؛ `AuthViewModel` يمنع العمليات في Release لكن التسجيل يحتاج قيد بناء أيضًا.
- مواضع التعديل المستهدفة هي حدود المستودعات والجلسة وسياسة نشر المحتوى، مع توصيلها بمدخل القائمة والبحث والمسار المباشر. التحقق من الترقية على الهاتف يتوقف عند الهوية والتوقيع وملاءمة مسار اختبار اصطناعي.

## جرد المستودع

| المجال | الدليل في الشجرة قبل التعديل | التقييم الأولي |
|---|---|---|
| الحسابات والضيوف | `LocalLearnerStore` ينشئ UUID ويحفظ `StudyStage` والملف النشط. إعادة اختيار ضيف المرحلة تعيد UUID السابق. `LocalDemoRepository` يفتح لقطة المالك ويزيد الجيل عند التفعيل والخروج. | موجود، مع فجوة عند اعتماد كتابة متأخرة |
| التخزين والملفات | `LocalLearnerStore` و`ProductCodec` يقرآن مخازن v1. `Grade9Files` يستخدم SAF وإذن قراءة URI مستمرًا. `PlannerRepository` و`SourceWorkspaceRepository` و`FocusSessionRepository` مخازن مستقلة. | موجود، تحديث حقيقي على الهاتف لم يُجرَ |
| التاسع | `G9SourceCatalog`، 32 موضوعًا في 10 وحدات. `Grade9StudyRepository` يحفظ مسودة ونتائج الكسور. `NaturePracticeRepository` يحفظ النشاط الآخر في مستند مستقل. `G9LearningPlayer` موجود في الشجرة قبل التنفيذ. | موجود، بعض مسارات التجربة كانت متاحة في Release |
| البكالوريا | `BacSourceCatalog`، كتابان و14 وحدة و63 موضوعًا. التدريب التجريبي يستخدم `QuizViewModel` و`SavedStateHandle`، ونتائجه في `ProductState.attempts`. | مسار وفهرس موجودان، اعتماد الطبعات والحفظ الدائم للمسودة الطويلة معلقان |
| المعلّم والواجبات | `teacherGraph` و`TeacherViewModel`، و`ProductCodec` للصفوف والأسئلة والتسليمات المحلية. الهوية القديمة التجريبية تتطلب بناءً قابلًا للتصحيح. | موجود، اختبار توافق المضيف ممكن |
| التقدم والجواهر | `StudentCatalog.completed/attempts`، `StudentLearningProgressEngine`، و`SQLiteLocalGems` بمالك وبمفتاح مكافأة. `AppViewModel` يعيد تسليم أحداث المكافأة المثبتة محليًا. | موجود، اختبار ترقية المحفظة على هاتف معلق |
| المزامنة | `StudentCloudSync` عقود وتحقق من الملكية. Manifest الرئيسي يعلن Launcher، مع `allowBackup=false`، دون مرشح روابط محتوى أو إذن إنترنت صريح. | التخزين والهوية محليان |

## مسارات التنقل من تسجيلات الشيفرة

التصنيف أدناه مراجعة ثابتة لـ`ENMathApp.kt` و`ProductGraphs.kt` و`Routes.kt` واستدعاءات الواجهات في الشجرة، مع توضيح تغيير الإتاحة الناتج عن Section 01. الوصول الفعلي إلى المسارات المختبرة مذكور في تقرير الاختبار.

| المسارات | Debug / w1Qa | Release بعد التعديل |
|---|---|---|
| Splash وOnboarding | الدخول المحلي يسبق NavHost، مع تسجيل الوجهات القديمة أيضًا | الدخول المحلي، والوجهات القديمة تبقى للتوافق |
| `started` و`login` و`account-choice` و`register-student` و`register-teacher` و`verify` و`forgot` و`new-password` | دخول demo داخلي من شاشة الهوية | الوجهات القديمة تعيد المستخدم إلى الرسم المحلي عند وجود جلسة |
| `main` و`home` و`study` و`tools` و`progress` و`profile` | مداخل الطالب لكل مرحلة | مداخل الطالب لكل مرحلة |
| `book/{id}` و`topic/{id}` و`lesson/{id}` و`search` و`study/catalog` و`g9/reference/{id}` | فهرس المرحلة ومداخلها المؤهلة. بعض الأسماء القديمة تُقبل للتوافق | الفهرس والمرجع، والهوية والمرحلة تتحكمان في الوصول |
| `study/demo` و`demo/book/{id}` ودرس/تدريب demo للبكالوريا | مسار تجريبي موجود | لا يبدأ درس أو تدريب demo. نتائج محاولات المالك المؤكدة تُقرأ من المسار التاريخي |
| `g9/player/{id}` و`g9/practice` وNature practice و`qa/practice/{id}` و`qa/result/{id}` و`qa/review` | L01/L03 وفق معرّف المرجع، وبنك الـ192 سؤالًا في Debug فقط. تحميل الأصول قيد إضافي على المسار | المسارات المباشرة لبدء هذه التجارب و`qa/*` ترفض الوصول. رابط درس L01/L03 يفتح المرجع |
| `g9/result/{id}` و`g9/nature-result/{id}` و`practice/{id}/result?attempt={attempt}` | نتائج الملف النشط فقط | نتائج تاريخية مملوكة للملف. لا زر لإعادة بدء تدريب غير متاح |
| `g9/algebra-race` و`g9/fraction-ship` | مدخل اختبار خارجي عبر `enmath_qa_route` بعد تفعيل التاسع. ليس تبويبًا أو رابطًا من تجربة الطالب الحالية | وجهات مسجّلة تحجب الألعاب، والـextra مهمل |
| `g9/algebra` و`g9/geometry` و`g9/exercises` و`g9/source` و`g9/help` و`g9/activity` و`g9/goal/{id}` | رسومات فرعية للتاسع، بعضها وصلات ثانوية أو قديمة | تبقى تحت سياق التاسع. بعض المداخل من الواجهات الأقدم، فلا تعدّ واجهة مصرحًا بوصولها لمجرد التسجيل |
| `g9/files` و`g9/file/{id}` و`library` و`planner` و`focus` و`focus/lesson/{id}` | أدوات محلية، ملفات G9 للمرحلة نفسها | الأدوات المحلية متاحة. الرابط المفقود أو إذن الملف المسحوب له مسار خاص في قارئ الملفات |
| `training` و`review` و`review/history` و`progress/streak` و`progress/activity` و`progress/coverage` و`progress/book/{id}` و`progress/unit/{id}` و`study/review/{id}` و`study/laws` | قوائم تقدم ومراجعات ومعرّفات قديمة | متاحة ضمن السياق حين توجد وصلة فعلية، مع نتائج تاريخية وإتاحة مرجعية منفصلة |
| `solver` و`solver/history` و`solver/solution/{id}` و`explore` و`solver/scan` | الحل والرسم والسجل لهم مداخل. `solver/scan` وجهة توافق تعود إلى الحل | نفس العقد. لا مدخل OCR. `Routes.Solution` ثابت واجهة بلا تسجيل مطابق مستقل في الرسم الحالي |
| `gems/wallet` و`gems/review` و`profile/avatar` و`settings` و`notifications` | مداخل من الطالب، وفق ملكية المحفظة وبيانات الجلسة | نفس المداخل المحلية المشروطة بالمالك |
| `assignments` و`assignments/{id}` و`assignments/{id}/work` و`assignments/{id}/result` | سياق demo يدعم واجبات موجودة. الحساب المحلي UUID يملك لقطة منفصلة | الوجهات موجودة وفق بيانات الملف. لا توزيع سحابي للواجبات |
| `content/status` و`student/privacy` و`student/help` | معلومات الطالب في الرسم، ومدخلها من الملف أو المساعدة إذا استدعته الواجهة | نفس صفحات المعلومات |
| `teacher-main` و`teacher` و`teacher/reference/*` و`teacher/classes[/…]` و`teacher/assignments[/…]` و`teacher/resources` و`teacher/profile` و`teacher/settings` و`teacher/notifications` | الرسم التجريبي بعد الدور الداخلي. ملفات الطالب المحلية لا ترث بيانات المعلّم | رسم المعلّم التجريبي غير مسجّل في Release |

## ناتج git status --short قبل العمل

```text
 M app/src/androidTest/java/com/ahmadmol/enmath/AppFlowTest.kt
 M app/src/hostQa/kotlin/com/ahmadmol/enmath/Grade9JourneyHostRuntimeTest.kt
 M app/src/hostQa/kotlin/com/ahmadmol/enmath/ModernStudentHostTest.kt
 M app/src/hostQa/kotlin/com/ahmadmol/enmath/StudentLearningProgressHostTest.kt
 M app/src/main/java/com/ahmadmol/enmath/MainActivity.kt
 M app/src/main/java/com/ahmadmol/enmath/core/data/LocalDemoRepository.kt
 M app/src/main/java/com/ahmadmol/enmath/core/data/MathInput.kt
 M app/src/main/java/com/ahmadmol/enmath/core/data/ModernContent.kt
 M app/src/main/java/com/ahmadmol/enmath/core/data/ModernStudentRepository.kt
 M app/src/main/java/com/ahmadmol/enmath/core/data/StudentLearningProgress.kt
 M app/src/main/java/com/ahmadmol/enmath/core/design/EntryDesign.kt
 M app/src/main/java/com/ahmadmol/enmath/core/design/ModernStudentDesign.kt
 M app/src/main/java/com/ahmadmol/enmath/core/design/StudentSourceDesign.kt
 M app/src/main/java/com/ahmadmol/enmath/core/design/Theme.kt
 M app/src/main/java/com/ahmadmol/enmath/core/navigation/ENMathApp.kt
 M app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt
 M app/src/main/java/com/ahmadmol/enmath/core/navigation/Routes.kt
 M app/src/main/java/com/ahmadmol/enmath/features/auth/LocalIdentityScreen.kt
 M app/src/main/java/com/ahmadmol/enmath/features/auth/LocalOnboarding.kt
 M app/src/main/java/com/ahmadmol/enmath/features/courses/SourceCurriculumScreens.kt
 M app/src/main/java/com/ahmadmol/enmath/features/onboarding/OnboardingScreens.kt
 M app/src/main/java/com/ahmadmol/enmath/features/planner/PlannerScreen.kt
 M app/src/main/java/com/ahmadmol/enmath/features/solver/WorkspaceScreens.kt
 M app/src/main/java/com/ahmadmol/enmath/features/student/Grade9Experience.kt
 M app/src/main/java/com/ahmadmol/enmath/features/student/Grade9LearningScreens.kt
 M app/src/main/java/com/ahmadmol/enmath/features/student/ModernJourneyHome.kt
 M app/src/main/java/com/ahmadmol/enmath/features/student/ModernStudentScreens.kt
 M app/src/main/res/values-ar/entry_strings.xml
 M app/src/main/res/values/themes.xml
 M app/src/test/java/com/ahmadmol/enmath/ModernStudentExperienceTest.kt
 M app/src/test/java/com/ahmadmol/enmath/StudentLearningCycleTest.kt
?? CONTENT_APPROVAL_MATRIX.csv
?? ENMATH_CLAUDE_MASTER_PLAN_PROMPT_AR.md
?? IMPLEMENTATION_TRACEABILITY.md
?? app/src/androidTest/java/com/ahmadmol/enmath/FocusSessionUiTest.kt
?? app/src/main/java/com/ahmadmol/enmath/core/data/FocusSessionModels.kt
?? app/src/main/java/com/ahmadmol/enmath/core/data/FocusSessionRepository.kt
?? app/src/main/java/com/ahmadmol/enmath/core/data/G9AnswerPolicy.kt
?? app/src/main/java/com/ahmadmol/enmath/core/design/CompanionJankProbe.kt
?? app/src/main/java/com/ahmadmol/enmath/core/design/CompanionMotion.kt
?? app/src/main/java/com/ahmadmol/enmath/features/focus/
?? app/src/main/java/com/ahmadmol/enmath/features/student/AlgebraRaceGame.kt
?? app/src/main/java/com/ahmadmol/enmath/features/student/FractionShipGame.kt
?? app/src/main/java/com/ahmadmol/enmath/features/student/G9LearningPlayer.kt
?? app/src/main/res/drawable-nodpi/bg_companion_select.png
?? app/src/main/res/drawable-nodpi/bg_dark_base.png
?? app/src/main/res/drawable-nodpi/bg_onboarding_companions.png
?? app/src/main/res/drawable-nodpi/bg_onboarding_math.png
?? app/src/main/res/drawable-nodpi/bg_onboarding_plan.png
?? app/src/main/res/drawable-nodpi/bg_splash_night.png
?? app/src/main/res/drawable-nodpi/bg_stage_selection.png
?? app/src/main/res/drawable-nodpi/bg_success.png
?? app/src/main/res/drawable-nodpi/companion_lama.png
?? app/src/main/res/drawable-nodpi/companion_lama_celebration.png
?? app/src/main/res/drawable-nodpi/companion_lama_encouragement.png
?? app/src/main/res/drawable-nodpi/companion_lama_greeting.png
?? app/src/main/res/drawable-nodpi/companion_lama_success.png
?? app/src/main/res/drawable-nodpi/companion_lama_thinking.png
?? app/src/main/res/drawable-nodpi/companion_muadh.png
?? app/src/main/res/drawable-nodpi/companion_muadh_celebration.png
?? app/src/main/res/drawable-nodpi/companion_muadh_encouragement.png
?? app/src/main/res/drawable-nodpi/companion_muadh_greeting.png
?? app/src/main/res/drawable-nodpi/companion_muadh_success.png
?? app/src/main/res/drawable-nodpi/companion_muadh_thinking.png
?? app/src/main/res/drawable-nodpi/companion_omar.png
?? app/src/main/res/drawable-nodpi/companion_sara.png
?? app/src/main/res/drawable-nodpi/companion_waseem.png
?? app/src/main/res/drawable-nodpi/companion_waseem_celebration.png
?? app/src/main/res/drawable-nodpi/companion_waseem_encouragement.png
?? app/src/main/res/drawable-nodpi/companion_waseem_greeting.png
?? app/src/main/res/drawable-nodpi/companion_waseem_success.png
?? app/src/main/res/drawable-nodpi/companion_waseem_thinking.png
?? app/src/screenshotTest/kotlin/com/ahmadmol/enmath/FocusSessionPreviews.kt
?? app/src/test/java/com/ahmadmol/enmath/FocusSessionTest.kt
?? app/src/test/java/com/ahmadmol/enmath/G9FourHourInspectionTest.kt
?? app/src/test/java/com/ahmadmol/enmath/G9StationFaceTest.kt
?? docs/CHARACTER_PERF_SPRINT_2026-11-11/
?? docs/ENMATH_FINAL_MASTER_PLAN/
?? docs/ENMATH_PROJECT_ANALYSIS_AR.md
?? docs/FOCUS_SESSION_1_1_1/
?? docs/FOCUS_SESSION_ACCEPTANCE/
?? docs/G9_4H_INSPECTION/
?? docs/G9_FINAL_MASTER_EXECUTION/
?? docs/G9_VISUAL_ACCEPTANCE/
?? docs/STUDENT_COMPACT_UI_2026-11-11/
?? docs/STUDENT_FINAL_POLISH_2026-11-11/
?? tools/process_companions.cs
?? tools/process_companions.exe

```
