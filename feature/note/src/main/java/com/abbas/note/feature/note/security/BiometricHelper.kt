package com.abbas.note.feature.note.security

import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal

/**
 * Thin wrapper over the platform [BiometricPrompt] (available since API 28; this module's minSdk
 * is 29, so no support library is needed).
 *
 * Biometrics here are only a convenience shortcut for the passcode — the passcode remains the
 * source of truth and is always offered as a fallback, so a device with no enrolled biometrics
 * simply never sees this prompt.
 */
object BiometricHelper {

    /** True when the device has biometric hardware with at least one enrolled biometric. */
    fun isAvailable(context: Context): Boolean {
        val manager = context.getSystemService(BiometricManager::class.java) ?: return false
        val status = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
        } else {
            @Suppress("DEPRECATION")
            manager.canAuthenticate()
        }
        return status == BiometricManager.BIOMETRIC_SUCCESS
    }

    /**
     * Shows the system biometric sheet.
     *
     * @param onSuccess invoked on the main thread once the biometric is accepted.
     * @param onFailure invoked when the user cancels or authentication permanently fails; the
     * caller should simply leave the passcode keypad on screen.
     * @return a [CancellationSignal] the caller must cancel if it goes away before the user answers.
     */
    fun authenticate(
        context: Context,
        title: String,
        subtitle: String,
        negativeButtonText: String,
        onSuccess: () -> Unit,
        onFailure: () -> Unit,
    ): CancellationSignal {
        val executor = context.mainExecutor
        val cancellationSignal = CancellationSignal()

        val prompt = BiometricPrompt.Builder(context)
            .setTitle(title)
            .setSubtitle(subtitle)
            // A negative button is mandatory unless device credentials are allowed; it doubles as
            // the "use my passcode instead" escape hatch.
            .setNegativeButton(negativeButtonText, executor) { _, _ -> onFailure() }
            .build()

        prompt.authenticate(
            cancellationSignal,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onFailure()
                }
            },
        )
        return cancellationSignal
    }
}
