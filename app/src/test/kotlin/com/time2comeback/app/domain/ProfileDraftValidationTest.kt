package com.time2comeback.app.domain

import com.time2comeback.app.domain.repository.ProfileDraftError
import com.time2comeback.app.domain.repository.validateProfileDraft
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileDraftValidationTest {
    @Test
    fun nameIsRequiredBeforeOtherFields() {
        assertEquals(ProfileDraftError.NAME_REQUIRED, validateProfileDraft(" ", "10", "Board"))
    }

    @Test
    fun gradeIsRequired() {
        assertEquals(ProfileDraftError.GRADE_REQUIRED, validateProfileDraft("Sam", "", "Board"))
    }

    @Test
    fun boardIsRequired() {
        assertEquals(ProfileDraftError.BOARD_REQUIRED, validateProfileDraft("Sam", "10", " "))
    }

    @Test
    fun completeDraftIsAccepted() {
        assertEquals(null, validateProfileDraft("Sam", "10", "Student-entered board"))
    }
}
