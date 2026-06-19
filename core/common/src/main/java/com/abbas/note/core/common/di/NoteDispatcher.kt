package com.abbas.note.core.common.di

import javax.inject.Qualifier
import kotlin.annotation.AnnotationRetention.RUNTIME

@Qualifier
@Retention(RUNTIME)
annotation class Dispatcher(val noteDispatcher: NoteDispatcher)

enum class NoteDispatcher {
    Default,
    IO,
}