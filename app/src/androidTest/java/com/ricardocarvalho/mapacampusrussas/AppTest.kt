package com.ricardocarvalho.mapacampusrussas

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun androidLaunchesSharedContent() {
        assertEquals("com.ricardocarvalho.mapacampusrussas", compose.activity.packageName)
        compose.onNodeWithText("MapaCampusRussas").assertIsDisplayed()
    }
}
