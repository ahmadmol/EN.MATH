# L1 — المراجعة المستقلة ومعالجتها

**المراجِع:** وكيل مستقل للقراءة فقط. لم يُعطَ استنتاجاتنا، بل الشاشات (874 صورة) والشيفرة وملفي `DECISIONS.md` و`LIMITS.md` فقط. غطّى كل المجموعات في العربية الفاتحة، وأخذ عينات من الداكن والإنجليزي و200%.
**الحصيلة:** 39 ملاحظة: 2 حاجبة، و17 كبيرة، و20 صغيرة.
**بعد المعالجة:**
- صُحّحت 31 ملاحظة.
- 5 ملاحظات صُحّحت جزئيًا، والجزء الباقي مذكور في جدولها.
- 3 ملاحظات بقيت قرارًا لصاحب المنتج أو أُرجئت إلى L2 بسبب موثّق.
- الفحوص الآلية أُعيدت كلها بعد الإصلاح: الحسابات، والتباين، وفحص DOM.

## الأنماط الجذرية وما تغيّر فيها
1. **انجراف البيانات بين الشاشات.** كان كل ملف شاشة يحمل بيانات الطالب الخاصة به. ثبّتنا «يومًا مرجعيًا» واحدًا وطالبًا مرجعيًا واحدًا (`L1-20`)، وصحّحنا كل رقم متعارض وجدناه. صارت المجاميع تُحسب من البيانات نفسها التي ترسمها الشاشة، وأُضيفت إلى `MATH_CHECK.csv`.
2. **انكسار الهندسة الثابتة عند 200%.**
   - العناوين تلتفّ إلى سطرين بدل البتر، والشريط العلوي يكبر معها.
   - الأوراق السفلية لا تغطي شريط الحالة.
   - الحلقات والدوائر والمفاتيح صارت بأحجام نسبية، أو تُعرض قيمتها بجانبها.
   - الرياضيات لا تنكسر داخل الحد الواحد.
3. **اللغة والاتجاه.**
   - صار للإتقان سلّم واحد (`L1-21`).
   - استُخدم «تابع/توابع» بدل «دالة».
   - أي رقم بإشارة يُعزل باتجاه LTR (`.num` و`.ltr`).
   - بطاقات الإحصاء تستخدم أسماء فئات معرّفة (`L1-22`).
   - صُحّحت أخطاء النحو.

## الملاحظات ومعالجتها

| # | الشدة | الملاحظة (مختصرة) | المعالجة | الحالة |
|---|---|---|---|---|
| 1 | حاجبة | ASM-04: مجموع كل مهارة يخالف نقاط الأسئلة | المجموع يُحسب الآن من مصفوفة الأسئلة نفسها. صُحّحت بيانات حالة «يحتاج عملًا»: الاختزال 2/3، والمقارنة 1/3، والجمع 0/2، والمجموع 3. أُضيف ادعاءان إلى MATH_CHECK | مُصلحة |
| 2 | حاجبة | ASM-07 عند 200%: المجال يغطي نص التابع، والدوائر والعلامات تفيض | نص التابع المختصر يتراصّ عموديًا (`fs-col`)، وشرائح الأجزاء تلتفّ، والدوائر بوحدة `em` | مُصلحة |
| 3 | كبيرة | الأدوات عند 200%: الرياضيات تنكسر داخل التعبير | خُفّض حجم الرياضيات قليلًا عند 200%، ورُبط «5√2» حدًّا واحدًا. الانكسار ما زال ممكنًا بعد «→» فقط | مُصلحة |
| 4 | كبيرة | PLN-02: البطاقة تغطي السطر الثاني من العنوان | الشريط العلوي يكبر مع العنوان عند 200% (قاعدة عامة) | مُصلحة |
| 5 | كبيرة | PRF-01: الورقة السفلية تتجاوز أعلى الشاشة | حدّ أقصى للأوراق أسفل شريط الحالة، والمحتوى يُمرَّر (قاعدة عامة) | مُصلحة |
| 6 | كبيرة | PRF-02: الرفيق يختفي عند 200% | لم يعد الرسم مخفيًا، فالبطاقة ثابتة الارتفاع | مُصلحة |
| 7 | كبيرة | PRG-09: الزر الأساسي تحت الطي | عند 200% يأتي «متابعة» أولًا (`fs-colr`) | مُصلحة |
| 8 | كبيرة | ثلاثة سلالم إتقان | سلّم واحد في كل الشاشات: لم تبدأ، بداية، مألوفة، ثابتة، متقنة (`L1-21`) | مُصلحة |
| 9 | كبيرة | المهارة نفسها بمستويات مختلفة | HOME-04 وCUR-03 وPRG-02 متطابقة الآن: القاسم المشترك الأكبر «ثابتة»، والاختزال «مألوفة». نسب البحث في CUR-06 بقيت أرقامًا تقريبية | جزئية |
| 10 | كبيرة | الملف الشخصي يخالف التقدّم لدى نور | الانضمام 3 كانون الأول، والسلسلة 5، و«ثابتة فأعلى: 3» (1 متقنة + 2 ثابتة) | مُصلحة |
| 11 | كبيرة | «اليوم» يختلف بين PLN-01 وPRG-07 وPRG-04 | لم يُصلح. يحتاج سيناريو يوم واحد لكل الملفات، ويُبنى مع البيانات المشتركة في L2 (`LIMITS`) | مؤجلة |
| 12 | كبيرة | الخطة بخمسة أيام تستهلك دروع السلسلة | **قرار لصاحب المنتج:** هل تُحسب السلسلة على أيام الخطة فقط، فلا يستهلك يوم الراحة درعًا؟ (موصى به) | قرار |
| 13 | كبيرة | حجم منهج التاسع متناقض | كتاب الجبر صار «5 وحدات · 15 قسمًا»، ويطابق القائمة. خريطة الإتقان صارت «وحدات هذا الفصل» | مُصلحة |
| 14 | كبيرة | البكالوريا: الخطوة التالية لقسم مكتمل | الخطوة التالية صارت «العمليات على النهايات»، وهو قسم ما زال جاريًا | مُصلحة |
| 15 | كبيرة | 6/9 تُعد «خطأً» في جولة الإصلاح | صارت «لنراجع إجابتين». الصيغة غير المطلوبة تظهر بلون محايد «قيمة صحيحة، وما زال يقبل القسمة»، والزر «راجع إجابتين» | مُصلحة |
| 16 | كبيرة | شيفرون بين الإجابة والنموذج يُقرأ «أصغر من» | أُزيل الرمز | مُصلحة |
| 17 | كبيرة | «10+» تنقلب في RTL | `.num` معزولة بـ LTR في كل مكان، وعُزلت الإشارات في النصوص (`.ltr`) | مُصلحة |
| 18 | كبيرة | «دالة» بدل «تابع» | تابع/توابع/التابع الخطي في كل الأدوات | مُصلحة |
| 19 | كبيرة | بريد إلكتروني جزئي على هاتف مشترك | حُذف، ويُعرض الاسم والمرحلة فقط | مُصلحة |
| 20 | صغيرة | عدد مقاطع شريط التقدّم يختلف داخل الدرس | مؤجلة إلى L2 مع نموذج الدرس الموحّد | مؤجلة |
| 21 | صغيرة | صياغة المهمة ووقتها بين HOME-01 وHOME-04 | «6 دقائق» زمن الدرس و«بقي 3» للجاري، وهذا متّسق. توحيد «الدرس/المحطة» يؤجَّل إلى معجم المصطلحات في L2 | جزئية |
| 22 | صغيرة | نطاقات الصفحات تختلف | HOME-03 يطابق CUR-02 | مُصلحة |
| 23 | صغيرة | مطابقة العدد والمعدود | بطاقات الإحصاء صارت أسماء فئات: الأسئلة، الجواهر، المحطات، أيام السلسلة (`L1-22`) | مُصلحة |
| 24 | صغيرة | «أمّا 3/2 أكبر» | «أمّا 3/2 فأكبر» | مُصلحة |
| 25 | صغيرة | «قسّم… ثلاثة أثلاث»، «تصبح مألوفًا» | «إلى ثلاثة أثلاث»، «حين تصبح مهارة الكسور المتكافئة مألوفة» | مُصلحة |
| 26 | صغيرة | صياغات غير طبيعية | «اختار 12 منهم»، «التعبير عن الحصة»، «على أنها»، «أخطاؤك لا تُحسب عليك» | مُصلحة |
| 27 | صغيرة | «ما زال رفيقك لمى» | «ما زالت لمى رفيقتك» | مُصلحة |
| 28 | صغيرة | ENT-04 يرفض «نور» ثم ENT-10 ينشئ «نور» | الاسم المرفوض صار «سامي»، وهو موجود على الجهاز في ENT-05 | مُصلحة |
| 29 | صغيرة | اسم الامتحان التجريبي يختلف | «التجريبي 3» في الصفحة الرئيسية وفي الامتحان | مُصلحة |
| 30 | صغيرة | G2: «المستوى التالي» وهو آخر مستوى، واسم المهارة | «جولة أخرى بالمستوى نفسه»، و«الترتيب والتقريب» في الموضعين | مُصلحة |
| 31 | صغيرة | «المستحق» بعددين مختلفين | REV-01 صار «راجع الأخطاء المستحقة (3)» | مُصلحة |
| 32 | صغيرة | عدّادات الشرائح أكبر من المعروض | مؤجلة: نتائج البحث تُبنى من فهرس حقيقي في L2 | مؤجلة |
| 33 | صغيرة | تسمية النموذج تكشف الإجابة | «النموذج: الوحدة مقسومة أجزاءً متساوية» | مُصلحة |
| 34 | صغيرة | «2/4» يفيض من الحلقة، و«لا أعرف» من المفتاح | عند 200% يُكتب العدد بجانب الحلقة، وعنوان المفتاح يلتفّ | مُصلحة |
| 35 | صغيرة | بتر العناوين بنقاط | العناوين تلتفّ إلى سطرين عند 200% (قاعدة عامة) | مُصلحة |
| 36 | صغيرة | اسم ملف النسخة مبتور فيخفي التاريخ | يلتفّ عند 200% (`fs-brk`) | مُصلحة |
| 37 | صغيرة | خط «هدف 20 د» يتعارض مع تعريف يوم التعلّم | الخط مرجع للوقت فقط ولا يحدد يوم التعلّم. تُضاف عبارة توضيحية في L2 | جزئية |
| 38 | صغيرة | التواريخ متأخرة بيوم | اليوم المرجعي الثلاثاء 8 كانون الأول 2026 في كل الشاشات: 163 يومًا للامتحان، والتصدير بتاريخ 2026-12-08، و«قبل 8 أيام» | مُصلحة |
| 39 | صغيرة | خطوات G2 بلا أسهم | العرض LTR مقصود لأن المعادلات LTR، والسطر معنون «طريقك». تُضاف أسهم في L2 | جزئية |

## ما تحقّق منه المراجع ولم يجد فيه خطأ
- اتجاه الشيفرونات وأشرطة التقدّم في RTL.
- أيام تقويم كانون الأول 2026.
- حساب سجل الجواهر: السقف 40/120، والقيم +10/+5.
- الحسابات في ASM-07/08 وGAM-G1/G2 وTOL-02/05 وCUR-04.
- مجال «]−∞, 5]».
- حدّ المفتاح في وضع الإطفاء.
- تباين عينات الوضع الداكن.

## Rubric score (SKILLS §4, AC-D-06)

Independent reviewer (read-only, not shown REVIEW.md or DECISIONS.md), sampling 63 renders across all 12 groups:

| Axis | Weight | 1st pass | After fixes |
|---|---:|---:|---:|
| Learning clarity | 20 | 18 | 18 |
| Delight & motivation | 15 | 13 | 13 |
| Visual hierarchy | 15 | 12 | 13 |
| Identity | 10 | 8 | 8 |
| Usability | 15 | 12 | 13 |
| Accessibility & language | 15 | 11 | 12 |
| Buildability & performance | 10 | 8 | 8 |
| **Total** | **100** | **82 (fail)** | **85 (pass)** |

No axis falls below 70% of its weight; the lowest is accessibility at 80%.

**Fixed between the passes:**
- 200% layouts: home path spacing, the Bac home action above the fold, the exam work area.
- Navigation labels kept at 200% (L1-24).
- One percent convention (L1-25).
- Slider steppers and exam-keypad digits (L1-26).
- The calculator collision and the English margins.
- Streak and mistake counts.

**Fixed after the second pass** (these were its remaining findings):
- The GAM-G1 mode toggle at 200%.
- GAM-G2 move order.
- The duplicate PRG-07 caption.
- PLN-01 "today" drawn one way.
- The ASM-07 header, tabs and stem at 200%.

**Still open for L2** (reviewer notes):
- No celebratory peak yet; delight axis 13/15.
- The home path reads close to a familiar learning app; identity axis 8/10.
- Stacked math in Compose is the main build cost.

## Fresh re-scores (reviewers with no prior context, not shown REVIEW/DECISIONS/G-D1)
The first score of 85 came from the reviewer who had already seen the earlier rounds. Two fresh reviewers then scored lower. Their scores stand; they are not averaged.

| Round | Score | Gate | Lowest axis |
|---|---:|---|---|
| Fresh reviewer 1 | 80 | FAIL | Accessibility 11/15 |
| Fresh reviewer 2 (after the fixes in b5581e2) | 79.5 | FAIL | Identity 7/10 (70%, at the floor) |
| Fresh reviewer 3 (after round 3, 13b907f) | 79 | FAIL | Identity 7/10 (70%, at the floor) |

The second reviewer's top five issues, all fixed in this round:
1. ASM-07 ten-left at 200%: the warning and the problem text become one-line chips, and the active line stays above the keypad.
2. Clipped English buttons (HOME-04, CUR-03 and 12 more found by the audit): buttons wrap to two lines and never clip. The DOM audit now checks for clipping, in English as well as Arabic (812 renders).
3. PLY-01 at 200%: the 12/18 dot model stays on screen.
4. Option letters set in the text font at full contrast, and dimmed options use colour instead of opacity. Inline icons ≤22px grow 1.5× at large text.
5. PRG-09 level-up: a solid scrim, and the new level shown large on the notebook grid. Design notes removed from TOL-03 and HOME-05.

Still open, by the reviewer's reading: identity still reads as Material 3, and the Home path as Duolingo-like. A distinctive identity is the job of a later level (new visual identity); L1 only makes the notebook-grid motif more visible.

Round 4, fixes from fresh reviewer 3: ASM-08 rows stack at 200% (label, then bar and score); dark dialogs get a deeper scrim and a raised surface (PRF-04, PRG-09); one set of fixture data (streak 5 everywhere; geometry unit 2 named as on Home on the progress map and the plan); «بكالوريا» instead of the Latin "Bac" on Arabic screens; TOL-04 at 200% shows the two fixes before the explanation; logical padding for the PRF-01 title; the G1 timer number capped inside its ring.

Pattern across three fresh reviewers (80, 79.5, 79): each fixes round removes the issues named, and the next reviewer finds a similar number of new, smaller ones. Identity stays at 7/10 every time. What remains structural: a visual identity of our own (planned for a later level), one Curriculum root and one Me hub, and one keypad component with modes across the player, solver and exam.

## Round 5: unification (one keypad, one Me hub, one Curriculum root)
By the owner's decision (2026-12-09) there are no more numeric re-scores: one independent review per major round, its findings fixed and re-checked.

The independent reviewer's verdict: all three unifications hold.
- One keypad in the player (PLY-01, PLY-04), the exam (ASM-07) and the solver (TOL-03/04/06). The calculator (TOL-02) keeps its own.
- One Me header and tabs on PRG-01, PRG-05 and PLN-01. The profile (PRF-01) is a pushed screen with Back.
- PLN-07 draws the real CUR-01 under its timer pill.
- PLN-02 (Bac plan setup) and PLN-06 (session summary) are pushed or modal screens, not roots, so they keep their own header.

Defects it found, and what was done:
| # | Defect | Status |
|---|---|---|
| 1 | PLY-01 at 200%: the field being typed was hidden behind the keypad | Fixed: the screen scrolls the field above the keypad |
| 2 | Four keypad tabs too wide in English | Fixed: glyphs only when four tabs share the strip |
| 3 | Exam action key "New line" wrapped | Fixed: «سطر» / "Line" |
| 4 | Cursor keys looked like < and > | Fixed: drawn as cursor moves (‹| and |›) |
| 5 | Keypad tabs not mirrored in Arabic | Fixed: they start from the right, each glyph kept LTR |
| 6 | Line numbers sit differently in the exam and in TOL-06 | Open (minor), left for L2 |
| 7 | TOL-03 pad card cut at 200% | Fixed: the card is shown at 100% only |
| 8 | Problem text cut under the exam's sticky strip | Fixed: an edge under the strip shows it is scrolled |
| 9 | PLN-07 timer pill covers the last tiles | Accepted: the pill floats and the list scrolls beneath it |
| 10 | TOL-06 Arabic count missing | Fixed: «سطر واحد صحيح من 3» |

Targeted audit after the fixes: 84 renders, 0 FAIL, 0 WARN.
