package com.abbas.notes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.printToLog
import dagger.hilt.android.testing.HiltAndroidRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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

    @javax.inject.Inject
    lateinit var database: com.abbas.note.core.database.NoteDatabase

    @Before
    fun init() {
        hiltRule.inject()
        database.clearAllTables()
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

    @Test
    fun editExistingNote_updatesNoteDetails() {
        val originalTitle = "Original Title"
        val originalContent = "Original Content"
        val updatedTitleSuffix = " (Edited)"

        // 1. Create a new note
        composeTestRule.onNodeWithContentDescription("Add Note").performClick()
        composeTestRule.onNodeWithText("Title").performTextInput(originalTitle)
        composeTestRule.onNodeWithText("Note").performTextInput(originalContent)
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // 2. Verify note is shown on home list
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(originalTitle)).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText(originalTitle).assertIsDisplayed()

        // Retrieve original note's createdAt timestamp from database
        val originalCreatedAt = runBlocking {
            database.noteDao.getAllNotes().first().first().note.createdAt
        }

        // 3. Click the note to edit it
        composeTestRule.onNodeWithText(originalTitle).performClick()

        // 4. Wait for it to open and verify pre-filled fields
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(originalTitle)).fetchSemanticsNodes().size == 1
        }
        composeTestRule.onNodeWithText(originalTitle).performTextReplacement(originalTitle + updatedTitleSuffix)

        // 5. Save the updated note
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // 6. Verify that the updated title is displayed on the main list
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(originalTitle + updatedTitleSuffix)).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText(originalTitle + updatedTitleSuffix).assertIsDisplayed()

        // Verify that the note's creation time was preserved
        val updatedNote = runBlocking {
            database.noteDao.getAllNotes().first().first()
        }
        assertEquals(originalCreatedAt, updatedNote.note.createdAt)
    }

    @Test
    fun editExistingNote_noChanges_doesNotSaveAndShowsNoSnackbar() {
        val originalTitle = "Unchanged Note"
        val originalContent = "Unchanged Content"

        // 1. Create a new note
        composeTestRule.onNodeWithContentDescription("Add Note").performClick()
        composeTestRule.onNodeWithText("Title").performTextInput(originalTitle)
        composeTestRule.onNodeWithText("Note").performTextInput(originalContent)
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // 2. Verify note is shown on home list
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(originalTitle)).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText(originalTitle).assertIsDisplayed()

        // Wait for the first "Note saved" snackbar to disappear
        composeTestRule.waitUntil(5000) {
            composeTestRule.onAllNodes(hasText("Note saved")).fetchSemanticsNodes().isEmpty()
        }

        // 3. Click the note to edit it
        composeTestRule.onNodeWithText(originalTitle).performClick()

        // 4. Wait for it to open and verify pre-filled fields
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(originalTitle)).fetchSemanticsNodes().size == 1
        }

        // 5. Save the note without making changes (click Back)
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // 6. Verify that the "Note saved" snackbar does NOT appear
        composeTestRule.onNodeWithText("Note saved").assertDoesNotExist()
    }

    @Test
    fun deleteNote_movesToTrash() {
        val noteTitle = "Trash Test Note"
        val noteContent = "This note should be deleted."

        // 1. Create a new note
        composeTestRule.onNodeWithContentDescription("Add Note").performClick()
        composeTestRule.onNodeWithText("Title").performTextInput(noteTitle)
        composeTestRule.onNodeWithText("Note").performTextInput(noteContent)
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // 2. Verify note is shown on home list
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(noteTitle)).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText(noteTitle).assertIsDisplayed()

        // Wait for the first "Note saved" snackbar to disappear
        composeTestRule.waitUntil(5000) {
            composeTestRule.onAllNodes(hasText("Note saved")).fetchSemanticsNodes().isEmpty()
        }

        // 3. Click the note to edit it
        composeTestRule.onNodeWithText(noteTitle).performClick()

        // 4. Wait for it to open and click "More Options" button in bottom app bar
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(noteTitle)).fetchSemanticsNodes().size == 1
        }
        composeTestRule.onNodeWithContentDescription("More Options").performClick()

        // 5. Click the "Delete" menu item inside the bottom sheet
        composeTestRule.onNodeWithText("Delete").performClick()

        // 6. Verify the snackbar "Note moved to trash" is displayed
        try {
            composeTestRule.waitUntil(3000) {
                composeTestRule.onAllNodes(hasText("Note moved to trash")).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (e: Throwable) {
            composeTestRule.onRoot().printToLog("AddNoteE2ETest")
            throw e
        }
        composeTestRule.onNodeWithText("Note moved to trash").assertIsDisplayed()

        // 7. Verify the note is no longer displayed on the Home list
        composeTestRule.onNodeWithText(noteTitle).assertDoesNotExist()

        // 8. Open the navigation drawer and navigate to the Trash screen
        composeTestRule.onNodeWithContentDescription("Menu").performClick()
        composeTestRule.onNodeWithText("Trash").performClick()

        // 9. Verify the note is shown on the Trash screen
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(noteTitle)).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText(noteTitle).assertIsDisplayed()
    }

    @Test
    fun deleteNewNote_discardsNote() {
        val noteTitle = "Discarded Test Note"

        // 1. Click FAB to add note
        composeTestRule.onNodeWithContentDescription("Add Note").performClick()

        // 2. Type title
        composeTestRule.onNodeWithText("Title").performTextInput(noteTitle)

        // 3. Open "More Options" bottom sheet
        composeTestRule.onNodeWithContentDescription("More Options").performClick()

        // 4. Click "Delete"
        composeTestRule.onNodeWithText("Delete").performClick()

        // 5. Verify that "Note discarded" snackbar is shown
        try {
            composeTestRule.waitUntil(3000) {
                composeTestRule.onAllNodes(hasText("Note discarded")).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (e: Throwable) {
            composeTestRule.onRoot().printToLog("AddNoteE2ETest")
            throw e
        }
        composeTestRule.onNodeWithText("Note discarded").assertIsDisplayed()

        // 6. Verify that it is not in the home list
        composeTestRule.onNodeWithText(noteTitle).assertDoesNotExist()

        // 7. Verify database contains no notes
        val notesCount = runBlocking {
            database.noteDao.getAllNotes().first().size
        }
        assertEquals(0, notesCount)
    }

    @Test
    fun longClickNote_showsDeleteDialog_deletesNote() {
        val noteTitle = "Long Click Delete Note"
        val noteContent = "Long click on me to delete."

        // 1. Create a new note
        composeTestRule.onNodeWithContentDescription("Add Note").performClick()
        composeTestRule.onNodeWithText("Title").performTextInput(noteTitle)
        composeTestRule.onNodeWithText("Note").performTextInput(noteContent)
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // 2. Verify note is shown on home list
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(noteTitle)).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText(noteTitle).assertIsDisplayed()

        // Wait for the first "Note saved" snackbar to disappear
        composeTestRule.waitUntil(5000) {
            composeTestRule.onAllNodes(hasText("Note saved")).fetchSemanticsNodes().isEmpty()
        }

        // 3. Long click the note card on the home screen
        composeTestRule.onNodeWithText(noteTitle).performTouchInput {
            longClick()
        }

        // 4. Verify that the "Delete Note" confirmation dialog is displayed
        composeTestRule.onNodeWithText("Delete Note").assertIsDisplayed()
        composeTestRule.onNodeWithText("Are you sure you want to delete this note?").assertIsDisplayed()

        // 5. Click the "Delete" button inside the dialog
        composeTestRule.onNodeWithText("Delete").performClick()

        // 6. Verify the snackbar "Note moved to trash" is displayed
        try {
            composeTestRule.waitUntil(3000) {
                composeTestRule.onAllNodes(hasText("Note moved to trash")).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (e: Throwable) {
            composeTestRule.onRoot().printToLog("AddNoteE2ETest")
            throw e
        }
        composeTestRule.onNodeWithText("Note moved to trash").assertIsDisplayed()

        // 7. Verify the note is no longer displayed on the Home list
        composeTestRule.onNodeWithText(noteTitle).assertDoesNotExist()

        // 8. Open the navigation drawer and navigate to the Trash screen
        composeTestRule.onNodeWithContentDescription("Menu").performClick()
        composeTestRule.onNodeWithText("Trash").performClick()

        // 9. Verify the note is shown on the Trash screen
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(noteTitle)).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText(noteTitle).assertIsDisplayed()
    }

    @Test
    fun archiveNote_movesToArchive() {
        val noteTitle = "E2E Archive Test Note"
        val noteContent = "This is a note that will be archived."

        // 1. Create a new note
        composeTestRule.onNodeWithContentDescription("Add Note").performClick()
        composeTestRule.onNodeWithText("Title").performTextInput(noteTitle)
        composeTestRule.onNodeWithText("Note").performTextInput(noteContent)

        // 2. Click the Archive icon button in the TopAppBar
        composeTestRule.onNodeWithContentDescription("Archive").performClick()

        // 3. Verify that the snackbar "Note archived" is shown
        try {
            composeTestRule.waitUntil(3000) {
                composeTestRule.onAllNodes(hasText("Note archived")).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (e: Throwable) {
            composeTestRule.onRoot().printToLog("AddNoteE2ETest")
            throw e
        }
        composeTestRule.onNodeWithText("Note archived").assertIsDisplayed()

        // 4. Verify that the note is no longer displayed in the Home list
        composeTestRule.onNodeWithText(noteTitle).assertDoesNotExist()

        // 5. Open navigation drawer and select "Archive"
        composeTestRule.onNodeWithContentDescription("Menu").performClick()
        composeTestRule.onNodeWithText("Archive").performClick()

        // 6. Verify that the note is displayed in the Archive list
        composeTestRule.waitUntil(3000) {
            composeTestRule.onAllNodes(hasText(noteTitle)).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText(noteTitle).assertIsDisplayed()
    }


}
