package com.metro.tvlauncher

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var pivotStart: TextView
    private lateinit var pivotApps: TextView
    private lateinit var pivotSettings: TextView
    private lateinit var pageContainer: FrameLayout
    private lateinit var currentGrid: GridLayout
    private lateinit var clockText: TextView

    private var currentPage = 0 // 0 = Start, 1 = All Apps, 2 = Settings
    private var installedApps: List<MetroApp> = emptyList()
    private val clockHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installedApps = AppRepository.loadInstalledApps(this)
        if (PrefsManager.getPinnedPackages(this).isEmpty() && installedApps.isNotEmpty()) {
            PrefsManager.setPinnedPackages(this, installedApps.take(8).map { it.packageName })
        }
        setupUI()
        renderPage(0, animate = true)
        startClock()
    }

    private fun setupUI() {
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(80, 48, 80, 48)
        }

        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 36 }
        }

        pivotStart = createPivotHeader("start", 0)
        pivotApps = createPivotHeader("all apps", 1)
        pivotSettings = createPivotHeader("settings", 2)

        clockText = TextView(this).apply {
            textSize = 28f
            setTextColor(Color.parseColor("#B3FFFFFF"))
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        headerRow.addView(pivotStart)
        headerRow.addView(pivotApps)
        headerRow.addView(pivotSettings)
        headerRow.addView(clockText)

        pageContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        rootLayout.addView(headerRow)
        rootLayout.addView(pageContainer)
        setContentView(rootLayout)
    }

    private fun createPivotHeader(title: String, index: Int): TextView {
        return TextView(this).apply {
            text = title
            textSize = 46f
            setPadding(0, 0, 56, 0)
            isFocusable = true
            isFocusableInTouchMode = false
            setTextColor(if (index == 0) Color.WHITE else Color.parseColor("#55FFFFFF"))

            setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus && currentPage != index) {
                    switchPage(index)
                }
            }
            setOnClickListener { switchPage(index) }
        }
    }

    private fun switchPage(newPage: Int) {
        if (newPage == currentPage) return
        updatePivotColors(newPage)

        MetroAnimator.turnstileExit(currentGrid) {
            currentPage = newPage
            renderPage(newPage, animate = true)
        }
    }

    private fun updatePivotColors(activeIndex: Int) {
        val headers = listOf(pivotStart, pivotApps, pivotSettings)
        headers.forEachIndexed { idx, tv ->
            val targetColor = if (idx == activeIndex) Color.WHITE else Color.parseColor("#55FFFFFF")
            tv.animate().alpha(if (idx == activeIndex) 1f else 0.45f).setDuration(200).start()
            tv.setTextColor(targetColor)
        }
    }

    private fun renderPage(page: Int, animate: Boolean) {
        pageContainer.removeAllViews()

        val scrollView = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
        }

        currentGrid = GridLayout(this).apply {
            columnCount = if (page == 0) 4 else 5
            useDefaultMargins = false
        }

        val accentHex = PrefsManager.getAccentColor(this)

        when (page) {
            0 -> {
                val pinnedPkgs = PrefsManager.getPinnedPackages(this)
                val pinnedApps = pinnedPkgs.mapNotNull { pkg -> installedApps.find { it.packageName == pkg } }
                pinnedApps.forEachIndexed { index, app ->
                    val isWide = PrefsManager.isWide(this, app.packageName) || (index == 0 && !PrefsManager.getWidePackages(this).contains(app.packageName))
                    currentGrid.addView(createMetroTile(app, accentHex, isWide, allowPinMenu = true))
                }
            }
            1 -> {
                installedApps.forEach { app ->
                    currentGrid.addView(createMetroTile(app, accentHex, isWide = false, allowPinMenu = true))
                }
            }
            2 -> {
                addSystemTile("TV Settings", "android.settings.SETTINGS", accentHex)
                addSystemTile("Wi-Fi & Network", "android.settings.WIFI_SETTINGS", "#FF0050EF")
                addSystemTile("Display", "android.settings.DISPLAY_SETTINGS", "#FFA20025")
                addSystemTile("Apps", "android.settings.APPLICATION_SETTINGS", "#FFD80073")
                addAccentColorPickerTile(accentHex)
            }
        }

        scrollView.addView(currentGrid)
        pageContainer.addView(scrollView)

        if (animate) {
            currentGrid.post { MetroAnimator.turnstileEnter(currentGrid) }
        }
        currentGrid.getChildAt(0)?.requestFocus()
    }

    private fun addSystemTile(label: String, action: String, hexColor: String) {
        val intent = Intent(action)
        val dummy = MetroApp(label, action, null, null, intent)
        currentGrid.addView(createMetroTile(dummy, hexColor, isWide = true, allowPinMenu = false))
    }

    private fun addAccentColorPickerTile(currentHex: String) {
        val tile = FrameLayout(this).apply {
            isFocusable = true
            isClickable = true
            layoutParams = GridLayout.LayoutParams().apply {
                width = 460
                height = 190
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 2)
                setMargins(10, 10, 10, 10)
            }
            background = buildTileDrawable(Color.parseColor(currentHex), focused = false)
        }

        val text = TextView(this).apply {
            this.text = "theme accent color
(press OK to change)"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        tile.addView(text)

        tile.setOnFocusChangeListener { v, hasFocus ->
            v.background = buildTileDrawable(Color.parseColor(currentHex), focused = hasFocus)
            v.animate().scaleX(if (hasFocus) 1.06f else 1.0f).scaleY(if (hasFocus) 1.06f else 1.0f).setDuration(130L).start()
        }

        tile.setOnClickListener { showAccentDialog() }
        currentGrid.addView(tile)
    }

    private fun showAccentDialog() {
        val names = PrefsManager.ACCENT_PALETTE.map { it.first }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Choose Metro Accent Color")
            .setItems(names) { _, which ->
                val (_, hex) = PrefsManager.ACCENT_PALETTE[which]
                PrefsManager.setAccentColor(this, hex)
                renderPage(2, animate = true)
            }
            .show()
    }

    private fun showTileOptionsDialog(app: MetroApp) {
        val pinned = PrefsManager.isPinned(this, app.packageName)
        val wide = PrefsManager.isWide(this, app.packageName)
        val options = arrayOf(
            if (pinned) "Unpin from Start" else "Pin to Start",
            if (wide) "Resize to Square Tile" else "Resize to Wide Tile",
            "Open App"
        )
        AlertDialog.Builder(this)
            .setTitle(app.label)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        PrefsManager.togglePin(this, app.packageName)
                        renderPage(currentPage, animate = false)
                    }
                    1 -> {
                        PrefsManager.toggleWide(this, app.packageName)
                        renderPage(currentPage, animate = false)
                    }
                    2 -> app.launchIntent?.let { startActivity(it) }
                }
            }
            .show()
    }

    private fun createMetroTile(app: MetroApp, hexColor: String, isWide: Boolean, allowPinMenu: Boolean): View {
        val tileWidth = if (isWide) 460 else 220
        val tileHeight = 190

        val container = FrameLayout(this).apply {
            isFocusable = true
            isClickable = true
            isLongClickable = allowPinMenu
            layoutParams = GridLayout.LayoutParams().apply {
                width = tileWidth
                height = tileHeight
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, if (isWide) 2 else 1)
                setMargins(10, 10, 10, 10)
            }
            background = buildTileDrawable(Color.parseColor(hexColor), focused = false)
        }

        val iconView = ImageView(this).apply {
            setImageDrawable(app.banner ?: app.icon)
            scaleType = if (app.banner != null) ImageView.ScaleType.CENTER_CROP else ImageView.ScaleType.FIT_CENTER
            val pad = if (app.banner != null) 0 else 42
            setPadding(pad, pad, pad, pad)
        }

        val labelView = TextView(this).apply {
            text = app.label.lowercase()
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(16, 8, 16, 12)
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.START
            )
            setBackgroundColor(Color.parseColor("#55000000"))
        }

        container.addView(iconView)
        container.addView(labelView)

        container.setOnFocusChangeListener { v, hasFocus ->
            v.background = buildTileDrawable(Color.parseColor(hexColor), focused = hasFocus)
            v.animate()
                .scaleX(if (hasFocus) 1.06f else 1.0f)
                .scaleY(if (hasFocus) 1.06f else 1.0f)
                .translationZ(if (hasFocus) 12f else 0f)
                .setDuration(130L)
                .start()
        }

        container.setOnClickListener { v ->
            MetroAnimator.applyTilePressEffect(v) {
                MetroAnimator.turnstileExit(currentGrid) {
                    app.launchIntent?.let { startActivity(it) }
                }
            }
        }

        if (allowPinMenu) {
            container.setOnLongClickListener {
                showTileOptionsDialog(app)
                true
            }
        }

        return container
    }

    private fun buildTileDrawable(fillColor: Int, focused: Boolean): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fillColor)
            cornerRadius = 0f
            if (focused) setStroke(5, Color.WHITE)
        }
    }

    private fun startClock() {
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val runnable = object : Runnable {
            override fun run() {
                clockText.text = fmt.format(Date())
                clockHandler.postDelayed(this, 30_000L)
            }
        }
        clockHandler.post(runnable)
    }

    override fun onResume() {
        super.onResume()
        if (::currentGrid.isInitialized) {
            installedApps = AppRepository.loadInstalledApps(this)
            MetroAnimator.turnstileEnter(currentGrid)
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (currentPage != 0) switchPage(0)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        super.onDestroy()
        clockHandler.removeCallbacksAndMessages(null)
    }
}
