package com.tacticalhud.app

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Foreground service that:
 *  1. mirrors the screen at half resolution via MediaProjection,
 *  2. every SCAN_MS crops the 5 enemy pick slots and matches them against learned portraits,
 *  3. shows the web HUD in a floating overlay window and pushes detected heroes into it.
 */
class HudService : Service() {

    companion object {
        const val EXTRA_RESULT_CODE = "code"
        const val EXTRA_RESULT_DATA = "data"
        const val ACTION_STOP = "com.tacticalhud.app.STOP"
        const val ACTION_RELOAD_TEMPLATES = "com.tacticalhud.app.RELOAD"

        private const val CHANNEL = "hud"
        private const val NOTIF_ID = 42
        private const val SCAN_MS = 700L
        private const val STABLE_FRAMES = 2
        private const val TEACH_MAX_AGE_MS = 4000L
        /** Off the draft screen this long (a match) means the next draft is a new one. */
        private const val NEW_DRAFT_GAP_MS = 60_000L

        @Volatile
        var isRunning = false
            private set
    }

    private lateinit var wm: WindowManager
    private val main = Handler(Looper.getMainLooper())
    private lateinit var workThread: HandlerThread
    private lateinit var work: Handler
    private lateinit var store: TemplateStore

    // Capture (touched only on the work thread)
    private var projection: MediaProjection? = null
    private var display: VirtualDisplay? = null
    private var reader: ImageReader? = null
    private var screenW = 0
    private var screenH = 0

    // Detection state (work thread)
    private class SlotState {
        var print: Fingerprint? = null
        var candidate: String? = null
        var frames = 0
        var confirmed: String? = null
        fun reset() { candidate = null; frames = 0; confirmed = null }
    }
    private val groups: Map<String, Array<SlotState>> =
        HudPrefs.GROUP_SIZES.mapValues { (_, n) -> Array(n) { SlotState() } }
    private var lastPrintAt = 0L
    @Volatile private var threshold = HudPrefs.DEFAULT_THRESHOLD
    /** While calibrating: build thumbnails and use the boxes being dragged instead of saved ones. */
    @Volatile private var debugMode = false
    private val pendingRects = java.util.concurrent.ConcurrentHashMap<String, RectF>()
    private var calibView: CalibrationView? = null
    @Volatile private var markerRef: FloatArray? = null
    @Volatile private var lastMarkerPrint: Fingerprint? = null
    @Volatile private var onDraft = true
    private var lastDraftSeenAt = 0L

    // Overlay (main thread)
    private var panel: LinearLayout? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private var webView: WebView? = null
    private var statusView: TextView? = null
    private var collapseBtn: TextView? = null
    private var expanded = true
    private var docked = false
    private var edgeTab: TextView? = null
    private var edgeParams: WindowManager.LayoutParams? = null
    private var edgeOnRight = false
    private var detectedCount = 0
    private var calibrationRoot: FrameLayout? = null
    private var lastStatus = ""

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        workThread = HandlerThread("hud-scan").also { it.start() }
        work = Handler(workThread.looper)
        store = TemplateStore.forContext(this)
        threshold = HudPrefs.threshold(this)
        if (HudPrefs.isCalibrated(this, HudPrefs.MARKER)) markerRef = Fingerprint.read(HudPrefs.markerFile(this))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_RELOAD_TEMPLATES -> {
                work.post { store.load() }
                return START_NOT_STICKY
            }
        }

        // Must be in the foreground (type mediaProjection) before obtaining the projection.
        startInForeground()
        if (projection != null) return START_NOT_STICKY

        val code = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        @Suppress("DEPRECATION")
        val data: Intent? = intent?.getParcelableExtra(EXTRA_RESULT_DATA)
        if (data == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        val mpm = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        val proj = try {
            mpm.getMediaProjection(code, data)
        } catch (e: Exception) {
            null
        }
        if (proj == null) {
            Toast.makeText(this, "Screen capture permission was not granted", Toast.LENGTH_LONG).show()
            stopSelf()
            return START_NOT_STICKY
        }
        proj.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() {
                main.post { stopSelf() }
            }
        }, main)
        projection = proj
        isRunning = true

        work.post { setupCapture() }
        showPanel()
        work.postDelayed(scanLoop, SCAN_MS)
        if (!HudPrefs.isCalibrated(this, HudPrefs.REGIONS.first())) {
            toast("Open a draft in MLBB, then tap ⌖ to mark the pick and ban slots")
        }
        return START_NOT_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Rotation (MLBB is landscape): re-size the mirror and the overlay.
        work.post { setupCapture() }
        main.post { relayoutPanel() }
    }

    override fun onDestroy() {
        isRunning = false
        work.removeCallbacksAndMessages(null)
        work.post {
            display?.release(); display = null
            reader?.close(); reader = null
            projection?.stop(); projection = null
        }
        workThread.quitSafely()
        removeCalibration()
        edgeTab?.let { runCatching { wm.removeView(it) } }
        edgeTab = null
        panel?.let { runCatching { wm.removeView(it) } }
        webView?.destroy()
        panel = null
        webView = null
        super.onDestroy()
    }

    // ---------------------------------------------------------------------------------------
    // Foreground notification
    // ---------------------------------------------------------------------------------------

    private fun startInForeground() {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "Tactical HUD", NotificationManager.IMPORTANCE_LOW)
        )
        val stop = PendingIntent.getService(
            this, 1, Intent(this, HudService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val open = PendingIntent.getActivity(
            this, 2, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_hud)
            .setContentTitle("Tactical HUD is watching the draft")
            .setContentText("Enemy picks are detected from the screen and filled into the HUD.")
            .setContentIntent(open)
            .setOngoing(true)
            .addAction(Notification.Action.Builder(null, "Stop", stop).build())
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        } else {
            startForeground(NOTIF_ID, n)
        }
    }

    // ---------------------------------------------------------------------------------------
    // Screen capture (work thread)
    // ---------------------------------------------------------------------------------------

    private fun screenSize(): Pair<Int, Int> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val b = wm.currentWindowMetrics.bounds
            b.width() to b.height()
        } else {
            val dm = DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(dm)
            dm.widthPixels to dm.heightPixels
        }
    }

    private fun setupCapture() {
        val proj = projection ?: return
        val (w, h) = screenSize()
        if (w == screenW && h == screenH && display != null) return
        screenW = w
        screenH = h

        // Half resolution is plenty for 24x24 fingerprints and keeps the scan cheap.
        val cw = max(2, w / 2)
        val ch = max(2, h / 2)
        val dpi = max(1, resources.displayMetrics.densityDpi / 2)

        val newReader = ImageReader.newInstance(cw, ch, PixelFormat.RGBA_8888, 2)
        val old = reader
        reader = newReader
        val vd = display
        if (vd == null) {
            // Android 14+: one virtual display per projection token, so later changes use resize().
            display = proj.createVirtualDisplay(
                "tacticalhud-capture", cw, ch, dpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                newReader.surface, null, work
            )
        } else {
            vd.resize(cw, ch, dpi)
            vd.surface = newReader.surface
        }
        old?.close()
    }

    private val scanLoop = object : Runnable {
        override fun run() {
            try {
                scanOnce()
            } catch (e: Exception) {
                // Never let a bad frame kill the service.
            }
            work.postDelayed(this, SCAN_MS)
        }
    }

    private fun regionRect(r: Region): RectF = pendingRects[r.id] ?: HudPrefs.rect(this, r)

    private fun scanOnce() {
        val rd = reader ?: return
        val img = rd.acquireLatestImage() ?: return
        // Crop every active strip while the frame is held, then release it quickly.
        val strips = mutableListOf<Pair<Region, Bitmap>>()
        try {
            for (r in HudPrefs.REGIONS) {
                if (!debugMode && !HudPrefs.isActive(this, r)) continue
                val f = regionRect(r)
                val rect = Rect(
                    (f.left * img.width).roundToInt(), (f.top * img.height).roundToInt(),
                    (f.right * img.width).roundToInt(), (f.bottom * img.height).roundToInt()
                )
                if (!rect.intersect(0, 0, img.width, img.height) || rect.width() < 5 || rect.height() < 5) continue
                strips += r to cropImage(img, rect)
            }
        } finally {
            img.close()
        }

        var changed = false
        var enemySeen = 0
        val now = SystemClock.elapsedRealtime()
        val debug = if (debugMode) mutableMapOf<String, List<SlotDebug>>() else null

        // 1. Draft marker: is a draft on screen at all? (No marker set = assume yes.)
        val ref = markerRef
        var markerSim: Float? = null
        strips.firstOrNull { it.first.kind == "marker" }?.let { (r, strip) ->
            val cell = cellOf(strip, r.vertical, 0, r.slots)
            val fp = Fingerprint.of(cell)
            lastMarkerPrint = fp
            markerSim = ref?.let { fp.similarity(it) }
            if (debug != null) {
                val sim = markerSim
                val good = sim != null && sim >= HudPrefs.MARKER_THRESHOLD
                val note = when {
                    sim == null -> "tap Save to store this as the draft look"
                    good -> "draft ✓ %.2f".format(sim)
                    else -> "not a draft %.2f".format(sim)
                }
                debug[r.id] = listOf(SlotDebug(thumb(cell), null, sim ?: 0f, fp.isBlank, note, good))
            }
            cell.recycle()
        }
        val draftNow = ref == null || (markerSim ?: 0f) >= HudPrefs.MARKER_THRESHOLD
        onDraft = draftNow
        if (draftNow && ref != null) {
            // Back on a draft after a long break (a match was played): start a clean draft.
            if (lastDraftSeenAt > 0 && now - lastDraftSeenAt > NEW_DRAFT_GAP_MS) {
                resetAll()
                main.post {
                    webView?.evaluateJavascript("typeof resetDraft==='function' && resetDraft()", null)
                    toast("New draft detected — HUD cleared")
                }
            }
            lastDraftSeenAt = now
        }

        // 2. Hero slots. Outside a draft nothing is matched, so in-game HUD can't cause false fills.
        for ((r, strip) in strips) {
            if (r.kind == "marker") { strip.recycle(); continue }
            if (!draftNow && !debugMode) {
                groups.getValue(r.group).forEach { it.print = null }
                strip.recycle()
                continue
            }
            val states = groups.getValue(r.group)
            val dbg = mutableListOf<SlotDebug>()
            for (i in 0 until r.slots) {
                val cell = cellOf(strip, r.vertical, i, r.slots)
                val fp = Fingerprint.of(cell)
                // Ally and enemy cards may face opposite ways, so picks also match mirrored.
                val best = if (fp.isBlank) null else store.best(r.kind, fp, allowMirror = r.kind == "pick")
                val hero = best?.takeIf { it.second >= threshold }?.first
                if (debug != null) dbg += SlotDebug(thumb(cell), best?.first, best?.second ?: 0f, fp.isBlank)
                cell.recycle()

                val s = states[r.offset + i]
                s.print = if (fp.isBlank) null else fp
                if (!draftNow) continue // calibrating off-draft: show readout, change nothing
                if (hero != null && r.group == "enemy") enemySeen++
                if (hero == s.candidate) s.frames++ else {
                    s.candidate = hero
                    s.frames = 1
                }
                // A slot only changes after STABLE_FRAMES identical reads (ignores pick animations).
                if (hero != null && s.frames >= STABLE_FRAMES && s.confirmed != hero) {
                    s.confirmed = hero
                    changed = true
                }
            }
            strip.recycle()
            debug?.put(r.id, dbg)
        }
        lastPrintAt = now

        if (changed) {
            val snapshot = snapshot()
            main.post { pushDraft(snapshot) }
        }
        if (debug != null) main.post { calibView?.setDebug(debug) }
        val status = when {
            ref == null -> "👁 $enemySeen/5 · ${store.heroCount()} learned"
            draftNow -> "draft ✓ 👁 $enemySeen/5 · ${store.heroCount()} learned"
            else -> "waiting for draft · ${store.heroCount()} learned"
        }
        main.post { setStatus(status) }
    }

    private fun thumb(cell: Bitmap): Bitmap =
        Bitmap.createScaledBitmap(cell, 48, max(1, 48 * cell.height / max(1, cell.width)), true)

    /** One slot of a strip, inset a little so borders / selection glow don't dominate the print. */
    private fun cellOf(strip: Bitmap, vertical: Boolean, i: Int, n: Int): Bitmap {
        val (l, t, r, b) = if (vertical) {
            val ch = strip.height / n.toFloat()
            listOf(strip.width * 0.06f, ch * i + ch * 0.08f, strip.width * 0.94f, ch * (i + 1) - ch * 0.08f)
        } else {
            val cw = strip.width / n.toFloat()
            listOf(cw * i + cw * 0.08f, strip.height * 0.06f, cw * (i + 1) - cw * 0.08f, strip.height * 0.94f)
        }
        val left = l.roundToInt().coerceIn(0, strip.width - 1)
        val top = t.roundToInt().coerceIn(0, strip.height - 1)
        val w = (r.roundToInt() - left).coerceIn(1, strip.width - left)
        val h = (b.roundToInt() - top).coerceIn(1, strip.height - top)
        return Bitmap.createBitmap(strip, left, top, w, h)
    }

    private fun snapshot(): Map<String, List<String?>> = groups.mapValues { (_, s) -> s.map { it.confirmed } }

    private fun resetAll() {
        groups.values.forEach { arr -> arr.forEach { it.reset() } }
    }

    /** Copies just [rect] out of an RGBA_8888 Image, honouring row/pixel stride padding. */
    private fun cropImage(img: Image, rect: Rect): Bitmap {
        val plane = img.planes[0]
        val buf = plane.buffer
        val ps = plane.pixelStride
        val rs = plane.rowStride
        val w = rect.width()
        val h = rect.height()
        val out = IntArray(w * h)
        val row = ByteArray(w * ps)
        for (y in 0 until h) {
            buf.position((rect.top + y) * rs + rect.left * ps)
            buf.get(row, 0, min(row.size, buf.remaining()))
            for (x in 0 until w) {
                val o = x * ps
                val rr = row[o].toInt() and 0xFF
                val gg = row[o + 1].toInt() and 0xFF
                val bb = row[o + 2].toInt() and 0xFF
                out[y * w + x] = (0xFF shl 24) or (rr shl 16) or (gg shl 8) or bb
            }
        }
        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
    }

    // ---------------------------------------------------------------------------------------
    // Web bridge
    // ---------------------------------------------------------------------------------------

    /** Sends {enemy:[…5], ally:[…5], bans:[…10]} (hero ids or null) to the page. */
    private fun pushDraft(draft: Map<String, List<String?>>) {
        detectedCount = draft["enemy"]?.count { it != null } ?: 0
        updateEdgeTabLabel()
        val json = JSONObject()
        draft.forEach { (g, ids) -> json.put(g, JSONArray(ids.map { it ?: JSONObject.NULL })) }
        webView?.evaluateJavascript("window.hudSetDraft && window.hudSetDraft($json)", null)
    }

    /** Exposed to the page as `window.AndroidHud`. Called on a WebView binder thread. */
    inner class Bridge {
        @JavascriptInterface
        fun isOverlay(): Boolean = true

        /**
         * The player put [heroId] in slot [slot] of [group] ("enemy" | "ally" | "bans") by hand:
         * learn the portrait currently on screen in that slot.
         */
        @JavascriptInterface
        fun teach(group: String, slot: Int, heroId: String) {
            val states = groups[group] ?: return
            if (slot !in states.indices) return
            val kind = if (group == "bans") "ban" else "pick"
            if (!onDraft) {
                main.post { toast("Not on the draft screen — nothing learned") }
                return
            }
            work.post {
                val s = states[slot]
                val fp = s.print
                val fresh = SystemClock.elapsedRealtime() - lastPrintAt < TEACH_MAX_AGE_MS
                if (fp != null && fresh) {
                    store.add(kind, heroId, fp)
                    s.confirmed = heroId
                    s.candidate = heroId
                    s.frames = STABLE_FRAMES
                    main.post { toast("Learned ${if (kind == "ban") "ban icon" else "portrait"}: $heroId") }
                }
            }
        }

        /** Player cleared a slot: forget what we had confirmed there. group "all" resets everything. */
        @JavascriptInterface
        fun clearSlot(group: String, slot: Int) {
            work.post {
                if (group == "all") resetAll() else groups[group]?.getOrNull(slot)?.reset()
            }
        }
    }

    // ---------------------------------------------------------------------------------------
    // Floating panel (main thread)
    // ---------------------------------------------------------------------------------------

    private fun dp(v: Float) = v * resources.displayMetrics.density

    private fun panelSize(): Pair<Int, Int> {
        val (w, h) = screenSize()
        val width = min((w * 0.42f).roundToInt(), dp(440f).roundToInt())
        val webHeight = (h * 0.72f).roundToInt()
        return width to webHeight
    }

    private fun headerButton(text: String, onClick: () -> Unit) = TextView(this).apply {
        this.text = text
        setTextColor(Color.rgb(229, 231, 235))
        textSize = 15f
        gravity = Gravity.CENTER
        val pad = dp(8f).roundToInt()
        setPadding(pad, pad / 2, pad, pad / 2)
        setOnClickListener { onClick() }
    }

    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
    private fun showPanel() {
        val (width, webHeight) = panelSize()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                setColor(Color.argb(238, 11, 15, 25))
                cornerRadius = dp(12f)
                setStroke(dp(1f).roundToInt(), Color.argb(120, 34, 211, 238))
            }
            clipToOutline = true
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val p = dp(6f).roundToInt()
            setPadding(p * 2, p, p, p)
        }
        val title = TextView(this).apply {
            text = "⚔ HUD"
            setTextColor(Color.rgb(245, 158, 11))
            textSize = 13f
        }
        val status = TextView(this).apply {
            text = "starting…"
            setTextColor(Color.rgb(156, 163, 175))
            textSize = 11f
            setPadding(dp(8f).roundToInt(), 0, 0, 0)
            maxLines = 1
        }
        statusView = status
        header.addView(title)
        header.addView(status, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        collapseBtn = headerButton("▾") { setExpanded(!expanded) }
        header.addView(headerButton("⌖") { showCalibration() })
        header.addView(headerButton("⟲") {
            work.post { resetAll() }
            webView?.evaluateJavascript("typeof resetDraft==='function' && resetDraft()", null)
        })
        header.addView(collapseBtn)
        header.addView(headerButton("⇥") { dockToEdge() })
        header.addView(headerButton("✕") { stopSelf() })

        val web = WebView(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            addJavascriptInterface(Bridge(), "AndroidHud")
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String?) {
                    // Start the overlay in the page's own compact (PiP) layout.
                    view.evaluateJavascript(
                        "if(!document.body.classList.contains('compact-mode') && typeof toggleCompactMode==='function') toggleCompactMode();",
                        null
                    )
                    work.post {
                        val snapshot = snapshot()
                        main.post { pushDraft(snapshot) }
                    }
                }
            }
            loadUrl("file:///android_asset/index.html")
        }
        webView = web

        root.addView(header, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(web, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, webHeight))

        val params = WindowManager.LayoutParams(
            width,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            // Default: horizontally centred near the top, away from both teams' pick columns.
            x = (screenSize().first - width) / 2
            y = dp(8f).roundToInt()
        }
        panelParams = params

        // Drag the panel by its header.
        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0
        header.setOnTouchListener { _, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX; downY = e.rawY; startX = params.x; startY = params.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (e.rawX - downX).roundToInt()
                    params.y = startY + (e.rawY - downY).roundToInt()
                    if (abs(e.rawX - downX) + abs(e.rawY - downY) > dp(4f)) {
                        runCatching { wm.updateViewLayout(root, params) }
                    }
                    true
                }
                else -> false
            }
        }

        wm.addView(root, params)
        panel = root
    }

    private fun relayoutPanel() {
        val root = panel ?: return
        val params = panelParams ?: return
        val (width, webHeight) = panelSize()
        params.width = width
        val (sw, sh) = screenSize()
        params.x = params.x.coerceIn(0, max(0, sw - width))
        params.y = params.y.coerceIn(0, max(0, sh - dp(40f).roundToInt()))
        webView?.layoutParams = webView?.layoutParams?.apply { height = webHeight }
        runCatching { wm.updateViewLayout(root, params) }
        placeEdgeTab()
    }

    /** Window flags for the panel: never steal focus when collapsed, ignore touches when docked. */
    private fun applyPanelFlags() {
        val root = panel ?: return
        val params = panelParams ?: return
        var f = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        if (!expanded || docked) f = f or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        if (docked) f = f or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        params.flags = f
        runCatching { wm.updateViewLayout(root, params) }
    }

    private fun setExpanded(value: Boolean) {
        expanded = value
        webView?.visibility = if (value) View.VISIBLE else View.GONE
        collapseBtn?.text = if (value) "▾" else "▸"
        applyPanelFlags()
    }

    // ---------------------------------------------------------------------------------------
    // Edge dock: hide the panel into a small tab on the side of the screen (main thread)
    // ---------------------------------------------------------------------------------------

    private fun edgeTabBackground() = GradientDrawable().apply {
        setColor(Color.argb(225, 11, 15, 25))
        setStroke(dp(1f).roundToInt(), Color.argb(150, 245, 158, 11))
        val r = dp(14f)
        // Round only the side facing the middle of the screen.
        cornerRadii = if (edgeOnRight) floatArrayOf(r, r, 0f, 0f, 0f, 0f, r, r)
        else floatArrayOf(0f, 0f, r, r, r, r, 0f, 0f)
    }

    private fun updateEdgeTabLabel() {
        edgeTab?.text = if (detectedCount > 0) "⚔\n$detectedCount" else "⚔"
    }

    private fun placeEdgeTab() {
        val tab = edgeTab ?: return
        val params = edgeParams ?: return
        val (sw, sh) = screenSize()
        params.x = if (edgeOnRight) sw - params.width else 0
        params.y = params.y.coerceIn(0, max(0, sh - params.height))
        tab.background = edgeTabBackground()
        runCatching { wm.updateViewLayout(tab, params) }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun dockToEdge() {
        if (docked) return
        docked = true
        panel?.visibility = View.GONE
        applyPanelFlags()

        val (sw, sh) = screenSize()
        // Dock to the edge nearest the panel (left by default, away from the enemy pick column).
        edgeOnRight = (panelParams?.x ?: 0) + (panelParams?.width ?: 0) / 2 > sw * 0.75f

        val tab = TextView(this).apply {
            setTextColor(Color.rgb(245, 158, 11))
            textSize = 13f
            gravity = Gravity.CENTER
            background = edgeTabBackground()
        }
        edgeTab = tab
        updateEdgeTabLabel()

        val w = dp(30f).roundToInt()
        val h = dp(60f).roundToInt()
        val params = WindowManager.LayoutParams(
            w, h,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = if (edgeOnRight) sw - w else 0
            y = (sh - h) / 2
        }
        edgeParams = params

        // Tap: bring the HUD back. Drag: move the tab; it snaps to the nearest side on release.
        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0; var moved = false
        tab.setOnTouchListener { _, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX; downY = e.rawY; startX = params.x; startY = params.y; moved = false
                }
                MotionEvent.ACTION_MOVE -> {
                    if (abs(e.rawX - downX) + abs(e.rawY - downY) > dp(6f)) moved = true
                    if (moved) {
                        params.x = startX + (e.rawX - downX).roundToInt()
                        params.y = startY + (e.rawY - downY).roundToInt()
                        runCatching { wm.updateViewLayout(tab, params) }
                    }
                }
                MotionEvent.ACTION_UP -> {
                    if (moved) {
                        edgeOnRight = e.rawX > screenSize().first / 2f
                        placeEdgeTab()
                    } else {
                        undock()
                    }
                }
            }
            true
        }
        wm.addView(tab, params)
    }

    private fun undock() {
        if (!docked) return
        docked = false
        edgeTab?.let { runCatching { wm.removeView(it) } }
        edgeTab = null
        if (calibrationRoot == null) panel?.visibility = View.VISIBLE
        applyPanelFlags()
    }

    private fun setStatus(text: String) {
        if (text == lastStatus) return
        lastStatus = text
        statusView?.text = text
    }

    // ---------------------------------------------------------------------------------------
    // Calibration (main thread)
    // ---------------------------------------------------------------------------------------

    private fun showCalibration() {
        if (calibrationRoot != null) return
        val (sw, sh) = screenSize()
        val loc = IntArray(2) // the overlay's offset from the physical screen (cutouts), known after layout
        fun toFraction(b: RectF) = RectF(
            ((b.left + loc[0]) / sw).coerceIn(0f, 1f), ((b.top + loc[1]) / sh).coerceIn(0f, 1f),
            ((b.right + loc[0]) / sw).coerceIn(0f, 1f), ((b.bottom + loc[1]) / sh).coerceIn(0f, 1f)
        )

        val touched = mutableSetOf(HudPrefs.REGIONS.first().id)
        val initial = HudPrefs.REGIONS.associate { r ->
            val f = HudPrefs.rect(this, r)
            r.id to RectF(f.left * sw, f.top * sh, f.right * sw, f.bottom * sh)
        }
        val calib = CalibrationView(this, initial) { id, box ->
            touched += id
            pendingRects[id] = toFraction(box)
        }
        calib.threshold = threshold
        calibView = calib
        debugMode = true

        val root = FrameLayout(this)
        root.addView(calib, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        calib.post {
            calib.getLocationOnScreen(loc)
            calib.boxes.values.forEach { it.offset(-loc[0].toFloat(), -loc[1].toFloat()) }
            touched.forEach { pendingRects[it] = toFraction(calib.boxes.getValue(it)) }
            calib.invalidate()
        }

        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = GradientDrawable().apply { setColor(Color.argb(230, 11, 15, 25)); cornerRadius = dp(10f) }
        }

        // Region tabs: choose which box to drag.
        val tabs = mutableMapOf<String, TextView>()
        fun selectTab(id: String) {
            calib.activeId = id
            touched += id
            pendingRects[id] = toFraction(calib.boxes.getValue(id))
            tabs.forEach { (tid, tv) ->
                val r = HudPrefs.REGIONS.first { it.id == tid }
                tv.setTextColor(if (tid == id) r.color else Color.rgb(156, 163, 175))
            }
        }
        for (r in HudPrefs.REGIONS) {
            val tv = headerButton(r.label) { selectTab(r.id) }.apply { textSize = 12f }
            if (r.kind == "marker") tv.setOnLongClickListener {
                HudPrefs.clearRect(this, r)
                HudPrefs.markerFile(this).delete()
                markerRef = null
                touched -= r.id
                toast("Draft marker removed — the HUD now reads every screen")
                true
            }
            tabs[r.id] = tv
            bar.addView(tv)
        }
        selectTab(HudPrefs.REGIONS.first().id)

        // Match threshold: lower = fills more eagerly, higher = fewer wrong fills.
        val thrLabel = headerButton("") {}.apply { textSize = 12f }
        fun showThr() { thrLabel.text = "match ≥ %.2f".format(threshold) }
        showThr()
        bar.addView(headerButton("−") { threshold = (threshold - 0.02f).coerceAtLeast(0.5f); calib.threshold = threshold; showThr() })
        bar.addView(thrLabel)
        bar.addView(headerButton("+") { threshold = (threshold + 0.02f).coerceAtMost(0.98f); calib.threshold = threshold; showThr() })

        bar.addView(headerButton("Cancel") {
            threshold = HudPrefs.threshold(this)
            removeCalibration()
        }.apply { textSize = 12f })
        bar.addView(headerButton("Save") {
            for (r in HudPrefs.REGIONS) {
                if (r.id in touched) HudPrefs.saveRect(this, r, toFraction(calib.boxes.getValue(r.id)))
            }
            HudPrefs.saveThreshold(this, threshold)
            var msg = "Calibration saved"
            if (HudPrefs.MARKER.id in touched) {
                // The marker's current look becomes the "this is a draft" reference.
                val fp = lastMarkerPrint
                if (fp == null || fp.isBlank) {
                    HudPrefs.clearRect(this, HudPrefs.MARKER)
                    msg = "Saved — but the draft marker spot is too plain; pick a more detailed spot"
                } else {
                    Fingerprint.write(fp.vec, HudPrefs.markerFile(this))
                    markerRef = fp.vec
                    lastDraftSeenAt = 0L
                }
            }
            work.post { resetAll() }
            removeCalibration()
            toast(msg)
        }.apply { textSize = 12f; setTextColor(Color.rgb(245, 158, 11)) })
        val buttons = bar
        root.addView(
            buttons,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                bottomMargin = dp(16f).roundToInt()
            }
        )

        val params = WindowManager.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        panel?.visibility = View.GONE
        wm.addView(root, params)
        calibrationRoot = root
    }

    private fun removeCalibration() {
        debugMode = false
        pendingRects.clear()
        calibView = null
        calibrationRoot?.let { runCatching { wm.removeView(it) } }
        calibrationRoot = null
        if (!docked) panel?.visibility = View.VISIBLE
    }

    private fun toast(msg: String) {
        Toast.makeText(applicationContext, msg, Toast.LENGTH_SHORT).show()
    }
}
