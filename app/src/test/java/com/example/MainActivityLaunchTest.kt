package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityLaunchTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_launchesWithoutCrash_andDisplaysCanvas() {
        composeTestRule.onNodeWithTag("tracing_canvas").assertExists()
        composeTestRule.onNodeWithTag("listen_button").assertExists()
        composeTestRule.onNodeWithTag("celebrate_button").assertExists()
    }
}
