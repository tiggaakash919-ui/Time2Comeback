package com.time2comeback.app.ui.components

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.time2comeback.app.ui.theme.Time2ComebackTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class T2CPrimaryButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun buttonShowsItsLabelAndRunsAction() {
        var clicked = false
        composeRule.setContent {
            Time2ComebackTheme {
                T2CPrimaryButton(text = "Open dashboard", onClick = { clicked = true })
            }
        }

        composeRule.onNodeWithText("Open dashboard").assertExists().performClick()
        assertTrue(clicked)
    }
}
