# E02 — تطابق الجواهر (AC-E02-02، الخطوة 7)

## القرار: المرحلة الأولى فقط. الدمج في Room مؤجل

- **ما بُني:** `SQLiteLocalGems` انتقل من `:app` إلى `:core:data` دون تغيير في الملف `enmath_local_gems_v1.db` ولا في مخططه. صار يطبّق واجهة `GemsLedger` (في `:core:gamification`). `LocalGemsCoordinator` والشاشات الحالية تستخدمه كما كانت.
- **ما لم يُبنَ:** نقل الجواهر إلى جداول Room. السكربت يشترط اختبار تطابق 100% للرصيد والقيود قبل الدمج. الدمج لا يضيف قيمة للطالب الآن، ويضيف خطر وجود دفترين. **يُعاد فتحه عندما تنتقل شاشات الجواهر إلى Room (E05).**
- **الاستيراد لا يلمس الجواهر.** `LegacyImporter` لا يفتح ملف الجواهر. التصدير يضع الرصيد للعلم فقط، والاستيراد لا يمنح أي جوهرة (F-04).

## التطابق المثبت بالاختبار

`GemsLedgerTest.ledgerReadsEveryFixtureRowExactly` يقرأ اللقطة `multi-profile` بطريقتين: SQL خام على الملف، ثم `GemsLedger.account(owner)`. ويقارن صفًا بصف:

| الجدول | صفوف اللقطة | النتيجة |
|---|---:|---|
| `gem_accounts` (الرصيد، تاريخ التفعيل) | 1 | مطابق. الرصيد 15 |
| `gem_rewards` (المفتاح، النوع، الوحدات، الوقت، اليوم، الأسبوع) | 2 | مطابق بالترتيب |
| `gem_unlocks` | 0 | مطابق |
| `gem_exclusions` | 0 | مطابق |
| `gem_lessons` | 1 | مطابق |
| `gem_assessments` | 1 | مطابق |

- **الرصيد مفسَّر بالكامل بالقيود:** مجموع المكافآت − مجموع الفتح = الرصيد (15). لا منح مخفي ولا تصفير. و`LocalGemsPolicy.validate` ينجح.
- **اختبارات الإصدارات:**
  - `aFileFromANewerVersionOpensReadOnlyAndIsNeverRewritten`: ملف بـ `user_version` أحدث يُقرأ، والكتابة تُرفض، وبصمة الملف لا تتغير.
  - `upgradeLadderNeverThrows`: سلّم الترقية لا يرمي.
  - `anUnknownOwnerHasNoAccountAndReadsDoNotCreateTheFile`: القراءة لا تنشئ الملف.
- **الحذف بتأكيد مزدوج** يحذف حساب المالك من الدفتر، ويبقى الملف نفسه (`ProfileDataPorterTest.deletionNeedsTwoStepsAndRemovesEveryTrace`). وحذف مالك لا يغيّر أي صف لمالك آخر (`GemsLedgerTest.deletingOneOwnerLeavesEveryOtherOwnerRowForRow`).
- اختبارات الجواهر القديمة في `:app` (`*Gems*` و`characterization`) نجحت كلها على الملف بعد نقله.

**النتيجة:** الجواهر متطابقة 100% في اللقطة. لا داعي لـ «توقف واسأل».
