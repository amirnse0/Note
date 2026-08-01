package com.abbas.note.feature.note.security

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abbas.note.core.model.security.PasscodeHasher
import com.abbas.note.feature.note.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Failed attempts allowed before the keypad is temporarily disabled. */
private const val MAX_ATTEMPTS = 5

/** How long the keypad stays disabled after [MAX_ATTEMPTS] failures. */
private const val COOLDOWN_SECONDS = 30

/**
 * Full-screen passcode gate shown instead of the app content while the app is locked.
 *
 * Verification happens against the stored PBKDF2 hash only; the passcode is never read back from
 * storage. Repeated failures trigger a cooldown so the small PIN keyspace cannot be walked by hand.
 *
 * The system back button is swallowed: backing out of a lock screen into the notes would defeat it.
 */
@Composable
fun LockScreen(
    passcodeHash: String,
    passcodeSalt: String,
    biometricEnabled: Boolean,
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var entry by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var cooldownEndsAt by remember { mutableLongStateOf(0L) }
    var secondsLeft by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var errorNonce by remember { mutableIntStateOf(0) }

    val wrongPasscodeText = stringResource(R.string.lock_wrong_passcode)
    val biometricAvailable = remember(biometricEnabled) {
        biometricEnabled && BiometricHelper.isAvailable(context)
    }

    // Do not let back dismiss the lock; leaving the app entirely is still possible via Home.
    BackHandler(enabled = true) { }

    // Drive the visible countdown while the keypad is in cooldown.
    LaunchedEffect(cooldownEndsAt) {
        while (true) {
            val remaining = cooldownEndsAt - System.currentTimeMillis()
            if (remaining <= 0) {
                secondsLeft = 0
                break
            }
            secondsLeft = ((remaining + 999) / 1000).toInt()
            delay(250)
        }
    }

    val cooldownActive = secondsLeft > 0

    val submit: () -> Unit = submit@{
        if (checking || cooldownActive) return@submit
        val candidate = entry
        checking = true
        scope.launch {
            val ok = withContext(Dispatchers.Default) {
                PasscodeHasher.verify(candidate, passcodeHash, passcodeSalt)
            }
            checking = false
            if (ok) {
                onUnlocked()
            } else {
                entry = ""
                failedAttempts += 1
                errorMessage = wrongPasscodeText
                errorNonce += 1
                if (failedAttempts >= MAX_ATTEMPTS) {
                    failedAttempts = 0
                    cooldownEndsAt = System.currentTimeMillis() + COOLDOWN_SECONDS * 1000L
                }
            }
        }
    }

    val biometricTitle = stringResource(R.string.lock_biometric_title)
    val biometricSubtitle = stringResource(R.string.lock_biometric_subtitle)
    val biometricNegative = stringResource(R.string.lock_use_passcode)

    val promptBiometric: () -> Unit = {
        BiometricHelper.authenticate(
            context = context,
            title = biometricTitle,
            subtitle = biometricSubtitle,
            negativeButtonText = biometricNegative,
            onSuccess = onUnlocked,
            onFailure = { /* Fall back to the keypad, which is already on screen. */ },
        )
    }

    // Offer biometrics straight away so the common case needs no taps at all.
    DisposableEffect(biometricAvailable) {
        val signal = if (biometricAvailable) {
            BiometricHelper.authenticate(
                context = context,
                title = biometricTitle,
                subtitle = biometricSubtitle,
                negativeButtonText = biometricNegative,
                onSuccess = onUnlocked,
                onFailure = { },
            )
        } else {
            null
        }
        onDispose { signal?.cancel() }
    }

    Surface(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp),
                )
                Spacer(Modifier.height(20.dp))
                PasscodeEntry(
                    title = stringResource(R.string.lock_title),
                    subtitle = stringResource(R.string.lock_subtitle),
                    entry = entry,
                    onEntryChange = {
                        entry = it
                        errorMessage = null
                    },
                    confirmLabel = stringResource(R.string.lock_unlock),
                    onConfirm = submit,
                    enabled = !checking && !cooldownActive,
                    errorMessage = if (cooldownActive) {
                        stringResource(R.string.lock_too_many_attempts, secondsLeft)
                    } else {
                        errorMessage
                    },
                    errorNonce = errorNonce,
                    onBiometricClick = if (biometricAvailable) promptBiometric else null,
                )
            }
        }
    }
}
