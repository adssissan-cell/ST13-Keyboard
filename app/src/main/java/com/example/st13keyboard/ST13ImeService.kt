package com.example.st13keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputConnection
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView

class ST13ImeService : InputMethodService() {
    private var arabic = true
    private var symbols = false
    private var shifted = false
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
        listOf("1", "2", "3"), listOf("4", "5", "6"),
        listOf("7", "8", "9"), listOf("0", "@", "#"),
        listOf(".", ",", "?"), listOf("!", "'", "-"),
        listOf("+", "=", "/", ":")
    )

    override fun onCreateInputView(): View {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(3), dp(3), dp(3), dp(3))
            setBackgroundColor(Color.rgb(24, 27, 33))
            layoutParams = LinearLayout.LayoutParams(-1, dp(248))
        }

        // الحروف تتحرك أفقياً، وعمود الوظائف يبقى ثابتاً على اليمين.
        val scroll = HorizontalScrollView(this).apply {
            isFillViewport = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            layoutParams = LinearLayout.LayoutParams(0, -1, 3f)
        }

        letterColumn = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        scroll.addView(letterColumn, HorizontalScrollView.LayoutParams(-2, -1))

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
        if (!::letterColumn.isInitialized || !::functionColumn.isInitialized) return
        letterColumn.removeAllViews()
        functionColumn.removeAllViews()

        val groups = when {
            symbols -> symbolKeys
            arabic -> arKeys
            else -> enKeys
        }

        // كل مجموعة تصبح عمود حروف، والأعمدة تُمرّر أفقياً.
        groups.forEach { group ->
            val keyColumn = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(dp(44), -1)
            }

            group.forEach { key ->
                val shown = if (!arabic && shifted && key.length == 1) key.uppercase() else key
                keyColumn.addView(
                    makeKey(shown) { commit(shown) },
                    LinearLayout.LayoutParams(-1, 0, 1f).apply {
                        setMargins(dp(2), dp(2), dp(2), dp(2))
                    }
                )
            }
            letterColumn.addView(keyColumn)
        }

        // ترتيب عمود الوظائف من الأعلى إلى الأسفل، في الجهة اليمنى.
        addFunction("⌫") {
            currentInputConnection?.deleteSurroundingText(1, 0)
        }
        addFunction("⌄") {
            requestHideSelf(0)
        }
        addFunction("␣") {
            currentInputConnection?.commitText(" ", 1)
        }
        addFunction("🌐") {
            arabic = !arabic
            symbols = false
            shifted = false
            refreshKeys()
        }
    }

    private fun addFunction(label: String, action: () -> Unit) {
        val b = makeKey(label, action)
        functionColumn.addView(
            b,
            LinearLayout.LayoutParams(-1, 0, 1f).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
        )
    }

    private fun makeKey(label: String, action: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            textSize = if (label.length > 2) 12f else 19f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.rgb(62, 68, 80))
                cornerRadius = dp(7).toFloat()
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
    }

    private fun commit(value: String) {
        val output = if (!arabic && shifted && value.length == 1) value.lowercase() else value
        currentInputConnection?.commitText(output, 1)
        if (!arabic) shifted = false
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
