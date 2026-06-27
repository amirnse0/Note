package com.abbas.note.core.database

import com.abbas.note.core.database.model.FolderEntity
import com.abbas.note.core.database.model.LabelEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class NoteDaoTest : DatabaseTest() {
    @Test
    fun `add new note and check if it is added to database`() = runTest {
        val generatedNoteId = noteDao.insertNote(FAKE_NOTE)

        val retrievedNote = noteDao.getNoteById(generatedNoteId)

        assertNotNull("The retrieved note should not be null", retrievedNote)
        assertEquals(FAKE_NOTE.title, retrievedNote?.note?.title)
        assertEquals(FAKE_NOTE.content, retrievedNote?.note?.content)
    }

    @Test
    fun `add new note and then assign it some label and check label assigned`() = runTest {
        val noteId = noteDao.insertNote(FAKE_NOTE)

        val label1 = LabelEntity(name = "label1")
        val label2 = LabelEntity(name = "label2")
        val labelId1 = labelDao.insertLabel(label1)
        val labelId2 = labelDao.insertLabel(label2)

        noteDao.addLabelsToNote(noteId = noteId, listOf(labelId1, labelId2))

        val label1Notes = noteDao.getNotesByLabel(labelId1)
        val label2Notes = noteDao.getNotesByLabel(labelId2)

        for (retrievedNotesFlow in listOf(label1Notes, label2Notes)) {
            val retrievedNotes = retrievedNotesFlow.first()

            assertNotEquals("The retrieved note should not be null", retrievedNotes.size, 0)
            assertTrue(
                "There is no note inserted with label",
                retrievedNotes.any { it.note.title == FAKE_NOTE.title })
        }
    }

    @Test
    fun `add note with labels creates labeled note`() = runTest {
        val label1 = LabelEntity(name = "label1")
        val label2 = LabelEntity(name = "label2")
        val labelId1 = labelDao.insertLabel(label1)
        val labelId2 = labelDao.insertLabel(label2)

        noteDao.insertNoteWithLabels(FAKE_NOTE, listOf(labelId1, labelId2))

        val label1Notes = noteDao.getNotesByLabel(labelId1)
        val label2Notes = noteDao.getNotesByLabel(labelId2)

        for (retrievedNotesFlow in listOf(label1Notes, label2Notes)) {
            val retrievedNotes = retrievedNotesFlow.first()

            assertNotEquals("The retrieved note should not be null", retrievedNotes.size, 0)
            assertTrue(
                "There is no note inserted with label",
                retrievedNotes.any { it.note.title == FAKE_NOTE.title })
        }
    }

    @Test
    fun `add and then delete note and check it deleted`() = runTest {
        val note1 = FAKE_NOTE.copy(title = "Note 1")
        val note2 = FAKE_NOTE.copy(title = "Note 2")
        val noteId1 = noteDao.insertNote(note1)
        noteDao.insertNote(note2)

        noteDao.deleteNote(note1.copy(id = noteId1))

        val notes = noteDao.getAllNotes().first()
        assertEquals("There is more or less than 1 notes in db", 1, notes.size)
        assertFalse("Item Note 2 was not deleted", notes.any { it.note.title == note1.title })
        assertTrue("Item Note 1 was deleted", notes.any { it.note.title == note2.title })
    }

    @Test
    fun `add and then update note and check it updated`() = runTest {
        val noteId = noteDao.insertNote(FAKE_NOTE)

        val updatedNote = FAKE_NOTE.copy(title = "Updated Note")
        noteDao.updateNote(updatedNote.copy(id = noteId))

        val notes = noteDao.getAllNotes().first()

        assertTrue("Note not updated", notes.any { updatedNote.title == it.note.title })
    }

    @Test
    fun `check delete the note cause deletion of cross ref table`() = runTest {
        val noteId = noteDao.insertNote(FAKE_NOTE)

        val label1 = LabelEntity(name = "label1")
        val label2 = LabelEntity(name = "label2")
        val labelId1 = labelDao.insertLabel(label1)
        val labelId2 = labelDao.insertLabel(label2)

        noteDao.addLabelsToNote(noteId = noteId, listOf(labelId1, labelId2))

        noteDao.deleteNote(FAKE_NOTE.copy(id = noteId))
        noteDao.insertNote(FAKE_NOTE.copy(id = noteId))

        val label1Notes = noteDao.getNotesByLabel(labelId1)
        val label2Notes = noteDao.getNotesByLabel(labelId2)

        for (retrievedNotesFlow in listOf(label1Notes, label2Notes)) {
            val retrievedNotes = retrievedNotesFlow.first()

            assertEquals("The items in cross ref table did not deleted", retrievedNotes.size, 0)
        }

    }

    @Test
    fun `get note with id works correctly`() = runTest {
        val mainNoteId = noteDao.insertNote(FAKE_NOTE)
        noteDao.insertNote(FAKE_NOTE.copy(title = "Note 1"))
        noteDao.insertNote(FAKE_NOTE.copy(title = "Note 2"))
        val retrievedNote = noteDao.getNoteById(mainNoteId)

        assertEquals("Retrieved Note differ from the main one", FAKE_NOTE.title, retrievedNote?.note?.title)
    }

    @Test
    fun `get notes in a folder works correctly`() = runTest {
        val folderId = folderDao.insertNewFolder(FolderEntity(name = "folder"))
        noteDao.insertNote(FAKE_NOTE.copy(folderId = folderId, title = "Note 1"))
        noteDao.insertNote(FAKE_NOTE.copy(folderId = folderId, title = "Note 2"))

        val notes = noteDao.getNotesInFolder(folderId).first()

        assertEquals("There is no notes for folder", 2, notes.size)
        for (title in listOf("Note 1", "Note 2")) {
            assertTrue(
                "Note with title $title not found in folder",
                notes.any { title == it.note.title })
        }
    }

    @Test
    fun `search notes using FTS returns only matching results`() = runTest {
        val targetNote = FAKE_NOTE.copy(
            title = "Grocery List",
            content = "Remember to buy milk and fresh apples"
        )

        val decoyNote = FAKE_NOTE.copy(
            title = "Meeting Notes",
            content = "Discuss the new architecture"
        )

        noteDao.insertNote(targetNote)
        noteDao.insertNote(decoyNote)

        val searchResults = noteDao.searchNotes("apples").first()

        assertEquals("Only one note should match the search query", 1, searchResults.size)
        assertEquals("The matching note should be the grocery list", targetNote.title, searchResults.first().note.title)
    }

    @Test
    fun `update note with labels updates details and cross references`() = runTest {
        val label1 = LabelEntity(name = "label1")
        val label2 = LabelEntity(name = "label2")
        val label3 = LabelEntity(name = "label3")
        val labelId1 = labelDao.insertLabel(label1)
        val labelId2 = labelDao.insertLabel(label2)
        val labelId3 = labelDao.insertLabel(label3)

        val noteId = noteDao.insertNoteWithLabels(FAKE_NOTE, listOf(labelId1, labelId2))

        val updatedNote = FAKE_NOTE.copy(id = noteId, title = "Updated Title", content = "Updated Content")
        noteDao.updateNoteWithLabels(updatedNote, listOf(labelId2, labelId3))

        val retrievedNote = noteDao.getNoteById(noteId)
        assertNotNull(retrievedNote)
        assertEquals("Updated Title", retrievedNote?.note?.title)
        assertEquals("Updated Content", retrievedNote?.note?.content)

        val label1Notes = noteDao.getNotesByLabel(labelId1).first()
        val label2Notes = noteDao.getNotesByLabel(labelId2).first()
        val label3Notes = noteDao.getNotesByLabel(labelId3).first()

        assertFalse("Note should be removed from label1", label1Notes.any { it.note.id == noteId })
        assertTrue("Note should be associated with label2", label2Notes.any { it.note.id == noteId })
        assertTrue("Note should be associated with label3", label3Notes.any { it.note.id == noteId })
    }
}