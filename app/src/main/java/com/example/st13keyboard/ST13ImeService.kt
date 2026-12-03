
package com.example.st13keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class ST13ImeService : InputMethodService() {

    private var arabic = true
    private var symbols = false

    private lateinit var letterColumn: LinearLayout
    private lateinit var functionColumn: LinearLayout

    private val arKeys = listOf(
        listOf("ض", "ص", "ث"),
        listOf("ق", "ف", "غ"),
        listOf("ع", "ه", "خ"),
        listOf("ح", "ج", "د"),
        listOf("ش", "س", "ي"),
        listOf("ب", "ل", "ا"),
        listOf("ت", "ن", "م"),
        listOf("ك", "ط", "ئ"),
        listOf("ء", "ؤ", "ر"),
        listOf("ز", "و", "ة")
    )

    private val enKeys = listOf(
        listOf("Q", "W", "E"),
        listOf("R", "T", "Y"),
        listOf("U", "I", "O"),
        listOf("P", "A", "S"),
        listOf("D", "F", "G"),
        listOf("H", "J", "K"),
        listOf("L", "Z", "X"),
        listOf("C", "V", "B"),
        listOf("N", "M", ",")
    )

    private val symbolKeys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("0", "@", "#"),
        listOf(".", ",", "?"),
        listOf("!", "'", "-"),
        listOf("+", "=", "/", ":")
    )

    override fun onCreateInputView(): View {

        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(3), dp(3), dp(3), dp(3))
            setBackgroundColor(Color.rgb(24, 27, 33))
            layoutParams = LinearLayout.LayoutParams(-1, dp(170))
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            isSmoothScrollingEnabled = true
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            layoutParams = LinearLayout.LayoutParams(0, -1, 3f)
        }

        letterColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        scroll.addView(
            letterColumn,
            LinearLayout.LayoutParams(-1, -2)
        )

        functionColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, -1, 1f)
        }

        outer.addView(scroll)
        outer.addView(functionColumn)

        refreshKeys()

        return outer
    }

    private fun refreshKeys() {

        if (!::letterColumn.isInitialized ||
            !::functionColumn.isInitialized) return

        letterColumn.removeAllViews()
        functionColumn.removeAllViews()

        val rows = when {
            symbols -> symbolKeys
            arabic -> arKeys
            else -> enKeys
        }

        rows.forEach { row ->

            val rowView = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(-1, dp(42))
            }

            row.forEach { key ->

                rowView.addView(
                    makeKey(key) { commit(key) },
                    LinearLayout.LayoutParams(0, -1, 1f).apply {
                        setMargins(dp(2), dp(2), dp(2), dp(2))
                    }
                )
            }

            letterColumn.addView(rowView)
        }

        addFunction("⌫") {
            currentInputConnection?.deleteSurroundingText(1, 0)
        }

        addFunction("⌄") {
            requestHideSelf(0)
        }

        addFunction("🌐") {
            arabic = !arabic
            symbols = false
            refreshKeys()
        }

        addFunction("123") {
            symbols = !symbols
            refreshKeys()
        }

        addFunction("مسافة") {
            currentInputConnection?.commitText(" ", 1)
        }

        addFunction("تم") {
            sendDone()
        }
    }

    private fun addFunction(
        label: String,
        action: () -> Unit
    ) {

        val button = makeKey(label, action, true)

        functionColumn.addView(
            button,
            LinearLayout.LayoutParams(-1, 0, 1f).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
        )
    }

    private fun makeKey(
        label: String,
        action: () -> Unit,
        isFunction: Boolean = false
    ): TextView {

        return TextView(this).apply {

            text = label

            textSize = if (isFunction) {
                if (label.length > 3) 12f else 16f
            } else {
                22f
            }

            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            maxLines = 1

            background = GradientDrawable().apply {
                setColor(Color.rgb(62, 68, 80))
                cornerRadius = dp(7).toFloat()
            }

            isClickable = true
            isFocusable = true

            setOnClickListener {
                action()
            }
        }
    }

    private fun commit(value: String) {
        currentInputConnection?.commitText(value, 1)
    }

    private fun sendDone() {

        val ic: InputConnection =
            currentInputConnection ?: return

        val options = currentInputEditorInfo?.imeOptions ?: 0
        val action = options and EditorInfo.IME_MASK_ACTION

        if (action != EditorInfo.IME_ACTION_NONE &&
            action != EditorInfo.IME_ACTION_UNSPECIFIED) {

            ic.performEditorAction(action)

        } else {
            ic.commitText("\n", 1)
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
