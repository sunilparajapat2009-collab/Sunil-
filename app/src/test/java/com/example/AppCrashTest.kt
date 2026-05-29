package com.example

import android.app.Application
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.ReelYatraAppContainer
import com.example.ui.theme.ReelYatraTheme
import com.example.viewmodel.ReelYatraViewModel
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AppCrashTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun testAppRenderAndNavigateAllTabs() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = ReelYatraViewModel(app)
        
        composeTestRule.setContent {
            ReelYatraTheme {
                ReelYatraAppContainer(viewModel = viewModel)
            }
        }
        
        composeTestRule.waitForIdle()

        // 1. HOME SCREEN rendering check
        composeTestRule.onNodeWithTag("bottom_nav_HOME").assertExists().assertIsSelected()

        // Toggle Dev Hub and verify it shows up
        composeTestRule.onNodeWithTag("dev_hub_toggle").assertExists().performClick()
        composeTestRule.waitForIdle()
        // Close Dev Hub using its close button or clicking close
        composeTestRule.onNodeWithContentDescription("Close").assertExists().performClick()
        composeTestRule.waitForIdle()

        // Trigger SOS emergency alert
        composeTestRule.onNodeWithTag("sos_alert").assertExists().performClick()
        composeTestRule.waitForIdle()
        // Click Dismiss Safety Beacon on the active SOS toast
        composeTestRule.onNodeWithText("Dismiss Safety Beacon").assertExists().performClick()
        composeTestRule.waitForIdle()

        // Click EXPLORE tab
        composeTestRule.onNodeWithTag("bottom_nav_EXPLORE").assertExists().performClick()
        composeTestRule.waitForIdle()

        // Click AI_STUDIO tab
        composeTestRule.onNodeWithTag("bottom_nav_AI_STUDIO").assertExists().performClick()
        composeTestRule.waitForIdle()

        // Click CREATOR tab
        composeTestRule.onNodeWithTag("bottom_nav_CREATOR").assertExists().performClick()
        composeTestRule.waitForIdle()

        // Click ADMIN tab
        composeTestRule.onNodeWithTag("bottom_nav_ADMIN").assertExists().performClick()
        composeTestRule.waitForIdle()

        // Navigate back to HOME to verify state preservation
        composeTestRule.onNodeWithTag("bottom_nav_HOME").performClick()
        composeTestRule.waitForIdle()
    }
}
