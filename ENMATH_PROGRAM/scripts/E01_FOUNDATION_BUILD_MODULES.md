# E01 — الأساس الهندسي: أدوات البناء والوحدات والحقن وأدوات الاختبار

| البند | القيمة |
|---|---|
| المسار | هندسة |
| البوابة القبلية | `G-ARCH`، و`S00` مغلق، وقرارات `D-001` و`D-002` و`D-016` و`D-020` |
| الأدوار القائدة | Architect، Kotlin/Compose Engineer، KMP Engineer |
| الأدوار المساندة | QA |
| الحجم | كبير |
| الفرع | `program/e01-foundation` |

## الهدف
بناء أرضية حديثة تسمح بإعادة البناء الآمن، **دون تغيير ما يراه المستخدم**:
- أدوات بناء محدّثة.
- وحدات بحدود مفروضة.
- جذر تركيب (Composition Root) حقيقي.
- أدوات اختبار ولقطات وقياس.

## المدخلات
- [ARCHITECTURE_PLAN.md](../ARCHITECTURE_PLAN.md) §1–§3 و§8 و§9 و§12.
- [QA_STRATEGY.md](../QA_STRATEGY.md) §1 و§5.
- مخرجات S00.

## الخطوات
1. **تحقق من الإصدارات الحالية** من صفحات الإصدارات الرسمية وقت التنفيذ: Kotlin، وAGP، وGradle، وCompose BOM، وNavigation 3، وRoom، وRoborazzi، وMaestro، وسياسة targetSdk في Google Play. سجّلها في `evidence/E01/VERSIONS.md`.
2. **Version Catalog وbuild-logic:**
   - أنشئ `gradle/libs.versions.toml`.
   - أنشئ Convention Plugins في `build-logic/`: `enmath.android.application`، و`enmath.android.library`، و`enmath.android.feature`، و`enmath.jvm.library`، و`enmath.compose`.
   - يُحذف `kotlinOptions` لصالح `compilerOptions`.
3. **الترقية المتدرجة** (Commit لكل خطوة، وبناء واختبار بعد كل منها):
   1. Kotlin مع Compose BOM، وإصلاح ترحيلات material3 1.5: Slider، وBottomSheet، وTopAppBar، و`LocalMotionScheme`.
   2. AGP 9 مع Gradle 9: Kotlin المدمج، وإزالة إضافة `kotlin-android`، وKSP.
   3. compileSdk وtargetSdk.
   - أي كسر في الاختبارات يُصلح في الخطوة نفسها.
4. **هيكل الوحدات** (ARCHITECTURE_PLAN §2):
   - أنشئ الوحدات بهيكل فارغ واختبار واحد لكل منها.
   - انقل الشيفرة النقية الموجودة إلى `:core:model` و`:core:common`: النماذج، و`LearningRules`، و`G9AnswerPolicy`، و`LocalGemsPolicy`.
   - **الباقي يبقى في `:app` مؤقتًا** (Strangler).
5. **فرض الحدود:**
   - إضافة أو مهمة تمنع `feature→feature`.
   - مهمة تمنع `android.*` في الوحدات النقية.
   - اختبار يفشل عند المخالفة.
6. **AppGraph:**
   - أنشئ صنف `ENMathApplication` مع `AppGraph`، وسجّله في الـ Manifest.
   - أنشئ واجهات للمخازن الحالية (`PlannerStore`، `FocusStore`، `Grade9StudyStore`…) تُنفّذ فوق `LocalDemoRepository` كمحولات (Adapters).
   - استبدل **كل** التحويلات الـ 42 `as? LocalDemoRepository` بحقن تلك الواجهات.
   - السلوك لا يتغير، واختبارات التوصيف من S00 تثبت ذلك.
7. **StrictMode في Debug:** فعّل كشف القراءة والكتابة على القرص. وثّق المخالفات الحالية في `evidence/E01/STRICTMODE.md`، وإزالتها من مهام E02.
8. **الاختبارات:**
   - اجعل اختبارات Robolectric جزءًا من `test` العادي، أي احذف الحاجة إلى علم `natureHostQa`.
   - صنّف الاختبارات الـ 12 الفاشلة: عيب، أو تغيّر متطلب، أو اختبار هش. أصلحها أو وثّقها.
   - أضف Roborazzi، مع لقطات للشاشات الرئيسية الحالية كخط أساس.
   - أعد تسمية الاختبارات المرتبة بحسب «المرحلة» إلى أسماء سلوكية، وانقلها بحسب الوحدة، دون حذف أي اختبار.
   - استبدل الاختبارات التي تقرأ نص الشيفرة المصدرية باختبارات سلوك.
9. **Baseline Profile:** وحدة `:benchmark` بمولّد Profile للرحلات الحالية. قس البدء البارد قبله وبعده.
10. **تنظيف آمن:**
    - احذف الشاشات الميتة: نحو 3.8 ألف سطر، وكل منها موثق في PROJECT_AUDIT UI6، بعد التحقق من عدم وجود أي استدعاء لها.
    - احذف أصول KaTeX غير المستخدمة.
    - احذف الصور غير المستخدمة والمكررة.
    - كل حذف في Commit مستقل، مع قائمة.
11. **CI:** مهمة `ciCheck`، وملف سير عمل إن أُقر `D-020`.

## المخرجات
- بناء حديث، ووحدات، وAppGraph، وصفر تحويلات.
- Roborazzi، وBaseline Profile، وStrictMode، وCI.
- `evidence/E01/`: `VERSIONS.md`، و`STRICTMODE.md`، و`BASELINE_STARTUP.md`، و`DELETED.md`، و`COMMANDS.md`.

## معايير القبول
`AC-E01-01` … `AC-E01-06`، و`AC-G-*`. واختبارات التوصيف من S00 كلها خضراء.

## الاختبارات
- كل الاختبارات الحالية.
- لقطات Roborazzi الأساسية.
- رحلتا `J01` و`J08` يدويًا أو بـ Maestro على الهاتف، للتحقق من عدم تغير السلوك.

## توقّف واسأل
- إذا تطلبت مكتبة ما رفع minSdk (`D-016`).
- إذا تعذرت ترقية AGP 9 بسبب اعتمادية.
- قبل حذف أي ملف لم يرد في قائمة PROJECT_AUDIT.
