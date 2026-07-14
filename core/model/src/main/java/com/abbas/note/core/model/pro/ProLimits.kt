package com.abbas.note.core.model.pro

/**
 * Attachment limits for free (non-Pro) users. Pro users are unlimited.
 *
 * A single photo and a single voice memo per note are free; adding more requires the Pro
 * subscription.
 */
object ProLimits {
    const val FREE_PHOTOS = 1
    const val FREE_VOICES = 1

    fun canAddPhoto(isPro: Boolean, currentPhotoCount: Int): Boolean =
        isPro || currentPhotoCount < FREE_PHOTOS

    fun canAddVoice(isPro: Boolean, currentVoiceCount: Int): Boolean =
        isPro || currentVoiceCount < FREE_VOICES
}
