package com.time2comeback.app.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppDestinationTest {
    @Test
    fun everyDestinationHasAUniqueRoute() {
        val routes = AppDestination.entries.map(AppDestination::route)
        assertEquals(routes.size, routes.distinct().size)
    }

    @Test
    fun moreMenuExposesSecondaryStudyAreasAndSettings() {
        assertTrue(moreDestinationItems.containsAll(listOf(
            AppDestination.SYLLABUS,
            AppDestination.MATHS_HOME,
            AppDestination.NOTES_STUDIO,
            AppDestination.EXAMS,
            AppDestination.PROFILE,
            AppDestination.SETTINGS,
            AppDestination.API_KEY,
            AppDestination.BACKUP
        )))
    }
}
