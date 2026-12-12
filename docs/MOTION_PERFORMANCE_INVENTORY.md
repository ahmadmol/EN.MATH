# جرد الشاشات والحالات

ترتيب المراجعة في [سجل التنفيذ](MOTION_PERFORMANCE_EXECUTION.md). كل وجهة أو حالة غير موثّقة كناجحة هنا تظل ضمن دورة التحقق، حتى إذا كانت تستفيد من الإعداد المشترك.

## مدخل التطبيق خارج رسم التنقل

| الشاشة أو الحالة | الملف | بوابة التحقق |
| --- | --- | --- |
| تحميل بدء التشغيل وشاشة الشعار واسترداد التخزين | `core/navigation/ENMathApp.kt` و`features/onboarding/OnboardingScreens.kt` | `BLOCKED`، تعطل اختبار الواجهة المصغّر وقياس ماكرو. التحقق الوظيفي موثّق. |
| التعريف الأول، ثلاث صفحات | `features/auth/LocalOnboarding.kt` | `PENDING` |
| اختيار المرحلة، مدخل المرحلة، إشعار الضيف، إنشاء ملف، استرجاع ملف أو استيراده | `features/auth/LocalIdentityScreen.kt` | `PENDING` |
| اختيار الرفيق ونجاح إنشاء الملف | `features/student/ModernStudentScreens.kt` | `PENDING` |

## وجهات الرسوم

`main` يبدأ من `home`. رسم `teacher-main` يبدأ من `teacher` عند إتاحة مسار المعلم التجريبي. وجهات `qa` مشروطة بسياسة المحتوى الداخلية، ووجهات الدخول التجريبي لها إعادة توجيه في إصدار الإنتاج.

| الرسم | المسار | المصدر | بوابة التحقق |
| --- | --- | --- | --- |
| مدخل | `splash` | [ENMathApp.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ENMathApp.kt) | `PENDING` |
| مدخل | `onboarding` | [ENMathApp.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ENMathApp.kt) | `PENDING` |
| مدخل | `started` | [ENMathApp.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ENMathApp.kt) | `PENDING` |
| مدخل | `login` | [ENMathApp.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ENMathApp.kt) | `PENDING` |
| مدخل | `account-choice` | [ENMathApp.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ENMathApp.kt) | `PENDING` |
| مدخل | `register-student` | [ENMathApp.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ENMathApp.kt) | `PENDING` |
| مدخل | `register-teacher` | [ENMathApp.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ENMathApp.kt) | `PENDING` |
| مدخل | `verify` | [ENMathApp.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ENMathApp.kt) | `PENDING` |
| مدخل | `forgot` | [ENMathApp.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ENMathApp.kt) | `PENDING` |
| مدخل | `new-password` | [ENMathApp.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ENMathApp.kt) | `PENDING` |
| الجواهر | `gems/wallet` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الجواهر | `gems/review` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `tools` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `focus` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `focus/lesson/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `profile/avatar` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `progress/streak` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `progress/activity` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `training` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `content/status` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `student/privacy` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `student/help` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `qa/practice/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `qa/result/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `qa/review` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/activity` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/goal/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/nature-practice` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/nature-result/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/practice` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/result/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/reference/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/files` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/file/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/player/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/algebra-race` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/fraction-ship` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/algebra` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/geometry` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/exercises` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/source` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `g9/help` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `home` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `study` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `planner` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `review/history` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `review` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `book/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `study/catalog` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `study/demo` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `demo/book/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `topic/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `lesson/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `practice/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `practice/{id}/result?attempt={attempt}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `solver` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `solver/scan` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `solver/history` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `solver/solution/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `explore` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `progress` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `progress/coverage` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `progress/book/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `progress/unit/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `study/review/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `study/laws` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `assignments` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `assignments/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `assignments/{id}/work` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `assignments/{id}/result` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `library` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `search` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `notifications` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `profile` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| الطالب | `settings` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/reference/home` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/reference/study` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/reference/solver` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/reference/lab` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/reference/study/catalog` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/reference/book/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/reference/topic/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/reference/lesson/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/classes` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/classes/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/classes/{id}/students/{student}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/assignments` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/assignments/new` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/assignments/{id}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/assignments/{id}/responses/{student}` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/resources` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/profile` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/settings` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |
| المعلم التجريبي | `teacher/notifications` | [ProductGraphs.kt](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt) | `PENDING` |

## الحوارات والمكونات والحالات

تضاف إلى فحص الوجهة المالكة. تحافظ الحوارات والأوراق على انتقال المكوّن. تفحص المؤشرات حسب تقدّم البيانات الفعلي، وتراجع الحلقات حسب ظهور الشاشة وتقليل الحركة. القائمة أدناه تمثل مواقع استخدام المكونات في الشيفرة.

| المكوّن | الملف | عدد مواقع الاستخدام |
| --- | --- | --- |
| `AlertDialog` | [`core/design/ProductComponents.kt`](../app/src/main/java/com/ahmadmol/enmath/core/design/ProductComponents.kt) | 1 |
| `AlertDialog` | [`core/navigation/ENMathApp.kt`](../app/src/main/java/com/ahmadmol/enmath/core/navigation/ENMathApp.kt) | 2 |
| `AlertDialog` | [`features/auth/AuthScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/auth/AuthScreens.kt) | 1 |
| `AlertDialog` | [`features/focus/FocusSessionScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/focus/FocusSessionScreens.kt) | 2 |
| `AlertDialog` | [`features/library/Grade9Files.kt`](../app/src/main/java/com/ahmadmol/enmath/features/library/Grade9Files.kt) | 1 |
| `AlertDialog` | [`features/library/Grade9ResourceOrganization.kt`](../app/src/main/java/com/ahmadmol/enmath/features/library/Grade9ResourceOrganization.kt) | 1 |
| `AlertDialog` | [`features/localgems/LocalGemsScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/localgems/LocalGemsScreens.kt) | 2 |
| `AlertDialog` | [`features/planner/PlannerScreen.kt`](../app/src/main/java/com/ahmadmol/enmath/features/planner/PlannerScreen.kt) | 2 |
| `AlertDialog` | [`features/practice/PracticeScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/practice/PracticeScreens.kt) | 1 |
| `AlertDialog` | [`features/profile/Grade9ProfileScreen.kt`](../app/src/main/java/com/ahmadmol/enmath/features/profile/Grade9ProfileScreen.kt) | 1 |
| `AlertDialog` | [`features/profile/ProductProfileScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/profile/ProductProfileScreens.kt) | 2 |
| `AlertDialog` | [`features/reference/SessionExit.kt`](../app/src/main/java/com/ahmadmol/enmath/features/reference/SessionExit.kt) | 1 |
| `AlertDialog` | [`features/solver/TeacherSolverWorkspace.kt`](../app/src/main/java/com/ahmadmol/enmath/features/solver/TeacherSolverWorkspace.kt) | 1 |
| `AlertDialog` | [`features/solver/WorkspaceScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/solver/WorkspaceScreens.kt) | 3 |
| `AlertDialog` | [`features/student/G9LearningPlayer.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/G9LearningPlayer.kt) | 1 |
| `AlertDialog` | [`features/student/Grade9LearningScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/Grade9LearningScreens.kt) | 1 |
| `AlertDialog` | [`features/student/ModernStudentScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/ModernStudentScreens.kt) | 1 |
| `AlertDialog` | [`features/teacher/AssignmentBuilderScreen.kt`](../app/src/main/java/com/ahmadmol/enmath/features/teacher/AssignmentBuilderScreen.kt) | 2 |
| `AlertDialog` | [`features/teacher/ClassScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/teacher/ClassScreens.kt) | 1 |
| `AlertDialog` | [`features/teacher/TeacherReferenceDashboard.kt`](../app/src/main/java/com/ahmadmol/enmath/features/teacher/TeacherReferenceDashboard.kt) | 2 |
| `AlertDialog` | [`features/teacher/TeacherResourcesScreen.kt`](../app/src/main/java/com/ahmadmol/enmath/features/teacher/TeacherResourcesScreen.kt) | 2 |
| `CircularProgressIndicator` | [`core/design/Components.kt`](../app/src/main/java/com/ahmadmol/enmath/core/design/Components.kt) | 1 |
| `CircularProgressIndicator` | [`core/design/ProductComponents.kt`](../app/src/main/java/com/ahmadmol/enmath/core/design/ProductComponents.kt) | 1 |
| `CircularProgressIndicator` | [`features/library/Grade9Files.kt`](../app/src/main/java/com/ahmadmol/enmath/features/library/Grade9Files.kt) | 1 |
| `CircularProgressIndicator` | [`features/localgems/LocalGemsScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/localgems/LocalGemsScreens.kt) | 1 |
| `CircularProgressIndicator` | [`features/planner/PlannerScreen.kt`](../app/src/main/java/com/ahmadmol/enmath/features/planner/PlannerScreen.kt) | 1 |
| `CircularProgressIndicator` | [`features/student/G9LearningPlayer.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/G9LearningPlayer.kt) | 1 |
| `CircularProgressIndicator` | [`features/student/Grade9LearningScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/Grade9LearningScreens.kt) | 1 |
| `CircularProgressIndicator` | [`features/student/NaturePracticeScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/NaturePracticeScreens.kt) | 1 |
| `CircularProgressIndicator` | [`features/student/StudentHomeBeforeApproved.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/StudentHomeBeforeApproved.kt) | 1 |
| `CircularProgressIndicator` | [`features/student/StudentHomeV2.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/StudentHomeV2.kt) | 1 |
| `Dialog` | [`features/planner/PlannerScreen.kt`](../app/src/main/java/com/ahmadmol/enmath/features/planner/PlannerScreen.kt) | 1 |
| `HorizontalPager` | [`features/auth/LocalOnboarding.kt`](../app/src/main/java/com/ahmadmol/enmath/features/auth/LocalOnboarding.kt) | 1 |
| `LinearProgressIndicator` | [`core/design/Components.kt`](../app/src/main/java/com/ahmadmol/enmath/core/design/Components.kt) | 2 |
| `LinearProgressIndicator` | [`core/design/components/student/InteractiveComponents.kt`](../app/src/main/java/com/ahmadmol/enmath/core/design/components/student/InteractiveComponents.kt) | 1 |
| `LinearProgressIndicator` | [`core/design/components/teacher/ProductivityComponents.kt`](../app/src/main/java/com/ahmadmol/enmath/core/design/components/teacher/ProductivityComponents.kt) | 1 |
| `LinearProgressIndicator` | [`core/design/PremiumLearning.kt`](../app/src/main/java/com/ahmadmol/enmath/core/design/PremiumLearning.kt) | 1 |
| `LinearProgressIndicator` | [`features/auth/LocalIdentityScreen.kt`](../app/src/main/java/com/ahmadmol/enmath/features/auth/LocalIdentityScreen.kt) | 1 |
| `LinearProgressIndicator` | [`features/library/Grade9Files.kt`](../app/src/main/java/com/ahmadmol/enmath/features/library/Grade9Files.kt) | 1 |
| `LinearProgressIndicator` | [`features/localgems/LocalGemsScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/localgems/LocalGemsScreens.kt) | 3 |
| `LinearProgressIndicator` | [`features/planner/PlannerScreen.kt`](../app/src/main/java/com/ahmadmol/enmath/features/planner/PlannerScreen.kt) | 2 |
| `LinearProgressIndicator` | [`features/profile/ProductProfileScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/profile/ProductProfileScreens.kt) | 1 |
| `LinearProgressIndicator` | [`features/reference/ReferenceHome.kt`](../app/src/main/java/com/ahmadmol/enmath/features/reference/ReferenceHome.kt) | 1 |
| `LinearProgressIndicator` | [`features/student/CurriculumScreen.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/CurriculumScreen.kt) | 1 |
| `LinearProgressIndicator` | [`features/student/G9LearningPlayer.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/G9LearningPlayer.kt) | 1 |
| `LinearProgressIndicator` | [`features/student/Grade9Experience.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/Grade9Experience.kt) | 1 |
| `LinearProgressIndicator` | [`features/student/Grade9LearningScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/Grade9LearningScreens.kt) | 1 |
| `LinearProgressIndicator` | [`features/student/NaturePracticeScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/NaturePracticeScreens.kt) | 1 |
| `LinearProgressIndicator` | [`features/student/OriginalDraftPracticeScreen.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/OriginalDraftPracticeScreen.kt) | 1 |
| `LinearProgressIndicator` | [`features/teacher/AssignmentBuilderScreen.kt`](../app/src/main/java/com/ahmadmol/enmath/features/teacher/AssignmentBuilderScreen.kt) | 1 |
| `LinearProgressIndicator` | [`features/teacher/ClassScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/teacher/ClassScreens.kt) | 1 |
| `LinearProgressIndicator` | [`features/teacher/TeacherProductivityScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/teacher/TeacherProductivityScreens.kt) | 1 |
| `ModalBottomSheet` | [`features/student/ModernJourneyHome.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/ModernJourneyHome.kt) | 2 |
| `rememberInfiniteTransition` | [`core/design/ModernStudentDesign.kt`](../app/src/main/java/com/ahmadmol/enmath/core/design/ModernStudentDesign.kt) | 1 |
| `rememberInfiniteTransition` | [`features/focus/FocusSessionScreens.kt`](../app/src/main/java/com/ahmadmol/enmath/features/focus/FocusSessionScreens.kt) | 1 |
| `rememberInfiniteTransition` | [`features/student/StudentHomeV2.kt`](../app/src/main/java/com/ahmadmol/enmath/features/student/StudentHomeV2.kt) | 1 |

تشمل حالات المراجعة أيضًا استرداد التخزين والملف التالف، قيود مرحلة الدراسة والمحتوى الداخلي والضيف، ملف PDF أو Word مفقودًا أو غير قابل للفتح، بيانات الجواهر والمراجعة الأسبوعية قيد التحميل أو المتعذّرة، نتائج البحث الفارغة، القوائم المحلية الفارغة، وإلغاء التدريب والخروج من جلسة التركيز. تسرد [مصفوفة الحالات السابقة](../SUPPORTING_STATES_COVERAGE.csv) الحدود الوظيفية المعروفة. تُحدّد الحاجة إلى سحب التحديث والترقيم عند مراجعة مصدر كل قائمة.
