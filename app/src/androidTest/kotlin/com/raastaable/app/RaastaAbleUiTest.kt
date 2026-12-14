package com.raastaable.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RaastaAbleUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun onboarding_guestMode_reachesDashboard() {
        composeRule.waitForIdle()
        // Wait past splash screen into Onboarding or Welcome
        composeRule.waitUntil(timeoutMillis = 5000) {
            runCatching {
                composeRule.onNodeWithText("Get Started").assertIsDisplayed()
                true
            }.getOrDefault(false) || runCatching {
                composeRule.onNodeWithText("Continue as Guest (Offline Ready)").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        runCatching {
            composeRule.onNodeWithText("Get Started").performClick()
        }
        composeRule.onNodeWithText("Continue as Guest (Offline Ready)").performClick()
        composeRule.onNodeWithText("Quick Actions").assertIsDisplayed()
        composeRule.onNodeWithText("Scan Surroundings").assertIsDisplayed()
        composeRule.onNodeWithText("Report Barrier").assertIsDisplayed()
    }
}
