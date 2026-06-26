package com.abbas.notes

import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToLog
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onLast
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
class LabelE2ETest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @javax.inject.Inject
    lateinit var database: com.abbas.note.core.database.NoteDatabase

    @Before
    fun init() {
        hiltRule.inject()
        database.clearAllTables()
    }

    @Test
    fun createNewLabel_showsInNavigationDrawer() {
        val labelName = "Drawer Test Label"

        // 1. Open drawer and click "Create new label"
        composeTestRule.onNodeWithContentDescription("Menu").performClick()
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText("Create new label")).fetchSemanticsNodes().size == 1
        }
        composeTestRule.onNodeWithText("Create new label").performClick()

        // 2. Type label name and save it
        composeTestRule.onNode(hasText("Create new label") and hasSetTextAction()).performTextInput(labelName)
        composeTestRule.onNodeWithContentDescription("Save label").performClick()

        // 3. Go back to main screen
        composeTestRule.onNodeWithContentDescription("Navigate up").performClick()

        // 4. Open drawer to verify the label is in the drawer
        composeTestRule.onNodeWithContentDescription("Menu").performClick()
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(labelName)).fetchSemanticsNodes().size == 1
        }
        composeTestRule.onNodeWithText(labelName).assertIsDisplayed()
    }

    @Test
    fun assignLabelToNote_showsLabelChip() {
        val labelName = "Chip Test Label"
        val noteTitle = "Chip Note Title"
        val noteContent = "Chip Note Content"

        // 1. Create a label first via UI
        composeTestRule.onNodeWithContentDescription("Menu").performClick()
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText("Create new label")).fetchSemanticsNodes().size == 1
        }
        composeTestRule.onNodeWithText("Create new label").performClick()
        composeTestRule.onNode(hasText("Create new label") and hasSetTextAction()).performTextInput(labelName)
        composeTestRule.onNodeWithContentDescription("Save label").performClick()
        composeTestRule.onNodeWithContentDescription("Navigate up").performClick()

        // 2. Click Add Note FAB
        composeTestRule.onNodeWithContentDescription("Add Note").performClick()

        // 3. Write note details
        composeTestRule.onNodeWithText("Title").performTextInput(noteTitle)
        composeTestRule.onNodeWithText("Note").performTextInput(noteContent)

        // Close soft keyboard to ensure bottom bar is visible and clickable
        androidx.test.espresso.Espresso.closeSoftKeyboard()
        composeTestRule.waitForIdle()

        // 4. Open labels sheet and check our new label
        composeTestRule.onNodeWithContentDescription("More Options").performClick()
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText("Labels")).fetchSemanticsNodes().size == 1
        }
        composeTestRule.onNodeWithText("Labels").performClick()
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(labelName)).fetchSemanticsNodes().size == 2
        }
        composeTestRule.onAllNodes(hasText(labelName)).onLast().performClick()

        // 5. Verify the label chip is shown on the AddNoteScreen
        composeTestRule.onAllNodes(hasText(labelName)).onLast().assertIsDisplayed()

        // 6. Press Back to save the note (clean up state)
        composeTestRule.onNodeWithContentDescription("Back").performClick()
    }

    @Test
    fun filterNotesByLabel_showsOnlyMatchingNotes() {
        val labelName = "Filter Test Label"
        val noteTitle = "Filter Note Title"
        val noteContent = "Filter Note Content"

        // 1. Create a label first via UI
        composeTestRule.onNodeWithContentDescription("Menu").performClick()
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText("Create new label")).fetchSemanticsNodes().size == 1
        }
        composeTestRule.onNodeWithText("Create new label").performClick()
        composeTestRule.onNode(hasText("Create new label") and hasSetTextAction()).performTextInput(labelName)
        composeTestRule.onNodeWithContentDescription("Save label").performClick()
        composeTestRule.onNodeWithContentDescription("Navigate up").performClick()

        // 2. Add a note with the label applied
        composeTestRule.onNodeWithContentDescription("Add Note").performClick()
        composeTestRule.onNodeWithText("Title").performTextInput(noteTitle)
        composeTestRule.onNodeWithText("Note").performTextInput(noteContent)

        // Close soft keyboard to ensure bottom bar is visible and clickable
        androidx.test.espresso.Espresso.closeSoftKeyboard()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("More Options").performClick()
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText("Labels")).fetchSemanticsNodes().size == 1
        }
        composeTestRule.onNodeWithText("Labels").performClick()
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(labelName)).fetchSemanticsNodes().size == 2
        }
        composeTestRule.onAllNodes(hasText(labelName)).onLast().performClick()
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // 3. Open drawer and click on our label to filter by it
        composeTestRule.onNodeWithContentDescription("Menu").performClick()
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(labelName)).fetchSemanticsNodes().size == 1
        }
        composeTestRule.onNodeWithText(labelName).performClick()

        // 4. Verify we are on the label screen showing the note
        composeTestRule.onAllNodes(hasText(labelName)).onLast().assertIsDisplayed()
        composeTestRule.onNodeWithText(noteTitle).assertIsDisplayed()
    }
}
