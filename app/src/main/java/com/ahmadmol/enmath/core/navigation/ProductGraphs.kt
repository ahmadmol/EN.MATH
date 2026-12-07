package com.ahmadmol.enmath.core.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.core.AssignmentSubmissionResult
import com.ahmadmol.enmath.core.localgems.LocalGemsPolicy
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.ahmadmol.enmath.core.AppViewModel
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.design.*
import com.ahmadmol.enmath.core.model.*
import com.ahmadmol.enmath.features.assignments.*
import com.ahmadmol.enmath.features.courses.*
import com.ahmadmol.enmath.features.courses.interactive.*
import com.ahmadmol.enmath.features.explore.*
import com.ahmadmol.enmath.features.home.*
import com.ahmadmol.enmath.features.library.*
import com.ahmadmol.enmath.features.localgems.*
import com.ahmadmol.enmath.core.localgems.LocalGemsUiState
import com.ahmadmol.enmath.features.notifications.*
import com.ahmadmol.enmath.features.practice.*
import com.ahmadmol.enmath.features.profile.*
import com.ahmadmol.enmath.features.progress.*
import com.ahmadmol.enmath.features.reference.*
import com.ahmadmol.enmath.features.search.*
import com.ahmadmol.enmath.features.solver.*
import com.ahmadmol.enmath.features.focus.FocusSessionEntry
import com.ahmadmol.enmath.features.student.*
import com.ahmadmol.enmath.features.teacher.*

/** Shared with host QA so the wallet destination uses its real production component. */
fun NavGraphBuilder.localGemsGraph(app: AppViewModel, back: () -> Unit, logout: () -> Unit) {
    composable("gems/wallet") {
        val state by app.state.collectAsStateWithLifecycle()
        app.gems?.let { LocalGemsScreen(state, it, logout) }
    }
    composable("gems/review") {
        val state by app.state.collectAsStateWithLifecycle()
        app.gems?.let { LocalWeeklyReviewScreen(state, it, back) }
    }
}

fun NavGraphBuilder.studentGraph(
    nav: NavHostController,
    app: AppViewModel,
    solver: SolverViewModel,
    open: (String) -> Unit,
    logout: () -> Unit,
    guarded: (() -> Unit) -> Unit,
    switchRole: (() -> Unit)?,
) {
    fun route(path: String) {
        open(path)
    }
    fun openHistory(id: String) {
        val item = app.state.value.product.history.find { it.id == id } ?: return
        if (item.topicId == "graph") { solver.graph(item.expression); route("explore") }
        else route("solver/solution/$id")
    }
    fun lesson(id: String) {
        route("lesson/$id")
    }
    fun solve(expression: String, topic: String, owner: String?) {
        val id = app.history(expression, topic, owner)
        if (id.isNotEmpty()) route("solver/solution/$id")
    }
    composable(Routes.Tools) {
        val state by app.state.collectAsStateWithLifecycle()
        ModernToolsScreen(state, ::route)
    }
    composable(Routes.Focus) {
        val state by app.state.collectAsStateWithLifecycle()
        val demo = app.repository as? LocalDemoRepository
        FocusSessionEntry(state, demo?.focusSessions, demo?.studentExperience, ::route)
    }
    composable(Routes.FocusLesson) { entry ->
        val state by app.state.collectAsStateWithLifecycle()
        val demo = app.repository as? LocalDemoRepository
        FocusSessionEntry(state, demo?.focusSessions, demo?.studentExperience, ::route,
            initialLessonId = entry.arguments?.getString("id"))
    }
    composable(Routes.Avatar) {
        val state by app.state.collectAsStateWithLifecycle()
        AvatarSelectionScreen(state, (app.repository as? LocalDemoRepository)?.studentExperience) { nav.popBackStack() }
    }
    composable(Routes.Streak) {
        val state by app.state.collectAsStateWithLifecycle()
        ModernStreakScreen(state, app.repository as? LocalDemoRepository, ::route)
    }
    composable(Routes.Activity) {
        val state by app.state.collectAsStateWithLifecycle()
        ModernProgressScreen(state, app.repository as? LocalDemoRepository, ::route, activity = true)
    }
    composable("training") {
        val state by app.state.collectAsStateWithLifecycle()
        ModernTrainingHub(state, ::route)
    }
    listOf("content/status", "student/privacy", "student/help").forEach { page ->
        composable(page) {
            val state by app.state.collectAsStateWithLifecycle()
            StudentInformationScreen(state, page.substringAfter('/'), ::route)
        }
    }
    composable("qa/practice/{id}") { entry ->
        val state by app.state.collectAsStateWithLifecycle()
        if (!StudentContentManifest.allowsInternal(state, StudyStage.G9)) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        OriginalDraftPracticeScreen(state, (app.repository as? LocalDemoRepository)?.studentExperience, entry.arguments?.getString("id").orEmpty(), ::route)
    }
    composable("qa/result/{id}") { entry ->
        val state by app.state.collectAsStateWithLifecycle()
        if (!StudentContentManifest.allowsInternal(state, StudyStage.G9)) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        OriginalDraftPracticeScreen(state, (app.repository as? LocalDemoRepository)?.studentExperience, entry.arguments?.getString("id").orEmpty(), ::route, result = true)
    }
    composable("qa/review") {
        val state by app.state.collectAsStateWithLifecycle()
        if (!StudentContentManifest.allowsInternal(state, StudyStage.G9)) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        OriginalDraftReviewScreen(state, (app.repository as? LocalDemoRepository)?.studentExperience, ::route)
    }
    composable(Routes.Grade9Activity) {
        val state by app.state.collectAsStateWithLifecycle()
        if(state.user?.studyStage != StudyStage.G9 || state.user?.type == AccountType.Teacher || !state.catalogAvailable) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        val repo=app.repository as? LocalDemoRepository
        val gems=app.gems?.ui?.collectAsStateWithLifecycle()?.value ?: LocalGemsUiState()
        Grade9ActivityScreen(state,repo?.grade9Study,repo?.planner,gems,::route)
    }
    composable(Routes.Grade9Goal) { entry ->
        val state by app.state.collectAsStateWithLifecycle()
        if(state.user?.studyStage != StudyStage.G9 || state.user?.type == AccountType.Teacher || !state.catalogAvailable) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        Grade9GoalScreen(state,(app.repository as? LocalDemoRepository)?.planner,entry.arguments?.getString("id").orEmpty(),::route)
    }
    // A separate six-question pilot for internal builds.
    composable(NaturePracticeGrader.ROUTE) {
        val state by app.state.collectAsStateWithLifecycle()
        val context = LocalContext.current
        val debuggable = context.applicationInfo.flags and
            android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
        val firstTopic = SourceCurricula.forStage(StudyStage.G9).book("G9-ALG")
            ?.units?.firstOrNull()?.researches?.firstOrNull()
        if (!debuggable || !StudentContentManifest.allowsGrade9Activity(state, Grade9NatureLesson.LESSON_ID) ||
            firstTopic == null || !NaturePracticeBank.matches(firstTopic)) {
            StageContentUnavailable { route(Routes.Study) }
            return@composable
        }
        NaturePracticeScreen(state, (app.repository as? LocalDemoRepository)?.naturePractice,
            openResult = { attemptId ->
                nav.navigate("g9/nature-result/$attemptId") {
                    popUpTo(NaturePracticeGrader.ROUTE) { inclusive = true }
                    launchSingleTop = true
                }
            },
            goBack = { nav.popBackStack() },
            openLesson = { nav.navigate("lesson/${Grade9NatureLesson.LESSON_ID}") })
    }
    composable("g9/nature-result/{id}") { entry ->
        val state by app.state.collectAsStateWithLifecycle()
        val scope = StudentCatalog.scope(state)
        if (scope?.stage != StudyStage.G9 || !StudentCatalog.accepts(state, scope)) {
            StageContentUnavailable { route(Routes.Study) }
            return@composable
        }
        val id = entry.arguments?.getString("id").orEmpty()
        val repository = (app.repository as? LocalDemoRepository)?.naturePractice
        val debuggable = LocalContext.current.applicationInfo.flags and
            android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
        if (!debuggable || !state.internalContentEnabled) {
            val owned = remember(scope, id, repository) {
                (repository?.read(scope) as? NatureRead.Ready)?.data?.attempts?.any { it.id == id } == true
            }
            if (!owned) {
                StageContentUnavailable { route(Routes.Study) }
                return@composable
            }
        }
        NaturePracticeResultScreen(state, repository, id,
            backToPath = { nav.navigate(Routes.Home) {
                popUpTo(Routes.Home) { inclusive = false }
                launchSingleTop = true
            } },
            retry = { nav.navigate(NaturePracticeGrader.ROUTE) {
                popUpTo("g9/nature-result/{id}") { inclusive = true }
                launchSingleTop = true
            } },
            openLesson = { nav.navigate("lesson/${Grade9NatureLesson.LESSON_ID}") })
    }
    composable("g9/practice") { entry ->
        val state by app.state.collectAsStateWithLifecycle()
        if (!StudentContentManifest.allowsGrade9Activity(state, Grade9Pilot.lessonId)) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        val vm: Grade9PracticeViewModel = viewModel(entry)
        Grade9PracticeScreen(state, (app.repository as? LocalDemoRepository)?.grade9Study, vm) { path ->
            nav.navigate(path) { popUpTo("g9/practice") { inclusive = true }; launchSingleTop = true }
        }
    }
    composable("g9/result/{id}") { entry ->
        val state by app.state.collectAsStateWithLifecycle()
        if (state.user?.studyStage != StudyStage.G9 || !state.catalogAvailable) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        Grade9ResultScreen(state, (app.repository as? LocalDemoRepository)?.grade9Study, entry.arguments?.getString("id").orEmpty(), ::route)
    }
    composable("g9/reference/{id}") { entry ->
        val state by app.state.collectAsStateWithLifecycle()
        val id = entry.arguments?.getString("id").orEmpty()
        if (state.user?.studyStage != StudyStage.G9 || !state.catalogAvailable ||
            SourceCurricula.forStage(StudyStage.G9).research(id) == null) {
            StageContentUnavailable { route(Routes.Study) }
            return@composable
        }
        SourceResearchScreen(id, state,
            (app.repository as? LocalDemoRepository)?.planner, (app.repository as? LocalDemoRepository)?.sourceWorkspace, ::route)
    }
    composable("g9/files") {
        val state by app.state.collectAsStateWithLifecycle()
        if (state.user?.studyStage != StudyStage.G9 || !state.catalogAvailable) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        Grade9FilesScreen(state, (app.repository as? LocalDemoRepository)?.grade9Study, ::route)
    }
    composable("g9/file/{id}") { entry ->
        val state by app.state.collectAsStateWithLifecycle()
        if (state.user?.studyStage != StudyStage.G9 || !state.catalogAvailable) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        Grade9FileScreen(state, (app.repository as? LocalDemoRepository)?.grade9Study, entry.arguments?.getString("id").orEmpty())
    }
    composable(Routes.Grade9Player) { entry ->
        val state by app.state.collectAsStateWithLifecycle()
        val id = entry.arguments?.getString("id").orEmpty()
        if (!StudentContentManifest.allowsGrade9Activity(state, id)) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        G9LearningPlayer(
            stationId = id,
            state = state,
            repository = app.repository as? LocalDemoRepository,
            onFinish = { attemptId ->
                nav.navigate("g9/result/$attemptId") {
                    popUpTo(Routes.Home) { inclusive = false }
                    launchSingleTop = true
                }
            },
            onNatureResult = { attemptId ->
                nav.navigate("g9/nature-result/$attemptId") {
                    popUpTo(Routes.Home) { inclusive = false }
                    launchSingleTop = true
                }
            },
            onOpenReference = { refId -> route("g9/reference/$refId") },
            onClose = { nav.popBackStack() }
        )
    }
    composable(Routes.AlgebraRace) {
        val state by app.state.collectAsStateWithLifecycle()
        if (!StudentContentManifest.allowsInternal(state, StudyStage.G9)) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        AlgebraRaceGame(onBack = { nav.popBackStack() })
    }
    composable(Routes.FractionShip) {
        val state by app.state.collectAsStateWithLifecycle()
        if (!StudentContentManifest.allowsInternal(state, StudyStage.G9)) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        FractionShipGame(onBack = { nav.popBackStack() })
    }
    listOf(Routes.Grade9Algebra, Routes.Grade9Geometry, Routes.Grade9Exercises,
        Routes.Grade9Source, Routes.Grade9Help).forEach { destination ->
        composable(destination) {
            val state by app.state.collectAsStateWithLifecycle()
            if (state.user?.studyStage != StudyStage.G9 || !state.catalogAvailable) {
                StageContentUnavailable { route(Routes.Study) }
            } else when (destination) {
                Routes.Grade9Algebra -> Grade9SubjectScreen(state, false, ::route)
                Routes.Grade9Geometry -> Grade9SubjectScreen(state, true, ::route)
                Routes.Grade9Exercises -> Grade9ExercisesScreen(state, ::route, (app.repository as? LocalDemoRepository)?.grade9Study)
                Routes.Grade9Source -> Grade9SourceScreen()
                Routes.Grade9Help -> Grade9HelpScreen(::route)
            }
        }
    }
    composable(Routes.Home) {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        val gems = app.gems?.ui?.collectAsStateWithLifecycle()?.value ?: LocalGemsUiState()
        if (state.user?.localId != null) ModernJourneyHome(state, ::route, gems, app.repository as? LocalDemoRepository)
        else DualStageHome(state, ::route, gems, (app.repository as? LocalDemoRepository)?.planner, (app.repository as? LocalDemoRepository)?.sourceWorkspace, (app.repository as? LocalDemoRepository)?.grade9Study, (app.repository as? LocalDemoRepository)?.naturePractice)
    }
    composable(Routes.Study) {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        ScopedStudyScreen(state, ::route)
    }
    composable("planner") {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        (app.repository as? LocalDemoRepository)?.let { com.ahmadmol.enmath.features.planner.PlannerScreen(state, it.planner, open = ::route) }
    }
    composable("review/history") {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        PreservedLearningHistory(state)
    }
    composable("review") {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        val context = LocalContext.current
        val qaAvailable = remember(context) { OriginalDraftBank.loadQa(context) != null }
        Column(Modifier.fillMaxSize()) {
            if (qaAvailable && state.user?.studyStage == StudyStage.G9) OutlinedButton({ route("qa/review") }, Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("review-qa-mistakes")) { Text(tr("Internal QA mistake notebook", "دفتر أخطاء الاختبار الداخلي")) }
            Box(Modifier.weight(1f)) {
                RecordedProgressScreen(state, ::route, review = true, grade9Study = (app.repository as? LocalDemoRepository)?.grade9Study, naturePractice = (app.repository as? LocalDemoRepository)?.naturePractice)
            }
        }
    }
    composable(Routes.Book) { e ->
        val state by app.state.collectAsStateWithLifecycle()
        if (state.user?.studyStage == StudyStage.G9 && state.catalogAvailable) {
            val id = e.arguments?.getString("id").orEmpty()
            if (SourceCurricula.forStage(StudyStage.G9).book(id) == null) StageContentUnavailable { route(Routes.Study) }
            else SourceBookScreen(StudyStage.G9, id, ::route, state, (app.repository as? LocalDemoRepository)?.sourceWorkspace)
            return@composable
        }
        val ticket = LearningRules.sessionOwner(state)
        if (state.user?.studyStage == StudyStage.BAC && state.catalogAvailable && BacSourceCatalog.book(e.arguments?.getString("id").orEmpty()) != null) {
            SourceBookScreen(StudyStage.BAC, e.arguments?.getString("id").orEmpty(), ::route, state, (app.repository as? LocalDemoRepository)?.sourceWorkspace); return@composable
        }
        if (state.books.none { it.id == e.arguments?.getString("id") }) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        BookDetailsScreen(
            e.arguments?.getString("id").orEmpty(),
            state.copy(completed = StudentCatalog.completed(state)),
            { route("topic/$it") },
            ::lesson,
        )
    }
    composable("study/catalog") {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        ScopedStudyScreen(state, ::route)
    }
    composable("study/demo") {
        val state by app.state.collectAsStateWithLifecycle()
        if (!StudentContentManifest.allowsInternal(state, StudyStage.BAC)) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        ScopedStudyScreen(state, ::route, showDemo = true)
    }
    composable("demo/book/{id}") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        if (state.user?.studyStage != StudyStage.BAC || state.books.none { it.id == e.arguments?.getString("id") }) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        BookDetailsScreen(e.arguments?.getString("id").orEmpty(), state.copy(completed = StudentCatalog.completed(state)),
            { route("topic/$it") }, ::lesson)
    }
    composable(Routes.Topic) { e ->
        val state by app.state.collectAsStateWithLifecycle()
        if(state.user?.studyStage == StudyStage.G9 && state.user?.type != AccountType.Teacher && state.catalogAvailable) {
            val id=e.arguments?.getString("id").orEmpty()
            if (SourceCurricula.forStage(StudyStage.G9).unit(id) == null) StageContentUnavailable { route(Routes.Study) }
            else SourceUnitScreen(StudyStage.G9,id,::route) { G9PinUnitAction(state,(app.repository as? LocalDemoRepository)?.planner,id) }
            return@composable
        }
        val ticket = LearningRules.sessionOwner(state)
        if (state.user?.studyStage == StudyStage.BAC && state.catalogAvailable && BacSourceCatalog.unit(e.arguments?.getString("id").orEmpty()) != null) {
            BacSourceUnitScreen(e.arguments?.getString("id").orEmpty(), ::route, { nav.popBackStack() }); return@composable
        }
        val id = e.arguments?.getString("id").orEmpty()
        if (state.topic(id) == null) StageContentUnavailable { route(Routes.Study) }
        else ScopedStudyScreen(state, ::route, id)
    }
    composable(Routes.Lesson) { e ->
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        val id = e.arguments?.getString("id").orEmpty()
        if (state.user?.studyStage == StudyStage.G9 && state.catalogAvailable) {
            if (id == Grade9NatureLesson.LESSON_ID && StudentContentManifest.allowsGrade9Activity(state, id)) {
                val sourceScope = StudentCatalog.scope(state)
                LaunchedEffect(sourceScope, id) {
                    sourceScope?.let { (app.repository as? LocalDemoRepository)?.sourceWorkspace?.visit(it, Grade9NatureLesson.ref) }
                }
                NatureLessonScreen(
                    state = state,
                    repository = (app.repository as? LocalDemoRepository)?.naturePractice,
                    open = ::route,
                    goBack = { nav.popBackStack() }
                )
                return@composable
            }
            if (id == Grade9Pilot.lessonId && StudentContentManifest.allowsGrade9Activity(state, id)) {
                val sourceScope = StudentCatalog.scope(state)
                LaunchedEffect(sourceScope, id) { sourceScope?.let { (app.repository as? LocalDemoRepository)?.sourceWorkspace?.visit(it, Grade9Pilot.ref) } }
                Grade9LessonScreen(state, (app.repository as? LocalDemoRepository)?.grade9Study, ::route); return@composable
            }
            if (SourceCurricula.forStage(StudyStage.G9).research(id) == null) {
                StageContentUnavailable { route(Routes.Study) }; return@composable
            }
            SourceResearchScreen(id, state, (app.repository as? LocalDemoRepository)?.planner, (app.repository as? LocalDemoRepository)?.sourceWorkspace, ::route); return@composable
        }
        if (state.user?.studyStage == StudyStage.BAC && state.catalogAvailable && BacSourceCatalog.lesson(id) != null) {
            SourceResearchScreen(id, state, (app.repository as? LocalDemoRepository)?.planner, (app.repository as? LocalDemoRepository)?.sourceWorkspace, ::route); return@composable
        }
        if (state.lesson(id) == null) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        val lessonOwner by rememberSaveable(id, "gems-lesson-owner") { mutableStateOf(ticket) }
        LaunchedEffect(id, state.user?.localId) { app.openLesson(id, lessonOwner) }
        if (id == LimitsLessonSequence.lessonId) {
            val vm: InteractiveLessonViewModel = viewModel(e)
            val interactiveOwner = vm.gemsOwner(ticket)
            InteractiveLimitsScreen(
                state,
                vm,
                { if (!app.completeInteractive(id, vm.answers.value, interactiveOwner)) vm.releaseCompletion() },
                { route("practice/${LimitsLessonSequence.practiceId}") },
            )
        } else
            LessonScreen(
                id = id,
                state = state,
                onComplete = { app.complete(id, lessonOwner) },
                onPractice = { route("practice/$it") },
                onNext = ::lesson,
                onBookmark = { app.bookmark(id, startedBy = ticket) },
                onVerified = { answer, owner -> app.verifyLesson(id, answer, owner) },
                onBack = { nav.popBackStack() },
                onSearch = { route("search") },
                onNotification = { route("notifications") },
            )
    }
    composable("practice/{id}") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        val id = e.arguments?.getString("id").orEmpty()
        if (state.user?.studyStage == StudyStage.G9 && state.catalogAvailable) {
            val catalog = SourceCurricula.forStage(StudyStage.G9)
            if (catalog.research(id) == null && catalog.unit(id.removeSuffix("-review")) == null) {
                StageContentUnavailable { route(Routes.Study) }; return@composable
            }
            SourceExercisePending(StudyStage.G9, id, ::route); return@composable
        }
        if (state.user?.studyStage == StudyStage.BAC && state.catalogAvailable && (BacSourceCatalog.lesson(id) != null || BacSourceCatalog.section(id) != null)) {
            SourceExercisePending(StudyStage.BAC, id, ::route); return@composable
        }
        val set = state.practiceSets.find { it.id == id }
        if (set == null) { StageContentUnavailable { route(Routes.Study) }; return@composable }
        val vm: QuizViewModel = viewModel(e)
        val practiceOwner = vm.gemsOwner(ticket)
        val finish: (Map<String, String>, Int) -> Unit = { answers, seconds ->
            if (app.recordPractice(id, answers, seconds, practiceOwner, vm.commandId))
                nav.navigate("practice/$id/result?attempt=${vm.commandId}") { popUpTo("practice/{id}") { inclusive = true } }
            else vm.releaseFinish()
        }
        if (id == LimitsLessonSequence.practiceId) LimitsPracticeScreen(state, vm, finish)
        else
            PracticeScreen(
                set?.questionIds.orEmpty(),
                set?.title?.text().orEmpty(),
                vm,
                product = state.product,
                onFinish = finish,
            )
    }
    composable("practice/{id}/result?attempt={attempt}", arguments = listOf(androidx.navigation.navArgument("attempt") { type = androidx.navigation.NavType.StringType; nullable = true; defaultValue = null })) { e ->
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        val id = e.arguments?.getString("id").orEmpty()
        val source = SourceCurricula.forState(state)
        if (source?.research(id) != null) { SourceExercisePending(source.stage, id, ::route); return@composable }
        val attempt = e.arguments?.getString("attempt")
        if (savedPracticeAttempt(state, id, attempt) == null) StageContentUnavailable { route(Routes.Study) }
        else SavedPracticeResultScreen(state, id, ::route, attempt)
    }
    composable(Routes.Solver) {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        val owner = ticket
        SolverWorkspace(solver, state, { expression, topic ->
            val result = app.history(expression, topic, owner)
            if (result.isNotEmpty()) route("solver/solution/$result")
        }, { path ->
            if (path == "explore") solver.graph(solver.expression.value)
            route(path)
        })
    }
    composable("solver/scan") {
        SolverScanScreen(onClose = { nav.popBackStack() })
    }
    composable("solver/history") {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        SolverHistoryScreen(
            state,
            ::openHistory,
            { id ->
                app.product(ticket) { p ->
                    p.copy(
                        history = p.history.filterNot { it.id == id },
                        savedProblems = p.savedProblems - id,
                    )
                }
            },
            { app.product(ticket) { it.copy(history = emptyList(), savedProblems = emptySet()) } },
            onBack = { nav.popBackStack() },
        )
    }
    composable("solver/solution/{id}") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        val id = e.arguments?.getString("id").orEmpty()
        val h = state.product.history.find { it.id == id }
        if (h == null || h.topicId == "graph") { StageContentUnavailable { route(Routes.Study) }; return@composable }
        val solution = DemoSolverEngine().solve(h?.expression.orEmpty())
        ProductSolutionScreen(
            solution,
            state,
            id in state.product.savedProblems,
            { app.bookmark(id, true, ticket) },
            {
                if (LearningRules.acceptsCommand(app.state.value, ticket)) {
                solver.edit(solution.expression)
                nav.navigate(Routes.Solver) {
                    popUpTo(Routes.Solver)
                    launchSingleTop = true
                }
                }
            },
            ::lesson,
            {
                if (LearningRules.acceptsCommand(app.state.value, ticket)) {
                    solver.edit(it)
                    solver.solve()
                    solve(it, solver.solution.topicId, ticket)
                }
            },
        )
    }
    composable("explore") {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        androidx.compose.runtime.key(ticket, solver.graphInput) {
            ExploreScreen(solver.graphInput, ::route) { expression ->
                app.saveGraph(expression, ticket)
            }
        }
    }
    composable(Routes.Progress) {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        if (state.user?.localId != null) { ModernProgressScreen(state, app.repository as? LocalDemoRepository, ::route); return@composable }
        SourceProgressScreen(state, ::route, (app.repository as? LocalDemoRepository)?.planner, grade9Study = (app.repository as? LocalDemoRepository)?.grade9Study, naturePractice = (app.repository as? LocalDemoRepository)?.naturePractice)
    }
    composable("progress/coverage") {
        val state by app.state.collectAsStateWithLifecycle()
        SourceProgressScreen(state, ::route, (app.repository as? LocalDemoRepository)?.planner, grade9Study = (app.repository as? LocalDemoRepository)?.grade9Study, naturePractice = (app.repository as? LocalDemoRepository)?.naturePractice)
    }
    composable("progress/book/{id}") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        SourceProgressScreen(state, ::route, (app.repository as? LocalDemoRepository)?.planner, bookId = e.arguments?.getString("id"), grade9Study = (app.repository as? LocalDemoRepository)?.grade9Study, naturePractice = (app.repository as? LocalDemoRepository)?.naturePractice)
    }
    composable("progress/unit/{id}") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        SourceProgressScreen(state, ::route, (app.repository as? LocalDemoRepository)?.planner, unitId = e.arguments?.getString("id"), grade9Study = (app.repository as? LocalDemoRepository)?.grade9Study, naturePractice = (app.repository as? LocalDemoRepository)?.naturePractice)
    }
    composable("study/review/{id}") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        SourceReviewHub(state, e.arguments?.getString("id").orEmpty(), ::route)
    }
    composable("study/laws") {
        val state by app.state.collectAsStateWithLifecycle()
        SourceReviewHub(state, "all", ::route, laws = true)
    }
    composable("assignments") {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        ProtectedContent(state, guarded) {
            AssignmentListScreen(state, { route("assignments/$it") })
        }
    }
    composable("assignments/{id}") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        val id = e.arguments?.getString("id").orEmpty()
        ProtectedContent(state, guarded) {
            AssignmentDetailsScreen(
                id,
                state,
                { route("assignments/$id/work") },
                { route("assignments/$id/result") },
            )
        }
    }
    composable("assignments/{id}/work") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        val id = e.arguments?.getString("id").orEmpty()
        val a = state.product.assignments.find { it.id == id }
        val vm: QuizViewModel = viewModel(e)
        val assignmentOwner = vm.gemsOwner(ticket)
        var rejectionReason by remember { mutableStateOf<AssignmentSubmissionResult?>(null) }
        var isSubmitting by remember { mutableStateOf(false) }
        ProtectedContent(state, guarded) {
            Column(Modifier.fillMaxSize()) {
                rejectionReason?.let { reason ->
                    val message = when (reason) {
                        is AssignmentSubmissionResult.DeadlinePassed ->
                            if (state.language == Language.Arabic)
                                "انتهى موعد تسليم الواجب. تعذر حفظ التسليم."
                            else
                                "The assignment deadline has passed. Submission could not be saved."
                        is AssignmentSubmissionResult.AttemptsExhausted ->
                            if (state.language == Language.Arabic)
                                "استنفدت جميع المحاولات المتاحة لهذا الواجب."
                            else
                                "You have used all available attempts for this assignment."
                        is AssignmentSubmissionResult.GuestUser ->
                            if (state.language == Language.Arabic)
                                "الزائر لا يمكنه تسليم الواجبات. يرجى تسجيل الدخول."
                            else
                                "Guest users cannot submit assignments. Please sign in."
                        else ->
                            if (state.language == Language.Arabic)
                                "تعذر تسليم الواجب."
                            else
                                "Could not submit assignment."
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("assignment-rejection-banner")
                    ) {
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                Box(Modifier.weight(1f)) {
                    PracticeScreen(
                        a?.questionIds.orEmpty(),
                        a?.title?.text().orEmpty(),
                        vm,
                        hints = a?.hints == true,
                        assignment = true,
                        product = state.product,
                    ) { answers, seconds ->
                        if (isSubmitting) return@PracticeScreen
                        isSubmitting = true
                        val res = app.submitAssignment(id, answers, seconds, assignmentOwner, vm.commandId)
                        if (res is AssignmentSubmissionResult.Submitted) {
                            nav.navigate("assignments/$id/result") {
                                popUpTo("assignments/{id}/work") { inclusive = true }
                            }
                        } else {
                            isSubmitting = false
                            vm.releaseFinish()
                            rejectionReason = res
                        }
                    }
                }
            }
        }
    }
    composable("assignments/{id}/result") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        ProtectedContent(state, guarded) {
            AssignmentResultScreen(e.arguments?.getString("id").orEmpty(), state)
        }
    }
    composable("library") {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        LibraryScreen(state, ::lesson, ::openHistory) {
            if (state.user?.studyStage == StudyStage.G9) Grade9FilesEntry(::route)
            SourceSavedLibrary(state, (app.repository as? LocalDemoRepository)?.sourceWorkspace, ::route)
            if (state.user?.studyStage == StudyStage.G9 && state.catalogAvailable)
                Grade9LibraryLinks(state, (app.repository as? LocalDemoRepository)?.planner, ::route)
            else BacSourceLibraryLinks(state, (app.repository as? LocalDemoRepository)?.planner, ::route)
        }
    }
    composable("search") {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        SearchScreen(state, { app.search(it, ticket) }, ::route)
    }
    composable("notifications") {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        NotificationsScreen(
            state,
            false,
            { id -> app.product(ticket) { it.copy(readNotifications = it.readNotifications + id) } },
            {
                app.product(ticket) {
                    it.copy(
                        readNotifications =
                            it.readNotifications +
                                it.notifications.filterNot { it.teacher }.map { it.id }
                    )
                }
            },
            ::route,
        )
    }
    composable(Routes.Profile) {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        val gems = app.gems?.ui?.collectAsStateWithLifecycle()?.value ?: LocalGemsUiState()
        if (state.user?.localId != null) { ModernProfileScreen(state, app.repository as? LocalDemoRepository, gems, open, logout, app::language, app::theme); return@composable }
        ProductProfileScreen(state, false, open, logout, switchRole, app::language, gems, (app.repository as? LocalDemoRepository)?.planner)
    }
    composable("settings") {
        val state by app.state.collectAsStateWithLifecycle()
        val ticket = LearningRules.sessionOwner(state)
        SettingsScreen(
            state,
            app::theme,
            app::language,
            { enabled, reminder ->
                app.product(ticket) { it.copy(notificationsEnabled = enabled, reminder = reminder) }
            },
            logout,
        )
    }
}

@Composable
private fun ProtectedContent(
    state: LearningState,
    guarded: (() -> Unit) -> Unit,
    content: @Composable () -> Unit,
) {
    if (state.user?.type == AccountType.Guest && state.user.localId == null)
        ScreenPage {
            EmptyState(label(TextKey.t_e7bae5277c), label(TextKey.t_0656950f60))
            PrimaryButton(label(TextKey.t_604824dd52), { guarded {} })
        }
    else content()
}


@Composable
private fun StageContentUnavailable(returnToCurriculum: (() -> Unit)? = null) {
    ScreenPage { EmptyState(tr("Stage content unavailable", "محتوى المرحلة غير متاح"),
        tr("This item is unavailable for the active file.", "هذا العنصر غير متاح للملف النشط."))
        if (returnToCurriculum != null) {
            PrimaryButton(tr("Return to Curriculum", "العودة إلى المنهج"), returnToCurriculum,
                Modifier.testTag("return-to-curriculum"))
        }
    }
}

fun NavGraphBuilder.teacherGraph(
    nav: NavHostController,
    app: AppViewModel,
    open: (String) -> Unit,
    logout: () -> Unit,
    switchRole: (() -> Unit)?,
) {
    composable(Routes.TeacherHome) {
        val state by app.state.collectAsStateWithLifecycle()
        TeacherHome(state, open, switchRole)
    }
    composable(TeacherReferenceRoutes.Home) {
        val state by app.state.collectAsStateWithLifecycle()
        TeacherHome(state, open, switchRole)
    }
    composable(TeacherReferenceRoutes.Study) {
        val state by app.state.collectAsStateWithLifecycle()
        StudyScreen(
            state,
            { open("teacher/reference/book/$it") },
            { open("teacher/reference/lesson/$it") },
            { path ->
                open(if (path == "explore") TeacherReferenceRoutes.Lab else Routes.TeacherResources)
            },
        )
    }
    composable(TeacherReferenceRoutes.Solver) {
        val state by app.state.collectAsStateWithLifecycle()
        TeacherSolverWorkspace(app, state, open)
    }
    composable(TeacherReferenceRoutes.Lab) { ExploreScreen() }
    composable("teacher/reference/study/catalog") {
        val state by app.state.collectAsStateWithLifecycle()
        StudyScreen(
            state,
            { open("teacher/reference/book/$it") },
            { open("teacher/reference/lesson/$it") },
            { path ->
                open(
                    when (path) {
                        "assignments" -> Routes.TeacherAssignments
                        "explore" -> TeacherReferenceRoutes.Lab
                        else -> Routes.TeacherResources
                    }
                )
            },
        )
    }
    composable("teacher/reference/book/{id}") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        BookDetailsScreen(
            e.arguments?.getString("id").orEmpty(),
            state,
            { open("teacher/reference/topic/$it") },
            { open("teacher/reference/lesson/$it") },
        )
    }
    composable("teacher/reference/topic/{id}") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        ReferencePage("screen-teacher-topic") {
            val topic = state.topic(e.arguments?.getString("id").orEmpty())
            RefHeading(topic?.title?.text().orEmpty())
            topic?.lessons?.forEach { lesson ->
                RefButton(
                    lesson.title.text(),
                    { open("teacher/reference/lesson/${lesson.id}") },
                    selected = false,
                )
            }
        }
    }
    composable(TeacherReferenceRoutes.Lesson) { entry ->
        val state by app.state.collectAsStateWithLifecycle()
        TeacherReferenceLesson(entry.arguments?.getString("id").orEmpty(), state, open)
    }
    composable(Routes.TeacherClasses) {
        val state by app.state.collectAsStateWithLifecycle()
        ClassesScreen(
            state,
            {
                val id = app.createClass(it)
                open("teacher/classes/$id")
            },
            { open("teacher/classes/$it") },
        )
    }
    composable("teacher/classes/{id}") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        val id = e.arguments?.getString("id").orEmpty()
        TeacherClassDetails(
            id,
            state,
            { open("teacher/classes/$id/students/$it") },
            { open("teacher/assignments/$it") },
        )
    }
    composable("teacher/classes/{id}/students/{student}") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        TeacherStudentDetails(
            e.arguments?.getString("id").orEmpty(),
            e.arguments?.getString("student").orEmpty(),
            state,
            { open("teacher/assignments/$it/responses/${e.arguments?.getString("student")}") },
        )
    }
    composable(Routes.TeacherAssignments) {
        val state by app.state.collectAsStateWithLifecycle()
        TeacherAssignmentsScreen(
            state,
            { open("teacher/assignments/new") },
            { open("teacher/assignments/$it") },
        )
    }
    composable("teacher/assignments/new") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        val vm: AssignmentBuilderViewModel = viewModel(e)
        AssignmentBuilderScreen(
            state,
            vm,
            { q -> app.product { it.copy(questions = it.questions + q) } },
            { a ->
                app.publish(a)
                nav.navigate("teacher/assignments/${a.id}") {
                    popUpTo("teacher/assignments/new") { inclusive = true }
                }
            },
        )
    }
    composable("teacher/assignments/{id}") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        val id = e.arguments?.getString("id").orEmpty()
        TeacherResultsScreen(id, state, { open("teacher/assignments/$id/responses/$it") })
    }
    composable("teacher/assignments/{id}/responses/{student}") { e ->
        val state by app.state.collectAsStateWithLifecycle()
        AssignmentResultScreen(
            e.arguments?.getString("id").orEmpty(),
            state,
            e.arguments?.getString("student").orEmpty(),
            { body ->
                app.feedback(
                    e.arguments?.getString("id").orEmpty(),
                    e.arguments?.getString("student").orEmpty(),
                    body,
                )
            },
        )
    }
    composable(Routes.TeacherResources) {
        val state by app.state.collectAsStateWithLifecycle()
        TeacherResourcesScreen(state, app::createResource, app::shareResource, open)
    }
    composable(Routes.TeacherProfile) {
        val state by app.state.collectAsStateWithLifecycle()
        ProductProfileScreen(state, true, open, logout, switchRole, app::language)
    }
    composable("teacher/settings") {
        val state by app.state.collectAsStateWithLifecycle()
        SettingsScreen(
            state,
            app::theme,
            app::language,
            { enabled, reminder ->
                app.product { it.copy(notificationsEnabled = enabled, reminder = reminder) }
            },
            logout,
        )
    }
    composable("teacher/notifications") {
        val state by app.state.collectAsStateWithLifecycle()
        NotificationsScreen(
            state,
            true,
            { id -> app.product { it.copy(readNotifications = it.readNotifications + id) } },
            {
                app.product {
                    it.copy(
                        readNotifications =
                            it.readNotifications +
                                it.notifications.filter { it.teacher }.map { it.id }
                    )
                }
            },
            open,
        )
    }
}
