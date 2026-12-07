package com.ahmadmol.enmath

import com.ahmadmol.enmath.core.data.G9StationFace
import com.ahmadmol.enmath.core.data.Grade9NatureLesson
import com.ahmadmol.enmath.core.data.Grade9Pilot
import com.ahmadmol.enmath.core.data.g9StationFace
import com.ahmadmol.enmath.core.data.g9StationOpensPlayer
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

    @Test fun pilotOpensThePlayerAndAnUnstartedDraftDoesNot() {
        assertTrue(g9StationOpensPlayer(Grade9Pilot.lessonId, Grade9Pilot.lessonId, Grade9NatureLesson.LESSON_ID, false, false, false))
        assertFalse(g9StationOpensPlayer(Grade9NatureLesson.LESSON_ID, Grade9Pilot.lessonId, Grade9NatureLesson.LESSON_ID, false, false, true))
        assertTrue(g9StationOpensPlayer(Grade9NatureLesson.LESSON_ID, Grade9Pilot.lessonId, Grade9NatureLesson.LESSON_ID, true, false, true))
    }
}
