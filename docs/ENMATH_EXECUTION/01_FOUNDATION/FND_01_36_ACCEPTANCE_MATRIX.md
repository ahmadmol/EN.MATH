# مصفوفة قبول Section 01

الحالات `PASS / FAIL / BLOCKED / NOT_TESTED`. حالة السطر تخص الشرط الكامل المحدد في المواصفة. دليل المضيف مقيد بالمسار المختبر. راجع [الأوامر والنتائج](CHANGES_AND_TEST_RESULTS.md) لحالة كل مهمة.

| الحالة | النتيجة | الدليل أو ما يلزم لإغلاقها |
|---|---|---|
| FND-01 | FAIL | `ModernJourneyHome` يبرز المحطة الحالية للتاسع، ولا يعرض إجراء «ابدأ» رئيسيًا مستقلًا حسب المواصفة. مالك التسليم Script 04. |
| FND-02 | FAIL | مسودتا G9 موجودتان ويمكن فتحهما في QA من مساراتهما. إجراء «تابع» الرئيسي المفرد المحدد في المواصفة غائب. مالك التسليم Script 04. |
| FND-03 | FAIL | Home للبكالوريا يستند إلى آخر مرجع، و`QuizViewModel` لا يملك مستودع مسودة BAC بعد تشغيل جديد. |
| FND-04 | BLOCKED | اعتماد ونشر موضوع أول للبكالوريا معلقان. يوجد اختيار كتابين وفهرس لكل كتاب. |
| FND-05 | PASS | اختبار `FoundationRouteHostTest` يفتح Home للبكالوريا مع Manifest فارغ، ثم يضغط «Open curriculum» ويصل إلى شاشة الفهرس. قبول العرض على الهاتف معلق ضمن Q10. |
| FND-06 | BLOCKED | الاعتماد التربوي لمدة محطات التاسع يتطلب المراجع والمحتوى المرشح للنشر. |
| FND-07 | FAIL | التدريب التجريبي للبكالوريا يستعمل `SavedStateHandle`، ولم يُثبت له حفظ دائم على مستوى إدخال مستقل عن وجهة NavHost. |
| FND-08 | NOT_TESTED | حراس المرحلة والـID ومسارات العودة موجودة. اختبار الرسم المباشر ونتيجته في سجل الاختبارات، وحالات الإشعار وإعادة العملية تتطلب جهاز قبول. |
| FND-09 | BLOCKED | لا تغطية معتمدة لمنهج كامل. 0 من 32 في مصفوفة التاسع، واعتماد الطبعة والحقوق للبكالوريا معلق. |
| FND-10 | PASS | السياسة الحالية انتظار الاعتماد. `releaseKeepsBothIndexesAndRejectsUnpublishedPractice` و`releaseRepositoryUsesProductionEligibilityForBothStages` يفحصان Manifest الفارغ وفهرسي المرحلتين. تحديد إصدار محدود قرار صاحب المنتج. |
| FND-11 | NOT_TESTED | تشغيل محتوى مفهرس محجوب دون أهلية. لا توجد عينة وحدة نشر حقيقية بمزيج معتمد وغير معتمد لاختبار قرار النشر ككل. |
| FND-12 | PASS | مراجعة مداخل Release ومساراتها مع `W1AuthBoundaryTest` و`StudentCloudSyncContractTest`. الدخول محلي، ومسار scan القديم يعيد للحل، وعقود المزامنة غير مربوطة بخدمة. |
| FND-13 | PASS | `W1AuthBoundaryTest` وفحص سياق Release ناجحان. الرسم يسجل مداخل المصادقة القديمة كإعادة توجيه، و`AuthViewModel` و`LocalDemoRepository` يقيدان demo. اختبار نقر واجهات الجذر على الهاتف معلق ضمن Q10. |
| FND-14 | BLOCKED | توافق المضيف للتسليمات والدور في سجل الاختبار. قبول دورة المعلّم على هاتف الإصدار وترقية البيانات يتطلبان اعتماد قناة الاختبار والتوقيع. |
| FND-15 | PASS | HEAD والشجرة المتسخة موثقان قبل لمس مصادر التطبيق، ونُفذت مجموعة Debug الحالية مع 537 حالة و13 إخفاقًا. |
| FND-16 | PASS | `BASELINE_AUDIT.md` يضم ناتج `git status --short` السابق للعمل، بما فيه اللاعب والألعاب والتركيز. |
| FND-17 | PASS | جرد ثابت لتسجيلات الرسم ومسارات QA والوجهات الثانوية في `BASELINE_AUDIT.md`. لا تعادل نتيجة التدقيق الثابت اختبار عرض الأجهزة. |
| FND-18 | PASS | `FoundationContractsTest` و`NaturePracticeReleaseHostTest` يثبتان رفض L01/L03 في سياسة Release وبيئة موارده. الرسم يفتح المرجعين ويحجب player والتدريب. |
| FND-19 | BLOCKED | `BLOCKED_SIGNING_MATCH` لحزمة Release. الجهاز الفعلي يحوي بناء Debug بالتوقيع المطابق لـDebug الحالي، وبناء Release الحالي غير موقّع. |
| FND-20 | PASS | فشل اكتشاف المهام على JBR 25.0.4، وأعطى JBR 21.0.11 أسماء المهام الفعلية. |
| FND-21 | PASS | `FoundationContractsTest` يفحص التبديل أثناء تجهيز المحرر وإعادة التفعيل وإبطال تحويل قديم، وتغطي `Execution2BoundaryTest` و`W1CompletionIdentityTest` تذاكر الجلسات القديمة والمرحلة. |
| FND-22 | PASS | `W1CompletionIdentityTest.uuidStageAndPersonalDataSurviveRestartAndOtherStageCannotReadThem` واختبارات Foundation تفصل ملفي المرحلتين على تخزين اصطناعي. |
| FND-23 | PASS | `FoundationContractsTest.guestsRetainUuidAndFileAcrossStageChangesAndRestart` و`W1CompletionIdentityTest.guestScopesArePerStageStableAndNeverHaveWalletOrPendingRewards`. |
| FND-24 | PASS | مخطط v1 موثق. اختبارات `W1CompletionIdentityTest` للترحيل الاصطناعي تستعيد journal وتحافظ على المصدر ومفتاح المحفظة. هذا التعديل يستخدم التنسيق القائم. |
| FND-25 | PASS | اختبارات `changedSourceSuspendsPreparedMigrationAndDoesNotClaimOwner` و`failedJournalCommitCannotActivateOrConsumeLegacySource` ناجحة على بيانات اصطناعية. |
| FND-26 | FAIL | بعض الواجهات تعرض تنبيه تخزين عامًا أو تطلب إعادة فتح التطبيق. Retry على مستوى كل مكوّن غير مكتمل. |
| FND-27 | PASS | اختبار Foundation لنتيجة BAC يرفض معرّف محاولة الملف الآخر، واختبار الرسم يرفض النتائج غير المملوكة في G9. السجلات الاصطناعية الأصلية تبقى قابلة للقراءة لمالكها. |
| FND-28 | BLOCKED | `BLOCKED_SIGNING_MATCH` لفحص Release على الهاتف. مسودة G9 لها مخزن محلي، ويظل استئناف BAC عبر تشغيل كامل فجوة FND-07. |
| FND-29 | PASS | `releaseKeepsBothIndexesAndRejectsUnpublishedPractice` يحفظ زيارة مرجع ويثبت بقاء الإكمال فارغًا. اختبار الرسم يفتح L01/L03 كمرجع بعد إغلاق أهلية النشاط. |
| FND-30 | PASS | `publicationManifestMatchesCatalogAndRejectsBrokenIdsOrVersions` يستدعي مدقق Manifest الفعلي ضمن Unit Tests لكل Variant. يرفض ID ومرحلة وطبعة ومراجعة ومصدرًا وبصمة غير مطابقة للفهرس، وتستبعدها حراسة التشغيل. |
| FND-31 | FAIL | حراسة المسارات وغياب أصول بنوك JSON مقاسان مستقلاً. بعض تعريفات التجارب ما زالت في شيفرة `main` للتوافق وقراءة التاريخ، ومدقق شامل لحزمة الإصدار معلق. |
| FND-32 | NOT_TESTED | قواعد الأهلية مربوطة بالقائمة والبحث وبدء المشغل والمسارات المباشرة. دليل الرسم والتعبئة في سجل الاختبارات. |
| FND-33 | FAIL | مراجع المصدر تحمل الطبعة والمراجعة، وملفات G9 تحمل إصدار نشاطها، ومحاولة BAC تحفظ طبعة/مرحلة. لا يوجد عقد مشترك لحفظ إصدار المحرك لكل محاولة. |
| FND-34 | BLOCKED | يلزم بناء طالب موقّع ومحتوى منشور لتغطية الرحلة كاملة في وضع الطيران. |
| FND-35 | NOT_TESTED | لم تُنفّذ تجربة أصل شبكي غير متاح على هاتف. مكتبة G9 الحالية تعتمد URI من مزود المستندات ومعالجة خاصة لتعذر فتحه. |
| FND-36 | FAIL | نتائج BAC محفوظة محليًا، لكن لا يوجد عقد مسودة طويلة يعيدها في جلسة جديدة دون اتصال. |
