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
class NotesListE2ETest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun init() {
        hiltRule.inject()
    }

    @Test
    fun appStart_showsEmptyState_whenNoNotesExist() {
        // Since it's a fresh install/test run, there should be no notes.
        // The empty state message "Notes you add appear here" should be displayed.
        composeTestRule.onNodeWithText("Notes you add appear here").assertIsDisplayed()
        
        // Also the lightbulb icon should be displayed (has content description "Empty Notes")
        composeTestRule.onNodeWithContentDescription("Empty Notes").assertIsDisplayed()
    }

    @Test
    fun addValidNote_removesEmptyState_andShowsNoteInList() {
        // Verify empty state initially
        composeTestRule.onNodeWithText("Notes you add appear here").assertIsDisplayed()

        // 1. Click FAB to add a note
        composeTestRule.onNodeWithContentDescription("Add Note").performClick()

        // 2. Type Title and Content
        val testTitle = "Integration Test Title"
        val testContent = "Integration Test Content"
        
        composeTestRule.onNodeWithText("Title").performTextInput(testTitle)
        composeTestRule.onNodeWithText("Note").performTextInput(testContent)

        // 3. Click back to save the note
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // 4. Wait for the main screen. The empty state message should NO LONGER exist.
        composeTestRule.onNodeWithText("Notes you add appear here").assertDoesNotExist()

        // 5. The new note's title and content should be displayed in the lazy column/grid
        composeTestRule.onNodeWithText(testTitle).assertIsDisplayed()
        composeTestRule.onNodeWithText(testContent).assertIsDisplayed()
    }
}
