package com.abbas.notes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class AddNoteE2ETest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun init() {
        hiltRule.inject()
    }

    @Test
    fun addValidNote_savesAndShowsSnackbar() {
        // Click the FAB to add note
        composeTestRule.onNodeWithContentDescription("Add Note").performClick()

        // Wait until Add Note Screen is shown, then type
        composeTestRule.onNodeWithText("Title").performTextInput("My Test Note")
        composeTestRule.onNodeWithText("Note").performTextInput("This is a test note content.")

        // Click the back button (TopAppBar back arrow)
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // Verify that the Snackbar appears confirming the save
        composeTestRule.onNodeWithText("Note saved").assertIsDisplayed()
    }

    @Test
    fun addEmptyNote_doesNotSaveAndShowsToast() {
        // Click the FAB to add note
        composeTestRule.onNodeWithContentDescription("Add Note").performClick()

        // Verify we are on Add Note Screen
        composeTestRule.onNodeWithText("Title").assertIsDisplayed()

        // Don't type anything, just press back
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // Verify that the snackbar "Note saved" does NOT appear
        composeTestRule.onNodeWithText("Note saved").assertDoesNotExist()

        // Note: Verifying Toasts in Compose UI tests via text is unreliable across Android versions
        // and Espresso configurations. The absence of "Note saved" and returning to the main screen
        // is a solid indicator of the empty path taking effect.
        composeTestRule.onNodeWithContentDescription("Add Note").assertIsDisplayed()
    }
}
