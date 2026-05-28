package com.izhar.keyboard

import android.content.Intent
import android.provider.Settings
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod

/**
 * KeyboardModule
 *
 * React Native Native Module that bridges JavaScript calls to the native
 * IzharKeyboardService. Exposed to JS as "IzharKeyboard".
 *
 * Usage from JS / TypeScript:
 *   import { NativeModules } from 'react-native';
 *   const { IzharKeyboard } = NativeModules;
 *   await IzharKeyboard.sendSticker('/path/to/sticker.png');
 */
class KeyboardModule(
    private val reactContext: ReactApplicationContext
) : ReactContextBaseJavaModule(reactContext) {

    /** The name used by NativeModules on the JS side. */
    override fun getName(): String = "IzharKeyboard"

    // ─── Text input ───────────────────────────────────────────────────────────

    /**
     * Commits a text string to the currently focused input field.
     * Delegates to IzharKeyboardService.instance; if the keyboard is not
     * active as an IME, this is a no-op (no crash).
     *
     * @param text  The text to insert at the current cursor position.
     */
    @ReactMethod
    fun commitText(text: String) {
        IzharKeyboardService.instance?.commitText(text)
    }

    /**
     * Deletes the character immediately before the cursor.
     * Equivalent to pressing the ⌫ key once.
     */
    @ReactMethod
    fun deleteBackward() {
        IzharKeyboardService.instance?.deleteBackward()
    }

    // ─── Sticker sending ──────────────────────────────────────────────────────

    /**
     * Sends a sticker image to the current input connection via commitContent().
     *
     * The file must already exist on disk at [filePath]. Supported formats:
     * PNG, JPEG, GIF, WebP. The receiving app (e.g. WhatsApp) must support
     * the COMMIT_CONTENT action; if it does not, the promise is rejected.
     *
     * @param filePath  Absolute path to the sticker image file.
     * @param promise   Resolved with null on success; rejected with an error
     *                  message if the service is unavailable or the send fails.
     */
    @ReactMethod
    fun sendSticker(filePath: String, promise: Promise) {
        val service = IzharKeyboardService.instance
        if (service == null) {
            promise.reject(
                "SERVICE_UNAVAILABLE",
                "IzharKeyboardService is not currently active. " +
                "Make sure the Izhar keyboard is selected as the active IME."
            )
            return
        }

        try {
            val success = service.sendSticker(filePath)
            if (success) {
                promise.resolve(null)
            } else {
                promise.reject(
                    "SEND_FAILED",
                    "commitContent() returned false. The target app may not " +
                    "support rich content from keyboards, or the file was not found."
                )
            }
        } catch (e: Exception) {
            promise.reject("SEND_ERROR", e.message ?: "Unknown error while sending sticker", e)
        }
    }

    // ─── Keyboard status ──────────────────────────────────────────────────────

    /**
     * Resolves true if IzharKeyboardService is currently the active IME
     * (i.e. its instance is non-null), false otherwise.
     *
     * Use this from the onboarding flow to check whether the user has
     * already enabled and selected the Izhar keyboard.
     */
    @ReactMethod
    fun isKeyboardActive(promise: Promise) {
        promise.resolve(IzharKeyboardService.instance != null)
    }

    // ─── Settings navigation ──────────────────────────────────────────────────

    /**
     * Opens the Android Input Method Settings screen so the user can enable
     * the Izhar keyboard. Typically called from the app's onboarding screen.
     *
     * This launches ACTION_INPUT_METHOD_SETTINGS which shows the list of
     * installed keyboards and lets the user toggle them on/off.
     */
    @ReactMethod
    fun openKeyboardSettings() {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        reactContext.startActivity(intent)
    }
}
