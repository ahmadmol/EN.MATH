package com.ahmadmol.enmath.core.navigation

import androidx.activity.compose.ReportDrawn
import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.ahmadmol.enmath.core.AppViewModel
import com.ahmadmol.enmath.core.data.NaturePracticeGrader
import com.ahmadmol.enmath.core.design.*
import com.ahmadmol.enmath.core.design.tokens.ResourcePackPresentation
import com.ahmadmol.enmath.core.model.*
import com.ahmadmol.enmath.features.auth.*
import com.ahmadmol.enmath.features.courses.*
import com.ahmadmol.enmath.features.onboarding.*
import com.ahmadmol.enmath.features.reference.*
import com.ahmadmol.enmath.features.solver.*
import com.ahmadmol.enmath.features.teacher.TeacherReferenceBottomNav
import com.ahmadmol.enmath.features.teacher.TeacherReferenceRoutes
import com.ahmadmol.enmath.features.localgems.LocalGemsScreen
import com.ahmadmol.enmath.features.localgems.LocalWeeklyReviewScreen
import com.ahmadmol.enmath.core.localgems.LocalGemsPolicy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private class LocalRepositoryHolder(context: android.content.Context) : androidx.lifecycle.ViewModel() {
    private val initialization = MutableStateFlow<Result<com.ahmadmol.enmath.core.di.AppGraph>?>(null)
    val result = initialization.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            initialization.value = runCatching {
                (context.applicationContext as? com.ahmadmol.enmath.ENMathApplication)?.graph()
                    ?: com.ahmadmol.enmath.core.di.AppGraph.create(context.applicationContext)
            }
                .recoverCatching { failure ->
                    // Legacy preference type and JSON errors require the existing recovery UI.
                    if (failure is ClassCastException || failure is org.json.JSONException) {
                        throw com.ahmadmol.enmath.core.data.CorruptLocalData(failure)
                    }
                    throw failure
                }
        }
    }
}

@Composable
fun ENMathApp(providedNav: NavHostController? = null, qaRoute: String? = null) {
    val context = LocalContext.current.applicationContext
    val holder: LocalRepositoryHolder = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = LocalRepositoryHolder(context) as T
    })
    val initialization by holder.result.collectAsStateWithLifecycle()
    val repositoryResult = initialization
    if (repositoryResult == null) {
        ENMathTheme(ThemeMode.System, Language.Arabic, student = true) {
            val loadingLabel = tr("Loading", "جارٍ التحميل")
            Surface(
                Modifier.fillMaxSize().semantics { contentDescription = loadingLabel },
                color = MaterialTheme.colorScheme.background,
            ) {}
        }
        return
    }
    if (repositoryResult.isFailure) {
        val failure = repositoryResult.exceptionOrNull()
        if (failure !is com.ahmadmol.enmath.core.data.CorruptLocalData &&
            failure !is com.ahmadmol.enmath.core.data.LocalDataWriteFailed) throw requireNotNull(failure)
        ENMathTheme(ThemeMode.System, Language.Arabic, student = true) {
            ReportDrawn()
            Surface(Modifier.fillMaxSize().testTag("startup-storage-recovery")) {
                Column(Modifier.safeDrawingPadding().padding(24.dp), verticalArrangement = Arrangement.Center) {
                    Text("تعذّر قراءة البيانات المحلية — Local data needs recovery", style = MaterialTheme.typography.titleLarge)
                    // E02 (AC-E02-03): data from a newer app version is preserved read-only; say so plainly.
                    if (com.ahmadmol.enmath.core.data.LegacySchema.isNewer(failure)) {
                        Text("هذه البيانات من إصدار أحدث من التطبيق. حُفظت كما هي ولم يُغيَّر منها شيء. حدّث التطبيق لفتحها.\nThis data comes from a newer version of the app. It was kept unchanged. Update the app to open it.")
                    } else {
                        Text("حُفظت البيانات الأصلية دون استبدال. أغلق التطبيق واطلب المساعدة لاستعادتها. لا تمسح بيانات التطبيق.\nOriginal data was preserved. Close the app and seek recovery support; do not clear app storage.")
                    }
                }
            }
        }
        return
    }
    val graph = repositoryResult.getOrThrow()
    val repository = graph.repository
    val profiles = graph.profiles
    val stores = graph.stores
    val app: AppViewModel = viewModel(factory = AppViewModel.factory(graph.repository, context, graph.stores))
    val demoAllowed = context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
    val auth: AuthViewModel = viewModel(factory = AuthViewModel.factory(demoAllowed))
    val solver: SolverViewModel = viewModel()

    val state by app.state.collectAsStateWithLifecycle()
    val nav = providedNav ?: key(navigationSessionKey(state)) { rememberNavController() }
    var initialSplash by rememberSaveable { mutableStateOf(state.user == null && !state.onboarded) }
    if (initialSplash) {
        ENMathTheme(state.theme, state.language, student = state.user?.type != AccountType.Teacher, stage = state.user?.studyStage) {
            SplashScreen { initialSplash = false }
        }
        return
    }
    if (state.user == null && !state.onboarded) {
        ENMathTheme(state.theme, state.language, student = true) {
            ReportDrawn()
            LocalOnboarding { repository.finishOnboarding() }
        }
        return
    }
    var demoEntry by rememberSaveable { mutableStateOf(false) }
    var avatarOnboarding by rememberSaveable { mutableStateOf(false) }
    var profileSuccessOnboarding by rememberSaveable { mutableStateOf(false) }
    var renderedProfileId by rememberSaveable { mutableStateOf<String?>(null) }
    var renderedSession by rememberSaveable { mutableStateOf<String?>(null) }
    if (state.user?.localId == null && state.user?.type != AccountType.Teacher && (!demoAllowed || !demoEntry || state.user != null)) {
        ENMathTheme(state.theme, state.language, student = true) {
            ReportDrawn()
            LocalIdentityScreen(state,
                create = { name, stage, guest -> profiles.createLocalProfile(name, stage, guest); app.refreshIdentity(); avatarOnboarding = !guest },
                select = { id -> profiles.selectLocalProfile(id); app.refreshIdentity() },
                importLegacy = { source, stage, name -> profiles.importConfirmedLegacy(source, stage, name); app.refreshIdentity() },
                acknowledgeGuest = profiles::acknowledgeGuestNotice,
                debugEntry = if (demoAllowed) ({
                    if (app.logout()) { auth.chooseRole(AccountType.Teacher); demoEntry = true }
                }) else null)
        }
        return
    }
    if (avatarOnboarding && state.user?.localId != null) {
        ENMathTheme(state.theme, state.language, student = true, stage = state.user?.studyStage) {
            ReportDrawn()
            androidx.activity.compose.BackHandler { avatarOnboarding = false }
            com.ahmadmol.enmath.features.student.AvatarSelectionScreen(state, stores.studentExperience) {
                avatarOnboarding = false
                profileSuccessOnboarding = true
            }
        }
        return
    }
    if (profileSuccessOnboarding && state.user?.localId != null) {
        ENMathTheme(state.theme, state.language, student = true, stage = state.user?.studyStage) {
            ReportDrawn()
            androidx.activity.compose.BackHandler { profileSuccessOnboarding = false }
            com.ahmadmol.enmath.features.student.ProfileSuccessScreen(
                state = state,
                repository = stores.studentExperience,
                onContinue = { profileSuccessOnboarding = false },
                onChangeCompanion = { profileSuccessOnboarding = false; avatarOnboarding = true }
            )
        }
        return
    }
    LaunchedEffect(navigationSessionKey(state)) {
        app.refreshIdentity()
        val id = state.user?.localId
        val sessionKey = navigationSessionKey(state)
        if (sessionKey != renderedSession) {
            solver.reset()
            if (renderedSession != null && id != null) {
                val hasGraph = runCatching { nav.graph }.isSuccess
                if (hasGraph && nav.currentDestination?.route != Routes.Home && nav.currentDestination?.parent?.route != Routes.Main) {
                    runCatching {
                        nav.navigate(Routes.Main) {
                            popUpTo(nav.graph.startDestinationId) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                }
            }
            renderedProfileId = id
            renderedSession = sessionKey
        }
    }

    LaunchedEffect(qaRoute, navigationSessionKey(state)) {
        val target = qaRoute?.takeIf { it == Routes.AlgebraRace || it == Routes.FractionShip } ?: return@LaunchedEffect
        if (!com.ahmadmol.enmath.core.data.MathGames.available(state)) return@LaunchedEffect
        repeat(20) {
            val ready = runCatching { nav.graph }.isSuccess && nav.currentDestination != null
            if (ready) {
                if (nav.currentDestination?.route != target) runCatching { nav.navigate(target) { launchSingleTop = true } }
                return@LaunchedEffect
            }
            kotlinx.coroutines.delay(100)
        }
    }

    LaunchedEffect(nav.currentBackStackEntry) {
        val hasGraph = runCatching { nav.graph }.isSuccess
        if (hasGraph && nav.currentDestination == null && state.user?.localId != null) {
            runCatching {
                nav.navigate(Routes.Main) {
                    launchSingleTop = true
                }
            }
        }
    }

    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
        app.gems?.refresh(app.state.value)
        app.replayPendingGems()
    }
    val experienceRead = com.ahmadmol.enmath.features.student.rememberModernStudent(state, stores.studentExperience)
    val modernData = (experienceRead as? com.ahmadmol.enmath.core.data.ModernRead.Ready)?.data
    val selectedAvatar = modernData?.selectedAvatarId
    // Gems for finished G9 question sessions and games (>= 80% first try). The ledger dedupes by session key.
    LaunchedEffect(LocalGemsPolicy.owner(state.user), modernData?.results?.size, modernData?.games?.size) {
        val data = modernData ?: return@LaunchedEffect
        app.gems?.sessions(app.state.value, com.ahmadmol.enmath.core.data.LearningRewards.sessions(app.state.value, data, null, null))
    }
    ENMathTheme(state.theme, state.language, student = state.user?.type != AccountType.Teacher, stage = state.user?.studyStage, avatarId = selectedAvatar, reducedMotion = modernData?.reducedMotion == true) {
        if (state.storageIssue != null) AlertDialog(onDismissRequest = {},
            title = { Text(tr("Storage needs attention", "التخزين يحتاج مراجعة")) },
            text = { Text(tr("The latest operation was not acknowledged. Restart before retrying; do not clear app data.",
                "لم يُؤكَّد حفظ العملية الأخيرة. أعد التشغيل قبل المحاولة؛ لا تمسح بيانات التطبيق.")) },
            confirmButton = {})

        val backStack by nav.currentBackStackEntryAsState()
        val visibleEntries by nav.visibleEntries.collectAsStateWithLifecycle()
        val route = backStack?.destination?.route
        ReportDrawnWhen { route != null && route != Routes.Splash }
        val selectedTab = Routes.selectedTab(route)
        val gemOwner = LocalGemsPolicy.owner(state.user)
        val gemSnackbar = remember(gemOwner) { androidx.compose.material3.SnackbarHostState() }
        LaunchedEffect(gemOwner, state.language, route) {
            app.gems?.notices?.collect { event ->
                val onFocus = route == Routes.Focus || route?.startsWith("focus/") == true
                if (!onFocus && event.owner == gemOwner && event.owner == LocalGemsPolicy.owner(app.state.value.user)) {
                    gemSnackbar.showSnackbar(if (state.language == Language.Arabic) "أحسنت! +${event.units} جواهر" else "Well done! +${event.units} gems")
                }
            }
        }
        val teacher = state.user?.type == AccountType.Teacher
        val tabs = if (teacher) Routes.teacherTabs else Routes.studentTabs(state.user?.studyStage)
        val inMain = route in tabs
        val studentNavigationVisible = showStudentNavigation(
            route, visibleScreenRoutes(visibleEntries), state.user != null, state.user?.studyStage,
        )
        val teacherReference =
            teacher && route != Routes.TeacherHome && route in TeacherReferenceRoutes.screens
        val reference = false // All existing destinations share the approved app theme.
        if (reference) {
            val activity = androidx.activity.compose.LocalActivity.current
            SideEffect {
                activity?.window?.let { window ->
                    androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
                        .apply {
                            isAppearanceLightStatusBars = false
                            isAppearanceLightNavigationBars = false
                        }
                }
            }
        }
        var accountPrompt by remember { mutableStateOf(false) }
        val topTitle =
            when (route) {
                Routes.Grade9Activity -> tr("My achievements and activity", "إنجازاتي ونشاطي")
                Routes.Grade9Goal -> tr("Goal details and history", "تفاصيل الهدف وسجله")
                NaturePracticeGrader.ROUTE -> tr("Nature of numbers", "طبيعة الأعداد")
                "g9/nature-result/{id}" -> tr("Session result", "نتيجة الجلسة")
                "g9/practice" -> tr("Practice", "تدريب")
                "g9/result/{id}" -> tr("Saved result", "النتيجة المحفوظة")
                "g9/files", "g9/file/{id}" -> tr("My study files", "ملفات دراستي")
                "g9/reference/{id}" -> tr("Source reference", "مرجع المصدر")
                Routes.Grade9Source -> tr("Source and availability", "المصدر والتوفر")
                Routes.Grade9Help -> tr("Help", "المساعدة")
                "planner" -> tr("My study plan", "خطتي الدراسية")
                Routes.Focus, Routes.FocusLesson -> tr("Focus session", "جلسة إنجاز")
                "study/review/{id}" -> tr("Review and preparation", "المراجعة والاستعداد")
                "study/laws" -> tr("Laws and proofs", "القوانين والبراهين")
                "progress/book/{id}", "progress/unit/{id}" -> tr("Learning evidence", "أدلة التعلم")
                "review" -> tr("Mistake review", "مراجعة الأخطاء")
                Routes.Home -> "EN.MATH"
                Routes.Study -> label(TextKey.t_30593f37e9)
                "study/catalog" -> if (state.language == Language.Arabic) "كتالوج الكتب" else "Books Catalog"
                "gems/wallet" -> if (state.language == Language.Arabic) "جواهري" else "My Gems"
                "gems/review" -> if (state.language == Language.Arabic) "مراجعة الأسبوع" else "Weekly Review"
                Routes.Solver -> label(TextKey.t_28fd8d2a78)
                Routes.Progress -> label(TextKey.t_693fec8aa7)
                Routes.Profile -> label(TextKey.t_e269f67032)
                Routes.Tools -> tr("My study tools", "أدوات دراستي")
                Routes.Avatar -> tr("My companion", "شخصيتي")
                Routes.Streak -> tr("Learning days", "أيام التعلم")
                Routes.Activity -> tr("My activity", "نشاطي")
                "training" -> tr("Practice", "التدريبات")
                "content/status" -> tr("Content status", "حالة المحتوى")
                "student/privacy" -> tr("Privacy", "الخصوصية")
                "student/help" -> tr("Help", "المساعدة")
                "qa/practice/{id}" -> tr("Internal QA practice", "تدريب اختبار داخلي")
                "qa/result/{id}" -> tr("Saved QA result", "نتيجة اختبار محفوظة")
                Routes.Book -> label(TextKey.t_66df4d3113)
                Routes.Topic -> label(TextKey.t_686ffa1014)
                Routes.Lesson -> label(TextKey.t_553359b746)
                Routes.Solution,
                "solver/solution/{id}" -> label(TextKey.t_ada94e31a4)
                "practice/{id}" -> label(TextKey.t_054b6afa54)
                "practice/{id}/result", "practice/{id}/result?attempt={attempt}" -> label(TextKey.t_7b1a0e1b9f)
                "explore" -> label(TextKey.t_a0fc50de5a)
                "solver/history" -> label(TextKey.t_ae1c6ca083)
                "solver/scan" -> label(TextKey.t_af36e1e442)
                Routes.CheckSolution -> tr("Check my solution", "تحقق من حلّي")
                Routes.Calculator -> tr("Calculator", "الحاسبة")
                "assignments",
                "assignments/{id}" -> label(TextKey.t_f6202fc5ef)
                "assignments/{id}/work" -> label(TextKey.t_a311f1396c)
                "assignments/{id}/result" -> label(TextKey.t_4b58e315cf)
                "library" -> label(TextKey.t_455904a5d7)
                "search" -> label(TextKey.t_6bd3834813)
                "notifications",
                "teacher/notifications" -> label(TextKey.t_bda3e17468)
                "settings",
                "teacher/settings" -> label(TextKey.t_f3f3f790e0)
                Routes.TeacherHome -> label(TextKey.t_55d0767369)
                Routes.TeacherClasses,
                "teacher/classes/{id}" -> label(TextKey.t_2ade063f4e)
                "teacher/classes/{id}/students/{student}" -> label(TextKey.t_34ebd8f633)
                Routes.TeacherAssignments,
                "teacher/assignments/{id}" -> label(TextKey.t_4b3bb23d90)
                "teacher/assignments/new" -> label(TextKey.t_4c5461762c)
                "teacher/assignments/{id}/responses/{student}" -> label(TextKey.t_d4db0600b7)
                Routes.TeacherResources -> label(TextKey.t_7eb98c7118)
                Routes.TeacherProfile -> label(TextKey.t_e5cfa4402b)
                else -> "EN.MATH"
            }
        fun clearNavigate(destination: String) {
            nav.navigate(destination) {
                popUpTo(nav.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
        fun tab(destination: String) {
            nav.navigateToTab(
                destination,
                root = if (app.state.value.user?.type == AccountType.Teacher) Routes.TeacherHome else Routes.Home,
                restore = restoreStudentTabState(app.state.value.user?.studyStage, destination, teacher),
            )
        }
        fun openLesson(id: String) {
            app.openLesson(id)
            nav.navigate("lesson/$id") { launchSingleTop = true }
        }
        fun signIn() {
            val user = auth.user()
            if (!app.signIn(user)) return
            auth.clearSecrets()
            clearNavigate(if (user.type == AccountType.Teacher) Routes.TeacherMain else Routes.Main)
        }
        fun open(path: String) {
            if (
                path in
                    (if (app.state.value.user?.type == AccountType.Teacher)
                        Routes.teacherTabs + TeacherReferenceRoutes.screens
                    else Routes.studentTabs(app.state.value.user?.studyStage))
            )
                tab(path)
            else nav.navigate(path) { launchSingleTop = true }
        }
        fun logout() {
            if (!app.logout()) return
            demoEntry = false
            renderedProfileId = null
            auth.reset()
            solver.reset()
            clearNavigate(Routes.Started)
        }
        fun switchDemoRole() {
            val next = app.switchDemoRole() ?: return
            auth.chooseRole(next)
            clearNavigate(if (next == AccountType.Teacher) Routes.TeacherMain else Routes.Main)
        }
        fun guarded(action: () -> Unit) {
            if (app.state.value.user?.type == AccountType.Guest) accountPrompt = true else action()
        }
        LaunchedEffect(route, state.user?.type) {
            val public =
                route in
                    listOf(
                        Routes.Splash,
                        Routes.Onboarding,
                        Routes.Started,
                        Routes.Login,
                        Routes.AccountChoice,
                        Routes.RegisterStudent,
                        Routes.RegisterTeacher,
                        Routes.Verify,
                        Routes.Forgot,
                        Routes.NewPassword,
                    )
            if (route != null && !public) {
                if (state.user == null) clearNavigate(Routes.Started)
                else if (teacher && !route.startsWith("teacher") && route != "gems/wallet") clearNavigate(Routes.TeacherMain)
                else if (!teacher && route.startsWith("teacher")) clearNavigate(Routes.Main)
            }
        }
        ResourcePackPresentation(enabled = true) {
            BoxWithConstraints {
                val wide = maxWidth >= 768.dp
                val isPublic = route in listOf(
                    Routes.Splash, Routes.Onboarding, Routes.Started, Routes.Login,
                    Routes.AccountChoice, Routes.RegisterStudent, Routes.RegisterTeacher,
                    Routes.Verify, Routes.Forgot, Routes.NewPassword
                )
                val contentId = backStack?.arguments?.getString("id").orEmpty()
                val sourceScreen = route in listOf(Routes.Book, Routes.Topic, Routes.Lesson) &&
                    com.ahmadmol.enmath.core.data.SourceCurricula.forState(state)?.let {
                        it.book(contentId) != null || it.unit(contentId) != null || it.research(contentId) != null ||
                            (route == Routes.Book && state.user?.studyStage == StudyStage.BAC && com.ahmadmol.enmath.core.data.BacSourceCatalog.book(contentId) != null)
                    } == true
                val g9PilotScreen = state.user?.studyStage == StudyStage.G9 && route == Routes.Lesson &&
                    (contentId == com.ahmadmol.enmath.core.data.Grade9Pilot.lessonId || contentId == com.ahmadmol.enmath.core.data.Grade9NatureLesson.LESSON_ID)
                val hasSelfHeader = !g9PilotScreen && !sourceScreen && (route != Routes.Lesson || state.lesson(contentId) != null) && studentOwnsHeader(route, contentId) &&
                    (teacher || route !in listOf(Routes.Topic, Routes.Progress))
                val showSubHeader = !isPublic && !inMain && route != null && !hasSelfHeader

                Scaffold(
                    snackbarHost = { androidx.compose.material3.SnackbarHost(gemSnackbar) },
                    containerColor =
                        if (reference) RefPalette.background
                        else MaterialTheme.colorScheme.background,
                    bottomBar = {
                        if (teacherReference) TeacherReferenceBottomNav(route, ::open)
                        else if (reference) RefBottomNav(route, ::open)
                        else if (teacher && inMain && !wide)
                            TeacherReferenceBottomNav(route, ::open, dark = false)
                        else if (!teacher && studentNavigationVisible && !wide)
                            if (state.user?.studyStage == StudyStage.G9) {
                                com.ahmadmol.enmath.features.student.Grade9BottomNav(selectedTab, ::open)
                            } else RefBottomNav(
                                selectedTab,
                                ::open,
                                dark = false,
                            )
                    },
                ) { padding ->
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .imePadding()
                    ) {
                        if (showSubHeader) {
                            if (!teacher) {
                                RefTopBar(topTitle, { nav.popBackStack() },
                                    if (route != "search" && state.user?.studyStage != StudyStage.G9) ({ open("search") }) else null,
                                    null,
                                    0)
                            } else if (route in listOf("study/catalog", "gems/wallet", Routes.Book, "practice/{id}")) {
                                PremiumSubScreenTopBar(topTitle, { nav.popBackStack() },
                                    if (!teacher) ({ open("search") }) else null,
                                    { open(if (teacher) "teacher/notifications" else "notifications") },
                                    state.product.notifications.count { it.teacher == teacher && it.id !in state.product.readNotifications },
                                    circular = route == "practice/{id}")
                            } else {
                            AppTopBar(
                                title = topTitle,
                                onBack = { nav.popBackStack() },
                                onSearch = if (!teacher) ({ open("search") }) else null,
                                onNotifications = ({
                                    open(if (teacher) "teacher/notifications" else "notifications")
                                }),
                                unread = state.product.notifications.count {
                                    it.teacher == teacher && it.id !in state.product.readNotifications
                                }
                            )
                            }
                        }
                        if (!teacher && route != Routes.Focus && route?.startsWith("focus/") != true) {
                            com.ahmadmol.enmath.features.focus.FocusMiniBar(state, stores.focusSessions) { open(Routes.Focus) }
                        }
                        Row(Modifier.weight(1f).fillMaxWidth()) {
                            if (inMain && wide && !reference && (teacher || studentNavigationVisible)) {
                                if (!teacher) com.ahmadmol.enmath.features.student.ModernStudentRail(selectedTab, ::tab)
                                else NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                                    Spacer(Modifier.height(Space.xl))
                                    tabs.forEach { destination ->
                                        NavigationRailItem(
                                            selected = selectedTab == destination,
                                            onClick = { tab(destination) },
                                            icon = { Icon(tabIcon(destination), null) },
                                            label = { Text(tabLabel(destination)) },
                                            colors =
                                                NavigationRailItemDefaults.colors(
                                                    selectedIconColor =
                                                        MaterialTheme.colorScheme.primary,
                                                    indicatorColor =
                                                        MaterialTheme.colorScheme.primaryContainer,
                                                ),
                                            modifier =
                                                Modifier.testTag(
                                                    "${if (teacher) "teacher-nav-" else "nav-"}$destination"
                                                ),
                                        )
                                    }
                                }
                            }
                        val motion = LocalAppMotion.current
                        NavHost(
                            navController = nav,
                            startDestination = if (state.user?.localId != null) Routes.Main else Routes.Splash,
                            modifier = Modifier.weight(1f),
                            enterTransition = { EnterTransition.None },
                            exitTransition = { ExitTransition.None },
                            // Navigation 2.8 seeks these same transitions during predictive back.
                            popEnterTransition = { pagePopEnter(motion) },
                            popExitTransition = { pagePopExit(motion) },
                        ) {
                            composable(Routes.Splash) {
                                SplashScreen {
                                    clearNavigate(
                                        when {
                                            teacher -> Routes.TeacherMain
                                            state.user != null -> Routes.Main
                                            state.onboarded -> Routes.Started
                                            else -> Routes.Onboarding
                                        }
                                    )
                                }
                            }
                            composable(Routes.Onboarding) {
                                OnboardingScreen {
                                    repository.finishOnboarding()
                                    clearNavigate(Routes.Started)
                                }
                            }
                            if (demoAllowed) {
                                composable(Routes.Started) {
                                    GetStartedScreen(
                                        onRole = {
                                            auth.chooseRole(it)
                                            nav.navigate(Routes.Login)
                                        },
                                        onGuest = {
                                            app.signIn(
                                                User(
                                                    if (state.language == Language.Arabic) "ضيف"
                                                    else "Guest",
                                                    "",
                                                    AccountType.Guest,
                                                )
                                            )
                                            clearNavigate(Routes.Main)
                                        },
                                    )
                                }
                                composable(Routes.Login) {
                                    LoginScreen(
                                        auth,
                                        ::signIn,
                                        { nav.navigate(Routes.AccountChoice) },
                                        {
                                            auth.clearSecrets()
                                            nav.navigate(Routes.Forgot)
                                        },
                                    )
                                }
                                composable(Routes.AccountChoice) {
                                    AccountChoiceScreen { role ->
                                        auth.chooseRole(role)
                                        nav.navigate(
                                            if (role == AccountType.Teacher) Routes.RegisterTeacher
                                            else Routes.RegisterStudent
                                        )
                                    }
                                }
                                composable(Routes.RegisterStudent) {
                                    RegistrationScreen(auth, false) { nav.navigate(Routes.Verify) }
                                }
                                composable(Routes.RegisterTeacher) {
                                    RegistrationScreen(auth, true) { nav.navigate(Routes.Verify) }
                                }
                                composable(Routes.Verify) {
                                    VerificationScreen(auth) {
                                        if (auth.resetFlow.value) {
                                            auth.clearSecrets()
                                            nav.navigate(Routes.NewPassword)
                                        } else signIn()
                                    }
                                }
                                composable(Routes.Forgot) {
                                    ForgotPasswordScreen(auth) { nav.navigate(Routes.Verify) }
                                }
                                composable(Routes.NewPassword) {
                                    NewPasswordScreen(auth) {
                                        nav.navigate(Routes.Login) {
                                            popUpTo(Routes.Login)
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            } else {
                                listOf(Routes.Started, Routes.Login, Routes.AccountChoice, Routes.RegisterStudent,
                                    Routes.RegisterTeacher, Routes.Verify, Routes.Forgot, Routes.NewPassword).forEach { legacy ->
                                    composable(legacy) { LaunchedEffect(Unit) { clearNavigate(Routes.Main) } }
                                }
                            }
                            localGemsGraph(app, { nav.popBackStack() }, ::logout)
                            navigation(startDestination = Routes.Home, route = Routes.Main) {
                                studentGraph(
                                    nav,
                                    app,
                                    solver,
                                    ::open,
                                    ::logout,
                                    ::guarded,
                                    if (app.canSwitchDemoRole()) ::switchDemoRole else null,
                                )
                            }
                            if (demoAllowed) navigation(
                                startDestination = Routes.TeacherHome,
                                route = Routes.TeacherMain,
                            ) {
                                teacherGraph(nav, app, ::open, ::logout, if (app.canSwitchDemoRole()) ::switchDemoRole else null)
                            }
                        }
                    }
                }
            }
        }
    }
        if (accountPrompt)
            ResourcePackPresentation(enabled = true) {
                AlertDialog(onDismissRequest = { accountPrompt = false },
                    title = { Text(tr("A local student file is needed", "يلزم ملف طالب محلي")) },
                    text = { Text(tr("Guests can learn and plan locally. Cloud accounts are not connected. You can keep this guest file and choose a separate local student file.", "يمكن للزائر التعلم والتخطيط محليًا. الحسابات السحابية غير متصلة. يمكنك الاحتفاظ بملف الزائر واختيار ملف طالب محلي مستقل.")) },
                    confirmButton = { TextButton({ accountPrompt = false; logout() }) { Text(tr("Choose a local file", "اختيار ملف محلي")) } },
                    dismissButton = { TextButton({ accountPrompt = false }) { Text(tr("Back", "رجوع")) } })
            }
    }
}

@Composable
private fun tabLabel(route: String) =
    when (route) {
        Routes.Grade9Algebra -> tr("Algebra", "الجبر")
        Routes.Grade9Geometry -> tr("Geometry", "الهندسة")
        Routes.Grade9Exercises -> tr("Exercises", "التمارين")
        Routes.TeacherHome -> label(TextKey.t_bc2753a2c0)
        Routes.TeacherClasses -> label(TextKey.t_2ade063f4e)
        Routes.TeacherAssignments -> label(TextKey.t_f6202fc5ef)
        Routes.TeacherResources -> label(TextKey.t_7eb98c7118)
        Routes.TeacherProfile -> label(TextKey.t_e269f67032)
        Routes.Home -> label(TextKey.t_b5a4c86040)
        Routes.Study -> label(TextKey.t_30593f37e9)
        Routes.Solver -> label(TextKey.t_6e8911a0d6)
        Routes.Tools -> tr("Tools", "الأدوات")
        Routes.Progress -> label(TextKey.t_693fec8aa7)
        "explore" -> label(TextKey.t_a0fc50de5a)
        Routes.Profile -> label(TextKey.t_e269f67032)
        else -> label(TextKey.t_e269f67032)
    }

private fun tabIcon(route: String): ImageVector =
    when (route) {
        Routes.Grade9Algebra -> Icons.Outlined.Calculate
        Routes.Grade9Geometry -> Icons.Outlined.SquareFoot
        Routes.Grade9Exercises -> Icons.Outlined.EditNote
        Routes.TeacherHome -> Icons.Outlined.Dashboard
        Routes.TeacherClasses -> Icons.Outlined.Groups
        Routes.TeacherAssignments -> Icons.AutoMirrored.Outlined.Assignment
        Routes.TeacherResources -> Icons.Outlined.Folder
        Routes.TeacherProfile -> Icons.Outlined.Person
        Routes.Home -> Icons.Outlined.Home
        Routes.Study -> Icons.Outlined.School
        Routes.Solver -> Icons.Outlined.Calculate
        Routes.Tools -> Icons.Outlined.Widgets
        Routes.Progress -> Icons.AutoMirrored.Outlined.TrendingUp
        "explore" -> Icons.AutoMirrored.Outlined.ShowChart
        Routes.Profile -> Icons.Outlined.Person
        else -> Icons.Outlined.Person
    }
