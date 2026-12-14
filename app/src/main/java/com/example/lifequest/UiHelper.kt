package com.example.lifequest

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.material.button.MaterialButton

object UiHelper {

    fun dp(context: Context, value: Int): Int {
        return (
                value * context.resources.displayMetrics.density
                ).toInt()
    }

    fun text(
        context: Context,
        value: String,
        size: Float = 16f,
        color: Int = R.color.text_primary,
        bold: Boolean = false
    ): TextView {

        return TextView(context).apply {

            text = value
            textSize = size

            setTextColor(context.getColor(color))

            if (bold) {
                setTypeface(null, Typeface.BOLD)
            }
        }
    }

    fun card(context: Context): LinearLayout {

        return LinearLayout(context).apply {

            orientation = LinearLayout.VERTICAL

            setBackgroundResource(R.drawable.bg_card)

            val p = dp(context, 16)

            setPadding(p, p, p, p)

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(context, 12)
            }
        }
    }

    fun button(
        context: Context,
        label: String
    ): MaterialButton {

        return MaterialButton(context).apply {

            text = label
            isAllCaps = false

            setTextColor(
                context.getColor(R.color.button_text)
            )

            backgroundTintList = ColorStateList.valueOf(
                context.getColor(R.color.purple)
            )

            cornerRadius = dp(context, 14)
        }
    }
}