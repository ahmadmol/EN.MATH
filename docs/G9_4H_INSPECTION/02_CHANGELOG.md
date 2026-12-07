# 02 — ما تغيّر

| الملف | السبب | الأثر | الحد |
|---|---|---|---|
| `core/data/G9AnswerPolicy.kt` | تمييز الصحيحة/النسبية/غير النسبية، والتكافؤ عن الاختزال | منطق خالص بلا واجهة | لا يغيّر بنك الـ192 |
| `core/data/MathInput.kt` | توحيد شرطة الكسر `⁄` و`∕` | يصل إلى كل مصحح يستخدم normalize | لا يقيّم التعبير |
| `features/student/G9LearningPlayer.kt` | إزالة النتيجة المزيفة وربط الكسور بالمستودع | حفظ فعلي، ومرجع صريح لغير المعتمد | لا يغيّر مكافآت |
| `core/navigation/ProductGraphs.kt` | نتيجة الكسور إلى `g9/result` وطبيعة الأعداد إلى `g9/nature-result` | لا تُخلط النتيجتان | لا يمس البكالوريا |
| `features/student/AlgebraRaceGame.kt` | التحقق من المعادلة لا من رقم الخيار | بوابة خاطئة لا تحرّك السيارة | نموذج أولي بلا حفظ |
| `features/student/FractionShipGame.kt` | اشتراط كسر مختزل مكافئ | `2/4` لا يعبر جسر `1/2` | نموذج أولي بلا حفظ |
| `features/student/ModernStudentScreens.kt` | وصف الألعاب كنموذج أولي | الأدوات لا تعرضها كدرس منشور | الزر ما زال يفتح اللعبة |
| `features/solver/WorkspaceScreens.kt` | إيقاف نجاح OCR الزائف وتوضيح عدم الدعم للصف التاسع | لا تُحقن معادلة | المحرك المنتقى كما هو |
| `CONTENT_APPROVAL_MATRIX.csv` ونسخته في `docs/G9_FINAL_MASTER_EXECUTION` | إزالة APPROVED غير الموثق | `PENDING_REVIEW` و`release_ready=false` | لا يغيّر الفهرس البرمجي |
| `app/src/test/.../G9FourHourInspectionTest.kt` | قفل الإصلاحات | 6 اختبارات | لا يغيّر اختبارًا قديمًا ليصير أخضر |
| `app/src/androidTest/.../AppFlowTest.kt` | الاختبار كان يضغط زر المحاكاة المحذوف | يتوقع شاشة عدم التوفر ثم يحل النهاية مباشرة | لم يُشغَّل على الجهاز |

لم تُعد كبسولة الأسهم ولا تبويبات الخمس ولا شاشة التدريب القديمة `Grade9PracticeScreen`؛ اللاعب صار يستدعي محركها.
