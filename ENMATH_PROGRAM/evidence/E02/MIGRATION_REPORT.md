# E02 — تقرير الترحيل (AC-E02-01، AC-E02-02)

**ما يحدث عند أول تشغيل للنسخة الجديدة:** `AppGraph.create` يفتح `enmath.db` (Room 3، الإصدار 1)، ثم يشغّل `LegacyImporter` في الخلفية على `Dispatchers.IO`. الشاشات الحالية تبقى تقرأ SharedPreferences كما هي (AD-10). Room نسخة مطابقة تُحدَّث كلما تغيّر المصدر، ولا تصبح مصدر الحقيقة إلا عندما تنتقل الشاشات إليها في I-scripts.

**ضمانات المصدر:**
- المستورد يقرأ عبر `getAll()` فقط، ولا يكتب ولا يحذف أي ملف قديم. الاختبار يقارن SHA-256 لكل ملف قبل الاستيراد وبعده.
- كل ملف شخصي يُكتب في معاملة واحدة. الاختبار يقتل العملية بعد مسح الملف وقبل كتابته (`profile:<id>:cleared`)، ثم يستأنف: النتيجة مطابقة بلا تكرار.
- التشغيل الثاني لا يغيّر شيئًا (بصمة المصدر في `migration_journal`). وتغيّر ملف واحد يعيد استيراد صاحبه فقط.
- الملف الشخصي المحذوف بتأكيد مزدوج له شاهد في `deleted_profile`، فلا يعيده أي استيراد لاحق.

## 1. اللقطة `multi-profile` (أربعة ملفات، جواهر، إعدادات)

**124 حقلًا، كلها مطابقة، 0 اختلاف.** الجدول الكامل (الملف، العائلة، الحقل، القيمة القديمة، القيمة في Room، النتيجة) في [`migration-fields-multi-profile.tsv`](migration-fields-multi-profile.tsv). يولّده `LegacyImporterTest.multiProfileMigratesFieldByFieldAndLeavesSourceUntouched` في `core/data/build/reports/e02/`.

| العائلة القديمة | الحقول المقارنة | إلى أين في Room |
|---|---:|---|
| `enmath_local_identities_v1` (السجل) | 24 | `profile` (المعرّف، الاسم، المرحلة، الزائر، الرفيق، تاريخ الإنشاء)، و`session_state` (الملف النشط) |
| المستند الحرفي لكل عائلة | 32 | `legacy_document` (JSON كما هو + SHA-256 + الإصدار) |
| `enmath_learner_*` | 10 | `profile`، و`learning_event` (الدروس المكتملة والمحاولات) |
| `enmath_plan_v1_*` | 21 | `planner_task` |
| `enmath_focus_v1_*` | 15 | `focus_session` |
| `enmath_g9_study_v1_*` | 10 | `learning_event`، `item_response`، `session_draft`، `saved_file` |
| `enmath_g9_nature_pilot_v1_*` | 7 | `learning_event`، `mistake`، `session_draft` |
| `enmath_student_experience_v1_*` | 1 | `profile.companionId` |
| إعدادات الجهاز (`enmath_demo`) | 4 | DataStore `enmath_settings`: الثيم، اللغة، التهيئة، إشعار الزائر |

**عدد الصفوف** (يطابق README اللقطة): 4 ملفات، 5 أحداث تعلّم، 3 مسودات، 3 مهام خطة، 3 جلسات تركيز، ملف SAF واحد، خطأ واحد.

**الجواهر:** لا تُنسخ. الملف `enmath_local_gems_v1.db` يبقى كما هو خلف `GemsLedger`. التطابق في [`GEMS_PARITY.md`](GEMS_PARITY.md).

## 2. اللقطة `legacy-demo-account` (حساب بريد تجريبي قبل W1)

لا سجل هويات فيها، فلا يُنشأ أي ملف شخصي. الحسابان يذهبان إلى `legacy_quarantine` بحالة `PENDING`:

| المصدر | قابل للتأكيد؟ | السبب |
|---|---|---|
| `enmath_personal_<hash>` | نعم | المالك في المستند يطابق مفتاح التخزين، بالقواعد نفسها في `LocalLearnerStore.confirmedWallet` |
| `enmath_demo` (الحالة القديمة المشتركة) | لا | لا يُثبت ملكية ملف بعينه |

الملفات لم تتغير (SHA-256). **شاشة القرار لم تُبنَ** لأنها واجهة جديدة، والواجهات محجوبة حتى `G-D3`. البيانات محفوظة وجاهزة للشاشة.

## 3. القراءة المتسامحة (AC-E02-03)

| الحالة | السلوك | الاختبار |
|---|---|---|
| مستند `version` أحدث من 1 | يُحفظ حرفيًا بحالة `NEWER_READ_ONLY` ولا يُفسَّر. في التطبيق الحالي تظهر الخطة «غير متاحة» ويُرفض الحفظ، فلا يُكتب فوقه | `LegacyImporterTest.newerCorrupt…`، `LegacyMirrorAndToleranceTest.aNewerPlannerDocument…` |
| سجل هويات أحدث | شاشة الاسترداد الحالية تعرض سبب «إصدار أحدث» بدل «تالف». الملف لا يُلمس | `aNewerRegistryStopsStartup…` |
| JSON تالف أو مالك مختلف | `CORRUPT_PRESERVED`، يُحفظ حرفيًا ولا يمنع بقية الاستيراد | `newerCorrupt…` |
| `enmath.db` من إصدار أحدث | لا يُفتح ولا يُرقّى. التطبيق يعمل على التخزين القديم | `SchemaAndSettingsTest.aDatabaseFromANewerVersion…` |
| قاعدة الجواهر بـ `user_version` أحدث | تُفتح للقراءة فقط، وأي كتابة ترمي `NewerDataReadOnlyException` | `GemsLedgerTest.aFileFromANewerVersion…` |
| أسماء عربية تالفة الترميز | تُصلَح في `profile.displayName` عبر `ArabicMojibake.repair` (B-03)، والمستند الحرفي يبقى كما هو | `mojibakeNamesAreRepaired…` |

كل `require(version == 1)` في `:app` (9 مواضع) صار `LegacySchema.supported(...)`. و`onUpgrade` في الجواهر صار سلّم ترحيل لا يرمي.

## 4. المخطط (AC-E02-01)

- Room 3 بـ 20 جدولًا (ARCHITECTURE_PLAN §4.1 + جداول الترحيل: `legacy_document`، `migration_journal`، `legacy_quarantine`، `deleted_profile`). المخطط المصدَّر في `core/data/schemas/…/1.json`.
- `SchemaAndSettingsTest.exportedSchemaV1MatchesTheEntities` يفتح المخطط المحفوظ عبر `MigrationTestHelper` ويطابقه مع الكيانات. لا ترحيل Room بعد لأن هذا هو الإصدار الأول. أي إصدار لاحق يضيف اختبار ترحيل من 1.
- كل جدول خاص بملف شخصي مربوط بـ `profile` بـ `ON DELETE CASCADE`.
