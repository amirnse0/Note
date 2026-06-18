package com.abbas.note.core.database

import com.abbas.note.core.database.model.ROOT_FOLDER_ID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FolderDaoTest : DatabaseTest() {
    @Test
    fun `add new folder works correctly`() = runTest {
        folderDao.insertNewFolder(FAKE_FOLDER.copy(name = "Folder 1"))
        folderDao.insertNewFolder(FAKE_FOLDER.copy(name = "Folder 2"))

        val folders = folderDao.getChildFolders(ROOT_FOLDER_ID).first()
        assertEquals(2, folders.size)
    }

    @Test
    fun `update folder works correctly`() = runTest {
        val folder1 = FAKE_FOLDER.copy(name = "Folder 1")
        val folder2 = FAKE_FOLDER.copy(name = "Folder 2")
        val folderId1 = folderDao.insertNewFolder(folder1)
        folderDao.insertNewFolder(folder2)

        folderDao.updateFolder(folder1.copy(id = folderId1, name = "Updated"))

        val folders = folderDao.getChildFolders(ROOT_FOLDER_ID).first()
        assertEquals(2, folders.size)
        assertTrue(folders.any { it.name == folder2.name })
        assertFalse(folders.any { it.name == folder1.name })
    }

    @Test
    fun `delete folder delete the main folder`() = runTest {
        val folder1 = FAKE_FOLDER.copy(name = "Folder 1")
        val folder2 = FAKE_FOLDER.copy(name = "Folder 2")
        val folderId1 = folderDao.insertNewFolder(folder1)
        folderDao.insertNewFolder(folder2)

        folderDao.deleteFolder(folder1.copy(id = folderId1))

        val folders = folderDao.getChildFolders(ROOT_FOLDER_ID).first()
        assertEquals(1, folders.size)
        assertTrue(folders.any { it.name == folder2.name })
        assertFalse(folders.any { it.name == folder1.name })
    }

    @Test
    fun `find folder by id works correctly`() = runTest {
        val folder1 = FAKE_FOLDER.copy(name = "Folder 1")
        val folder2 = FAKE_FOLDER.copy(name = "Folder 2")
        val folderId1 = folderDao.insertNewFolder(folder1)
        folderDao.insertNewFolder(folder2)

        val targetFolder = folderDao.getFolderById(folderId1)
        assertEquals(folder1.name, targetFolder?.name)
    }

    @Test
    fun `find child of folder in folder by folder structure`() = runTest {
        val rootFolder = FAKE_FOLDER.copy(name = "Root")
        val rootId = folderDao.insertNewFolder(rootFolder)

        val folder1 = FAKE_FOLDER.copy(name = "Folder 1", parentFolderId = rootId)
        val folder2 = FAKE_FOLDER.copy(name = "Folder 2", parentFolderId = rootId)
        folderDao.insertNewFolder(folder1)
        folderDao.insertNewFolder(folder2)

        val folders = folderDao.getChildFolders(rootId).first()
        assertEquals(2, folders.size)
        assertTrue(folders.any { it.name == folder1.name })
        assertTrue(folders.any { it.name == folder2.name })
    }

    @Test
    fun `delete folder deletes all of its adjacent children recursively`() = runTest {
        val parentId = folderDao.insertNewFolder(FAKE_FOLDER.copy(name = "Parent Folder"))

        val childId1 = folderDao.insertNewFolder(FAKE_FOLDER.copy(name = "Child 1", parentFolderId = parentId))
        val childId2 = folderDao.insertNewFolder(FAKE_FOLDER.copy(name = "Child 2", parentFolderId = parentId))

        val grandChildId = folderDao.insertNewFolder(FAKE_FOLDER.copy(name = "Grandchild", parentFolderId = childId1))

        folderDao.deleteFolder(FAKE_FOLDER.copy(id = parentId))

        assertNull("Child 1 should be deleted", folderDao.getFolderById(childId1))
        assertNull("Child 2 should be deleted", folderDao.getFolderById(childId2))
        assertNull("Grandchild should be recursively deleted", folderDao.getFolderById(grandChildId))
    }

    @Test
    fun `delete folder makes all adjacent notes fall back to root folder`() = runTest {
        val targetFolderId = folderDao.insertNewFolder(FAKE_FOLDER.copy(name = "Target Folder"))

        val noteId = noteDao.insertNote(FAKE_NOTE.copy(folderId = targetFolderId))

        folderDao.deleteFolder(FAKE_FOLDER.copy(id = targetFolderId))

        val updatedNote = noteDao.getNoteById(noteId)
        assertNotNull("The note should not be deleted, just moved", updatedNote)

        assertEquals("The note's folderId should be reassigned to Root (-1)", -1L, updatedNote?.folderId)
    }
}