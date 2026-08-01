package com.abbas.note.feature.note.security

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.abbas.note.core.model.security.PasscodeHasher
import com.abbas.note.core.model.settings.UserSettings
import com.abbas.note.feature.note.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class SetupStep { VerifyCurrent, EnterNew, ConfirmNew }

/**
 * Guided flow for creating or changing the passcode.
 *
 * When [requireCurrent] is true the user must prove they know the existing passcode first, so
 * someone who finds an unlocked phone cannot silently swap the PIN.
 *
 * @param onPasscodeSet receives the plain new passcode; the caller is responsible for handing it
 * to the repository, which hashes it. It is never persisted or logged here.
 */
@Composable
fun PasscodeSetupDialog(
    requireCurrent: Boolean,
    currentHash: String,
    currentSalt: String,
    onPasscodeSet: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()

    var step by remember {
        mutableStateOf(if (requireCurrent) SetupStep.VerifyCurrent else SetupStep.EnterNew)
    }
    var entry by remember { mutableStateOf("") }
    var firstEntry by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var errorNonce by remember { mutableIntStateOf(0) }

    val wrongPasscodeText = stringResource(R.string.lock_wrong_passcode)
    val mismatchText = stringResource(R.string.passcode_mismatch)

    val fail: (String) -> Unit = { message ->
        entry = ""
        errorMessage = message
        errorNonce += 1
    }

    val confirm: () -> Unit = confirm@{
        if (checking) return@confirm
        when (step) {
            SetupStep.VerifyCurrent -> {
                val candidate = entry
                checking = true
                scope.launch {
                    val ok = withContext(Dispatchers.Default) {
                        PasscodeHasher.verify(candidate, currentHash, currentSalt)
                    }
                    checking = false
                    if (ok) {
                        entry = ""
                        errorMessage = null
                        step = SetupStep.EnterNew
                    } else {
                        fail(wrongPasscodeText)
                    }
                }
            }

            SetupStep.EnterNew -> {
                firstEntry = entry
                entry = ""
                errorMessage = null
                step = SetupStep.ConfirmNew
            }

            SetupStep.ConfirmNew -> {
                if (entry == firstEntry) {
                    onPasscodeSet(entry)
                } else {
                    // Start over from the first entry — confirming against a typo is worse than retyping.
                    firstEntry = ""
                    step = SetupStep.EnterNew
                    fail(mismatchText)
                }
            }
        }
    }

    PasscodeDialogShell(onDismiss = onDismiss) {
        PasscodeEntry(
            title = when (step) {
                SetupStep.VerifyCurrent -> stringResource(R.string.passcode_enter_current)
                SetupStep.EnterNew -> stringResource(R.string.passcode_enter_new)
                SetupStep.ConfirmNew -> stringResource(R.string.passcode_confirm_new)
            },
            subtitle = when (step) {
                SetupStep.VerifyCurrent -> null
                else -> stringResource(
                    R.string.passcode_length_hint,
                    UserSettings.MIN_PASSCODE_LENGTH,
                    UserSettings.MAX_PASSCODE_LENGTH,
                )
            },
            entry = entry,
            onEntryChange = {
                entry = it
                errorMessage = null
            },
            confirmLabel = when (step) {
                SetupStep.ConfirmNew -> stringResource(R.string.passcode_save)
                else -> stringResource(R.string.passcode_continue)
            },
            onConfirm = confirm,
            enabled = !checking,
            errorMessage = errorMessage,
            errorNonce = errorNonce,
        )
    }
}

/**
 * Asks for the existing passcode and nothing else. Used to guard destructive actions such as
 * turning the app lock off.
 */
@Composable
fun PasscodeConfirmDialog(
    title: String,
    currentHash: String,
    currentSalt: String,
    onVerified: () -> Unit,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()

    var entry by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var errorNonce by remember { mutableIntStateOf(0) }

    val wrongPasscodeText = stringResource(R.string.lock_wrong_passcode)

    PasscodeDialogShell(onDismiss = onDismiss) {
        PasscodeEntry(
            title = title,
            entry = entry,
            onEntryChange = {
                entry = it
                errorMessage = null
            },
            confirmLabel = stringResource(R.string.passcode_continue),
            onConfirm = onConfirm@{
                if (checking) return@onConfirm
                val candidate = entry
                checking = true
                scope.launch {
                    val ok = withContext(Dispatchers.Default) {
                        PasscodeHasher.verify(candidate, currentHash, currentSalt)
                    }
                    checking = false
                    if (ok) {
                        onVerified()
                    } else {
                        entry = ""
                        errorMessage = wrongPasscodeText
                        errorNonce += 1
                    }
                }
            },
            enabled = !checking,
            errorMessage = errorMessage,
            errorNonce = errorNonce,
        )
    }
}

/** Shared dialog chrome: scrollable so the keypad still fits on short screens, plus a Cancel action. */
@Composable
private fun PasscodeDialogShell(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                content()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.passcode_cancel))
                    }
                }
            }
        }
    }
}
