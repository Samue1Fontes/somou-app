package com.somou.app.ui.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * Reliable, crisp tactile feedback for real Android devices.
 *
 * Uses both [View.performHapticFeedback] (respects system touch feedback cleanly) and a short
 * [VibrationEffect] fallback for OEM skins where Compose's `TextHandleMove` is silenced.
 */
object SomouHaptics {

    fun keyPress(view: View, enabled: Boolean) {
        if (!enabled) return
        val performed = view.performHapticFeedback(
            HapticFeedbackConstants.KEYBOARD_TAP,
            HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
        )
        if (!performed) {
            vibrate(view.context, durationMs = 14L, amplitude = 90)
        } else {
            // Subtle crisp pulse for devices that route KEYBOARD_TAP silently
            vibrate(view.context, durationMs = 12L, amplitude = 70)
        }
    }

    fun confirm(view: View, enabled: Boolean) {
        if (!enabled) return
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }
        view.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
        vibrate(view.context, durationMs = 24L, amplitude = 150)
    }

    fun dragPickup(view: View, enabled: Boolean) {
        if (!enabled) return
        view.performHapticFeedback(
            HapticFeedbackConstants.LONG_PRESS,
            HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
        )
        vibrate(view.context, durationMs = 28L, amplitude = 170)
    }

    @Suppress("DEPRECATION")
    private fun vibrate(context: Context, durationMs: Long, amplitude: Int) {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator == null || !vibrator.hasVibrator()) return

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255))
                )
            } else {
                vibrator.vibrate(durationMs)
            }
        }
    }
}
