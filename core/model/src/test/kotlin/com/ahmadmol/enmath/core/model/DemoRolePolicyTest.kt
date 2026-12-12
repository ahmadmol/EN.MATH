package com.ahmadmol.enmath.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DemoRolePolicyTest {
    private val student = User("Nour", "nour@local", AccountType.Student)

    @Test fun releaseBuildsNeverSwitchRoles() = assertNull(DemoRolePolicy.target(student, debuggable = false))

    @Test fun guestsAndAnonymousProfilesNeverSwitch() {
        assertNull(DemoRolePolicy.target(student.copy(type = AccountType.Guest), true))
        assertNull(DemoRolePolicy.target(student.copy(email = " "), true))
    }

    @Test fun debugPreviewTogglesStudentAndTeacher() {
        assertEquals(AccountType.Teacher, DemoRolePolicy.target(student, true))
        assertEquals(AccountType.Student, DemoRolePolicy.target(student.copy(type = AccountType.Teacher), true))
    }
}
