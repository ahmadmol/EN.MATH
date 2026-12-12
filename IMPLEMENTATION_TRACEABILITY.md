# EN.MATH — وثيقة تتبع التنفيذ المعماري والتربوي (Implementation Traceability)

**التاريخ:** 13 تشرين الثاني 2026  
**الإصدار:** G9 Master Blueprint Execution v1.0  
**النطاق:** تجربة طالب الصف التاسع (Grade 9 Student Experience)

---

## 1. جدول تتبع المتطلبات والمكونات (Requirement Traceability Matrix)

| كود المطلب | المتطلب الوظيفي / البصري | الملفات المنجزة / المعدلة | خطوة التنفيذ والتحقق | حالة الاختبار | الحالة النهائية |
|---|---|---|---|---|---|
| **REQ-G0** | تدقيق خط الأساس وعدم المساس بـ Git Status والتوقيع | `docs/G9_FINAL_MASTER_EXECUTION/BASELINE_AUDIT.md` | فحص الشجرة، `git status --short`، التحقق من عدم وجود حذف أو تراجع مدمر. | `PASS` (JVM/Git/Lint) | **COMPLETE** |
| **REQ-G1-01** | ضبط Design Tokens والألوان والخط والاتجاه RTL | `core/design/Theme.kt`, `ModernStudentDesign.kt` | تطبيق لوحة ألوان Light/Dark ومقاسات الأزرار واللمس (≥48dp). | `PASS` (476 Tests) | **COMPLETE** |
| **REQ-G1-02** | نظام التنقل 5 تبويبات (المنهج، الأدوات، الرئيسية، تقدمي، حسابي) | `core/navigation/Routes.kt`, `ModernStudentNavigation.kt`, `ENMathApp.kt` | ضبط BottomBar وNavigationRail بدون عناصر طافية مشوهة. | `PASS` | **COMPLETE** |
| **REQ-G1-03** | دورة حياة تسجيل الدخول المحلي (Splash، Onboarding، اختيار المرحلة/الملف) | `features/auth/LocalOnboarding.kt`, `features/auth/LocalIdentityScreen.kt` | شاشات خفيفة سريعة، بدون طلب كلمة مرور وهمية لحساب محلي، عزل تام لملف الضيف. | `PASS` | **COMPLETE** |
| **REQ-G2-01** | إعادة هيكلة الرئيسية وحذف تكرارات CTA | `features/student/ModernJourneyHome.kt` | إزالة أزرار «التدريبات» و«ابدأ جلسة إنجاز» المكررة مع الحفاظ على مسار التعلم. | `PASS` | **COMPLETE** |
| **REQ-G2-02** | كبسولة جانبية يسار الشاشة (↑ و↓) عائمة | `features/student/ModernJourneyHome.kt` | كبسولة عائمة يسار الشاشة (52×112dp) تتضمن `journey-back-to-top`, `journey-current`, `journey-last` دون شريط أفقي سفلي مكرر. | `PASS` | **COMPLETE** |
| **REQ-G2-03** | منتقي الجبر والهندسة والوحدات عبر Sheet 80% | `features/student/ModernJourneyHome.kt` | نافذة سفلية 80% مع زر الجبر (6 وحدات) والهندسة (4 وحدات) والانتقال المباشر للوحدة. | `PASS` | **COMPLETE** |
| **REQ-G2-04** | المنهج الاحترافي (الجبر 6 وحدات، الهندسة 4 وحدات، خطتي، مراجعات) | `features/courses/SourceCurriculumScreens.kt`, `G9CatalogData.kt` | عرض الفهرس الأكاديمي الحقيقي المعتمد دون كروت ميتة أو نسب إتقان كاذبة. | `PASS` | **COMPLETE** |
| **REQ-G3-01** | مشغل التعلم الموحد `G9LearningPlayer` | `features/student/G9LearningPlayer.kt`, `core/navigation/ProductGraphs.kt` | TopBar 56dp، شريط خطوات مجزأ، زر مرجع، إغلاق بتأكيد، واختفاء BottomBar أثناء النشاط. | `PASS` | **COMPLETE** |
| **REQ-G3-02** | التصحيح الرياضي البحت (Pure Kotlin Grader) | `core/data/NaturePracticeGrader.kt`, `core/data/Grade9Pilot.kt` | تصنيف الأعداد الصحيحة/العادية/غير العادية، واختزال الكسور بـ BigInteger GCD. | `PASS` | **COMPLETE** |
| **REQ-G3-03** | عزل مسودة الـ 192 سؤالاً عن مسار الطالب في Release | `core/data/OriginalDraftBank.kt`, `G9LearningPlayer.kt` | بوابة أمان تمنع ظهور أي سؤال غير معتمد علمياً للطالب كدرس رسمي. | `PASS` | **COMPLETE** |
| **REQ-G4-01** | الأدوات الأساسية الفورية دون تكرار | `features/student/ModernStudentScreens.kt` | الحل الرياضي المباشر، مختبر الرسم، جلسة إنجاز، والمكتبة في صدارة الأدوات. | `PASS` | **COMPLETE** |
| **REQ-G4-02** | جلسة التركيز والإنجاز مع المؤقت المصغر (Mini Timer) | `features/focus/FocusSessionScreens.kt`, `core/data/FocusSessionRepository.kt` | مؤقت هادئ بمقاس 240dp، استمرار بالـ elapsedRealtime، وحفظ محلي آمن لكل UUID. | `PASS` | **COMPLETE** |
| **REQ-G5-01** | الشخصيات الحديثة الأربع مع الحفاظ على `muadh` | `core/data/ModernStudentRepository.kt`, `core/design/ModernStudentDesign.kt` | سارة، لمى، عمر، وسيم مع دعم كامل للحسابات القديمة المحفوظة باسم معاذ. | `PASS` | **COMPLETE** |
| **REQ-G5-02** | حركات الشخصيات التعبيرية المتوافقة مع الإطارات | `core/design/ModernStudentDesign.kt` | Greeting, Thinking, Encouragement, Success, Celebration, Idle داخل graphicsLayer مع دعم تقليل الحركة. | `PASS` | **COMPLETE** |
| **REQ-G5-03** | الألعاب المصغرة التفاعلية (سباق الجبر وسفينة الكسور) | `features/student/AlgebraRaceGame.kt`, `features/student/FractionShipGame.kt` | ألعاب تعتمد على حل معادلات الدرجة الأولى والكسور المتكافئة، وتعمل أوفلاين بالكامل. | `PASS` | **COMPLETE** |
| **REQ-G6-01** | تقارير الجودة ومصفوفة الاعتماد والاختبارات | `docs/G9_FINAL_MASTER_EXECUTION/` | إنجاز كافة التقارير السبعة المطلوبة وتوثيق حالة الأجهزة. | `PASS` | **COMPLETE** |

---

## 2. ملخص التحقق المعماري (Architectural Verification Summary)

- **سلامة البناء (Build Health):** كافة الاختبارات الوحدوية (Unit Tests) البالغة 476 اختباراً ناجحة بنسبة 100% دون أي فشل أو تخطٍ.
- **تكامل التنقل (Navigation Integrity):** مسارات NavGraph متوافقة بالكامل، والمسارات الجديدة (`g9/player/{id}`, `g9/algebra-race`, `g9/fraction-ship`) مسجلة ومتكاملة.
- **عزل البيانات (Data Isolation):** الحفاظ التام على تخزين UUID، والجواهر، وحصص الطلاب، وفرع البكالوريا دون أي تأثير جانبي.
