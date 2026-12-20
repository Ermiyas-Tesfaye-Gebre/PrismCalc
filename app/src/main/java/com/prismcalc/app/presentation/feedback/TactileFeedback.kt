package com.prismcalc.app.presentation.feedback

import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

enum class KeyFeedbackType {
    KEY_TAP,
    OPERATOR,
    EQUALS,
    CLEAR,
    TOGGLE,
    LONG_PRESS
}

class TactileFeedback(private val view: View) {

    fun perform(type: KeyFeedbackType, hapticsEnabled: Boolean, soundEnabled: Boolean) {
        if (hapticsEnabled) {
            val constant = when (type) {
                KeyFeedbackType.EQUALS,
                KeyFeedbackType.CLEAR,
                KeyFeedbackType.LONG_PRESS -> HapticFeedbackConstants.LONG_PRESS
                KeyFeedbackType.TOGGLE -> HapticFeedbackConstants.CLOCK_TICK
                KeyFeedbackType.OPERATOR,
                KeyFeedbackType.KEY_TAP -> HapticFeedbackConstants.KEYBOARD_TAP
            }
            view.performHapticFeedback(constant)
        }
        if (soundEnabled) {
            view.playSoundEffect(SoundEffectConstants.CLICK)
        }
    }
}

@Composable
fun rememberTactileFeedback(): TactileFeedback {
    val view = LocalView.current
    return remember(view) { TactileFeedback(view) }
}
