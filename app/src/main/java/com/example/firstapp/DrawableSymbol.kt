package com.example.firstapp

import android.graphics.Canvas
import android.graphics.drawable.Drawable

class DrawableSymbol(
    private val drawable: Drawable,
    private val x: Float,
    private val y: Float
) {
    fun draw(canvas: Canvas) {
        drawable.setBounds(
            x.toInt(),
            y.toInt(),
            (x + 150).toInt(),
            (y + 150).toInt()
        )
        drawable.draw(canvas)
    }
}
