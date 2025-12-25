package com.example.firstapp

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import java.io.FileOutputStream
import android.util.Log
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import java.io.ByteArrayOutputStream
import android.graphics.Bitmap
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    private lateinit var drawingView: DrawingView
    private lateinit var recyclerView: RecyclerView
    private val symbolList = mutableListOf<SymbolItem>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1️⃣ MUST be first
        setContentView(R.layout.activity_main)

        // 2️⃣ Initialize views immediately
        recyclerView = findViewById(R.id.paletteRecycler)
        drawingView = findViewById(R.id.drawingView)

        // 3️⃣ Defensive check (prevents crash)
        if (!::recyclerView.isInitialized) {
            throw RuntimeException("RecyclerView not found in layout")
        }

        recyclerView.layoutManager = LinearLayoutManager(this)

        loadSymbols()

        val adapter = SymbolAdapter(symbolList) { view, drawable ->
            val shadow = SymbolDragShadow(drawable)

            view.startDragAndDrop(
                null,                 // no ClipData
                shadow,               // 👈 custom shadow
                drawable,             // local state
                0
            )
        }
        recyclerView.adapter = adapter

        // ===== BUTTON REFERENCES =====
        val btnClearBoard = findViewById<Button>(R.id.btnClearBoard)
        val btnClearDraw = findViewById<Button>(R.id.btnClearDraw)
        val btnBlack = findViewById<Button>(R.id.btnBlack)
        val btnBlue = findViewById<Button>(R.id.btnBlue)
        val btnRed = findViewById<Button>(R.id.btnRed)
        val btnGreen = findViewById<Button>(R.id.btnGreen)

        if (!Python.isStarted()) {
            Python.start(AndroidPlatform(this))
        }

        // Clear everything (drawing + symbols)
        btnClearBoard.setOnClickListener {
            drawingView.clearAll()
        }

// Clear only free-hand drawing
        btnClearDraw.setOnClickListener {
            drawingView.clearDrawingOnly()
        }

// Pencil colors
        btnBlack.setOnClickListener {
            drawingView.setPenColor(Color.BLACK)

        }

        btnBlue.setOnClickListener {
            drawingView.setPenColor(Color.BLUE)
        }

        btnRed.setOnClickListener {
            drawingView.setPenColor(Color.RED)
        }

        btnGreen.setOnClickListener {
            drawingView.setPenColor(Color.GREEN)
        }
        findViewById<Button>(R.id.btnUpload).setOnClickListener {
            uploadSymbolLauncher.launch("image/png")
        }
        findViewById<Button>(R.id.btnReload).setOnClickListener {
            loadSymbols()
            recyclerView.adapter?.notifyDataSetChanged()
            Log.d("RELOAD", "Palette reloaded")
        }

        findViewById<Button>(R.id.btnDeleteSelected).setOnClickListener {
            drawingView.deleteSelectedSymbol()
        }

        findViewById<Button>(R.id.btnDetect).setOnClickListener {
            detectSymbolOffline()
        }


    }
    private fun copyPngToUserSymbols(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri)
            if (inputStream == null) {
                Log.e("UPLOAD", "InputStream is null")
                return
            }

            val userDir = getUserSymbolDir()
            Log.d("UPLOAD", "User symbol dir: ${userDir.absolutePath}")

            val fileName = "symbol_${System.currentTimeMillis()}.png"
            val outFile = File(userDir, fileName)

            val outputStream = FileOutputStream(outFile)
            inputStream.copyTo(outputStream)

            inputStream.close()
            outputStream.close()

            Log.d("UPLOAD", "File copied: ${outFile.absolutePath}")
            Log.d("UPLOAD", "File exists: ${outFile.exists()}  size=${outFile.length()}")

            // Reload palette
            loadSymbols()
            recyclerView.adapter?.notifyDataSetChanged()

        } catch (e: Exception) {
            Log.e("UPLOAD", "Copy failed", e)
        }
    }




    //    private fun loadSymbols() {
//        symbolList.clear()
//        symbolList.add(
//            androidx.appcompat.content.res.AppCompatResources
//                .getDrawable(this, R.drawable.sample_symbol)!!
//        )
//    }
    private fun loadSymbols() {
        symbolList.clear()

        // 1️⃣ Load asset symbols
        try {
            val assetFiles = assets.list("symbols") ?: emptyArray()
            for (fileName in assetFiles) {
                if (fileName.endsWith(".png") || fileName.endsWith(".jpg")) {

                    val stream = assets.open("symbols/$fileName")
                    val drawable = Drawable.createFromStream(stream, null)
                    stream.close()

                    if (drawable != null) {
                        val name = fileName.substringBeforeLast(".")
                        symbolList.add(SymbolItem(name, drawable))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2️⃣ Load user-uploaded symbols
        val userDir = getUserSymbolDir()
        val userFiles = userDir.listFiles() ?: emptyArray()

        for (file in userFiles) {
            if (file.name.endsWith(".png") || file.name.endsWith(".jpg")) {
                val drawable = Drawable.createFromPath(file.absolutePath)
                if (drawable != null) {
                    val name = file.name.substringBeforeLast(".")
                    symbolList.add(SymbolItem(name, drawable))
                }
            }
        }
    }


    private fun getUserSymbolDir(): File {
        val dir = File(filesDir, "symbols")
        if (!dir.exists()) {
            val created = dir.mkdirs()
            Log.d("UPLOAD", "symbols dir created=$created")
        }
        return dir
    }

    private val uploadSymbolLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                copyPngToUserSymbols(uri)
            }
        }

    private fun detectSymbolOffline() {

//        val bitmap = drawingView.getBoardBitmap()
//
//        val stream = ByteArrayOutputStream()
//        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
//        val imageBytes = stream.toByteArray()

//        val py = Python.getInstance()
//        val module = py.getModule("test")
//
//        val result = module.callAttr("result")
//
//        val label = result["label"].toString()
//        val confidence = result["confidence"].toString()

        val py = Python.getInstance()
        val module = py.getModule("test")

        val pyResult = module.callAttr("result")



        val label = pyResult.callAttr("__getitem__", "label").toString()
        val confidence = pyResult.callAttr("__getitem__", "confidence").toString()


        Toast.makeText(
            this,
            "Detected: $label ($confidence)",
            Toast.LENGTH_LONG
        ).show()
    }

}
