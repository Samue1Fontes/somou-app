package com.somou.app.ui.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * Satisfying, unmistakable tactile feedback for real Android hardware.
 *
 * Prioritizes crisp [VibrationEffect.createOneShot] pulses when the device has a vibrator so OEM
 * skins that soften [HapticFeedbackConstants.KEYBOARD_TAP] still feel solid and responsive.
 */
object SomouHaptics {

    fun keyPress(view: View, enabled: Boolean) {
        if (!enabled) return
        val vibrated = vibrateOneShot(view.context, durationMs = 26L, amplitude = 200)
        if (!vibrated) {
            view.performHapticFeedback(
                HapticFeedbackConstants.VIRTUAL_KEY,
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
            )
        }
    }

    fun confirm(view: View, enabled: Boolean) {
        if (!enabled) return
        val vibrated = vibrateDoublePulse(view.context)
        if (!vibrated) {
            val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.CONFIRM
            } else {
                HapticFeedbackConstants.LONG_PRESS
            }
            view.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
        }
    }

    fun errorNudge(view: View, enabled: Boolean) {
        if (!enabled) return
        val vibrated = vibrateOneShot(view.context, durationMs = 45L, amplitude = 170)
        if (!vibrated && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view.performHapticFeedback(
                HapticFeedbackConstants.REJECT,
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
            )
        }
    }

    fun dragPickup(view: View, enabled: Boolean) {
        if (!enabled) return
        val vibrated = vibrateOneShot(view.context, durationMs = 48L, amplitude = 255)
        if (!vibrated) {
            view.performHapticFeedback(
                HapticFeedbackConstants.LONG_PRESS,
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun getVibrator(context: Context): Vibrator? {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        return vibrator?.takeIf { it.hasVibrator() }
    }

    @Suppress("DEPRECATION")
    private fun vibrateOneShot(context: Context, durationMs: Long, amplitude: Int): Boolean {
        val vibrator = getVibrator(context) ?: return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255))
                )
            } else {
                vibrator.vibrate(durationMs)
            }
            true
        }.getOrDefault(false)
    }

    @Suppress("DEPRECATION")
    private fun vibrateDoublePulse(context: Context): Boolean {
        val vibrator = getVibrator(context) ?: return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0L, 28L, 38L, 42L)
                val amplitudes = intArrayOf(0, 210, 0, 255)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                vibrator.vibrate(longArrayOf(0L, 28L, 38L, 42L), -1)
            }
            true
        }.getOrDefault(false)
    }
}
