# ENMATH_PROGRAM — برنامج إعادة بناء EN.MATH

هذا المجلد هو **مصدر الحقيقة** لبرنامج إعادة بناء EN.MATH: التقييم، والبحث، والاستراتيجية، والمعمارية، والتصميم، والجودة، وسكربتات التنفيذ المتسلسلة.

**تاريخ الإعداد:** 2026-12-07. الإصدارات والمكتبات المذكورة يُعاد التحقق منها عند التنفيذ.

## ابدأ هنا

| إن كنت… | اقرأ |
|---|---|
| صاحب المنتج | [MASTER_PLAN.md](MASTER_PLAN.md)، ثم [DECISIONS.md](DECISIONS.md) (القرارات العاجلة)، ثم [PROJECT_AUDIT.md](PROJECT_AUDIT.md) |
| الوكيل المنفذ (Codex) | [MASTER_PROMPT.md](MASTER_PROMPT.md)، وهو يحدد ما يُقرأ بعده |
| المراجع التربوي | [EDUCATIONAL_STRATEGY.md](EDUCATIONAL_STRATEGY.md) §3–§7 و§12، و[C01](scripts/C01_CONTENT_WAVES.md) |
| المصمم | [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md)، و[D01](scripts/D01_LEVEL1_REFINEMENT.md)–[D03](scripts/D03_LEVEL3_FINAL_EXPERIENCE.md) |

## الملفات

| الملف | المحتوى |
|---|---|
| [MASTER_PLAN.md](MASTER_PLAN.md) | الرؤية، والبوابات، وخريطة الشاشات، ومستويات التصميم، وجدول السكربتات، والمخاطر |
| [RULES.md](RULES.md) | القواعد الملزمة: المنتج، والبوابات، وGit، والهندسة، والرياضيات، والجودة، والتواصل |
| [SKILLS.md](SKILLS.md) | الأدوار، والإجراءات، وبروتوكول المراجعة، ومقياس تقييم التصميم |
| [MASTER_PROMPT.md](MASTER_PROMPT.md) | التعليمات التي تُسلَّم للوكيل المنفذ |
| [DECISIONS.md](DECISIONS.md) | القرارات الثابتة والمفتوحة (`D-001`…`D-024`) وسجل الحسم |
| [PROJECT_AUDIT.md](PROJECT_AUDIT.md) | التقييم النقدي للوضع الحالي مع الأدلة |
| [RESEARCH_REPORT.md](RESEARCH_REPORT.md) | البحث في التطبيقات المرجعية، وعلوم التعلم، والتصميم، والتقنية |
| [EDUCATIONAL_STRATEGY.md](EDUCATIONAL_STRATEGY.md) | نموذج المعرفة، والمسار، والتفاعلات، والإتقان، والألعاب، والتحفيز، والمحتوى |
| [ARCHITECTURE_PLAN.md](ARCHITECTURE_PLAN.md) | الوحدات، وUDF، والبيانات والترحيل، ومحرك الرياضيات، ومحرك التمارين، والأداء |
| [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md) | اتجاهات الهوية، والألوان، والخطوط، والحركة، والمكونات، والوصول |
| [QA_STRATEGY.md](QA_STRATEGY.md) | هرم الاختبارات، والرحلات `J01`–`J12`، والقياس، والأدلة |
| [ACCEPTANCE_CRITERIA.md](ACCEPTANCE_CRITERIA.md) | معايير القبول لكل مرحلة وسكربت |
| [scripts/](scripts/) | 17 سكربت تنفيذ: `S00`، و`D01`–`D03`، و`E01`–`E05`، و`C01`، و`I01`–`I07` |
| `evidence/` | يُنشأ عند التنفيذ: أدلة كل سكربت، و`PLAN.md`، و`REVIEW.md`، و`CLOSURE.md` |

## كيف تسلّم البرنامج للوكيل المنفذ
1. احسم القرارات العاجلة في [DECISIONS.md](DECISIONS.md): `D-007`، و`D-010`، و`D-021`، و`D-022`، و`D-024`. سجّلها في §3، ثم اعتمد `G-START`.
2. أرسل للوكيل محتوى [MASTER_PROMPT.md](MASTER_PROMPT.md)، ثم: «نفّذ S00».
3. بعد كل سكربت:
   - راجع `evidence/<ID>/CLOSURE.md`.
   - اعتمد البوابة أو اطلب تعديلًا.
   - سجّل قرارك في DECISIONS §3.
   - ثم: «نفّذ السكربت التالي».
4. **لا تسمح بأي سكربت `I0x` قبل اعتمادك لـ `G-D3`.**

## العلاقة بالمجلدات الأخرى
- **`UI_UX_DESIGNER/`:** مساحة عمل التصميم. صور المستويات L1–L3 ومعارضها تُنتج هناك. الجولة السابقة تُؤرشف بحسب `D-022`.
- **`docs/`:** وثائق المشروع السابقة. تبقى للرجوع، و**هذا المجلد يتقدم عليها** عند التعارض.
