package com.example.firstapp

import android.graphics.drawable.Drawable
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import android.view.MotionEvent
import android.view.*
import android.widget.TextView

class SymbolAdapter(
    private val symbols: List<SymbolItem>,
    private val onDrag: (View, Drawable) -> Unit
) : RecyclerView.Adapter<SymbolAdapter.SymbolViewHolder>() {

    inner class SymbolViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.imgSymbol)
        val name: TextView = view.findViewById(R.id.txtSymbolName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SymbolViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_symbol, parent, false)
        return SymbolViewHolder(view)
    }

    override fun onBindViewHolder(holder: SymbolViewHolder, position: Int) {
        val item = symbols[position]

        holder.image.setImageDrawable(item.drawable)
        holder.name.text = item.name

        // Fast drag (touch + move)
        holder.image.setOnTouchListener(object : View.OnTouchListener {
            private var startX = 0f
            private var startY = 0f
            private val threshold = 10

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = event.x
                        startY = event.y
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = kotlin.math.abs(event.x - startX)
                        val dy = kotlin.math.abs(event.y - startY)
                        if (dx > threshold || dy > threshold) {
                            onDrag(holder.image, item.drawable)
                            return true
                        }
                    }
                }
                return true
            }
        })
    }

    override fun getItemCount(): Int = symbols.size
}
