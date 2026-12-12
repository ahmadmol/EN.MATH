package com.ahmadmol.enmath.features.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.design.*
import com.ahmadmol.enmath.core.localgems.*
import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.core.navigation.Routes
import com.ahmadmol.enmath.features.localgems.gemBalanceText
import com.ahmadmol.enmath.features.planner.PlanSummary
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable fun rememberModernStudent(state: LearningState, repository: ModernStudentRepository?): ModernRead? {
    val scope = StudentCatalog.scope(state)
    val changed = repository?.changes?.collectAsState()?.value
    return remember(scope, changed, repository) { scope?.let { repository?.read(it) } }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable fun ModernJourneyHome(state: LearningState, open: (String) -> Unit,
    gems: LocalGemsUiState, repository: com.ahmadmol.enmath.core.data.StudentStores?) {
    val catalog = SourceCurricula.forState(state) ?: return
    val g9Home = catalog.stage == StudyStage.G9
    val gamesAvailable = MathGames.available(state)
    val pathHeaders = if (g9Home) 3 else JourneyLayout.headerCount
    val scope = StudentCatalog.scope(state)
    val stationIndices = remember(catalog) {
        catalog.researches.mapIndexed { index, research -> research.id to index }.toMap()
    }
    val store = repository?.studentExperience
    val read = rememberModernStudent(state, store)
    val student = (read as? ModernRead.Ready)?.data
    val g9Change = repository?.grade9Study?.changes?.collectAsState()?.value
    val natureChange = repository?.naturePractice?.changes?.collectAsState()?.value
    val g9Read = remember(scope, g9Change) { scope?.takeIf { it.stage == StudyStage.G9 }?.let { repository?.grade9Study?.read(it) } }
    val natureRead = remember(scope, natureChange) { scope?.takeIf { it.stage == StudyStage.G9 }?.let { repository?.naturePractice?.read(it) } }
    val g9 = (g9Read as? G9StudyRead.Ready)?.data
    val nature = (natureRead as? NatureRead.Ready)?.data
    val workspaceChange = repository?.sourceWorkspace?.changes?.collectAsState()?.value
    val workspaceRead = remember(scope, workspaceChange) { scope?.let { repository?.sourceWorkspace?.read(it) } }
    val workspace = (workspaceRead as? SourceWorkspaceRead.Ready)?.workspace
    val context = LocalContext.current
    val energy = remember { StudentEnergy() }
    val bank = remember(context) { OriginalDraftBank.loadQa(context) }
    val list = key(scope?.ownerId) { rememberLazyListState() }
    val reduce = LocalReducedMotion.current || student?.reducedMotion == true
    val jobs = rememberCoroutineScope()
    var picker by rememberSaveable(scope?.ownerId) { mutableStateOf(false) }
    var selectedBook by rememberSaveable(scope?.ownerId) { mutableStateOf(catalog.books.first().id) }
    var selectedLesson by rememberSaveable(scope?.ownerId) { mutableStateOf<String?>(null) }
    var restored by rememberSaveable(scope?.ownerId) { mutableStateOf(false) }
    var saveError by remember(scope) { mutableStateOf(false) }
    val pickerSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val lessonSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    LaunchedEffect(scope, state.product.attempts, g9Change, natureChange) { if (scope != null) store?.refreshLearningDays(scope) }
    LaunchedEffect(scope, student?.resumeLesson) {
        if (!restored && student != null) {
            restored = true
            student.resumeLesson?.let { id ->
                JourneyLayout.stationIndex(catalog, id, pathHeaders)?.let { list.scrollToItem(it) }
            }
        }
    }
    LaunchedEffect(scope, list) {
        if (scope != null && store != null) snapshotFlow {
            if (!restored || list.isScrollInProgress) null
            else if (list.firstVisibleItemIndex < pathHeaders) null
            else list.layoutInfo.visibleItemsInfo.firstNotNullOfOrNull { item ->
                (item.key as? String)?.takeIf { it.startsWith("station:") }?.removePrefix("station:")
            }
        }.filterNotNull().distinctUntilChanged().collect { id ->
            if (store.rememberStation(scope, id) !in setOf(ModernWrite.SAVED, ModernWrite.ALREADY_SAVED)) saveError = true
        }
    }
    val visibleStationKeys by remember(list) {
        derivedStateOf {
            list.layoutInfo.visibleItemsInfo.mapNotNull { it.key as? String }
                .filter { it.startsWith("station:") }.toHashSet()
        }
    }
    val fractionsAvailable = StudentContentManifest.allowsGrade9Activity(state, Grade9Pilot.lessonId)
    val natureAvailable = StudentContentManifest.allowsGrade9Activity(state, Grade9NatureLesson.LESSON_ID)
    val draftAvailable = g9Home && bank != null && StudentContentManifest.allowsInternal(state, StudyStage.G9)
    val bacAttempts = if (g9Home) emptyList() else StudentCatalog.attempts(state)
    val completed = if (catalog.stage == StudyStage.G9) g9?.attempts?.size else StudentCatalog.attempts(state).size
    val nextRoute = when {
        natureAvailable && nature?.draft != null && bank != null -> NaturePracticeGrader.ROUTE
        fractionsAvailable && g9?.draft != null -> "g9/practice"
        fractionsAvailable -> "lesson/${Grade9Pilot.lessonId}"
        !state.internalContentEnabled -> Routes.Study
        else -> catalog.research(workspace?.visitedId.orEmpty())?.route ?: catalog.researches.first().route
    }
    val currentResearch = catalog.research(
        when {
            catalog.stage != StudyStage.G9 -> workspace?.visitedId.orEmpty()
            nextRoute == NaturePracticeGrader.ROUTE -> Grade9NatureLesson.LESSON_ID
            fractionsAvailable -> Grade9Pilot.lessonId
            else -> workspace?.visitedId.orEmpty()
        }
    ) ?: catalog.researches.first()
    fun jumpTo(index: Int) {
        jobs.launch {
            if (reduce || abs(index - list.firstVisibleItemIndex) > 12) list.scrollToItem(index)
            else list.animateScrollToItem(index)
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            Modifier.widthIn(max = StudentExperienceTokens.contentWidth).fillMaxSize()
                .absolutePadding(left = 68.dp)
                .testTag("screen-home"),
            state = list,
            contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item("status") {
                val streak = student?.let { LearningStreak.current(it.events, System.currentTimeMillis(), it.zone).toString() } ?: "—"
                val balance = gemBalanceText(gems, LocalGemsPolicy.owner(state.user), state.language)
                val colors = MaterialTheme.colorScheme
                val stage = studentStageLabel(catalog.stage)
                val streakLabel = tr("Learning streak", "أيام الاستمرارية")
                val gemsLabel = tr("Gems", "الجواهر")
                val energyLabel = tr("Unlimited energy", "طاقة غير محدودة")
                val fontScale = LocalDensity.current.fontScale
                BoxWithConstraints(Modifier.fillMaxWidth().testTag("home-metrics")) {
                    val columns = if (maxWidth < (320 * fontScale).dp) 2 else 4
                    val gap = 6.dp
                    val chip = Modifier.width((maxWidth - gap * (columns - 1)) / columns - 1.dp)
                    FlowRow(maxItemsInEachRow = columns, horizontalArrangement = Arrangement.spacedBy(gap),
                        verticalArrangement = Arrangement.spacedBy(gap)) {
                        val stageValue = if (catalog.stage == StudyStage.G9) stage else tr("Baccalaureate", "البكالوريا")
                        StatusChip(stageValue, stage, Icons.AutoMirrored.Rounded.MenuBook, colors.primary,
                            "home-stage", chip) { open(Routes.Study) }
                        StatusChip(streak, "$streakLabel: $streak", Icons.Rounded.LocalFireDepartment, colors.error,
                            "home-streak", chip) { open(Routes.Streak) }
                        StatusChip(if (balance.any(Char::isDigit)) balance else "—", "$gemsLabel: $balance",
                            Icons.Rounded.Diamond, colors.tertiary, "home-gems-badge", chip) { open("gems/wallet") }
                        StatusChip(when (energy.mode) { EnergyMode.UNLIMITED -> "∞" }, energyLabel,
                            Icons.Rounded.Bolt, colors.secondary, "home-unlimited-energy", chip)
                    }
                }
            }
            if (!g9Home) item("greeting") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    student?.selectedAvatarId?.let { avatarId ->
                        val greetingPose = remember(scope?.ownerId, avatarId, reduce) {
                            if (!reduce && CompanionSessionMotion.consumeWelcome(scope?.ownerId)) AvatarPose.WELCOME
                            else AvatarPose.IDLE
                        }
                        StudentAvatar(id = avatarId, pose = greetingPose, size = 74.dp, motionEnabled = true)
                    }
                    FlowRow(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilledTonalButton({ open(nextRoute) }, Modifier.heightIn(min = 48.dp).testTag("student-continue")) {
                            Icon(Icons.Rounded.PlayArrow, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (nextRoute == Routes.Study) tr("Open curriculum", "افتح المنهج") else tr("Continue reference", "تابع مرجعك"))
                        }
                        if (student?.selectedAvatarId == null) {
                            TextButton({ open(Routes.Avatar) }, Modifier.heightIn(min = 48.dp)) {
                                Text(tr("Choose a companion", "اختر رفيقًا"))
                            }
                        }
                    }
                }
            }
            item("learning-progress") {
                Column(Modifier.fillMaxWidth().testTag("g9-learning-progress-card")) {
                    if (natureRead == NatureRead.StorageError) NatureProgressReadError()
                    if (read == ModernRead.StorageError || saveError || g9Read == G9StudyRead.StorageError || workspaceRead == SourceWorkspaceRead.StorageError) {
                        Text(tr("Saved data needs attention. Restart before retrying.", "تحتاج البيانات المحفوظة مراجعة. أعد التشغيل قبل المحاولة."), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            item("selector") {
                if (g9Home) {
                    OutlinedButton({ picker = true }, Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("journey-sections")) {
                        Text(tr("Sections and units", "الأقسام والوحدات"))
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Rounded.ExpandMore, null, Modifier.size(18.dp))
                    }
                } else Column {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        catalog.books.forEachIndexed { index, book ->
                            OutlinedButton({ selectedBook = book.id; picker = true }, Modifier.heightIn(min = 48.dp)
                                .testTag("journey-select-${book.id}")) {
                                val title = if (index == 0) tr("Part 1", "الجزء الأول") else tr("Part 2", "الجزء الثاني")
                                Text(title)
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Rounded.ExpandMore, null, Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
            catalog.units.forEach { unit ->
                item("unit:${unit.id}") {
                    Surface(Modifier.fillMaxWidth().testTag("home-unit-${unit.id}"), shape = StudentExperienceTokens.compact,
                        color = MaterialTheme.colorScheme.primaryContainer) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${unit.order}. ${unit.title}", Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            // A small "play" link next to the units the two games practise (fractions, equations).
                            val gameRoute = if (g9Home && gamesAvailable) homeGameRoute(unit.id) else null
                            if (gameRoute != null) TextButton({ open(gameRoute) }, Modifier.heightIn(min = 48.dp).testTag("home-play-${unit.id}")) {
                                Text(tr("Play", "العب"), color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                }
                unit.researches.forEach { research ->
                    val index = stationIndices.getValue(research.id)
                    item("station:${research.id}") {
                        // The Nature pilot also needs its QA asset, which only debuggable builds can load.
                        val route = if (g9Home) g9StationRoute(research.id, fractionsAvailable, natureAvailable && bank != null,
                            if (draftAvailable) bank?.forLesson(research.id)?.size ?: 0 else 0)
                            else BacDemoPractice.route(state, research.unitId)
                        val playable = route != null
                        val bacSet = BacDemoPractice.setId(research.unitId)
                        val done = playable && when {
                            !g9Home -> bacAttempts.any { it.setId == bacSet }
                            research.id == Grade9Pilot.lessonId -> g9?.attempts?.isNotEmpty() == true
                            research.id == Grade9NatureLesson.LESSON_ID -> nature?.attempts?.isNotEmpty() == true
                            else -> student?.results?.any { it.lessonId == research.id } == true
                        }
                        val inProgress = playable && g9Home && when (research.id) {
                            Grade9Pilot.lessonId -> g9?.draft != null
                            Grade9NatureLesson.LESSON_ID -> nature?.draft != null
                            else -> student?.drafts?.any { it.lessonId == research.id } == true
                        }
                        val savedReference = research.id in workspace?.savedIds.orEmpty()
                        val face = g9StationFace(research.id, research.id.takeIf { playable }.orEmpty(), done, inProgress, savedReference)
                        val available = playable
                        val passed = nature?.draft?.passed?.size
                        val status = if (!g9Home) {
                            when {
                                done -> tr("Practice completed · practise again", "اكتمل التدريب · تدرّب مجددًا")
                                savedReference -> tr("Saved source reference", "مرجع مصدر محفوظ")
                                playable -> tr("Practice available", "تدريب متاح")
                                else -> tr("In preparation", "قيد الإعداد")
                            }
                        } else when (face) {
                            G9StationFace.Completed -> tr("Practice completed · review available", "اكتمل التدريب · المراجعة متاحة")
                            G9StationFace.AttemptInProgress -> if (research.id == Grade9NatureLesson.LESSON_ID && passed != null)
                                tr("Attempt in progress · $passed of 6", "محاولة جارية · $passed من 6")
                            else tr("Attempt in progress", "محاولة جارية")
                            G9StationFace.PracticeReady -> tr("Practice available", "تدريب متاح")
                            G9StationFace.SavedReference -> tr("Saved reference", "مرجع محفوظ")
                            G9StationFace.Unavailable -> tr("This activity is not available yet", "هذا النشاط غير متاح بعد")
                        }
                        val current = research.id == currentResearch.id
                        val showCompanion = current || (index != 0 && research == unit.researches.first() && unit.id != currentResearch.unitId)
                        val stationKey = "station:${research.id}"
                        val companionVisible = stationKey in visibleStationKeys
                        JourneyStation(
                            research, index, student?.selectedAvatarId?.takeIf { showCompanion },
                            status, done, inProgress, false, available, current,
                            motionEnabled = companionVisible && (current || !reduce),
                        ) {
                            if (scope != null) store?.rememberStation(scope, research.id)
                            if (route != null) open(route) else selectedLesson = research.id
                        }
                    }
                }
            }
            if (!g9Home) item("weekly-plan") { PlanSummary(state, repository?.planner, open) }
        }

        // Floating Capsule with Up and Down arrows on the side
        Surface(
            modifier = Modifier
                .align(AbsoluteAlignment.BottomLeft)
                .padding(start = 8.dp, bottom = 12.dp)
                .size(width = 52.dp, height = 104.dp)
                .testTag("journey-floating-arrows"),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            tonalElevation = 6.dp,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = { jumpTo(0) },
                    modifier = Modifier.size(48.dp).testTag("journey-back-to-top")
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowUp,
                        contentDescription = tr("Back to top", "العودة لبداية المسار"),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = {
                        JourneyLayout.stationIndex(catalog, catalog.researches.last().id, pathHeaders)?.let(::jumpTo)
                    },
                    modifier = Modifier.size(48.dp).testTag("journey-last")
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        contentDescription = tr("Go to last station", "اذهب لآخر محطة"),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
    if (picker) ModalBottomSheet(onDismissRequest = { picker = false }, sheetState = pickerSheetState) {
        val books = if (g9Home) catalog.books else listOf(catalog.book(selectedBook) ?: catalog.books.first())
        val sheetHeight = (LocalConfiguration.current.screenHeightDp * if (g9Home) 0.8f else 0.62f).dp
        Column(Modifier.fillMaxWidth().height(sheetHeight)) {
            LazyColumn(Modifier.fillMaxSize().testTag("journey-unit-picker"), contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                books.forEach { book ->
                    item("sheet-book-${book.id}") {
                        Text(book.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(vertical = 8.dp))
                    }
                    book.units.forEach { unit -> item(unit.id) {
                        TextButton({ picker = false
                            JourneyLayout.unitIndex(catalog, unit.id, pathHeaders)?.let(::jumpTo)
                        }, Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("journey-jump-${unit.id}")) {
                            Text("${unit.order}. ${unit.title}")
                        }
                    } }
                }
            }
        }
    }
    selectedLesson?.let(catalog::research)?.let { research ->
        ModalBottomSheet(onDismissRequest = { selectedLesson = null }, sheetState = lessonSheetState) {
            LearningPage(Modifier.testTag("journey-lesson-sheet"), stateKey = research.id) {
                Text(research.title, style = MaterialTheme.typography.headlineSmall)
                Text(catalog.unit(research.unitId)?.title.orEmpty())
                StudentAvatar(student?.selectedAvatarId, AvatarPose.ENCOURAGING, 64.dp)
                if (catalog.stage == StudyStage.G9) {
                    Text(tr("This activity is not available yet.", "هذا النشاط غير متاح بعد."))
                } else {
                    Text(research.summary.ifBlank { tr("Browse this lesson's reference.", "تصفّح مرجع هذا الدرس.") })
                }
                Text(tr("Browsing references does not grant completion or gems.", "تصفّح المراجع لا يمنح إكمالًا أو جواهر."))
                PrimaryButton(tr("Open reference", "افتح المرجع"), { selectedLesson = null; open(research.route) }, Modifier.testTag("journey-open-lesson"))
                OutlinedButton({ selectedLesson = null; open("focus/lesson/${research.id}") },
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("journey-focus-lesson")) {
                    Text(tr("Study this lesson", "ذاكر هذا الدرس"))
                }
            }
        }
    }
}

@Composable private fun StatusChip(value: String, description: String, icon: ImageVector, tint: Color, tag: String,
    modifier: Modifier, click: (() -> Unit)? = null) {
    val interaction = if (click == null) Modifier else Modifier.clickable(onClick = click)
    Row(modifier.heightIn(min = 48.dp).then(interaction).testTag(tag)
        .semantics { contentDescription = description }.padding(horizontal = 3.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(icon, null, Modifier.size(21.dp), tint = tint)
        Text(value, Modifier.weight(1f).testTag("$tag-label"),
            style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable private fun JourneyStation(research: SourceResearch, index: Int, avatar: String?, status: String,
    done: Boolean, started: Boolean, review: Boolean, available: Boolean, current: Boolean,
    motionEnabled: Boolean = false, click: () -> Unit) {
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val colors = MaterialTheme.colorScheme
    val connector = colors.outlineVariant
    BoxWithConstraints(Modifier.fillMaxWidth().testTag("journey-row-${research.id}")) {
        val cardWidth = minOf(240.dp, maxWidth * if (density.fontScale > 1.4f) .76f else .64f)
        val widthPx = with(density) { maxWidth.toPx() }
        val cardPx = with(density) { cardWidth.toPx() }
        val center = remember(widthPx, cardPx, index, rtl) { JourneyLayout.center(widthPx, cardPx, index, rtl) }
        val previous = remember(widthPx, cardPx, index, rtl) {
            JourneyLayout.center(widthPx, cardPx, (index - 1).coerceAtLeast(0), rtl)
        }
        Canvas(Modifier.matchParentSize()) {
            val y = 22.dp.toPx()
            val path = Path().apply { moveTo(previous, 0f); cubicTo(previous, y * .52f, center, y * .48f, center, y) }
            drawPath(path, connector, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            drawLine(connector, Offset(center, 66.dp.toPx()), Offset(center, size.height), 2.dp.toPx())
        }
        val opposite = if (center > widthPx / 2f || (center == widthPx / 2f && !rtl))
            AbsoluteAlignment.TopLeft else AbsoluteAlignment.TopRight
        if (avatar != null) {
            val reserved = if (center == widthPx / 2f) (maxWidth - cardWidth) / 2 else (maxWidth - cardWidth) * .88f
            val pose = when {
                current && available && !done -> AvatarPose.ENCOURAGING
                current -> AvatarPose.IDLE
                else -> AvatarPose.IDLE
            }
            // Animate only the current visible companion; unit markers stay static portraits.
            StudentAvatar(
                id = avatar,
                pose = pose,
                size = minOf(if (current) 108.dp else 88.dp, reserved),
                modifier = Modifier.align(opposite).padding(top = 15.dp),
                motionEnabled = motionEnabled && current,
            )
        }
        val caption = if (current && !done) tr("Current · $status", "الحالية · $status") else status
        Column(Modifier.width(cardWidth).align(Alignment.TopCenter)
            .absoluteOffset(x = with(density) { (center - widthPx / 2f).toDp() }).padding(top = 22.dp)
            .clickable(onClick = click).testTag("home-research-${research.id}").semantics { stateDescription = status },
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Surface(Modifier.size(56.dp).clickable(onClick = click).testTag("station-${research.id}").semantics { contentDescription = research.title + " · " + caption }, CircleShape,
                color = when {
                    done -> colors.tertiary
                    current -> colors.primary
                    started || available -> colors.primaryContainer
                    else -> colors.surfaceContainerHigh
                },
                contentColor = when {
                    done -> colors.onTertiary
                    current -> colors.onPrimary
                    started || available -> colors.onPrimaryContainer
                    else -> colors.onSurfaceVariant
                },
                border = BorderStroke(1.dp, if (done) colors.tertiary else if (started || available || current) colors.primary else colors.outlineVariant)) {
                Box(contentAlignment = Alignment.Center) {
                    val icon = when {
                        done -> Icons.Rounded.Check
                        current -> Icons.Rounded.MyLocation
                        started || available -> Icons.Rounded.PlayArrow
                        review -> Icons.Rounded.History
                        else -> Icons.AutoMirrored.Rounded.MenuBook
                    }
                    Icon(icon, null, Modifier.size(20.dp))
                }
            }
            Surface(Modifier.clickable(onClick = click).testTag("station-label-${research.id}"), shape = StudentExperienceTokens.compact, color = colors.surfaceContainerLow) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(research.title, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
                    Text(caption, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}

/** The game that practises a G9 unit: fractions (algebra unit 1) and equations (algebra unit 3). */
internal fun homeGameRoute(unitId: String): String? = when (unitId) {
    "G9-ALG-U01" -> Routes.FractionShip
    "G9-ALG-U03" -> Routes.AlgebraRace
    else -> null
}
