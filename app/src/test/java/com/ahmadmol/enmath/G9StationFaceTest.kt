package com.ahmadmol.enmath

import com.ahmadmol.enmath.core.data.G9StationFace
import com.ahmadmol.enmath.core.data.Grade9NatureLesson
import com.ahmadmol.enmath.core.data.Grade9Pilot
import com.ahmadmol.enmath.core.data.g9StationFace
import com.ahmadmol.enmath.core.data.g9StationRoute
import org.junit.Assert.assertNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class G9StationFaceTest {
    @Test fun draftBankLessonIsNotAvailablePractice() {
        assertEquals(
            G9StationFace.Unavailable,
            g9StationFace("G9-ALG-U01-L02", Grade9Pilot.lessonId, done = false, inProgress = false, savedReference = false),
        )
    }

    @Test fun savedAttemptOutranksAFinishedSession() {
        assertEquals(
            G9StationFace.AttemptInProgress,
            g9StationFace(Grade9NatureLesson.LESSON_ID, Grade9Pilot.lessonId, done = true, inProgress = true, savedReference = false),
        )
    }

    @Test fun pilotsOpenTheirPlayersAndDraftLessonsOpenPractice() {
        assertEquals("g9/player/${Grade9Pilot.lessonId}", g9StationRoute(Grade9Pilot.lessonId, true, true, 6))
        assertEquals("g9/player/${Grade9NatureLesson.LESSON_ID}", g9StationRoute(Grade9NatureLesson.LESSON_ID, true, true, 6))
        assertEquals("qa/practice/G9-ALG-U01-L02", g9StationRoute("G9-ALG-U01-L02", true, true, 6))
        assertNull(g9StationRoute("G9-ALG-U01-L02", true, true, 0))
        assertNull(g9StationRoute(Grade9Pilot.lessonId, false, false, 0))
        assertEquals(G9StationFace.PracticeReady, g9StationFace("G9-ALG-U01-L02", "G9-ALG-U01-L02", false, false, false))
    }
}
