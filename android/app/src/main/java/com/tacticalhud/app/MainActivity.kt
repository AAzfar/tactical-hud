package com.tacticalhud.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import kotlin.math.roundToInt

/**
 * Launcher screen: the full web HUD plus controls to start / stop the background overlay.
 */
class MainActivity : Activity() {

    private companion object {
        const val REQ_CAPTURE = 7
        const val REQ_NOTIF = 8
        const val REQ_BACKUP = 9
        const val REQ_RESTORE = 10
        const val REQ_ICONS = 11
    }

    /** Template kind chosen for the next icon import ("pick" or "ban"). */
    private var iconKind = "pick"

    private lateinit var statusText: TextView
    private lateinit var startBtn: TextView

    private fun dp(v: Float) = (v * resources.displayMetrics.density).roundToInt()

    private fun pill(text: String, accent: Int, onClick: () -> Unit) = TextView(this).apply {
        this.text = text
        setTextColor(accent)
        textSize = 13f
        gravity = Gravity.CENTER
        setPadding(dp(14f), dp(8f), dp(14f), dp(8f))
        background = GradientDrawable().apply {
            setColor(Color.argb(40, Color.red(accent), Color.green(accent), Color.blue(accent)))
            setStroke(dp(1f), Color.argb(140, Color.red(accent), Color.green(accent), Color.blue(accent)))
            cornerRadius = dp(10f).toFloat()
        }
        setOnClickListener { onClick() }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(11, 15, 25)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(11, 15, 25))
        }

        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12f), dp(10f), dp(12f), dp(10f))
        }
        statusText = TextView(this).apply {
            setTextColor(Color.rgb(156, 163, 175))
            textSize = 12f
        }
        startBtn = pill("▶ Start auto-detect", Color.rgb(245, 158, 11)) { toggleService() }
        val learnBtn = pill("Learned", Color.rgb(34, 211, 238)) { showLearnedMenu() }

        bar.addView(statusText, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        bar.addView(learnBtn)
        bar.addView(startBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            leftMargin = dp(8f)
        })

        val web = WebView(this).apply {
            setBackgroundColor(Color.rgb(11, 15, 25))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            loadUrl("file:///android_asset/index.html")
        }

        root.addView(bar)
        root.addView(web, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        refreshUi()
    }

    private fun refreshUi() {
        val running = HudService.isRunning
        val learned = TemplateStore.forContext(this).heroCount()
        startBtn.text = if (running) "■ Stop" else "▶ Start auto-detect"
        statusText.text = when {
            running -> "Running in background · $learned heroes learned"
            learned == 0 -> "Not running · no portraits learned yet"
            else -> "Not running · $learned heroes learned"
        }
    }

    private fun toggleService() {
        if (HudService.isRunning) {
            startService(Intent(this, HudService::class.java).setAction(HudService.ACTION_STOP))
            statusText.postDelayed({ refreshUi() }, 300)
            return
        }
        if (!Settings.canDrawOverlays(this)) {
            AlertDialog.Builder(this)
                .setTitle("Allow display over other apps")
                .setMessage("Tactical HUD floats on top of Mobile Legends. Enable \"Display over other apps\" for Tactical HUD, then come back and tap Start again.")
                .setPositiveButton("Open settings") { _, _ ->
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                }
                .setNegativeButton("Cancel", null)
                .show()
            return
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_NOTIF)
            return // continue in onRequestPermissionsResult
        }
        requestCapture()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // The notification is optional; carry on either way.
        if (requestCode == REQ_NOTIF) requestCapture()
    }

    private fun requestCapture() {
        val mpm = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        @Suppress("DEPRECATION")
        startActivityForResult(mpm.createScreenCaptureIntent(), REQ_CAPTURE)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQ_BACKUP, REQ_RESTORE, REQ_ICONS -> {
                if (resultCode == RESULT_OK && data != null) onLearnedFilePicked(requestCode, data)
                return
            }
        }
        if (requestCode != REQ_CAPTURE) return
        if (resultCode != RESULT_OK || data == null) {
            Toast.makeText(this, "Screen capture is needed to read enemy picks", Toast.LENGTH_LONG).show()
            return
        }
        startForegroundService(
            Intent(this, HudService::class.java)
                .putExtra(HudService.EXTRA_RESULT_CODE, resultCode)
                .putExtra(HudService.EXTRA_RESULT_DATA, data)
        )
        Toast.makeText(this, "HUD running — open Mobile Legends", Toast.LENGTH_LONG).show()
        statusText.postDelayed({ refreshUi() }, 500)
        moveTaskToBack(true)
    }

    // ---------------------------------------------------------------------------------------
    // Learned portraits: back up / restore / import icons / clear
    // ---------------------------------------------------------------------------------------

    private fun showLearnedMenu() {
        val store = TemplateStore.forContext(this)
        val picks = store.heroCount("pick")
        val bans = store.heroCount("ban")
        AlertDialog.Builder(this)
            .setTitle("Learned: $picks heroes (picks) · $bans (bans)")
            .setItems(
                arrayOf(
                    "Back up to a file…",
                    "Restore from a backup…",
                    "Import hero icons as draft portraits…",
                    "Import hero icons as ban icons…",
                    "How learning works",
                    "Clear everything learned"
                )
            ) { _, which ->
                when (which) {
                    0 -> pickBackupTarget()
                    1 -> pickFile(REQ_RESTORE, arrayOf("application/zip", "application/octet-stream"), multiple = false)
                    2 -> { iconKind = "pick"; pickFile(REQ_ICONS, arrayOf("image/*"), multiple = true) }
                    3 -> { iconKind = "ban"; pickFile(REQ_ICONS, arrayOf("image/*"), multiple = true) }
                    4 -> showLearningHelp()
                    5 -> confirmClearTemplates()
                }
            }
            .show()
    }

    private fun pickBackupTarget() {
        val stamp = java.text.SimpleDateFormat("yyyyMMdd-HHmm", java.util.Locale.US).format(java.util.Date())
        @Suppress("DEPRECATION")
        startActivityForResult(
            Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("application/zip")
                .putExtra(Intent.EXTRA_TITLE, "tacticalhud-learned-$stamp.zip"),
            REQ_BACKUP
        )
    }

    private fun pickFile(code: Int, types: Array<String>, multiple: Boolean) {
        @Suppress("DEPRECATION")
        startActivityForResult(
            Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType(if (types.size == 1) types[0] else "*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, types)
                .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, multiple),
            code
        )
    }

    /** File work runs off the UI thread; results come back as a dialog. */
    private fun onLearnedFilePicked(code: Int, data: Intent) {
        val uris = buildList {
            data.clipData?.let { c -> for (i in 0 until c.itemCount) add(c.getItemAt(i).uri) }
            if (isEmpty()) data.data?.let { add(it) }
        }
        if (uris.isEmpty()) return
        val kind = iconKind
        Toast.makeText(this, "Working…", Toast.LENGTH_SHORT).show()
        Thread {
            val message = try {
                when (code) {
                    REQ_BACKUP -> {
                        val n = contentResolver.openOutputStream(uris[0])?.use { LearnedData.backup(this, it) } ?: 0
                        "Backed up $n learned templates."
                    }
                    REQ_RESTORE -> {
                        val n = contentResolver.openInputStream(uris[0])?.use { LearnedData.restore(this, it) } ?: 0
                        "Restored $n templates (ones you already had were kept)."
                    }
                    else -> importIconsMessage(LearnedData.importIcons(this, uris, kind), kind)
                }
            } catch (e: Exception) {
                "Failed: ${e.message}"
            }
            runOnUiThread {
                if (HudService.isRunning) {
                    startService(Intent(this, HudService::class.java).setAction(HudService.ACTION_RELOAD_TEMPLATES))
                }
                refreshUi()
                AlertDialog.Builder(this).setMessage(message).setPositiveButton("OK", null).show()
            }
        }.start()
    }

    private fun importIconsMessage(r: LearnedData.ImportResult, kind: String): String = buildString {
        append("Imported ${r.imported.size} ${if (kind == "ban") "ban icons" else "draft portraits"}.")
        if (r.unknown.isNotEmpty()) {
            append("\n\nFile names that don't match a hero (rename to e.g. \"Yu Zhong.png\"):\n• ")
            append(r.unknown.take(15).joinToString("\n• "))
        }
        if (r.failed.isNotEmpty()) {
            append("\n\nCould not read:\n• ")
            append(r.failed.take(15).joinToString("\n• "))
        }
        if (r.imported.isNotEmpty()) {
            append("\n\nIcons rarely look exactly like the in-game draft art. Check the live readout in calibration (⌖); ")
            append("correcting a slot by hand still teaches the real look.")
        }
    }

    private fun showLearningHelp() {
        AlertDialog.Builder(this)
            .setTitle("How learning works")
            .setMessage(
                "• The HUD has no hero art built in. The first time a hero appears, fill that slot by hand " +
                    "in the floating HUD: the app saves what that slot looks like on screen.\n\n" +
                    "• Next time the same hero shows up in a pick slot, it is filled automatically. " +
                    "Ban icons are learned separately because they look different.\n\n" +
                    "• Set a Draft marker in calibration (⌖) so the app only reads and learns on the draft screen, " +
                    "and clears itself when a new draft starts.\n\n" +
                    "• Back up before uninstalling or switching signing keys: learned data is lost on uninstall."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun confirmClearTemplates() {
        AlertDialog.Builder(this)
            .setTitle("Clear everything learned?")
            .setMessage("Every learned portrait and ban icon is deleted. Back up first if you may want them again.")
            .setPositiveButton("Clear all") { _, _ ->
                TemplateStore.forContext(this).clear()
                if (HudService.isRunning) {
                    startService(Intent(this, HudService::class.java).setAction(HudService.ACTION_RELOAD_TEMPLATES))
                }
                refreshUi()
            }
            .setNegativeButton("Keep", null)
            .show()
    }
}
