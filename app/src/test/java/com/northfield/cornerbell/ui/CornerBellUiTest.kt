package com.northfield.cornerbell.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.northfield.cornerbell.CornerBellApplication
import com.northfield.cornerbell.ui.theme.CornerBellTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class CornerBellUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `console matrix combos camp and pro preview flow renders and responds`() {
        val app = ApplicationProvider.getApplicationContext<CornerBellApplication>()
        val vm = CornerBellViewModel(app)

        composeRule.setContent {
            CornerBellTheme {
                CornerBellAppRoot(viewModel = vm)
            }
        }

        composeRule.onNodeWithTag("canvas_radial_ring").assertIsDisplayed()
        composeRule.onNodeWithTag("tag_btn_start_pause").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("tag_btn_reset_timer").performScrollTo().performClick()

        composeRule.onNodeWithTag("tag_tab_matrix").performClick()
        composeRule.onNodeWithTag("tag_card_timeline_matrix").assertIsDisplayed()

        composeRule.onNodeWithTag("tag_tab_combos").performClick()
        composeRule.onNodeWithTag("tag_btn_preview_combo").assertIsDisplayed().performClick()

        composeRule.onNodeWithTag("tag_tab_camp").performClick()
        composeRule.onNodeWithTag("tag_btn_log_session").assertIsDisplayed()

        composeRule.onNodeWithTag("tag_btn_pro_pass").performClick()
        composeRule.onNodeWithTag("tag_switch_debug_pro").performScrollTo().assertIsDisplayed().performClick()
    }
}
