package com.sarotech.studyorganiser

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Build
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.Gravity
import android.view.WindowInsets
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.io.File

class PdfViewerActivity : Activity() {
    private var renderer: PdfRenderer? = null
    private var descriptor: ParcelFileDescriptor? = null
    private var currentBitmap: Bitmap? = null
    private var pageIndex = 0
    private lateinit var pageImage: ImageView
    private lateinit var pageLabel: TextView
    private lateinit var previous: Button
    private lateinit var next: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pageIndex = savedInstanceState?.getInt(KEY_PAGE_INDEX, 0) ?: 0

        val path = intent.getStringExtra("pdf_path")
        if (path.isNullOrBlank() || !File(path).exists()) {
            Toast.makeText(this, "PDF file not found.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        try {
            descriptor = ParcelFileDescriptor.open(File(path), ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(descriptor!!)
        } catch (_: Exception) {
            Toast.makeText(this, "Unable to open this PDF file.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        val totalPages = renderer?.pageCount ?: 0
        if (totalPages <= 0) {
            Toast.makeText(this, "This PDF has no readable pages.", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        pageIndex = pageIndex.coerceIn(0, totalPages - 1)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(12, 12, 12))
        }

        root.setOnApplyWindowInsetsListener { view, insets ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val bars = insets.getInsets(WindowInsets.Type.systemBars())
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            } else {
                @Suppress("DEPRECATION")
                view.setPadding(
                    insets.systemWindowInsetLeft,
                    insets.systemWindowInsetTop,
                    insets.systemWindowInsetRight,
                    insets.systemWindowInsetBottom
                )
            }
            insets
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 12, 12, 12)
        }
        val backButton = Button(this).apply {
            text = "Back"
            setOnClickListener { finish() }
        }
        val title = TextView(this).apply {
            text = intent.getStringExtra("pdf_title") ?: "PDF Viewer"
            setTextColor(Color.WHITE)
            textSize = 17f
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 4, 8, 4)
        }
        header.addView(backButton)
        header.addView(title, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        pageImage = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(12, 10, 12, 12)
        }
        previous = Button(this).apply {
            text = "Previous"
            setOnClickListener { showPage(pageIndex - 1) }
        }
        next = Button(this).apply {
            text = "Next"
            setOnClickListener { showPage(pageIndex + 1) }
        }
        pageLabel = TextView(this).apply {
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            textSize = 14f
        }
        nav.addView(previous)
        nav.addView(pageLabel, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        nav.addView(next)

        root.addView(header)
        root.addView(
            pageImage,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        )
        root.addView(nav)

        setContentView(root)
        showPage(pageIndex)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_PAGE_INDEX, pageIndex)
    }

    private fun showPage(index: Int) {
        val pdf = renderer ?: return
        if (index !in 0 until pdf.pageCount) return
        pageIndex = index
        pdf.openPage(index).use { page ->
            val scale = minOf(2.0f, 1800f / page.width.coerceAtLeast(1))
            val width = (page.width * scale).toInt().coerceAtLeast(1)
            val height = (page.height * scale).toInt().coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

            val oldBitmap = currentBitmap
            currentBitmap = bitmap
            pageImage.setImageBitmap(bitmap)
            if (oldBitmap != null && !oldBitmap.isRecycled) {
                oldBitmap.recycle()
            }
        }
        pageLabel.text = "${index + 1} / ${pdf.pageCount}"
        previous.isEnabled = index > 0
        next.isEnabled = index < pdf.pageCount - 1
    }

    override fun onDestroy() {
        if (::pageImage.isInitialized) {
            pageImage.setImageDrawable(null)
        }
        currentBitmap?.let {
            if (!it.isRecycled) it.recycle()
        }
        currentBitmap = null
        runCatching { renderer?.close() }
        runCatching { descriptor?.close() }
        super.onDestroy()
    }

    companion object {
        private const val KEY_PAGE_INDEX = "page_index"
    }
}
