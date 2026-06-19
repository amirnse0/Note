package com.abbas.note.core.common.exception

sealed class NoteException(message: String, cause: Throwable? = null) : Exception(message, cause)

sealed class ValidationException(message: String) : NoteException(message) {

    class EmptyContentTitleException : ValidationException("The note title cannot be empty.")
    class EmptyFolderNameException : ValidationException("The folder name cannot be empty.")
    class InvalidFolderNestingException :
        ValidationException("A folder cannot be moved inside of itself.")

    class DuplicateLabelException(name: String) :
        ValidationException("A label with the name '$name' already exists.")

    class ItemNotFoundException(name: String, id: Int) : ValidationException("A $name with id $id not found.")

}

sealed class StorageException(message: String, cause: Throwable? = null) :
    NoteException(message, cause) {

    class ItemNotFoundException(itemType: String) :
        StorageException("The requested $itemType was not found.")

    class DatabaseWriteException(cause: Throwable? = null) :
        StorageException("Failed to write to the local database.", cause)
}