# ARCHITECTURE_PLAN — خطة إعادة هندسة EN.MATH

> **الحالة:** مسودة تنتظر اعتماد صاحب المنتج (بوابة `G-ARCH`).
> التشخيص في [PROJECT_AUDIT.md §7](PROJECT_AUDIT.md)، والمصادر التقنية في [RESEARCH_REPORT.md §5](RESEARCH_REPORT.md).

## 1. القرارات الكبرى (ملخص)

| # | القرار | البديل المرفوض الآن | السبب |
|---|---|---|---|
| AD-01 | **Android أصلي + Compose، مع وحدات مجال Kotlin نقية جاهزة لـ KMP** | الترحيل الفوري إلى KMP/CMP | لا طلب على iOS اليوم. التخزين وSAF والاختبار على الجهاز مرتبطة بـ Android. CMP ناضج (iOS مستقر منذ 1.8)، لكن تكلفته الآن اختبار وصيانة لمنصة بلا مستخدمين. الوحدات النقية تجعل الانتقال لاحقًا نقلًا لا إعادة كتابة |
| AD-02 | **تقسيم إلى وحدات Gradle بحسب الطبقة والميزة** | `:app` واحدة | فرض الحدود وقت الترجمة، وكسر الدورات، وتسريع البناء، وعزل المحركات |
| AD-03 | **UDF/MVI: لكل شاشة ViewModel يكشف `StateFlow<UiState>` ويستقبل `onIntent()`، والآثار الجانبية عبر `Channel<Effect>`** | ViewModel واحد للتطبيق، أو Circuit/Molecule | نمط موثق وبسيط وقابل للاختبار. المكتبات الأثقل لا تضيف قيمة هنا |
| AD-04 | **DI يدوي بـ Constructor Injection و`AppGraph` في صنف `Application`** | Hilt (لـ Android فقط) | يكفي لحجم المشروع، ولا يحتاج kapt أو KSP، ويبقى جاهزًا لـ KMP. يُعاد التقييم إن ظهرت حاجة: Metro لـ KMP. القرار `D-002` |
| AD-05 | **Navigation 3 بمفاتيح `@Serializable` ومكدس رجوع يملكه التطبيق** | Navigation 2 بمسارات نصية | أمان الأنواع، وحفظ الحالة، والرجوع التنبؤي، والمشاهد التكيفية، وتوفره في KMP |
| AD-06 | **Room** (النسخة 3 إن تأكد استقرارها مع KSP وقت التنفيذ، وإلا 2.8) **لوقائع التعلم + DataStore للإعدادات** | SharedPreferences مع كتل JSON | ترحيلات مُدارة، واستعلامات، ومعاملات ذرية، وFlow. القرار `D-006` |
| AD-07 | **سجل أحداث التعلم (Append-only) هو مصدر الحقيقة، والحالات المشتقة (الإتقان، XP، السلسلة) قابلة لإعادة الحساب** | تخزين الحالة النهائية فقط | ترحيل آمن، ومزامنة مستقبلية بلا تعارضات، وتدقيق، وإصلاح أخطاء الحساب بأثر رجعي |
| AD-08 | **محرك رياضيات خاص مكتوب بـ Kotlin النقي** (`:core:math`)، **وSymPy في CI فقط للتحقق من المحتوى** | Symja، mXparser، Giac، Chaquopy | الرخص (GPL، تجاري)، والحجم، وJava 21، وminSdk 31. ثم إن الخطوات المنهجية تفوق خطوات أي CAS عام تربويًا. القرار `D-008` |
| AD-09 | **المحتوى حزم JSON مُصدّرة بـ Schema v2، وحجب Release يتم وقت البناء** | المحتوى داخل Kotlin، والحجب وقت التشغيل | فصل المحتوى عن الشيفرة، وتحديث المحتوى دون إعادة كتابة، وضمان عدم تسرب المسودات |
| AD-10 | **ترحيل تدريجي (Strangler):** الوحدات الجديدة تُبنى بجانب القديمة، وكل شاشة قديمة تُحذف لحظة استبدالها | إعادة كتابة كاملة في فرع طويل | تقليل المخاطرة، وإبقاء التطبيق قابلًا للبناء والاختبار في كل Commit |

## 2. خريطة الوحدات المستهدفة

```
EN.MATH/
├─ build-logic/                 Convention plugins (android-library, feature, pure-kotlin, compose)
├─ gradle/libs.versions.toml    Version catalog (واحد)
├─ app/                          Application, AppGraph, NavDisplay root, MainActivity
├─ core/
│  ├─ common/        [JVM]      Result، Clock، IdGenerator، Dispatchers abstraction، Logger
│  ├─ model/         [JVM]      ProfileId، Stage، SkillId، ItemId… (value classes)، enums
│  ├─ math/          [JVM]      AST، Parser، Rational/Surd، Simplifier، Equivalence، Solvers، Calculus، GraphSampler، Verify، Speakable
│  ├─ content/       [JVM]      Content schema v2، SkillGraph، TemplateInstantiator (seeded)، ContentValidator، ContentRepository (interface)
│  ├─ learning/      [JVM]      ExerciseEngine (interactions + graders)، ItemSession state machine، HintLadder، FixQueue، PathEngine، Mastery (Elo)، Scheduler (FSRS)، Assessment
│  ├─ gamification/  [JVM]      XpPolicy، GemsPolicy (منقول)، StreakPolicy، QuestEngine، AchievementRules، EnergyPolicy (challenge-only)
│  ├─ data/          [Android]  Room DB، DAOs، Repositories impl، LegacyImporter، DataStore، ContentAssetSource، GemsLedger adapter، Outbox
│  ├─ designsystem/  [Android]  Tokens (لون/خط/شكل/مسافة/حركة/ارتفاع)، Theme(stage)، Components، MathLayout، Icons، Illustrations
│  ├─ ui/            [Android]  MathKeyboard، InteractionRenderers المشتركة، Companion، Celebration، EmptyStates
│  ├─ navigation/    [JVM]      NavKeys (@Serializable)، AccessPolicy (guard as domain)
│  └─ testing/       [JVM+And]  Fakes، Fixtures، Golden data، Roborazzi rules
├─ feature/
│  ├─ entry/          Splash، Onboarding، Stage، Profile create/pick، Guest، Companion
│  ├─ home/           Path (G9 journey / Bac readiness)، Daily mission، Units sheet
│  ├─ curriculum/     Books، Units، Lessons index، Reference/pages، Search
│  ├─ player/         Lesson flow (concept/example/practice/fix/summary) + كل InteractionRenderers
│  ├─ assessment/     Quiz، Unit test، Test-out، Mock exam، Marking simulator، Results
│  ├─ review/         Mistake notebook، Smart review، Fix station
│  ├─ games/          G1..G10 (كل لعبة sub-package)
│  ├─ tools/          Calculator، Solver (+Check my work)، Graph lab، History
│  ├─ progress/       Mastery map، Stats، Achievements، Streak/rhythm، Gems wallet/shop
│  ├─ planner/        Study plan (G9 weekly / Bac backward plan)، Focus timer
│  ├─ profile/        Profile، Companion room، Settings، Privacy/data export/delete، Help
│  └─ teacher/        (debugImplementation فقط حتى D-009)
└─ benchmark/         Macrobenchmark + Baseline/Startup profiles
```

**قواعد الاعتماد (يتحقق منها Lint مخصص، أو أداة مثل `dependency-analysis`):**
- `feature:*` يعتمد على `core:*` فقط، ولا يعتمد على `feature:*` آخر.
- `core:{math,content,learning,gamification,model,common,navigation}` بلا أي اعتماد Android. تُبنى بإضافة `kotlin("jvm")`، وتحولها إلى KMP لاحقًا يعني تغيير الإضافة فقط.
- `app` هي الوحيدة التي تعرف كل الوحدات.

## 3. نمط الطبقات وتدفق البيانات

```mermaid
flowchart LR
  UI[Composable\nstateless] -- Intent --> VM[ViewModel\nreduce]
  VM -- StateFlow UiState --> UI
  VM -- Effect --> UI
  VM --> UC[UseCase / Engine\npure Kotlin]
  UC --> REPO[Repository interface\ncore:data API]
  REPO --> DB[(Room: events + projections)]
  REPO --> DS[(DataStore: settings)]
  REPO --> ASSET[(Content packs)]
  DB --> OUT[(Outbox: future sync)]
```

### 3.1 عقد الشاشة
```kotlin
@Immutable data class PlayerUiState(
    val phase: Phase, val item: RenderableItem?, val progress: SegmentProgress,
    val hint: HintUi?, val feedback: FeedbackUi?, val isSubmitting: Boolean,
)
sealed interface PlayerIntent { data class Answer(val r: Response): PlayerIntent; data object RequestHint: PlayerIntent; data object Continue: PlayerIntent }
sealed interface PlayerEffect { data class Haptic(val kind: HapticKind): PlayerEffect; data class Navigate(val key: NavKey): PlayerEffect }

class PlayerViewModel(
    private val session: ItemSessionEngine, private val repo: LearningRepository,
    private val clock: Clock, savedState: SavedStateHandle,
) : ViewModel() {
    val state: StateFlow<PlayerUiState>
    fun onIntent(intent: PlayerIntent)
}
```
- Composable الشاشة يتلقى `state` و`onIntent` فقط، ولا يقرأ مستودعًا.
- `SavedStateHandle` يحفظ المعرّفات (معرّف الجلسة ومؤشر السؤال)، أما المسودة الكاملة فتُحفظ في Room، فتُستعاد الحالة بعد موت العملية.
- `Clock` و`IdGenerator` و`Random(seed)` تُحقن، فلا `System.currentTimeMillis()` داخل القواعد.

### 3.2 نطاق الطالب
مفهوم «نطاق الطالب» الحالي يبقى، ويُنقل إلى `core:model` باسم `ProfileScope(profileId, stage, epoch)`:
- كل Repository يتطلب `ProfileScope` في كل استدعاء.
- الكتابة ترفض النطاق القديم إذا تغير الملف في المنتصف، كما يفعل `StudentSession.commit` اليوم.
- **الفرق الجوهري:** يصبح `epoch` رقمًا محفوظًا يزداد عند تبديل الملف، لا `System.nanoTime()`. بذلك تصمد الحالة أمام موت العملية، ويُحل الخلل A9.

## 4. البيانات والتخزين

### 4.1 الجداول (Room)
| الجدول | النوع | الحقول الأساسية |
|---|---|---|
| `profile` | حالة | id (UUID)، stage (ثابت)، displayName، companionId، isGuest، createdAt، epoch |
| `learning_event` | **سجل أحداث** | id، profileId، type (ITEM_ANSWERED، HINT_USED، STATION_COMPLETED، TEST_SUBMITTED…)، payload (JSON مُصدّر)، contentVersion، occurredAt، commandId (فريد) |
| `item_response` | إسقاط | profileId، itemId، templateId، seed، response، verdict، misconceptionId، hintsUsed، independent، ms |
| `skill_state` | إسقاط | profileId، skillId، theta، masteryLevel، fsrsStability، fsrsDifficulty، dueAt، lastReviewedAt |
| `session_draft` | حالة | profileId، sessionId، stationId، cursor، answersJson، updatedAt |
| `mistake` | إسقاط | profileId، itemId، skillId، misconceptionId، fixedAt? |
| `xp_event` / `streak_day` / `quest_progress` / `achievement` | إسقاطات | — |
| `gems_ledger` | دفتر | يبقى في SQLite الحالية خلف `GemsLedger` interface في المرحلة الأولى، ثم يُدمج مع ترحيل مُختبر (`D-006`) |
| `planner_task` / `focus_session` | حالة | تُرحَّل من JSON |
| `solver_history` | حالة | expression (canonical)، type، savedAt، bookmarked |
| `outbox` | مزامنة مستقبلية | eventId، status. يُملأ الآن ولا يُرسل |

- **الإسقاطات (Projections)** تُحدَّث داخل المعاملة نفسها التي يُكتب فيها الحدث. ويمكن إعادة بنائها من السجل بأمر `rebuildProjections(profileId)`.
- **فرادة `commandId`** تمنع التكرار عند إعادة الإرسال. هذا تعميم لفكرة إيصالات الأوامر الموجودة اليوم.

### 4.2 الترحيل من التخزين الحالي (أخطر عملية في البرنامج)
1. **`LegacyImporter`** يقرأ كل عائلات SharedPreferences (نحو 9 عائلات) وقاعدة الجواهر **للقراءة فقط**.
2. يحوّلها إلى أحداث وحالات Room داخل معاملة واحدة لكل ملف، ثم يسجل `migration_journal(profileId, sourceHash, status)`.
3. **لا يحذف المصدر.** تبقى الملفات القديمة كما هي لثلاثة إصدارات على الأقل، فيمكن إعادة الاستيراد أو التراجع.
4. **القراءة المتسامحة:** حقل غير معروف يُتجاهل، وحقل ناقص يأخذ قيمة افتراضية موثقة، و`version` أعلى من المعروف يعني وضع قراءة فقط مع رسالة واضحة. يُحذف كل `require(version == 1)`.
5. **الهوية القديمة:** حسابات البريد التجريبية القديمة تُربط فقط إذا ثبتت ملكيتها بلا لبس. الملتبس يذهب إلى الحجر مع شاشة «استيراد بيانات قديمة» يقرر فيها المستخدم (قرار سابق D03).
6. **الاختبارات:** لقطات تخزين حقيقية مأخوذة من نسخ QA بإذن صاحب المنتج ومجهّلة، ولقطات اصطناعية لكل صيغة تاريخية، واختبار «ترقية فوق تثبيت» على الهاتف (`R-QA-04`).
7. **الجواهر:** الرصيد بعد الترحيل يساوي الرصيد قبله، وكل قيد في الدفتر يبقى. هذا معيار قبول P0.

### 4.3 الخصوصية والتحكم بالبيانات
- **تصدير الملف:** ملف JSON مقروء عبر SAF.
- **حذف الملف:** حذف حقيقي مع تأكيد مزدوج، يشمل إلغاء أذونات SAF المحفوظة.
- **النسخ الاحتياطي:** يبقى `allowBackup=false` إلى أن يُتخذ قرار نسخ مشفّر (`D-014`)، ويُعوَّض عنه بالتصدير اليدوي.

## 5. المحتوى وقت التشغيل
- **الحزم:** `assets/content/{stage}/{unitId}.json`، ومعها `manifest.json` (القائمة والبصمة ونسخة الـ Schema).
- **الإنتاج:** تُولّد الحزم من مصدر المحتوى في `content/` بأداة `tools/content/build.py`، والمصدر مقسّم إلى ملفات صغيرة لكل مهارة ليسهل مراجعته.
- **مصادر Release وDebug:**
  - Release يقرأ من `src/main/assets/content`، ومهمة `verifyReleaseContent` تفشل البناء إذا وجدت عنصرًا حالته ليست `PUBLISHED`.
  - Debug وQA يضيفان `src/debug/assets/content-drafts`.
- **التحميل:** خارج الـ Main عبر `kotlinx.serialization`، مع ذاكرة مؤقتة (Cache) بحسب الوحدة، والتحقق من البصمة عند التحميل.
- **التوليد من القوالب:** `TemplateInstantiator.instantiate(template, seed)` حتمي. البذرة `hash(profileId, itemId, attemptNo)`، فيمكن إعادة إنتاج أي سؤال رآه الطالب للتشخيص.
- **ترقية المحتوى:** كل حدث يحفظ `contentVersion`. إذا تغير سؤال، تبقى المحاولات القديمة مرتبطة بنسختها، ويُعاد حساب الإسقاطات عند الحاجة.

## 6. محرك الرياضيات (`:core:math`)

### 6.1 المكونات
| المكوّن | المسؤولية | ملاحظات |
|---|---|---|
| `parse` | Pratt parser: الضرب الضمني، والسالب الأحادي، و`√ ^ |x| ln log exp sin cos tan`، والأقواس، والكسور، والمتباينات، والمجموعات، والمجالات | يطبّع الأرقام الهندية و`٫` و`،` و`÷` و`×` و`³`. يرجع خطأً بموضعه. المتغيرات العربية (س، ص) بحسب قرار `D-007` |
| `number` | `Rational(BigInteger)`، و`Surd (a+b√n)`، والثوابت π وe، و`BigDecimal(34)` للعرض التقريبي | — |
| `simplify` | الشكل القانوني: تسطيح الجمع والضرب، وجمع الحدود المتشابهة، وكثيرات حدود متفرقة بمعاملات كسرية، وتبسيط الجذور، وإنطاق المقام | — |
| `equivalence` | `equivalent(a, b, policy, domain)`: مقارنة قانونية، ثم 20 نقطة عشوائية دقيقة أو عشرية، مع تحقق من المجال | **أساس التصحيح** |
| `form` | التحقق من سياسة الشكل: `reduced_fraction`، `simplified_radical`، `factored`، `expanded`، `decimal(n)`، `interval` | — |
| `solve` | **حلّالات قوالب** لكل صنف: معادلة خطية، متباينة خطية، معادلة تربيعية (المميز، التحليل، الشكل القانوني)، جمل 2×2 و3×3، جدول إشارات، أسية ولوغاريتمية مع شروط المجال، معادلات بالتعويض | كل خطوة = `(ruleId, before, after, explanationKey)` |
| `calculus` | الاشتقاق بالقواعد، والنهايات (تحديد حالة عدم التعيين، ثم التحليل، ثم المرافق، ثم الحد المسيطر، ثم النهايات الشهيرة)، والتوابع الأصلية بجدول أنماط، والتكامل المحدد | إذا لم تنطبق قاعدة يرجع «غير مدعوم» صراحة |
| `graph` | معاينة تكيفية للمنحنى، والقطع عند الانقطاع، والمقاربات (الشاقولية والأفقية والمائلة)، والمجال، والنقاط الحرجة، وجدول التغيرات | التنفيذ على `Dispatchers.Default` |
| `verify` | كل خطوة تُفحص: هل `after` تكافئ `before` على المجال؟ وكل نتيجة نهائية تُعوَّض في المسألة | **لا تُعرض خطوة فشلت في التحقق** (`R-PRD-03`) |
| `render` | `MathNode`، شجرة عرض لـ `MathLayout` في Compose | — |
| `speak` | نص منطوق بالعربية والإنجليزية لـ TalkBack | — |

### 6.2 النطاق المدعوم في الإصدار الأول (يُعلن داخل التطبيق)
- **التاسع:**
  - الحساب الكسري والعشري والقوى والجذور.
  - التحليل والنشر والمتطابقات الشهيرة.
  - المعادلات والمتباينات الخطية.
  - المعادلات التربيعية بالتحليل.
  - جمل معادلتين.
  - الدالة الخطية والتآلفية.
  - النسب المثلثية.
- **البكالوريا:**
  - كثيرات الحدود والدوال الكسرية.
  - النهايات (حالات المنهج).
  - الاشتقاق.
  - دراسة الدالة: جدول التغيرات والمقاربات.
  - الأسي واللوغاريتمي.
  - التوابع الأصلية والتكامل المحدد (أنماط المنهج).
  - المعادلات التربيعية والجمل.
  - المتتاليات: تقييم الحدود، والحسابية والهندسية.
- **خارج النطاق، ويُعلن ذلك:**
  - المعادلات التفاضلية.
  - التكامل بالتجزئة المتعددة.
  - الأعداد العقدية، إلا إذا ثبت أنها في المنهج. القرار `D-011b`.
  - الإحصاء المتقدم.
  - التعرف بالكاميرا (`D-015`).

### 6.3 ضمان الصحة
- **اختبارات ذهبية:** 2,000 حالة على الأقل في الإصدار الأول، موزعة على كل الأصناف.
- **اختبارات الملكية:** `eval(simplify(e)) ≈ eval(e)`، و`solve(eq)` تحقق المعادلة، و`d/dx(∫f) = f`.
- **الوحي الخارجي (Oracle):** سكربت `tools/oracle/sympy_check.py` يولّد عشرة آلاف حالة عشوائية ويقارن نتائج SymPy في CI.
- **المرجع البشري:** عينة من 100 حل بخطواته يراجعها مدرّس قبل الإصدار.

## 7. محرك التمارين والتعلم (`:core:learning`)

### 7.1 الإضافات
```kotlin
interface Interaction<S : InteractionSpec, R : Response> {
    val type: InteractionType
    fun grade(spec: S, response: R, ctx: GradingContext): Verdict   // يستخدم core:math
    fun misconceptions(spec: S, response: R): List<MisconceptionId>
}
object InteractionRegistry { fun <S, R> register(i: Interaction<S, R>) }
```
- **العرض** (`InteractionRenderer` في `core:ui` أو `feature:player`) منفصل عن **التصحيح** (`Interaction` في `core:learning`). التصحيح قابل للاختبار دون Android.
- **`Verdict`:** `Correct(formNote?)`، أو `Incorrect(misconception?, interpretation)`، أو `PartiallyCorrect(parts)`، أو `FormMismatch(policy)` (صحيح رياضيًا لكن الشكل غير مطلوب)، أو `Invalid(parseError)`. لا وجود لـ `NeedsTeacherReview` في Release.

### 7.2 آلة حالات جلسة السؤال
```
Presented → Answering ⇄ HintShown → Submitted → Feedback(correct|incorrect)
  incorrect(1st) → Retry → Submitted → Feedback → (Explain) → Next
  bottom-out hint → Explain → TwinItem
Next → Presented | StationSummary
```
كل انتقال حدث يُسجَّل، والجلسة قابلة للاستئناف من `session_draft`.

### 7.3 المحركات الأخرى (دوال نقية)
- `PathEngine.compile(skillGraph, published, learner, stage, now): PathPlan` (التفاصيل في EDUCATIONAL_STRATEGY §5.3).
- `MasteryEngine`: تحديث Elo، وانتقالات مستويات الإتقان، والتراجع عند الإهمال.
- `ReviewScheduler`: منفذ FSRS لكل مهارة، مع ضغط الجدول قبل تاريخ الامتحان.
- `AssessmentEngine`: بناء الاختبار، والتصحيح، وسلّم العلامات بالدرجات الجزئية.
- `GamificationEngine`: XP، والجواهر (سياسة `LocalGemsPolicy` منقولة)، والسلسلة والإيقاع، والمهام، والإنجازات، والطاقة (للتحدي فقط).

## 8. واجهة المستخدم والتنقل
- **التنقل:** `NavDisplay` في جذر `app`. المفاتيح `@Serializable` في `core:navigation`، مثل `HomeKey` و`StationKey(stationId)` و`PlayerKey(sessionId)` و`ExamKey(examId)`.
- **الحراسة:** `AccessPolicy.check(key, scope, build): Access` يرجع `Allowed`، أو `Denied(reason, fallbackKey)`. الحارس منطق مجال مختبر، ومنه تُبنى شاشة رفض موحدة. يُحذف الحراس الثلاثون المنسوخون.
- **التبويبات الخمسة:** الرئيسية، المنهج، الأدوات، تقدمي، ملفي. لكل تبويب مكدس رجوع مستقل محفوظ.
- **الثيم:** `ENMathTheme(stage, dark, reducedMotion, fontScale)` **واحد فقط**، ويُحذف `ResourcePackPresentation` وكل الأنظمة الموازية. التفاصيل في DESIGN_SYSTEM.md.
- **التعريب:** `strings.xml` بمفاتيح مقروءة مثل `home_cta_continue`. تُستخدم `pluralStringResource` لصيغ العدد العربية الست. تُحذف `tr()` و`refText()` و`label()`، ويتم ذلك تدريجيًا مع كل شاشة يُعاد بناؤها.

## 9. الأداء
- **Baseline Profile وStartup Profile** للرحلات: البدء ← الرئيسية ← المحطة ← السؤال ← النتيجة، والبدء ← الأدوات ← الحاسبة.
- **ميزانيات** (على الهاتف المرجعي، بناء `benchmark`):
  - البدء البارد ≤ 1.2 ثانية إلى أول إطار للرئيسية.
  - Jank ≤ 1% في تمرير المسار.
  - الانتقال إلى المشغّل ≤ 300ms.
  - رسم منحنى ≤ 16ms للإطار بعد المعاينة.
- **الحالة:** `@Immutable` وقوائم `ImmutableList`. القوائم الطويلة كسولة (Lazy) ولها مفاتيح. لا تحليل ولا I/O داخل Composition.
- **الصور:** الشخصيات تتحول إلى WebP بلا فقد، أو إلى Vector أو Rive بعد قرار الأصول. تُحذف الأصول غير المستخدمة. تُستخدم مجلدات كثافة بدل `nodpi` للصور الكبيرة.
- **StrictMode** في Debug يكشف I/O على الـ Main.

## 10. الجاهزية لـ Backend والمزامنة
- **السجل كمصدر:** سجل الأحداث مع `commandId` فريد وجدول `outbox` جاهزان. المزامنة لاحقًا تعني رفع الأحداث كما هي، ودمج الأحداث (Append-only) لا يحتاج حل تعارضات.
- **الهوية:** `ProfileId` من نوع UUID يبقى المعرّف. ربطه بحساب خادم لاحقًا يتم بجدول `account_link`، دون تغيير المعرّفات.
- **المحتوى:** حزم بإصدارات، وتحميلها لاحقًا من الخادم يتم بنفس `ContentRepository`.
- **الجواهر:** الخادم يصبح المرجع (Server-authoritative) عند وجوده. الدفتر المحلي يُرفع كمطالبات تتحقق منها السياسة نفسها.
- **قيد ملزم:** لا Backend ولا حسابات ولا تحليلات قبل سياسة خصوصية وقرار `D-014`.

## 11. طريق KMP إن احتجناه
1. تحويل `core:{common,model,math,content,learning,gamification,navigation}` من `kotlin("jvm")` إلى `kotlin("multiplatform")`، ونقل الشيفرة إلى `commonMain`. استبدال `java.math.BigInteger` بمكتبة متعددة المنصات أو بتنفيذ خاص. استبدال `UUID` و`MessageDigest` بـ `expect/actual`.
2. الانتقال إلى Room 3 (متعدد المنصات) إن لم يُعتمد من البداية.
3. الواجهة: CMP للمكونات المشتركة، أو SwiftUI. القرار عند الحاجة.

**التكلفة المتوقعة** بعد هذه الخطة: أسابيع لا أشهر، لأن المنطق كله نقي أصلًا.

## 12. تحديث أدوات البناء (يُنفذ في `E01`، والأرقام يُعاد التحقق منها وقت التنفيذ)
| البند | الآن | الهدف (7 كانون الأول 2026) |
|---|---|---|
| Gradle | 8.11.1 | 9.6.x |
| AGP | 8.9.2 | 9.5.x (Kotlin مدمج، KSP بدل kapt، DSL جديد) |
| Kotlin | 2.1.20 | 2.5.0 (أو آخر 2.4.x إن تأخرت المكتبات) |
| Compose BOM | 2025.04.01 | 2026.12.00 (material3 1.5.0) |
| Navigation | 2.8.9 | Navigation 3 1.2.x |
| compileSdk / targetSdk | 35 | 36 أو ما تفرضه سياسة Google Play الحالية |
| minSdk | 24 | يبقى 24، إلا إذا قرر `D-016` رفعه |
| Version catalog وConvention plugins | لا يوجد | `libs.versions.toml` و`build-logic` |

**طريقة الترقية:** على خطوات. أولًا Kotlin وBOM مع ترحيلات material3 (Slider وBottomSheet وTopAppBar)، ثم AGP 9، ثم Navigation 3 تدريجيًا. في كل خطوة: بناء، ثم اختبارات، ثم Commit.

## 13. ترتيب التنفيذ الهندسي
| Script | المحتوى | يعتمد على |
|---|---|---|
| `S00` | حماية العمل القائم، وخط الأساس، واختبارات توصيف السلوك الحالي | — |
| `E01` | أدوات البناء، وVersion Catalog، وbuild-logic، وهيكل الوحدات، وAppGraph، وStrictMode، وRoborazzi، وBaseline Profile | G-ARCH |
| `E02` | Room وDataStore، وسجل الأحداث، وLegacyImporter، والهوية الموحدة، والتصدير والحذف، وإزالة `require(version==1)` | E01 |
| `E03` | `:core:math` كاملًا مع الاختبارات الذهبية واختبارات الملكية والوحي | E01 (يمكن أن يتوازى مع E02) |
| `E04` | `:core:content`: Schema v2، وشجرة المهارات، والقوالب، والمدقق، وأداة المراجعة، وترحيل البنوك الحالية كمسودات، والحجب وقت البناء | E03 |
| `E05` | `:core:learning` و`:core:gamification`: المحركات النقية واختباراتها | E03، E04 |
| `I01`… | الواجهات بعد G-D3 (MASTER_PLAN) | E01–E05 + G-D3 |
