package com.izhar.keyboard

import android.content.ClipDescription
import android.content.Context
import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.os.Vibrator
import android.os.VibratorManager
import android.util.TypedValue
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputContentInfo
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.FileProvider
import java.io.File

/**
 * IzharKeyboardService
 *
 * The core Android InputMethodService for the Izhar keyboard.
 * Renders a fully native QWERTY keyboard view with a sticker-tray bar at the top.
 * Sticker sending uses the standard commitContent() API, which is required by
 * apps like WhatsApp that accept rich media from IMEs.
 */
class IzharKeyboardService : InputMethodService() {

    companion object {
        /**
         * Singleton reference to the active service instance.
         * The React Native KeyboardModule uses this to call sendSticker() and
         * other methods from the JS layer. Cleared in onDestroy() to avoid leaks.
         */
        @Volatile
        var instance: IzharKeyboardService? = null
    }

    // ─── Keyboard layout rows ────────────────────────────────────────────────

    private val row1Keys = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
    private val row2Keys = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
    private val row3Keys = listOf("z", "x", "c", "v", "b", "n", "m")

    // Track caps-lock state
    private var isCapsLocked = false

    // ─── Lifecycle ────────────────────────────────────────────────────────────

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    /**
     * Called by the system when it needs the keyboard view.
     * Returns our fully custom IzharKeyboardView.
     */
    override fun onCreateInputView(): View {
        return IzharKeyboardView(this)
    }

    // ─── Text input helpers ───────────────────────────────────────────────────

    /** Commits a text string to the current input field. */
    fun commitText(text: String) {
        currentInputConnection?.commitText(text, 1)
    }

    /** Deletes the character immediately before the cursor. */
    fun deleteBackward() {
        currentInputConnection?.deleteSurroundingText(1, 0)
    }

    /**
     * Sends a sticker image to the current input connection via commitContent().
     *
     * This is the official Android API for IME-to-app rich content transfer.
     * The receiving app (e.g. WhatsApp) must support the COMMIT_CONTENT action
     * and declare the MIME types it accepts via EditorInfo.contentMimeTypes.
     *
     * @param filePath  Absolute path of the sticker image on disk.
     * @return          True if the sticker was accepted, false otherwise.
     */
    fun sendSticker(filePath: String): Boolean {
        val ic = currentInputConnection ?: return false
        val file = File(filePath)
        if (!file.exists()) return false

        // Determine MIME type from file extension
        val mimeType = when (file.extension.lowercase()) {
            "png"  -> "image/png"
            "gif"  -> "image/gif"
            "webp" -> "image/webp"
            "jpg", "jpeg" -> "image/jpeg"
            else   -> "image/*"
        }

        // Build a content URI via FileProvider (required; file:// URIs are blocked)
        val contentUri: Uri = FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            file
        )

        // Grant the target app permission to read the file
        grantUriPermission(
            currentInputEditorInfo?.packageName ?: return false,
            contentUri,
            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
        )

        val description = ClipDescription("sticker", arrayOf(mimeType))
        val inputContentInfo = InputContentInfo(contentUri, description)

        // commitContent() is the standard API for keyboard-to-app rich content.
        return ic.commitContent(inputContentInfo, 0, null)
    }

    // ─── Haptic feedback helper ────────────────────────────────────────────

    /** Provides a short vibration for haptic key feedback. */
    private fun vibrate() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(
                    android.os.VibrationEffect.createOneShot(
                        20, android.os.VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        android.os.VibrationEffect.createOneShot(
                            20, android.os.VibrationEffect.DEFAULT_AMPLITUDE
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(20)
                }
            }
        } catch (e: Exception) {
            // Vibration is non-critical; swallow any permission/availability errors.
        }
    }

    // ─── Keyboard View ────────────────────────────────────────────────────────

    /**
     * IzharKeyboardView
     *
     * A fully native Android View that renders:
     *   1. A horizontal sticker-tray bar at the top with 5 placeholder slots.
     *   2. Three QWERTY rows.
     *   3. A bottom action row (emoji, space, backspace, enter).
     *
     * All layout is done programmatically — no XML layout inflation — so this
     * file is entirely self-contained.
     */
    inner class IzharKeyboardView(context: Context) : LinearLayout(context) {

        // Colour palette
        private val colorBackground   = Color.parseColor("#F0F0F0")
        private val colorKeyBg        = Color.WHITE
        private val colorKeyPressed   = Color.parseColor("#D0D0D0")
        private val colorSpecialKeyBg = Color.parseColor("#B0B0B0")
        private val colorStickerSlot1 = Color.parseColor("#FF6B35")
        private val colorStickerSlot2 = Color.parseColor("#F7C59F")
        private val colorStickerSlot3 = Color.parseColor("#EFEFD0")
        private val colorStickerSlot4 = Color.parseColor("#004E89")
        private val colorStickerSlot5 = Color.parseColor("#1A936F")

        init {
            orientation = VERTICAL
            setBackgroundColor(colorBackground)
            setPadding(dp(4), dp(8), dp(4), dp(4))

            addView(buildStickerTray())
            addView(buildQwertyRow(row1Keys))
            addView(buildQwertyRow(row2Keys))
            addView(buildQwertyRow(row3Keys))
            addView(buildBottomRow())
        }

        // ── Sticker Tray ──────────────────────────────────────────────────────

        /**
         * Builds the scrollable sticker-tray bar.
         * Each coloured square is a placeholder that will later be replaced
         * with a real sticker thumbnail loaded from the sticker pack.
         */
        private fun buildStickerTray(): HorizontalScrollView {
            val scroll = HorizontalScrollView(context).apply {
                layoutParams = LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.WRAP_CONTENT
                )
                isHorizontalScrollBarEnabled = false
            }

            val row = LinearLayout(context).apply {
                orientation = HORIZONTAL
                setPadding(dp(4), dp(4), dp(4), dp(4))
            }

            val stickerColors = listOf(
                colorStickerSlot1, colorStickerSlot2, colorStickerSlot3,
                colorStickerSlot4, colorStickerSlot5
            )

            stickerColors.forEachIndexed { index, color ->
                val slot = View(context).apply {
                    layoutParams = LayoutParams(dp(60), dp(60)).also {
                        it.setMargins(dp(8), 0, dp(8), 0)
                    }
                    setBackgroundColor(color)
                    // Rounded corners via a drawable would go here in production;
                    // using flat colour as a placeholder.
                    contentDescription = "Sticker slot ${index + 1}"
                    setOnClickListener {
                        vibrate()
                        // In production: open the sticker pack browser or send
                        // the sticker at this index via sendSticker(filePath).
                    }
                }
                row.addView(slot)
            }

            scroll.addView(row)
            return scroll
        }

        // ── QWERTY Rows ───────────────────────────────────────────────────────

        /**
         * Builds a single QWERTY key row.
         * Keys are weighted equally within the row via layout_weight.
         */
        private fun buildQwertyRow(keys: List<String>): LinearLayout {
            return LinearLayout(context).apply {
                orientation = HORIZONTAL
                layoutParams = LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.WRAP_CONTENT
                ).also { it.setMargins(0, dp(3), 0, 0) }

                keys.forEach { key ->
                    addView(buildKeyView(key))
                }
            }
        }

        /**
         * Builds a single letter/character key TextView.
         * Applies a white rounded background, equal weight, and a press listener.
         */
        private fun buildKeyView(key: String): TextView {
            return TextView(context).apply {
                val displayText = if (isCapsLocked) key.uppercase() else key
                text = displayText
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                setTextColor(Color.BLACK)
                gravity = android.view.Gravity.CENTER
                setPadding(dp(4), dp(10), dp(4), dp(10))

                layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f).also {
                    it.setMargins(dp(2), 0, dp(2), 0)
                }

                // Rounded white background
                background = buildRoundedDrawable(colorKeyBg, dp(6).toFloat())

                isClickable = true
                isFocusable = false // keyboard keys must not steal focus

                setOnClickListener {
                    vibrate()
                    val char = if (isCapsLocked) key.uppercase() else key
                    commitText(char)
                }

                setOnLongClickListener {
                    // Long-press shows the uppercase variant if not already caps.
                    vibrate()
                    commitText(key.uppercase())
                    true
                }
            }
        }

        // ── Bottom Action Row ─────────────────────────────────────────────────

        /**
         * Builds the bottom row: [emoji 🎭] [space bar] [⌫ backspace] [↵ enter]
         */
        private fun buildBottomRow(): LinearLayout {
            return LinearLayout(context).apply {
                orientation = HORIZONTAL
                layoutParams = LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.WRAP_CONTENT
                ).also { it.setMargins(0, dp(3), 0, 0) }

                // Emoji / sticker picker button
                addView(buildActionKey("🎭", weight = 1.5f) {
                    // In production: toggle the sticker/emoji panel.
                    // Placeholder — sticker tray toggle will be wired in Week 2.
                })

                // Spacebar
                addView(buildActionKey("", weight = 4f) {
                    commitText(" ")
                }.also { it.setPadding(dp(4), dp(10), dp(4), dp(10)) })

                // Backspace
                addView(buildActionKey("⌫", weight = 1.5f, bgColor = colorSpecialKeyBg) {
                    deleteBackward()
                }.also {
                    // Long-press backspace: delete entire word
                    it.setOnLongClickListener { _ ->
                        vibrate()
                        val ic = currentInputConnection
                        if (ic != null) {
                            // Select the word to the left and delete it
                            val beforeCursor = ic.getTextBeforeCursor(100, 0) ?: ""
                            val trimmed = beforeCursor.trimEnd()
                            val lastSpace = trimmed.lastIndexOf(' ')
                            val deleteCount = if (lastSpace >= 0) {
                                trimmed.length - lastSpace
                            } else {
                                trimmed.length
                            }
                            if (deleteCount > 0) ic.deleteSurroundingText(deleteCount, 0)
                        }
                        true
                    }
                })

                // Enter / Send
                addView(buildActionKey("↵", weight = 1.5f, bgColor = colorSpecialKeyBg) {
                    // Respect the IME action from the current EditorInfo
                    val ic = currentInputConnection
                    val editorInfo = currentInputEditorInfo
                    if (ic != null && editorInfo != null) {
                        val action = editorInfo.imeOptions and EditorInfo.IME_MASK_ACTION
                        ic.performEditorAction(action)
                    } else {
                        ic?.sendKeyEvent(
                            KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)
                        )
                        ic?.sendKeyEvent(
                            KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER)
                        )
                    }
                })
            }
        }

        /**
         * Generic action key builder used for emoji, space, backspace, and enter.
         *
         * @param label    Display text / emoji for the key.
         * @param weight   Layout weight controlling the key's share of the row width.
         * @param bgColor  Background colour (defaults to key background white).
         * @param onClick  Lambda invoked when the key is tapped.
         */
        private fun buildActionKey(
            label: String,
            weight: Float = 1f,
            bgColor: Int = colorKeyBg,
            onClick: () -> Unit
        ): TextView {
            return TextView(context).apply {
                text = label
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                setTextColor(Color.BLACK)
                gravity = android.view.Gravity.CENTER
                setPadding(dp(4), dp(10), dp(4), dp(10))

                layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, weight).also {
                    it.setMargins(dp(2), 0, dp(2), 0)
                }

                background = buildRoundedDrawable(bgColor, dp(6).toFloat())
                isClickable = true
                isFocusable = false

                setOnClickListener {
                    vibrate()
                    onClick()
                }
            }
        }

        // ── Drawing helpers ───────────────────────────────────────────────────

        /**
         * Creates a simple rounded-rectangle GradientDrawable for key backgrounds.
         * Using GradientDrawable avoids the need for separate XML drawable resources.
         */
        private fun buildRoundedDrawable(
            fillColor: Int,
            cornerRadius: Float
        ): android.graphics.drawable.GradientDrawable {
            return android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setColor(fillColor)
                this.cornerRadius = cornerRadius
            }
        }

        /** Converts dp to pixels using the current display density. */
        private fun dp(value: Int): Int {
            return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value.toFloat(),
                context.resources.displayMetrics
            ).toInt()
        }
    }
}
