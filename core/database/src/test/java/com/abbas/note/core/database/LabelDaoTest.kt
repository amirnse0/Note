package com.abbas.note.core.database

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class LabelDaoTest: DatabaseTest() {

    @Test
    fun `add label works correctly`() = runTest {
        labelDao.insertLabel(FAKE_LABEL)
        val labels = labelDao.getAllLabels().first()

        assertEquals("There is no label in the db", 1, labels.size)
        assertTrue("Added label not found", labels.any{ it.name == FAKE_LABEL.name})
    }

    @Test
    fun `delete label works correctly`() = runTest {
        val label1 = FAKE_LABEL.copy(name = "Label 1")
        val label2 = FAKE_LABEL.copy(name = "Label 2")
        val labelId1 = labelDao.insertLabel(label1)
        labelDao.insertLabel(label2)
        labelDao.deleteLabel(FAKE_LABEL.copy(id = labelId1))

        val labels = labelDao.getAllLabels().first()
        assertEquals(1, labels.size)
        assertTrue("Added label not found", labels.any{ it.name == label2.name})
        assertFalse("Deleted label found", labels.any{ it.name == label1.name})
    }

    @Test
    fun `update label works correctly`() = runTest {
        val label1 = FAKE_LABEL.copy(name = "Label 1")
        val label2 = FAKE_LABEL.copy(name = "Label 2")
        val labelId1 = labelDao.insertLabel(label1)
        labelDao.insertLabel(label2)
        labelDao.updateLabel(FAKE_LABEL.copy(id = labelId1, name = "Updated"))

        val labels = labelDao.getAllLabels().first()
        assertEquals(2, labels.size)
        assertFalse("Label does not updated", labels.any{ it.name == label1.name})
    }

    @Test
    fun `get label by id works correctly`() = runTest {
        val label1 = FAKE_LABEL.copy(name = "Label 1")
        val label2 = FAKE_LABEL.copy(name = "Label 2")
        val labelId1 = labelDao.insertLabel(label1)
        labelDao.insertLabel(label2)

        val targetLabel = labelDao.getLabelById(labelId1)

        assertEquals(label1.name, targetLabel?.name)
    }

    @Test
    fun `get all of the labels for a note works correctly`() = runTest {
        val label1 = FAKE_LABEL.copy(name = "Label 1")
        val label2 = FAKE_LABEL.copy(name = "Label 2")
        val labelId1 = labelDao.insertLabel(label1)
        val labelId2 = labelDao.insertLabel(label2)

        val noteId = noteDao.insertNoteWithLabels(FAKE_NOTE, listOf(labelId1, labelId2))

        val labels = labelDao.getLabelsByNoteId(noteId).first()

        assertEquals(2, labels.size)
        for (label in listOf(label1, label2)) {
            assertTrue(labels.any{ it.name == label.name })
        }
    }

    @Test
    fun `delete the labels cause deletion related record in cross ref`() = runTest {
        val label1 = FAKE_LABEL.copy(name = "Label 1")
        val label2 = FAKE_LABEL.copy(name = "Label 2")
        val labelId1 = labelDao.insertLabel(label1)
        val labelId2 = labelDao.insertLabel(label2)

        val noteId = noteDao.insertNoteWithLabels(FAKE_NOTE, listOf(labelId1, labelId2))

        labelDao.deleteLabel(label1.copy(id = labelId1))
        labelDao.insertLabel(label1)

        val labels = labelDao.getLabelsByNoteId(noteId).first()

        assertEquals(1, labels.size)

        assertFalse(labels.any{ it.name == label1.name })
        assertTrue(labels.any{ it.name == label2.name })
    }

    @Test
    fun `search labels using FTS prefix returns all matching labels`() = runTest {
        labelDao.insertLabel(FAKE_LABEL.copy(name = "Workout"))
        labelDao.insertLabel(FAKE_LABEL.copy(name = "Work"))
        labelDao.insertLabel(FAKE_LABEL.copy(name = "Personal"))
        labelDao.insertLabel(FAKE_LABEL.copy(name = "Urgent"))

        val userQuery = "Work"
        val ftsQuery = "$userQuery*"

        val searchResults = labelDao.searchLabels(ftsQuery).first()

        assertEquals("Exactly two labels should match the prefix 'Work'", 2, searchResults.size)

        assertTrue("Should contain 'Work'", searchResults.any { it.name == "Work" })
        assertTrue("Should contain 'Workout'", searchResults.any { it.name == "Workout" })

        assertFalse("Should NOT contain 'Personal'", searchResults.any { it.name == "Personal" })
    }
}