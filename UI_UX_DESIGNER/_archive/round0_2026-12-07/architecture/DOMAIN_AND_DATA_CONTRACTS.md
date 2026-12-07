# عقود المجال والبيانات

| العقد | شكل المدخل والمخرج | الثابت الذي يختبر |
|---|---|---|
| ScopeTicket(ownerUuid, stage, edition, generation) | نطاق هوية فعالة | تبديل ملف أو مرحلة يبطل الطلب القديم قبل تثبيته |
| ContentRef(stage, book, unit, topic, edition, version, hash, review) | مفتاح ثابت وحقوق موثقة ونسخة معلنة | الفرق بين فهرس وDemo ومحتوى مؤهل؛ المحاولة تقرأ نسخة السؤال الملتقطة |
| Question(id, version, skill, prereqs, difficulty, interaction, rubric, hint, solution, a11y) | Grade يعيد Correct/Incorrect/Invalid/ReviewRequired مع تفسير | الأرقام العربية واللاتينية، التكافؤ والمجال والدقة ورفض المقام صفر؛ التعليل الحر يبقى للمراجعة |
| Attempt(owner, stage, version, attemptId, commandId, answers, resultState) | saveDraft/submit يعيدان نتيجة ثابتة بحسب المفتاح | Retry وdouble tap لا يكرران محاولة. يُثبت الحفظ قبل عرض النجاح |
| GameRound(ruleVersion, skill, mode, roundId, state) | حركة اللعبة من نتيجة مصحح حتمي، والجولة مرتبطة بالملف | الوضع الهادئ يحقق المهارة نفسها ويحترم الصوت والحركة |
| Focus(id, owner, phase, elapsedAnchor, wallStart, duration, actual) | running/paused/break/finished ووقت رتيب خلال تشغيل الجهاز | سياسة الاستعادة تتحقق من علامة إعادة التشغيل، وتاريخ الجلسة مستقل |
| LedgerEvent(owner, eventKey, policyVersion, amount, reason) | apply داخل معاملة ومفتاح فريد | تدارك سجل المكافأة بعد crash من دليل مؤهل دون مضاعفة نقاط |
| Calculator / Solver / GraphSampler | تحليل مدخل محدود ووقت أقصى ومجال، خطوات مكتوبة وأجزاء عينات منفصلة | رفض unsupported والتراكيب غير المحدودة واختبار القيم غير المعرفة والانقطاعات |

| من → إلى | الحدث | الثابت |
|---|---|---|
| Unavailable → Reference-only أو Ready | تحديث manifest موثّق | محطات بلا اعتماد تبقى مراجع |
| Locked → Ready | تحقيق متطلب سابق بمحاولة مؤهلة | فتح مرجع أو وقت التركيز لا يحقق الشرط |
| Ready → In progress | طلب بهوية سارية وإتاحة مثبتة | يستعاد snapshot دون فقد المحاولات |
| In progress → Submitted | أمر فريد وتأكيد وموعد صالح | يقرأ تكرار الأمر النتيجة نفسها. الاختبار يطبق قواعد التلميح والتوقيت |
| Submitted → Review due → Reviewed | جدولة محلية ومراجعة موثقة | تبقى الدرجة خاصة بالمحاولة، ويشتق الإتقان من عدة أدلة وفق سياسة مُراجعة |
| Eligible → Rewarded | معاملة مكافأة بمفتاح الحدث والسياسة | نفاد الطاقة يحجب التحدي مع بقاء الشروحات ومراجعة الأخطاء |

تعرض التغطية مراجع الفهرس، ووقت الدراسة جلسات التركيز، والدرجة نقاط المحاولة. الإتقان مجموعة أدلة مهارة محددة مع نسخة سياسة وحالة انتظار أدلة.
