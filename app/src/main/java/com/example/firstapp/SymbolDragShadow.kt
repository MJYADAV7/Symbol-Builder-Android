package com.example.firstapp

import android.graphics.Canvas
import android.graphics.Point
import android.graphics.drawable.Drawable
import android.view.View

class SymbolDragShadow(
    private val drawable: Drawable
) : View.DragShadowBuilder() {

    override fun onProvideShadowMetrics(size: Point, touch: Point) {
        val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: 120
        val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: 120

        size.set(width, height)
        touch.set(width / 2, height / 2)
    }

    override fun onDrawShadow(canvas: Canvas) {
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
    }
}
