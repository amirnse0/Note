package com.abbas.note.feature.note.security

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.abbas.note.core.model.settings.UserSettings
import com.abbas.note.feature.note.R
import kotlin.math.roundToInt

/**
 * Shared passcode UI: heading, the filled/empty dot indicator, a numeric keypad and a confirm
 * button. Used by both the lock screen and the set/change-passcode flow so the two always behave
 * identically.
 *
 * State is fully hoisted — the caller owns [entry] and decides what "confirm" means.
 *
 * @param errorNonce bump this to a new value to flash [errorMessage] and shake the dots. Using a
 * counter rather than the message itself means two identical consecutive errors still animate.
 */
@Composable
fun PasscodeEntry(
    title: String,
    entry: String,
    onEntryChange: (String) -> Unit,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    errorMessage: String? = null,
    errorNonce: Int = 0,
    enabled: Boolean = true,
    onBiometricClick: (() -> Unit)? = null,
) {
    val haptics = LocalHapticFeedback.current
    val shake = remember { Animatable(0f) }

    LaunchedEffect(errorNonce) {
        if (errorNonce == 0) return@LaunchedEffect
        shake.snapTo(0f)
        repeat(3) {
            shake.animateTo(10f, tween(durationMillis = 45))
            shake.animateTo(-10f, tween(durationMillis = 45))
        }
        shake.animateTo(0f, tween(durationMillis = 45))
    }

    val append: (Char) -> Unit = { digit ->
        if (enabled && entry.length < UserSettings.MAX_PASSCODE_LENGTH) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onEntryChange(entry + digit)
        }
    }
    val backspace: () -> Unit = {
        if (enabled && entry.isNotEmpty()) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onEntryChange(entry.dropLast(1))
        }
    }

    Column(
        modifier = modifier.widthIn(max = 340.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        if (subtitle != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(28.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.offset { IntOffset(shake.value.roundToInt(), 0) },
        ) {
            repeat(UserSettings.MAX_PASSCODE_LENGTH) { index ->
                PasscodeDot(
                    filled = index < entry.length,
                    isError = errorMessage != null,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Reserve the error line's height at all times so the keypad never jumps when it appears.
        Box(
            modifier = Modifier
                .height(20.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        listOf("123", "456", "789").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { digit ->
                    KeypadKey(enabled = enabled, onClick = { append(digit) }) {
                        Text(digit.toString(), style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(KEY_SIZE), contentAlignment = Alignment.Center) {
                if (onBiometricClick != null) {
                    IconButton(onClick = onBiometricClick, enabled = enabled) {
                        Icon(
                            imageVector = Icons.Filled.Fingerprint,
                            contentDescription = stringResource(R.string.lock_use_biometric),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            KeypadKey(enabled = enabled, onClick = { append('0') }) {
                Text("0", style = MaterialTheme.typography.headlineSmall)
            }
            Box(modifier = Modifier.size(KEY_SIZE), contentAlignment = Alignment.Center) {
                IconButton(onClick = backspace, enabled = enabled && entry.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = stringResource(R.string.lock_delete_digit),
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onConfirm,
            enabled = enabled && entry.length >= UserSettings.MIN_PASSCODE_LENGTH,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        ) {
            Text(confirmLabel)
        }
    }
}

private val KEY_SIZE = 72.dp

@Composable
private fun PasscodeDot(filled: Boolean, isError: Boolean) {
    val color = when {
        isError -> MaterialTheme.colorScheme.error
        filled -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    Box(
        modifier = Modifier
            .size(14.dp)
            .clip(CircleShape)
            .then(
                if (filled) {
                    Modifier.background(color)
                } else {
                    Modifier.border(width = 1.5.dp, color = color, shape = CircleShape)
                },
            ),
    )
}

@Composable
private fun KeypadKey(
    enabled: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(KEY_SIZE)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
