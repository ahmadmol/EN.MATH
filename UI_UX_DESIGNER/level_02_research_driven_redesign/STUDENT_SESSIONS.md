# Student usability sessions (D-019): plan, not yet run

**Decision (2026-12-10):** the owner approved D-019. In their words: "Approve usability testing with 3–5 students per educational stage, subject to parental consent."
**Status:** **no session has taken place.** There are no findings, quotes or scores here, and nothing in D02 is presented as tested with students. Results will be added below, one row per real session, only after a session has happened.

## 1. Who and how many
- **G9:** 3–5 students in Grade 9. **Bac:** 3–5 students in the scientific Baccalaureate. That makes 6–10 sessions in all.
- **Mix:** within each stage, try to include girls and boys, a student who finds maths hard, and a student who reads mostly in Arabic. At least one student per stage on a low-end Android phone.
- **Consent first:** a parent or guardian signs the consent form (section 3) before the session. The student also says yes out loud at the start and may stop at any time without giving a reason.
- **Not eligible:** anyone whose parent hasn't signed, and relatives of the team, whose answers would be biased.

## 2. Session plan (one student, 25 minutes)
**Setting:** the interactive prototype (`prototypes/app/index.html`) on a phone, in direction B (D-023). It runs offline, so the student enters no real data and there is no account. A parent may sit in.
**Roles:** one moderator, who reads the tasks and says as little as possible, and one note-taker, who writes coded notes only.
**Method:** think-aloud. The moderator never shows the answer. If the student is stuck for 60 seconds, the task is marked "needed help" and the moderator moves on.

| # | Task (read out to the student) | Stage | What we measure |
|---|---|---|---|
| T1 | "Where would you continue today?" (home) | both | Time to tap the right station or the floating Next card; wrong taps |
| T2 | "This station is locked. Why? What can you do?" | both | Explains the reason in their own words (yes/no); finds "test out" |
| T3 | Do a lesson up to the fix round | both | Tries before reading the hint (yes/no); reads the wrong-answer explanation (yes/no); how many hint levels used |
| T4 | "Type this answer with the maths keypad" (a fraction and a power) | both | Completed without help (yes/no); time; keypad errors |
| T5 | (G9) Play the balance game for 2 minutes | G9 | Can say which operation they used (yes/no) |
| T5 | (Bac) "How ready are you, and what should you study this week?" | Bac | Finds readiness, the skills map and the plan without help |
| T6 | (Bac) Start a mock exam, answer one part, then leave and come back | Bac | Understands the timer and the mark scheme; finds the report |
| T7 | Change text size to large and turn on reduced motion | both | Finds the settings (yes/no); screen still usable (moderator's yes/no) |
| T8 | Look at the companion and choose a style | both | Reads as "for my age" (1–5); prefers 2D, 3D or hidden |

**After the tasks (3 minutes):** four questions on a 1–5 scale: "clear", "for my age", "I would use it", "I'd trust it before an exam". Then one open question: "What one thing would you change?"

## 3. Parental consent form (read and signed before the session)

> **موافقة وليّ الأمر على مشاركة طالب في تجربة استخدام تطبيق EN.MATH**
>
> نحن نصمّم تطبيقًا لتعلّم الرياضيات لطلاب التاسع والبكالوريا في سوريا، ونريد أن نعرف هل يفهمه الطلاب ويسهل عليهم استخدامه.
>
> **ما الذي سيحدث:** يجرّب ابنكم أو ابنتكم نموذجًا من التطبيق على هاتف لمدة 25 دقيقة تقريبًا، ويقول بصوت مسموع ما يفكّر فيه. نحن نختبر التطبيق، لا الطالب، ولا توجد إجابة خاطئة.
>
> **ما الذي نسجّله:** ملاحظات مكتوبة فقط، برمز مثل «G9-2» بدل الاسم. **لا** نسجّل صوتًا ولا صورة ولا فيديو، ولا نأخذ اسم الطالب ولا مدرسته ولا رقم هاتفه. النموذج لا يتصل بالإنترنت ولا يحفظ أي بيانات.
>
> **كيف نستخدمها:** لتحسين تصميم التطبيق فقط. قد ننشر نتائج عامة داخل الفريق، مثل «طالبان من أربعة لم يجدا زر التلميح»، دون ما يدل على أي طالب.
>
> **حقكم:** المشاركة اختيارية ومجانية. يستطيع الطالب أن يتوقف في أي لحظة دون أن يذكر السبب، وتستطيعون أن تطلبوا حذف ملاحظاته خلال 30 يومًا. يحق لكم الحضور أثناء الجلسة.
>
> اسم وليّ الأمر: ………………… صلته بالطالب: ………………… المرحلة: ☐ التاسع ☐ البكالوريا
>
> ☐ أوافق على مشاركة ابني أو ابنتي في جلسة التجربة بالشروط أعلاه.
>
> التوقيع: ………………… التاريخ: …………………
>
> للتواصل وطلب الحذف: ………………… (يملؤه الفريق قبل الطباعة)

The signed paper form is kept by the team lead, apart from the notes, and is never scanned into the repository.

## 4. What we record and the success measures
| Measure | How | Target to call a design "working" |
|---|---|---|
| Task success | Done alone / needed help / not done, per task | ≥ 4 of 5 students (or ≥ 3 of 3–4) do T1, T2, T4 alone |
| Time on task | Stopwatch from end of instruction to first correct action | T1 ≤ 15 s median |
| Wrong taps | Count | T1 ≤ 1 median |
| Hint use | Hint levels opened in T3, and whether the first attempt came before the first hint | No student opens a hint before trying (the design blocks it; we check that nobody is confused by this) |
| Understanding | Student explains the lock (T2) or the readiness number (T5 Bac) correctly | ≥ 4 of 5 |
| Accessibility | T7 finished, and whether anything was cut off or overlapped at large text | No blocking problem |
| Ratings | Four 1–5 questions | Median ≥ 4 on "clear" and "for my age" |
| Severity of each problem seen | 1 cosmetic, 2 minor, 3 major (slows or confuses), 4 blocker (cannot finish) | No severity-4 problem left before D03 |

## 5. Data handling
- Notes use codes only (G9-1…G9-5, BAC-1…BAC-5). No names, photos, voice, video, school names or device IDs.
- Notes live in one file outside the repository until they are reduced to the anonymised table below.
- The prototype is offline and stores nothing between runs.

## 6. Results
_None yet. One row per real session, added only after it has happened._

| Code | Date | Tasks done alone | Problems found (severity) | Ratings (clear / age / use / trust) |
|---|---|---|---|---|
