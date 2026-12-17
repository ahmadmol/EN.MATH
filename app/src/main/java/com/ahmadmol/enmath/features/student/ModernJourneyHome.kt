package com.ahmadmol.enmath.features.student

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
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
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt

@Composable fun rememberModernStudent(state: LearningState, repository: ModernStudentRepository?): ModernRead? {
    val scope = StudentCatalog.scope(state)
    val changed = repository?.changes?.collectAsState()?.value
    return remember(scope, changed, repository) { scope?.let { repository?.read(it) } }
}

/** What the saved data says about one station (read only; the same rules the path always used). */
private data class StationFacts(
    val playable: Boolean, val done: Boolean, val inProgress: Boolean,
    val savedReference: Boolean, val face: G9StationFace, val available: Boolean,
)

/** Level 03 presentation inputs for one station row: trail, tone and art. No data or navigation authority. */
private data class StationLook(
    val first: Boolean, val last: Boolean, val currentIndex: Int, val zone: Color, val bac: Boolean,
    val practice: Boolean, val saved: Boolean, val progress: Float?, val resume: Boolean, val reduce: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable fun ModernJourneyHome(state: LearningState, open: (String) -> Unit,
    gems: LocalGemsUiState, repository: LocalDemoRepository?) {
    val catalog = SourceCurricula.forState(state) ?: return
    val g9Home = catalog.stage == StudyStage.G9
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
    fun facts(research: SourceResearch): StationFacts {
        val playable = when (research.id) {
            Grade9Pilot.lessonId -> fractionsAvailable
            Grade9NatureLesson.LESSON_ID -> natureAvailable
            else -> false
        }
        val done = playable && when {
            research.id == Grade9Pilot.lessonId && g9?.attempts?.isNotEmpty() == true -> true
            research.id == Grade9NatureLesson.LESSON_ID && nature?.attempts?.isNotEmpty() == true -> true
            else -> false
        }
        val inProgress = playable && (
            (research.id == Grade9Pilot.lessonId && g9?.draft != null) ||
            (research.id == Grade9NatureLesson.LESSON_ID && nature?.draft != null))
        val savedReference = research.id in workspace?.savedIds.orEmpty()
        val face = g9StationFace(research.id, Grade9Pilot.lessonId.takeIf { playable }.orEmpty(), done, inProgress, savedReference)
        val available = if (g9Home) face == G9StationFace.PracticeReady || face == G9StationFace.AttemptInProgress || face == G9StationFace.Completed
            else false
        return StationFacts(playable, done, inProgress, savedReference, face, available)
    }
    val currentIndex = stationIndices[currentResearch.id] ?: 0
    val currentUnit = catalog.unit(currentResearch.unitId)
    val p = L3.c
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            Modifier.widthIn(max = StudentExperienceTokens.contentWidth).fillMaxSize()
                .testTag("screen-home"),
            state = list,
            // 12 dp to the path grounds; header blocks add 8 dp more for the 20-dp gutter. The bottom clears the floating arrows.
            contentPadding = PaddingValues(start = 12.dp, top = 6.dp, end = 12.dp, bottom = 132.dp),
        ) {
            item("status") {
                val streak = student?.let { LearningStreak.current(it.events, System.currentTimeMillis(), it.zone).toString() } ?: "—"
                val balance = gemBalanceText(gems, LocalGemsPolicy.owner(state.user), state.language)
                val stage = studentStageLabel(catalog.stage)
                val streakLabel = tr("Learning streak", "أيام الاستمرارية")
                val gemsLabel = tr("Gems", "الجواهر")
                val energyLabel = tr("Unlimited energy", "طاقة غير محدودة")
                val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
                Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                    Text(if (hour in 4..11) tr("Good morning", "صباح الخير") else tr("Good evening", "مساء الخير"),
                        style = MaterialTheme.typography.labelMedium, color = p.ink2)
                    Text(studentFacingName(state.user), style = MaterialTheme.typography.headlineSmall, color = p.ink,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(Modifier.fillMaxWidth().testTag("home-metrics"), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val stageValue = if (catalog.stage == StudyStage.G9) stage else tr("Baccalaureate", "البكالوريا")
                        StatusChip(stageValue, stage, Icons.AutoMirrored.Rounded.MenuBook, p.pri,
                            "home-stage") { open(Routes.Study) }
                        StatusChip(streak, "$streakLabel: $streak", Icons.Rounded.LocalFireDepartment, p.acc,
                            "home-streak") { open(Routes.Streak) }
                        StatusChip(if (balance.any(Char::isDigit)) balance else "—", "$gemsLabel: $balance",
                            Icons.Rounded.Diamond, p.gem, "home-gems-badge") { open("gems/wallet") }
                        StatusChip(when (energy.mode) { EnergyMode.UNLIMITED -> "∞" }, energyLabel,
                            Icons.Rounded.Bolt, p.gold, "home-unlimited-energy")
                    }
                    if (g9Home) {
                        // G9 hero: the lively character stands on the card; the button takes the student down to the station.
                        val currentFacts = facts(currentResearch)
                        val heroPose = student?.selectedAvatarId?.let { avatarId ->
                            remember(scope?.ownerId, avatarId, reduce) {
                                if (!reduce && CompanionSessionMotion.consumeWelcome(scope?.ownerId)) AvatarPose.WELCOME
                                else AvatarPose.IDLE
                            }
                        } ?: AvatarPose.IDLE
                        HomeHero(
                            overline = tr("Pick up where you left off", "تابع من حيث توقفت"),
                            title = currentResearch.title,
                            subtitle = currentUnit?.let { tr("Unit ${it.order} · ${it.title}", "الوحدة ${it.order} · ${it.title}") },
                            avatar = student?.selectedAvatarId, pose = heroPose, calm = false, motion = !reduce,
                            modifier = Modifier.padding(top = 30.dp),
                            desk = {
                                HeroButton(tr("Go to your station", "اذهب إلى محطتك"), Icons.Rounded.South, {
                                    JourneyLayout.stationIndex(catalog, currentResearch.id, pathHeaders)?.let(::jumpTo)
                                })
                                Text(stationStatus(true, currentFacts.face, currentFacts.savedReference,
                                    currentResearch.id == Grade9NatureLesson.LESSON_ID, nature?.draft?.passed?.size),
                                    Modifier.weight(1f), style = MaterialTheme.typography.labelMedium,
                                    color = p.onPri.copy(alpha = .86f))
                            },
                        )
                    }
                }
            }
            if (!g9Home) item("greeting") {
                val avatarId = student?.selectedAvatarId
                val greetingPose = avatarId?.let {
                    remember(scope?.ownerId, avatarId, reduce) {
                        if (!reduce && CompanionSessionMotion.consumeWelcome(scope?.ownerId)) AvatarPose.WELCOME
                        else AvatarPose.IDLE
                    }
                } ?: AvatarPose.IDLE
                val curriculum = nextRoute == Routes.Study
                HomeHero(
                    overline = tr("Next step", "الخطوة التالية"),
                    title = if (curriculum) tr("Your curriculum", "منهجك") else currentResearch.title,
                    subtitle = if (curriculum) null else currentUnit?.let { tr("Unit ${it.order} · ${it.title}", "الوحدة ${it.order} · ${it.title}") },
                    avatar = avatarId, pose = greetingPose, calm = true, motion = !reduce,
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 26.dp),
                    actions = {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            HeroButton(if (curriculum) tr("Open curriculum", "افتح المنهج") else tr("Continue reference", "تابع مرجعك"),
                                Icons.Rounded.PlayArrow, { open(nextRoute) }, Modifier.testTag("student-continue"))
                            if (avatarId == null) {
                                TextButton({ open(Routes.Avatar) }, Modifier.heightIn(min = 48.dp),
                                    colors = ButtonDefaults.textButtonColors(contentColor = p.onPri)) {
                                    Text(tr("Choose a companion", "اختر رفيقًا"))
                                }
                            }
                        }
                    },
                )
            }
            item("learning-progress") {
                Column(Modifier.fillMaxWidth().testTag("g9-learning-progress-card").padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (natureRead == NatureRead.StorageError) NatureProgressReadError()
                    if (read == ModernRead.StorageError || saveError || g9Read == G9StudyRead.StorageError || workspaceRead == SourceWorkspaceRead.StorageError) {
                        Row(Modifier.fillMaxWidth().padding(top = 12.dp).clip(L3.rMd).background(p.badCont)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.ErrorOutline, null, Modifier.size(20.dp), tint = p.bad)
                            Text(tr("Saved data needs attention. Restart before retrying.", "تحتاج البيانات المحفوظة مراجعة. أعد التشغيل قبل المحاولة."),
                                style = MaterialTheme.typography.bodyMedium, color = p.onBadCont)
                        }
                    }
                }
            }
            item("selector") {
                Box(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 20.dp, bottom = 2.dp)) {
                    if (g9Home) {
                        SectionsGate(tr("Sections and units", "الأقسام والوحدات"),
                            currentUnit?.let { tr("Unit ${it.order} · ${it.title}", "الوحدة ${it.order} · ${it.title}") },
                            Modifier.testTag("journey-sections")) { picker = true }
                    } else FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        catalog.books.forEachIndexed { index, book ->
                            val title = if (index == 0) tr("Part 1", "الجزء الأول") else tr("Part 2", "الجزء الثاني")
                            PartPill(title, Modifier.testTag("journey-select-${book.id}")) { selectedBook = book.id; picker = true }
                        }
                    }
                }
            }
            catalog.units.forEachIndexed { unitIndex, unit ->
                item("unit:${unit.id}") {
                    UnitZoneHeader(unit, zoneTone(unitIndex, !g9Home), !g9Home,
                        unit.researches.map { facts(it).done },
                        unit.researches.indexOfFirst { it.id == currentResearch.id },
                        Modifier.testTag("home-unit-${unit.id}"))
                }
                unit.researches.forEachIndexed { position, research ->
                    val index = stationIndices.getValue(research.id)
                    item("station:${research.id}") {
                        val f = facts(research)
                        val playable = f.playable
                        val done = f.done
                        val inProgress = f.inProgress
                        val passed = nature?.draft?.passed?.size
                        val status = stationStatus(g9Home, f.face, f.savedReference, research.id == Grade9NatureLesson.LESSON_ID, passed)
                        val current = research.id == currentResearch.id
                        val stationKey = "station:${research.id}"
                        val companionVisible = stationKey in visibleStationKeys
                        val look = StationLook(
                            first = position == 0, last = position == unit.researches.lastIndex, currentIndex = currentIndex,
                            zone = zoneTone(unitIndex, !g9Home), bac = !g9Home, practice = playable, saved = f.savedReference,
                            progress = if (research.id == Grade9NatureLesson.LESSON_ID && inProgress) passed?.let { it / 6f } else null,
                            resume = inProgress || done || (!g9Home && workspace?.visitedId == research.id), reduce = reduce,
                        )
                        // Level 03: the companion stands beside the current station on G9 only; BAC stays calm.
                        JourneyStation(
                            research, index, student?.selectedAvatarId?.takeIf { current && g9Home },
                            status, done, inProgress, false, f.available, current,
                            motionEnabled = companionVisible && (current || !reduce), look = look,
                        ) {
                            if (scope != null) store?.rememberStation(scope, research.id)
                            val opensPlayer = playable && g9StationOpensPlayer(
                                research.id, Grade9Pilot.lessonId, Grade9NatureLesson.LESSON_ID,
                                inProgress, done, bank != null,
                            )
                            if (opensPlayer) open("g9/player/${research.id}") else selectedLesson = research.id
                        }
                    }
                }
            }
            if (!g9Home) item("weekly-plan") {
                Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp)) { PlanSummary(state, repository?.planner, open) }
            }
        }

        // Floating capsule with Up and Down arrows on the side
        Column(
            modifier = Modifier
                .align(AbsoluteAlignment.BottomLeft)
                .absolutePadding(left = 12.dp, bottom = 16.dp)
                .width(52.dp)
                .testTag("journey-floating-arrows")
                .l3Elevation(2, L3.rFull, p)
                .clip(L3.rFull)
                .background(p.surface)
                .border(1.dp, p.line, L3.rFull)
                .padding(vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            IconButton(
                onClick = { jumpTo(0) },
                modifier = Modifier.size(48.dp).testTag("journey-back-to-top")
            ) {
                Icon(
                    Icons.Rounded.KeyboardArrowUp,
                    contentDescription = tr("Back to top", "العودة لبداية المسار"),
                    tint = p.pri
                )
            }
            Box(Modifier.width(22.dp).height(1.dp).background(p.line))
            IconButton(
                onClick = {
                    JourneyLayout.stationIndex(catalog, catalog.researches.last().id, pathHeaders)?.let(::jumpTo)
                },
                modifier = Modifier.size(48.dp).testTag("journey-last")
            ) {
                Icon(
                    Icons.Rounded.KeyboardArrowDown,
                    contentDescription = tr("Go to last station", "اذهب لآخر محطة"),
                    tint = p.pri
                )
            }
        }
    }
    if (picker) ModalBottomSheet(onDismissRequest = { picker = false }, sheetState = pickerSheetState, containerColor = p.surface) {
        val books = if (g9Home) catalog.books else listOf(catalog.book(selectedBook) ?: catalog.books.first())
        val sheetHeight = (LocalConfiguration.current.screenHeightDp * if (g9Home) 0.8f else 0.62f).dp
        Column(Modifier.fillMaxWidth().height(sheetHeight)) {
            LazyColumn(Modifier.fillMaxSize().testTag("journey-unit-picker"),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                books.forEach { book ->
                    item("sheet-book-${book.id}") {
                        Text(book.title, style = MaterialTheme.typography.titleLarge, color = p.ink,
                            modifier = Modifier.padding(top = 12.dp, bottom = 2.dp))
                    }
                    book.units.forEach { unit -> item(unit.id) {
                        UnitPickRow(unit, unit.id == currentResearch.unitId, Modifier.testTag("journey-jump-${unit.id}")) {
                            picker = false
                            JourneyLayout.unitIndex(catalog, unit.id, pathHeaders)?.let(::jumpTo)
                        }
                    } }
                }
            }
        }
    }
    selectedLesson?.let(catalog::research)?.let { research ->
        ModalBottomSheet(onDismissRequest = { selectedLesson = null }, sheetState = lessonSheetState, containerColor = p.surface) {
            LearningPage(Modifier.testTag("journey-lesson-sheet"), stateKey = research.id) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    L3Tile(54.dp, p.pri) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, null, Modifier.size(24.dp).offset(y = (-2).dp), tint = p.onPri)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(research.title, style = MaterialTheme.typography.headlineSmall, color = p.ink)
                        Text(catalog.unit(research.unitId)?.title.orEmpty(), style = MaterialTheme.typography.labelMedium, color = p.ink3)
                    }
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudentAvatar(student?.selectedAvatarId, AvatarPose.ENCOURAGING, 64.dp)
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(p.surface2).padding(horizontal = 14.dp, vertical = 12.dp)) {
                        if (catalog.stage == StudyStage.G9) {
                            Text(tr("This activity is not available yet.", "هذا النشاط غير متاح بعد."),
                                style = MaterialTheme.typography.bodyMedium, color = p.ink)
                        } else {
                            Text(research.summary.ifBlank { tr("Browse this lesson's reference.", "تصفّح مرجع هذا الدرس.") },
                                style = MaterialTheme.typography.bodyMedium, color = p.ink)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Info, null, Modifier.size(18.dp).padding(top = 1.dp), tint = p.ink3)
                    Text(tr("Browsing references does not grant completion or gems.", "تصفّح المراجع لا يمنح إكمالًا أو جواهر."),
                        style = MaterialTheme.typography.labelMedium, color = p.ink3)
                }
                PrimaryButton(tr("Open reference", "افتح المرجع"), { selectedLesson = null; open(research.route) }, Modifier.testTag("journey-open-lesson"))
                L3Button(tr("Study this lesson", "ذاكر هذا الدرس"), { selectedLesson = null; open("focus/lesson/${research.id}") },
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("journey-focus-lesson"), kind = L3ButtonKind.Quiet)
            }
        }
    }
}

@Composable private fun stationStatus(g9Home: Boolean, face: G9StationFace, savedReference: Boolean,
    natureStation: Boolean, passed: Int?): String =
    if (!g9Home) {
        when {
            savedReference -> tr("Saved source reference", "مرجع مصدر محفوظ")
            else -> tr("In preparation", "قيد الإعداد")
        }
    } else when (face) {
        G9StationFace.Completed -> tr("Practice completed · review available", "اكتمل التدريب · المراجعة متاحة")
        G9StationFace.AttemptInProgress -> if (natureStation && passed != null)
            tr("Attempt in progress · $passed of 6", "محاولة جارية · $passed من 6")
        else tr("Attempt in progress", "محاولة جارية")
        G9StationFace.PracticeReady -> tr("Practice available", "تدريب متاح")
        G9StationFace.SavedReference -> tr("Saved reference", "مرجع محفوظ")
        G9StationFace.Unavailable -> tr("This activity is not available yet", "هذا النشاط غير متاح بعد")
    }

/* ───────────── Level 03 path geometry and grounds ───────────── */

/** Stations sway between 32 % and 68 % of the row (the prototype's sine); physical mirroring happens once, here. */
private fun stationX(index: Int, rtl: Boolean): Float =
    0.5f + (if (rtl) -1f else 1f) * sin(index * 0.95f + 0.4f) * 0.6f * 0.3f

/** Each unit gets its own soft ground: G9 jade / saffron / coral / indigo, BAC calmer inks. */
@Composable private fun zoneTone(index: Int, bac: Boolean): Color {
    val p = L3.c
    return if (bac) listOf(p.pri, p.ink3, p.hint, p.gem)[index % 4] else listOf(p.pri, p.acc, p.bad, p.hint)[index % 4]
}

@Composable private fun zoneEdge(tone: Color, bac: Boolean): Color {
    val p = L3.c
    return if (bac) lerpColor(p.line, tone, .14f) else lerpColor(p.bg, tone, if (p.dark) .20f else .17f)
}

/**
 * One slice of a unit's rounded ground. A unit spans several lazy rows, so the header draws the rounded top,
 * stations draw the sides and the last station draws the rounded bottom; the 1-dp edge follows the same split.
 */
private fun Modifier.zoneSlice(top: Boolean, bottom: Boolean, fill: Brush, edge: Color, glow: Color?, rtl: Boolean): Modifier = drawBehind {
    val r = 28.dp.toPx()
    val w = size.width
    val h = size.height
    val topCorner = if (top) CornerRadius(r) else CornerRadius.Zero
    val bottomCorner = if (bottom) CornerRadius(r) else CornerRadius.Zero
    val shape = Path().apply { addRoundRect(RoundRect(0f, 0f, w, h, topCorner, topCorner, bottomCorner, bottomCorner)) }
    drawPath(shape, fill)
    if (glow != null && top) clipPath(shape) {
        val c = Offset(if (rtl) w * .12f else w * .88f, 0f)
        val reach = minOf(w * .62f, h * .95f)
        drawCircle(Brush.radialGradient(listOf(glow, Color.Transparent), c, reach), reach, c)
    }
    val s = 1.dp.toPx()
    val i = s / 2f
    val d = 2f * (r - i)
    val line = Path().apply {
        when {
            top && bottom -> addRoundRect(RoundRect(i, i, w - i, h - i, CornerRadius(r - i)))
            top -> {
                moveTo(i, h); lineTo(i, r)
                arcTo(Rect(i, i, i + d, i + d), 180f, 90f, false)
                lineTo(w - r, i)
                arcTo(Rect(w - i - d, i, w - i, i + d), 270f, 90f, false)
                lineTo(w - i, h)
            }
            bottom -> {
                moveTo(i, 0f); lineTo(i, h - r)
                arcTo(Rect(i, h - i - d, i + d, h - i), 180f, -90f, false)
                lineTo(w - r, h - i)
                arcTo(Rect(w - i - d, h - i - d, w - i, h - i), 90f, -90f, false)
                lineTo(w - i, 0f)
            }
            else -> { moveTo(i, 0f); lineTo(i, h); moveTo(w - i, 0f); lineTo(w - i, h) }
        }
    }
    drawPath(line, edge, style = Stroke(s))
}

/**
 * The trail between stations. Each row draws its own halves (in from the row above, out to the row below); both sides
 * meet at the boundary midpoint with the same tangent, so the trail reads as one smooth road at any row height.
 * Walked part: solid primary (with a sheen on G9); the rest: dashed line2.
 */
private fun DrawScope.drawTrail(first: Boolean, last: Boolean, x: Float, xPrev: Float, xNext: Float, cy: Float,
    walkedIn: Boolean, walkedOut: Boolean, bac: Boolean, p: L3Palette) {
    val v = 100.dp.toPx()
    val b = 26.dp.toPx()
    fun dir(a: Float, c: Float): Offset { val dx = c - a; val l = sqrt(dx * dx + v * v); return Offset(dx / l, v / l) }
    val h = size.height
    val incoming = if (first) null else Path().apply {
        val m = (xPrev + x) / 2f; val t = dir(xPrev, x)
        // a 2-px lead-in above the row covers the boundary pixel the next row's ground paints over
        val e = 2f
        moveTo(m - t.x * e, -t.y * e); lineTo(m, 0f)
        cubicTo(m + t.x * b, t.y * b, x, cy * .5f, x, cy)
    }
    val outgoing = if (last) null else Path().apply {
        val m = (x + xNext) / 2f; val t = dir(x, xNext)
        moveTo(x, cy); cubicTo(x, cy + (h - cy) * .5f, m - t.x * b, h - t.y * b, m, h)
    }
    val road = Stroke((if (bac) 12 else 18).dp.toPx(), cap = StrokeCap.Butt)
    listOfNotNull(incoming, outgoing).forEach { drawPath(it, p.pri.copy(alpha = if (p.dark) .12f else .08f), style = road) }
    fun seg(path: Path, walked: Boolean) {
        if (walked) {
            drawPath(path, p.pri.copy(alpha = .92f), style = Stroke((if (bac) 4 else 6).dp.toPx(), cap = StrokeCap.Butt))
            if (!bac) translate(-1.dp.toPx(), -1.5.dp.toPx()) {
                drawPath(path, Color.White.copy(alpha = if (p.dark) .18f else .38f), style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Butt))
            }
        } else drawPath(path, lerpColor(p.line2, p.ink3, if (p.dark) .25f else .18f), style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 10.dp.toPx()))))
    }
    incoming?.let { seg(it, walkedIn) }
    outgoing?.let { seg(it, walkedOut) }
}

/** Places a child so its bottom sits on its slot without claiming height: the character stands on the card and may rise above it. */
private fun Modifier.standOnSlot(): Modifier = layout { measurable, _ ->
    val placeable = measurable.measure(Constraints())
    layout(placeable.width, 0) { placeable.placeRelative(0, -placeable.height) }
}

/* ───────────── Header pieces ───────────── */

@Composable private fun StatusChip(value: String, description: String, icon: ImageVector, tint: Color, tag: String,
    click: (() -> Unit)? = null) {
    val p = L3.c
    val interaction = remember { MutableInteractionSource() }
    val tap = if (click == null) Modifier else Modifier.clickable(interaction, indication = null, role = Role.Button, onClick = click)
    // 48-dp touch row; the visible counter is the prototype's 36-dp pill.
    Box(Modifier.heightIn(min = 48.dp).then(tap).testTag(tag)
        .semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        Row(Modifier.l3Press(interaction).heightIn(min = 36.dp).l3Elevation(1, L3.rFull, p).clip(L3.rFull)
            .background(p.surface).border(1.dp, p.line, L3.rFull).padding(start = 6.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(26.dp).clip(CircleShape).background(tint.copy(alpha = if (p.dark) .20f else .13f)),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(16.dp), tint = tint)
            }
            Text(value, Modifier.width(IntrinsicSize.Max).testTag("$tag-label"), style = MaterialTheme.typography.labelLarge, color = p.ink)
        }
    }
}

/** The prototype hero: primary gradient, r24, tinted shadow, the star pattern, the character at the inline-end edge. */
@OptIn(ExperimentalLayoutApi::class)
@Composable private fun HomeHero(
    overline: String, title: String, subtitle: String?, avatar: String?, pose: AvatarPose,
    calm: Boolean, motion: Boolean, modifier: Modifier = Modifier,
    desk: (@Composable RowScope.() -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
) {
    val p = L3.c
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val shape = L3.rLg
    val character = if (calm) 124.dp else 168.dp
    val reserve = if (calm) 100.dp else 122.dp
    Column(modifier.fillMaxWidth()
        .shadow(if (p.dark) 10.dp else 18.dp, shape, clip = false,
            ambientColor = p.pri.copy(alpha = .30f), spotColor = if (p.dark) Color.Black.copy(alpha = .7f) else p.pri.copy(alpha = .6f))
        .drawBehind { heroGround(p, rtl, calm) }) {
        Box(Modifier.fillMaxWidth().heightIn(min = if (calm) 136.dp else 150.dp)) {
            Column(Modifier.padding(start = 20.dp, top = 18.dp, end = 20.dp + reserve, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(overline, style = MaterialTheme.typography.labelMedium.copy(letterSpacing = .02.em),
                    color = p.onPri.copy(alpha = .78f))
                Text(title, style = if (calm) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                    color = p.onPri)
                subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = p.onPri.copy(alpha = .84f)) }
                actions?.let { Spacer(Modifier.height(10.dp)); it() }
            }
            if (avatar != null) {
                StudentAvatar(id = avatar, pose = pose, size = character, motionEnabled = motion,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = if (calm) 4.dp else 0.dp).standOnSlot())
            } else {
                Box(Modifier.align(Alignment.BottomEnd).padding(end = 22.dp, bottom = 18.dp)) {
                    L3Tile(if (calm) 64.dp else 76.dp, lerpColor(p.pri, Color.White, if (p.dark) .0f else .18f)) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, null, Modifier.size(30.dp), tint = p.onPri)
                    }
                }
            }
        }
        if (desk != null) {
            Row(Modifier.fillMaxWidth().drawBehind { heroDesk(p) }.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), content = desk)
        }
    }
}

private fun DrawScope.heroGround(p: L3Palette, rtl: Boolean, calm: Boolean) {
    val r = 24.dp.toPx()
    val w = size.width
    val h = size.height
    val path = Path().apply { addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius(r))) }
    clipPath(path) {
        drawRect(Brush.linearGradient(
            listOf(lerpColor(p.pri, Color.White, .10f), p.pri, lerpColor(p.pri, Color.Black, if (calm) .14f else .18f)),
            start = Offset(if (rtl) w else 0f, 0f), end = Offset(if (rtl) w * .2f else w * .8f, h)))
        // the octagram pattern (two rounded squares, one turned 45°), 9 % white
        val cell = 56.dp.toPx()
        val sq = 24.dp.toPx()
        val stroke = Stroke(1.2.dp.toPx())
        val tint = Color.White.copy(alpha = if (calm) .07f else .09f)
        var y = 0f
        while (y < h + cell) {
            var x = 0f
            while (x < w + cell) {
                val c = Offset(x + cell / 2f, y + cell / 2f)
                val tl = Offset(c.x - sq / 2f, c.y - sq / 2f)
                drawRoundRect(tint, tl, Size(sq, sq), CornerRadius(3.dp.toPx()), style = stroke)
                rotate(45f, c) { drawRoundRect(tint, tl, Size(sq, sq), CornerRadius(3.dp.toPx()), style = stroke) }
                x += cell
            }
            y += cell
        }
        val light = Offset(if (rtl) w * .88f else w * .12f, 0f)
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = .16f), Color.Transparent), light, w * .62f), w * .62f, light)
        val orb = Offset(if (rtl) 60.dp.toPx() else w - 60.dp.toPx(), 30.dp.toPx())
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = if (p.dark) .16f else .26f), Color.Transparent), orb, 120.dp.toPx()), 120.dp.toPx(), orb)
    }
}

private fun DrawScope.heroDesk(p: L3Palette) {
    val r = 24.dp.toPx()
    val w = size.width
    val h = size.height
    val path = Path().apply { addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius.Zero, CornerRadius.Zero, CornerRadius(r), CornerRadius(r))) }
    clipPath(path) {
        drawRect(Brush.verticalGradient(listOf(lerpColor(p.pri, Color.Black, if (p.dark) .20f else .26f),
            lerpColor(p.pri, Color.Black, if (p.dark) .28f else .34f))))
        drawRect(Color.White.copy(alpha = .22f), size = Size(w, 1.dp.toPx()))
        drawRect(Color.Black.copy(alpha = .08f), Offset(0f, 1.dp.toPx()), Size(w, 2.dp.toPx()))
    }
}

/** The hero's raised button: on-primary face, primary ink, top sheen and a soft drop shadow; press = spring scale. */
@Composable private fun HeroButton(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = L3.c
    val interaction = remember { MutableInteractionSource() }
    val shape = L3.rMd
    Row(modifier.heightIn(min = 52.dp).l3Press(interaction)
        .shadow(if (p.dark) 4.dp else 8.dp, shape, ambientColor = Color.Black.copy(alpha = .25f), spotColor = Color.Black.copy(alpha = .45f))
        .clip(shape)
        .background(Brush.verticalGradient(listOf(p.onPri, lerpColor(p.onPri, p.pri, .07f))))
        .clickable(interaction, indication = ripple(color = p.pri), role = Role.Button, onClick = onClick)
        .padding(start = 16.dp, end = 18.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, null, Modifier.size(20.dp), tint = p.pri)
        Text(text, style = MaterialTheme.typography.labelLarge, color = p.pri)
    }
}

/** G9 "sections and units" gate: the journey's door, opens the units sheet. */
@Composable private fun SectionsGate(title: String, detail: String?, modifier: Modifier, onClick: () -> Unit) {
    val p = L3.c
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val interaction = remember { MutableInteractionSource() }
    val shape = L3.rLg
    val tint = lerpColor(p.surface, p.pri, if (p.dark) .14f else .10f)
    Row(modifier.fillMaxWidth().heightIn(min = 64.dp).l3Press(interaction).l3Elevation(1, shape, p).clip(shape)
        .background(Brush.horizontalGradient(if (rtl) listOf(p.surface, p.surface, tint) else listOf(tint, p.surface, p.surface)))
        .border(1.dp, lerpColor(p.line, p.pri, .22f), shape)
        .clickable(interaction, indication = ripple(), role = Role.Button, onClick = onClick)
        .padding(start = 10.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        L3Tile(44.dp, p.pri) { Icon(Icons.Rounded.Map, null, Modifier.size(22.dp).offset(y = (-1).dp), tint = p.onPri) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = p.ink)
            detail?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = p.ink2, maxLines = 2, overflow = TextOverflow.Ellipsis) }
        }
        Box(Modifier.size(34.dp).clip(CircleShape).background(p.surface2), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.ExpandMore, null, Modifier.size(20.dp), tint = p.ink2)
        }
    }
}

/** BAC book pills (Part 1 / Part 2): quiet raised counters that open the units sheet. */
@Composable private fun PartPill(title: String, modifier: Modifier, onClick: () -> Unit) {
    val p = L3.c
    val interaction = remember { MutableInteractionSource() }
    Row(modifier.heightIn(min = 48.dp).l3Press(interaction).l3Elevation(1, L3.rFull, p).clip(L3.rFull)
        .background(p.surface).border(1.dp, p.line, L3.rFull)
        .clickable(interaction, indication = ripple(), role = Role.Button, onClick = onClick)
        .padding(start = 18.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = p.ink)
        Icon(Icons.Rounded.ExpandMore, null, Modifier.size(18.dp), tint = p.ink2)
    }
}

@Composable private fun UnitPickRow(unit: SourceUnit, current: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val p = L3.c
    val shape = L3.rMd
    Row(modifier.fillMaxWidth().heightIn(min = 56.dp).clip(shape)
        .background(if (current) p.priSoft else p.surface)
        .border(if (current) 1.5.dp else 1.dp, if (current) p.pri else p.line, shape)
        .clickable(role = Role.Button, onClick = onClick)
        .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(if (current) p.pri else p.priCont), contentAlignment = Alignment.Center) {
            Text("${unit.order}", style = MaterialTheme.typography.labelLarge.copy(fontFamily = L3Fonts.latin),
                color = if (current) p.onPri else p.onPriCont)
        }
        Text(unit.title, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = p.ink)
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(20.dp), tint = p.ink3)
    }
}

/* ───────────── The path ───────────── */

/** The top of a unit's ground: the unit badge, a diamond per station and the done count. */
@Composable private fun UnitZoneHeader(unit: SourceUnit, tone: Color, bac: Boolean, done: List<Boolean>, currentAt: Int, modifier: Modifier) {
    val p = L3.c
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val count = done.count { it }
    val top = lerpColor(p.bg, tone, if (bac) .05f else .11f)
    val rest = lerpColor(p.bg, tone, .05f)
    Box(modifier.fillMaxWidth()
        .zoneSlice(top = true, bottom = done.isEmpty(), fill = Brush.verticalGradient(listOf(top, rest)),
            edge = zoneEdge(tone, bac), glow = if (bac) null else tone.copy(alpha = .09f), rtl = rtl)
        .padding(start = 12.dp, end = 14.dp, top = 14.dp, bottom = 4.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val badge = RoundedCornerShape(16.dp)
            Box(Modifier.weight(1f)) {
                Column(Modifier.wrapContentWidth(Alignment.Start).l3Elevation(1, badge, p).clip(badge).background(p.surface)
                    .border(1.dp, lerpColor(p.line, tone, .20f), badge).padding(horizontal = 14.dp, vertical = 7.dp)) {
                    Text(tr("Unit ${unit.order}", "الوحدة ${unit.order}"),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = .03.em),
                        color = if (bac) p.ink3 else lerpColor(p.ink3, tone, .55f))
                    Text(unit.title, style = MaterialTheme.typography.labelLarge, color = p.ink)
                }
            }
            Column(Modifier.semantics(mergeDescendants = true) {
                contentDescription = "${unit.order}: $count / ${done.size}"
            }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    done.forEachIndexed { i, d ->
                        Box(Modifier.size(8.dp).rotate(45f).clip(RoundedCornerShape(2.dp)).background(when {
                            d -> p.ok
                            i == currentAt -> p.pri
                            else -> p.ink3.copy(alpha = .24f)
                        }))
                    }
                }
                Text("$count/${done.size}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = L3Fonts.latin, fontWeight = FontWeight.SemiBold),
                    color = p.ink2)
            }
        }
    }
}

@Composable private fun JourneyStation(research: SourceResearch, index: Int, avatar: String?, status: String,
    done: Boolean, started: Boolean, review: Boolean, available: Boolean, current: Boolean,
    motionEnabled: Boolean = false, look: StationLook, click: () -> Unit) {
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val p = L3.c
    val type = MaterialTheme.typography
    // G9 stations without a practice yet are "locked"; BAC stations always open their reference, so they stay open.
    val locked = !look.bac && !done && !started && !available && !current && !look.saved
    val tileSize = if (current) 82.dp else 62.dp
    val cy = if (current) 106.dp else 52.dp
    val minHeight = if (current) 174.dp else 104.dp
    val interaction = remember { MutableInteractionSource() }
    val octagon = remember { OctagonShape() }
    val bob = if (current && !look.bac && !look.reduce && motionEnabled) rememberInfiniteTransition(label = "station").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob",
    ) else null
    val caption = if (current && !done) tr("Current · $status", "الحالية · $status") else status
    val face = when {
        done -> p.ok
        current -> p.pri
        locked -> p.surface3
        started || available -> lerpColor(p.surface, p.pri, .05f)
        look.saved -> lerpColor(p.surface, p.acc, .06f)
        else -> p.surface
    }
    val stroke: Color? = when {
        done || current || locked -> null
        started || available -> p.pri
        look.saved -> p.acc
        else -> p.line2
    }
    val glyph = when {
        done -> Icons.Rounded.Check
        review -> Icons.Rounded.History
        look.saved && !current -> Icons.Rounded.Bookmark
        started || (look.practice && (available || current)) -> Icons.Rounded.EditNote
        else -> Icons.AutoMirrored.Rounded.MenuBook
    }
    val ink = when {
        done -> if (p.dark) p.bg else Color.White
        current -> p.onPri
        locked -> p.ink3
        started || available -> p.pri
        look.saved -> p.acc
        else -> p.ink2
    }
    val zoneFill = lerpColor(p.bg, look.zone, .05f)
    Column(Modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth()
            .zoneSlice(top = false, bottom = look.last, fill = SolidColor(zoneFill), edge = zoneEdge(look.zone, look.bac), glow = null, rtl = rtl)
            .testTag("journey-row-${research.id}")) {
            val w = constraints.maxWidth.toFloat()
            val x = w * stationX(index, rtl)
            val xPrev = w * stationX(index - 1, rtl)
            val xNext = w * stationX(index + 1, rtl)
            val leftHalf = x < w / 2f
            val tilePx = with(density) { tileSize.toPx() }
            val boxPx = tilePx * 1.08f
            val cyPx = with(density) { cy.toPx() }
            Canvas(Modifier.matchParentSize()) {
                drawTrail(look.first, look.last, x, xPrev, xNext, cyPx, index <= look.currentIndex, index + 1 <= look.currentIndex, look.bac, p)
            }
            Box(Modifier.fillMaxWidth().heightIn(min = minHeight + if (look.last) 10.dp else 0.dp)
                .clickable(interaction, indication = null, onClick = click)
                .testTag("home-research-${research.id}").semantics { stateDescription = status },
                contentAlignment = AbsoluteAlignment.TopLeft) {
                if (avatar != null) {
                    val gap = with(density) { 6.dp.toPx() }
                    val edge = with(density) { 6.dp.toPx() }
                    val room = if (leftHalf) x - tilePx / 2f - gap - edge else w - x - tilePx / 2f - gap - edge
                    val sizePx = minOf(with(density) { 80.dp.toPx() }, room)
                    if (sizePx >= with(density) { 44.dp.toPx() }) {
                        val left = if (leftHalf) x - tilePx / 2f - gap - sizePx else x + tilePx / 2f + gap
                        val pose = when {
                            current && available && !done -> AvatarPose.ENCOURAGING
                            current -> AvatarPose.IDLE
                            else -> AvatarPose.IDLE
                        }
                        // Animate only the current visible companion.
                        StudentAvatar(
                            id = avatar,
                            pose = pose,
                            size = with(density) { sizePx.toDp() },
                            modifier = Modifier.absoluteOffset(x = with(density) { left.toDp() }, y = with(density) { (cyPx - sizePx * .64f).toDp() }),
                            motionEnabled = motionEnabled && current,
                        )
                    }
                }
                if (current) {
                    val bubbleWidth = 160.dp
                    Box(Modifier.absoluteOffset(x = with(density) { x.toDp() } - bubbleWidth / 2, y = cy - tileSize / 2 - 58.dp)
                        .width(bubbleWidth)
                        .graphicsLayer { translationY = -(bob?.value ?: 0f) * 5.dp.toPx() }
                        .clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
                        StationBubble(if (look.resume) tr("Continue", "تابع") else tr("Start", "ابدأ"))
                    }
                }
                Box(Modifier.absoluteOffset(x = with(density) { (x - boxPx / 2f).toDp() }, y = cy - tileSize / 2)
                    .graphicsLayer { translationY = -(bob?.value ?: 0f) * 5.dp.toPx() }
                    .drawBehind {
                        if (current) {
                            val c = Offset(size.width / 2f, tilePx / 2f)
                            val glow = tilePx * .98f
                            drawCircle(Brush.radialGradient(listOf(p.pri.copy(alpha = if (p.dark) .30f else .22f), Color.Transparent), c, glow), glow, c)
                            val r = tilePx / 2f + 11.dp.toPx()
                            drawCircle(if (look.bac) p.priCont.copy(alpha = .8f) else p.priCont, r, c, style = Stroke(4.dp.toPx()))
                            look.progress?.let {
                                drawArc(p.pri, -90f, 360f * it.coerceIn(0f, 1f), false, Offset(c.x - r, c.y - r), Size(2 * r, 2 * r),
                                    style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
                            }
                        }
                    }
                    .l3Press(interaction)
                    .clickable(interaction, indication = null, role = Role.Button, onClick = click)
                    .testTag("station-${research.id}")
                    .semantics { contentDescription = research.title + " · " + caption }) {
                    val glyphContent: @Composable BoxScope.() -> Unit = {
                        if (stroke != null) Box(Modifier.matchParentSize().border(if (look.bac) 2.dp else 2.5.dp, stroke, octagon))
                        Icon(glyph, null, Modifier.size(if (current) 34.dp else 26.dp).offset(y = (-2).dp), tint = ink)
                    }
                    if (done || current) L3Tile(tileSize, face, lifted = true, content = glyphContent)
                    else ClayTile(tileSize, face, base = when {
                        locked -> if (p.dark) lerpColor(p.surface3, Color.Black, .32f) else p.line2
                        started || available -> lerpColor(p.pri, p.line2, .55f)
                        look.saved -> lerpColor(p.acc, p.line2, .55f)
                        else -> if (p.dark) lerpColor(p.line2, Color.Black, .1f) else p.line2
                    }, lifted = !locked, content = glyphContent)
                    if (locked) {
                        Box(Modifier.align(Alignment.BottomEnd).offset(x = 5.dp, y = 2.dp).size(24.dp)
                            .shadow(2.dp, CircleShape).clip(CircleShape).background(p.surface).border(1.dp, p.line2, CircleShape),
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Lock, null, Modifier.size(13.dp), tint = p.ink2)
                        }
                    }
                }
                val gapPx = with(density) { 14.dp.toPx() }
                val marginPx = with(density) { 12.dp.toPx() }
                val left = if (leftHalf) x + tilePx / 2f + gapPx else marginPx
                val right = if (leftHalf) w - marginPx else x - tilePx / 2f - gapPx
                val textAlign = if (leftHalf) TextAlign.Left else TextAlign.Right
                Box(Modifier.absoluteOffset(x = with(density) { left.toDp() })
                    .width(with(density) { (right - left).coerceAtLeast(0f).toDp() })
                    .padding(top = cy - 40.dp).heightIn(min = 80.dp),
                    contentAlignment = if (leftHalf) AbsoluteAlignment.CenterLeft else AbsoluteAlignment.CenterRight) {
                    Column(Modifier.clickable(interaction, indication = null, onClick = click).testTag("station-label-${research.id}"),
                        horizontalAlignment = if (leftHalf) AbsoluteAlignment.Left else AbsoluteAlignment.Right,
                        verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(research.title, textAlign = textAlign, color = if (locked) p.ink2 else p.ink,
                            style = if (current) type.bodyLarge.copy(fontWeight = FontWeight.SemiBold, lineHeight = 22.sp)
                                else type.bodyMedium.copy(fontWeight = if (locked) FontWeight.Medium else FontWeight.SemiBold, lineHeight = 20.sp))
                        val meta = if (current && !done) buildAnnotatedString {
                            withStyle(SpanStyle(color = p.pri, fontWeight = FontWeight.Bold)) { append(tr("Current", "الحالية")) }
                            append(" · "); append(status)
                        } else buildAnnotatedString { append(caption) }
                        Text(meta, textAlign = textAlign, style = type.labelSmall, color = if (done) p.ok else p.ink3)
                    }
                }
            }
        }
        if (look.last) Spacer(Modifier.height(16.dp))
    }
}

/** L3Tile's clay octagon for the quiet states: same depth and shape, a tinted base and no gloss. */
@Composable private fun ClayTile(size: Dp, face: Color, base: Color, lifted: Boolean, content: @Composable BoxScope.() -> Unit) {
    val shape = remember { OctagonShape() }
    val depth = size * 0.08f
    Box(Modifier.size(size + depth), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.size(size).graphicsLayer { translationY = depth.toPx() }
            .then(if (lifted) Modifier.shadow(size * 0.10f, shape, ambientColor = base.copy(alpha = .25f), spotColor = base.copy(alpha = .40f)) else Modifier)
            .clip(shape).background(base))
        Box(Modifier.size(size).clip(shape)
            .background(Brush.linearGradient(listOf(lerpColor(face, Color.White, .12f), face, lerpColor(face, Color.Black, .03f)),
                start = Offset.Zero, end = Offset.Infinite)),
            contentAlignment = Alignment.Center, content = content)
    }
}

/** The current station's speech bubble ("Start" / "Continue"), with its tail pointing at the tile. Decorative. */
@Composable private fun StationBubble(text: String) {
    val p = L3.c
    val shape = RoundedCornerShape(14.dp)
    val edge = p.pri.copy(alpha = .32f)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.shadow(if (p.dark) 4.dp else 8.dp, shape, ambientColor = Color(0x33101420), spotColor = Color(0x55101420))
            .clip(shape).background(p.surface).border(1.5.dp, edge, shape).padding(horizontal = 14.dp, vertical = 5.dp)) {
            Text(text, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = p.pri)
        }
        Canvas(Modifier.size(14.dp, 7.dp).offset(y = (-1.5).dp)) {
            val tri = Path().apply { moveTo(0f, 0f); lineTo(size.width / 2f, size.height); lineTo(size.width, 0f); close() }
            drawPath(tri, p.surface)
            val sides = Path().apply { moveTo(0f, 0f); lineTo(size.width / 2f, size.height); lineTo(size.width, 0f) }
            drawPath(sides, edge, style = Stroke(1.5.dp.toPx()))
        }
    }
}
