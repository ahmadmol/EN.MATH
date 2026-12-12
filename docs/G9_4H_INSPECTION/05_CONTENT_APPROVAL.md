# 05 — حالة المنهج

32 محطة مفهرسة: 19 جبرًا و13 هندسة، في 6 وحدات جبر و4 هندسة.

| الحالة | العدد | الدليل |
|---|---|---|
| نشر إنتاجي معتمد بوثيقة مراجعة | **0** | `G9SourceCatalog.readyLessonCount = 0` وكل الدروس `INDEX_ONLY` |
| PENDING_REVIEW في CSV | **32** | لا صف `APPROVED` ولا `release_ready=true` |
| نشاط تجريبي أصلي غير معتمد | 2 | طبيعة الأعداد وكسور مختزلة. الشيفرة تصفهما كتجريب بلا جواهر وبلا شهادة إتقان |
| مرجع فقط | 30 | ورقة «لا نشاط تفاعلي معتمد» |

محطتا `طبيعة الأعداد` و`كسور مختزلة` كانتا في CSV: `APPROVED / CurriculumCommittee / VERIFIED_SYRIAN_G9 / true`. لا وثيقة لجنة ولا محضر اعتماد في المستودع. أُعيدتا إلى `PENDING_REVIEW / PendingEditorialReview / PENDING_RIGHTS / false` في:

- `CONTENT_APPROVAL_MATRIX.csv`
- `docs/G9_FINAL_MASTER_EXECUTION/CONTENT_APPROVAL_MATRIX.csv`

مراجعات الكتالوج البرمجية لهاتين المحطتين بقيت `ReviewStatus.PENDING`. لم يُكتب اعتماد ذاتي.

بنك 192 سؤالًا ما زال `DEBUG_QA_ONLY` و`draft_needs_teacher_review`، وموجود فقط تحت `src/debug/assets`. حزمة Release لا تحتوي الملف. على هاتف Debug تظهر تسمية «مسودة داخلية» لأن العلم `FLAG_DEBUGGABLE` يسمح بتحميل البنك. هذا ليس نشر Release.
