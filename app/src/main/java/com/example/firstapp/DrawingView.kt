package com.example.firstapp

import android.content.ClipData
import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.DragEvent
import android.view.MotionEvent
import android.view.View
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.BitmapFactory

data class BoardSymbol(
    val drawable: Drawable,
    var x: Float,
    var y: Float,
    var selected: Boolean = false
)

data class Stroke(
    val path: Path,
    val paint: Paint
)
class DrawingView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val strokes = mutableListOf<Stroke>()

    private var currentPaintColor = Color.BLACK

    private var currentPath: Path? = null
    private var currentStroke: Stroke? = null
    private var backgroundBitmap: Bitmap? = null


    private val symbols = mutableListOf<DrawableSymbol>()
    private val boardSymbols = mutableListOf<BoardSymbol>()
    init {
        backgroundBitmap = BitmapFactory.decodeResource(
            resources,
            R.drawable.map_background   // your image
        )
    }


    fun clearDrawingOnly() {
        strokes.clear()
        invalidate()
    }

    fun clearAll() {
        strokes.clear()
        symbols.clear()
        boardSymbols.clear()
        invalidate()
    }

    fun startSymbolDrag(drawable: Drawable) {
        val data = ClipData.newPlainText("", "")
        startDragAndDrop(data, DragShadowBuilder(this), drawable, 0)
    }

    

    override fun onTouchEvent(event: MotionEvent): Boolean {

        when (event.action) {

            MotionEvent.ACTION_DOWN -> {
                performClick()

                // 1️⃣ Check if a symbol is touched → select only, NO drawing
                for (i in boardSymbols.size - 1 downTo 0) {
                    val symbol = boardSymbols[i]
                    if (symbol.drawable.bounds.contains(
                            event.x.toInt(),
                            event.y.toInt()
                        )
                    ) {
                        boardSymbols.forEach { it.selected = false }
                        symbol.selected = true

                        // 🚫 Cancel drawing
                        currentPath = null
                        currentStroke = null

                        invalidate()
                        return true
                    }
                }

                // 2️⃣ Start drawing (only if NOT touching symbol)
                boardSymbols.forEach { it.selected = false }

                val path = Path().apply {
                    moveTo(event.x, event.y)
                }

                val paint = Paint().apply {
                    color = currentPaintColor
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                    isAntiAlias = true
                    strokeCap = Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND
                }

                val stroke = Stroke(path, paint)

                strokes.add(stroke)

                currentPath = path
                currentStroke = stroke
            }

            MotionEvent.ACTION_MOVE -> {
                currentPath?.lineTo(event.x, event.y)
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                currentPath = null
                currentStroke = null
            }
        }

        invalidate()
        return true
    }




    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        backgroundBitmap?.let {
            val scaled = Bitmap.createScaledBitmap(it, width, height, true)
            canvas.drawBitmap(scaled, 0f, 0f, null)
        }
        for (stroke in strokes) {
            canvas.drawPath(stroke.path, stroke.paint)
        }
        symbols.forEach { it.draw(canvas) }
        for (symbol in boardSymbols) {
            val size = 120
            symbol.drawable.setBounds(
                (symbol.x - size / 2).toInt(),
                (symbol.y - size / 2).toInt(),
                (symbol.x + size / 2).toInt(),
                (symbol.y + size / 2).toInt()
            )
            symbol.drawable.draw(canvas)

            // Draw selection box
            if (symbol.selected) {
                val paint = Paint().apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 4f
                    color = Color.RED
                }
                canvas.drawRect(symbol.drawable.bounds, paint)
            }
        }

    }

    override fun onDragEvent(event: DragEvent): Boolean {
        if (event.action == DragEvent.ACTION_DROP) {
            val drawable = event.localState as Drawable
            val newDrawable = drawable.constantState!!.newDrawable().mutate()

            boardSymbols.add(
                BoardSymbol(
                    drawable = newDrawable,
                    x = event.x,
                    y = event.y
                )
            )
            invalidate()
        }
        return true
    }
    fun deleteSelectedSymbol() {
        val iterator = boardSymbols.iterator()
        var deleted = false

        while (iterator.hasNext()) {
            if (iterator.next().selected) {
                iterator.remove()
                deleted = true
                break
            }
        }

        if (deleted) invalidate()
    }
    fun getBoardBitmap(): Bitmap {
        val bitmap = Bitmap.createBitmap(
            width.coerceAtLeast(1),
            height.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        draw(canvas)
        return bitmap
    }
    fun setPenColor(color: Int) {
        currentPaintColor = color
    }
}
