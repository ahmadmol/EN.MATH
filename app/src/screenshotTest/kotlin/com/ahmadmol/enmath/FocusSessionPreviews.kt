package com.ahmadmol.enmath

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.design.*
import com.ahmadmol.enmath.core.model.*
import com.ahmadmol.enmath.features.focus.*

@Preview(name = "focus_setup_ar_light", widthDp = 393, heightDp = 900, locale = "ar", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "focus_setup_ar_dark", widthDp = 393, heightDp = 900, locale = "ar", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "focus_setup_en_light_200", widthDp = 393, heightDp = 1100, locale = "en", fontScale = 2f, uiMode = Configuration.UI_MODE_NIGHT_NO)
annotation class FocusSetupMatrix

@Preview(name = "focus_timer_ar_light", widthDp = 393, heightDp = 900, locale = "ar", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "focus_timer_ar_dark", widthDp = 393, heightDp = 900, locale = "ar", uiMode = Configuration.UI_MODE_NIGHT_YES)
annotation class FocusTimerMatrix

@Preview(name = "focus_summary_ar_light", widthDp = 393, heightDp = 1000, locale = "ar", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "focus_summary_en_dark", widthDp = 393, heightDp = 1000, locale = "en", uiMode = Configuration.UI_MODE_NIGHT_YES)
annotation class FocusSummaryMatrix

private fun previewSession(status: FocusSessionStatus, natural: Boolean = false) = FocusSession(
    id = "00000000-0000-4000-8000-000000000001",
    ownerId = "00000000-0000-4000-8000-0000000000aa",
    goal = FocusSessionGoal(
        title = "مراجعة الكسور المختزلة",
        type = FocusGoalType.CURRICULUM,
        lessonId = Grade9Pilot.lessonId,
        unitTitle = "الأعداد الحقيقية",
        bookTitle = "الجبر",
        approvedPractice = true,
    ),
    plannedFocusMs = FocusDefaults.FOCUS_25_MS,
    plannedBreakMs = FocusDefaults.BREAK_MS,
    status = status,
    accumulatedFocusMs = if (natural) FocusDefaults.FOCUS_25_MS else 12 * 60_000L,
    timerCompletedNaturally = natural,
    startedAtWall = 1L,
    createdAtWall = 1L,
    updatedAtWall = 1L,
)

@Composable private fun rememberPreviewVm(): FocusSessionViewModel {
    val files = remember { mutableMapOf<String, Grade9PreviewPreferences>() }
    val repo = remember {
        FocusSessionRepository(
            preferences = { files.getOrPut(it) { Grade9PreviewPreferences() } },
            current = {
                LearningState(
                    user = User("معاينة", "", AccountType.Student,
                        localId = "00000000-0000-4000-8000-0000000000aa", studyStage = StudyStage.G9),
                )
            },
        )
    }
    return remember { FocusSessionViewModel(repo) }
}

@Composable private fun FocusPreviewTheme(content: @Composable () -> Unit) {
    val language = if (LocalConfiguration.current.locales[0].language == "ar") Language.Arabic else Language.English
    ENMathTheme(ThemeMode.System, language, student = true, stage = StudyStage.G9, avatarId = "muadh") {
        CompositionLocalProvider(
            LocalStudentAvatarId provides "muadh",
            LocalReducedMotion provides false,
            content = content,
        )
    }
}

@PreviewTest
@FocusSetupMatrix
@Composable
fun FocusSetupPreview() = FocusPreviewTheme {
    val vm = rememberPreviewVm()
    FocusSetupScreen(
        state = LearningState(
            user = User("طالب", "", AccountType.Student,
                localId = "00000000-0000-4000-8000-0000000000aa", studyStage = StudyStage.G9),
        ),
        ui = FocusUiState(store = FocusStore()),
        vm = vm,
        open = {},
        avatarId = "muadh",
    )
}

@PreviewTest
@FocusTimerMatrix
@Composable
fun FocusTimerPreview() = FocusPreviewTheme {
    val session = previewSession(FocusSessionStatus.RUNNING)
    val vm = rememberPreviewVm()
    FocusTimerScreen(
        state = LearningState(
            user = User("طالب", "", AccountType.Student, localId = session.ownerId, studyStage = StudyStage.G9),
        ),
        ui = FocusUiState(store = FocusStore(active = session), remainingMs = 18 * 60_000L, progress = 0.28f),
        vm = vm,
        open = {},
        avatarId = "lama",
    )
}

@PreviewTest
@FocusSummaryMatrix
@Composable
fun FocusSummaryPreview() = FocusPreviewTheme {
    val session = previewSession(FocusSessionStatus.FINISHED, natural = true)
    val vm = rememberPreviewVm()
    FocusSummaryScreen(
        state = LearningState(
            user = User("طالب", "", AccountType.Student, localId = session.ownerId, studyStage = StudyStage.G9),
        ),
        session = session,
        ui = FocusUiState(store = FocusStore(history = listOf(session))),
        vm = vm,
        open = {},
        avatarId = "waseem",
    )
}
