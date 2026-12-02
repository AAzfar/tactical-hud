package com.tacticalhud.app

import android.content.Context
import android.graphics.RectF

/**
 * A strip of hero slots on the MLBB draft screen (or the single-cell draft marker).
 * [group] / [offset] say where its slots land in the web HUD (bans has 10 slots: 0-4 yours, 5-9 enemy's).
 * [kind] chooses which learned templates it matches against: pick cards and ban icons look different;
 * "marker" is a fixed piece of draft-screen UI used to tell whether a draft is on screen at all.
 */
data class Region(
    val id: String,
    val label: String,
    val vertical: Boolean,
    val group: String,
    val offset: Int,
    val kind: String,
    val color: Int,
    val default: RectF,
    val slots: Int = 5,
)

/** Persisted settings: where each slot strip sits on screen (as screen fractions) and the match threshold. */
object HudPrefs {
    private const val NAME = "hud_prefs"
    const val SLOTS_PER_REGION = 5
    const val DEFAULT_THRESHOLD = 0.82f

    val REGIONS = listOf(
        // Best guesses for MLBB's ranked draft screen; calibrate to fix.
        Region("enemy", "Enemy picks", true, "enemy", 0, "pick", 0xFFF43F5E.toInt(), RectF(0.865f, 0.13f, 0.985f, 0.93f)),
        Region("ally", "Your picks", true, "ally", 0, "pick", 0xFF10B981.toInt(), RectF(0.015f, 0.13f, 0.135f, 0.93f)),
        Region("banA", "Your bans", false, "bans", 0, "ban", 0xFF22D3EE.toInt(), RectF(0.03f, 0.015f, 0.30f, 0.095f)),
        Region("banE", "Enemy bans", false, "bans", 5, "ban", 0xFFF59E0B.toInt(), RectF(0.70f, 0.015f, 0.97f, 0.095f)),
        Region("marker", "Draft marker", false, "", 0, "marker", 0xFFA78BFA.toInt(), RectF(0.44f, 0.02f, 0.56f, 0.10f), slots = 1),
    )

    /** Regions that hold hero slots (everything except the draft marker). */
    val SLOT_REGIONS = REGIONS.filter { it.kind != "marker" }
    val MARKER = REGIONS.first { it.kind == "marker" }

    /** How closely the marker area must match the saved draft-screen reference. */
    const val MARKER_THRESHOLD = 0.80f

    val GROUP_SIZES = mapOf("enemy" to 5, "ally" to 5, "bans" to 10)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    /** v1 stored only the enemy column under unprefixed keys; keep reading it. */
    private fun key(id: String, k: String) = if (id == "enemy") k else "${id}_$k"

    fun rect(ctx: Context, r: Region): RectF {
        val p = prefs(ctx)
        if (!p.contains(key(r.id, "l"))) return RectF(r.default)
        return RectF(
            p.getFloat(key(r.id, "l"), 0f), p.getFloat(key(r.id, "t"), 0f),
            p.getFloat(key(r.id, "r"), 1f), p.getFloat(key(r.id, "b"), 1f)
        )
    }

    fun saveRect(ctx: Context, r: Region, f: RectF) {
        prefs(ctx).edit()
            .putFloat(key(r.id, "l"), f.left).putFloat(key(r.id, "t"), f.top)
            .putFloat(key(r.id, "r"), f.right).putFloat(key(r.id, "b"), f.bottom)
            .apply()
    }

    fun clearRect(ctx: Context, r: Region) {
        prefs(ctx).edit()
            .remove(key(r.id, "l")).remove(key(r.id, "t")).remove(key(r.id, "r")).remove(key(r.id, "b"))
            .apply()
    }

    fun isCalibrated(ctx: Context, r: Region): Boolean = prefs(ctx).contains(key(r.id, "l"))

    /** Bans and the marker are only read once the player has placed their boxes. */
    fun isActive(ctx: Context, r: Region): Boolean = r.kind == "pick" || isCalibrated(ctx, r)

    /** Reference fingerprint of the draft marker, captured when calibration is saved. */
    fun markerFile(ctx: Context) = java.io.File(ctx.filesDir, "draft_marker.fp")

    fun threshold(ctx: Context): Float = prefs(ctx).getFloat("threshold", DEFAULT_THRESHOLD)

    fun saveThreshold(ctx: Context, v: Float) {
        prefs(ctx).edit().putFloat("threshold", v.coerceIn(0.5f, 0.98f)).apply()
    }
}
