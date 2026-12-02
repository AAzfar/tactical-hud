package com.tacticalhud.app

import android.graphics.Bitmap
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import kotlin.math.sqrt

/**
 * A portrait fingerprint: the slot image shrunk to SIZE x SIZE RGB, mean-centred and
 * L2-normalised, so the dot product of two fingerprints is their normalised cross-correlation
 * (1.0 = identical, robust to overall brightness shifts).
 */
class Fingerprint(val vec: FloatArray, val contrast: Float) {
    /** Empty pick slots are near-uniform; real portraits have plenty of contrast. */
    val isBlank: Boolean get() = contrast < BLANK_CONTRAST

    fun similarity(other: FloatArray): Float {
        var s = 0f
        for (i in vec.indices) s += vec[i] * other[i]
        return s
    }

    companion object {
        const val SIZE = 24
        const val LEN = SIZE * SIZE * 3
        private const val BLANK_CONTRAST = 14f

        fun write(vec: FloatArray, f: File) {
            DataOutputStream(f.outputStream().buffered()).use { out ->
                out.writeInt(vec.size)
                vec.forEach { out.writeFloat(it) }
            }
        }

        /** Reads a stored fingerprint vector, or null if missing / corrupt. */
        fun read(f: File): FloatArray? = try {
            DataInputStream(f.inputStream().buffered()).use { inp ->
                val n = inp.readInt()
                if (n != LEN) null else FloatArray(n) { inp.readFloat() }
            }
        } catch (_: Exception) {
            null
        }

        /** Left-right mirror of a fingerprint (ally cards may face the other way). */
        fun mirror(v: FloatArray): FloatArray {
            val out = FloatArray(v.size)
            for (y in 0 until SIZE) for (x in 0 until SIZE) for (c in 0 until 3) {
                out[(y * SIZE + (SIZE - 1 - x)) * 3 + c] = v[(y * SIZE + x) * 3 + c]
            }
            return out
        }

        fun of(cell: Bitmap): Fingerprint {
            val small = Bitmap.createScaledBitmap(cell, SIZE, SIZE, true)
            val px = IntArray(SIZE * SIZE)
            small.getPixels(px, 0, SIZE, 0, 0, SIZE, SIZE)
            if (small !== cell) small.recycle()

            val v = FloatArray(LEN)
            var sum = 0f
            for (i in px.indices) {
                val c = px[i]
                v[i * 3] = ((c shr 16) and 0xFF).toFloat()
                v[i * 3 + 1] = ((c shr 8) and 0xFF).toFloat()
                v[i * 3 + 2] = (c and 0xFF).toFloat()
                sum += v[i * 3] + v[i * 3 + 1] + v[i * 3 + 2]
            }
            val mean = sum / LEN
            var sq = 0f
            for (i in v.indices) {
                v[i] -= mean
                sq += v[i] * v[i]
            }
            val std = sqrt(sq / LEN)
            val norm = sqrt(sq).takeIf { it > 1e-6f } ?: 1f
            for (i in v.indices) v[i] /= norm
            return Fingerprint(v, std)
        }
    }
}

/**
 * Learned hero portraits, stored on disk as `<kind>__<heroId>__<timestamp>.fp` files
 * (kind = "pick" for draft cards, "ban" for ban icons; v1 files without a kind are picks).
 * Templates are added whenever the player corrects or confirms a slot in the HUD.
 */
class TemplateStore(private val dir: File) {
    private class Template(val kind: String, val heroId: String, val vec: FloatArray, val file: File) {
        val mirrored: FloatArray by lazy { Fingerprint.mirror(vec) }
    }

    private val templates = mutableListOf<Template>()

    init {
        load()
    }

    @Synchronized
    fun load() {
        templates.clear()
        dir.mkdirs()
        dir.listFiles { f -> f.name.endsWith(".fp") }?.sortedBy { it.name.substringAfterLast("__") }?.forEach { f ->
            try {
                val parts = f.name.removeSuffix(".fp").split("__")
                val (kind, hero) = when (parts.size) {
                    3 -> parts[0] to parts[1]
                    2 -> "pick" to parts[0]
                    else -> return@forEach
                }
                val v = Fingerprint.read(f)
                if (v == null) f.delete() else templates += Template(kind, hero, v, f)
            } catch (_: Exception) {
                f.delete()
            }
        }
    }

    @Synchronized
    fun add(kind: String, heroId: String, fp: Fingerprint) {
        val id = heroId.lowercase().replace(Regex("[^a-z0-9-]"), "")
        if (id.isEmpty() || fp.isBlank) return
        // Skip near-duplicates of what we already know for this hero.
        if (templates.any { it.kind == kind && it.heroId == id && fp.similarity(it.vec) > 0.97f }) return

        // nanoTime keeps names unique when many icons are imported in the same millisecond.
        val f = File(dir, "${kind}__${id}__${System.currentTimeMillis()}${System.nanoTime() % 1000}.fp")
        Fingerprint.write(fp.vec, f)
        templates += Template(kind, id, fp.vec, f)

        // Keep at most MAX_PER_HERO samples per hero and kind (drop the oldest).
        val mine = templates.filter { it.kind == kind && it.heroId == id }
        if (mine.size > MAX_PER_HERO) {
            mine.take(mine.size - MAX_PER_HERO).forEach { old ->
                old.file.delete()
                templates.remove(old)
            }
        }
    }

    /**
     * Best matching hero of [kind] and its score, or null when nothing of that kind is learned.
     * With [allowMirror], a left-right flipped template also counts (ally cards may face the other way).
     */
    @Synchronized
    fun best(kind: String, fp: Fingerprint, allowMirror: Boolean = false): Pair<String, Float>? {
        var bestId: String? = null
        var bestScore = -1f
        for (t in templates) {
            if (t.kind != kind) continue
            var s = fp.similarity(t.vec)
            if (allowMirror) s = maxOf(s, fp.similarity(t.mirrored))
            if (s > bestScore) {
                bestScore = s
                bestId = t.heroId
            }
        }
        return bestId?.let { it to bestScore }
    }

    @Synchronized
    fun heroCount(kind: String = "pick"): Int = templates.filter { it.kind == kind }.map { it.heroId }.toSet().size

    @Synchronized
    fun clear() {
        templates.forEach { it.file.delete() }
        templates.clear()
    }

    companion object {
        private const val MAX_PER_HERO = 6
        /** File names a learned template may have (v2 with kind, or v1 legacy). */
        val FILE_NAME = Regex("""^((pick|ban)__)?[a-z0-9-]+__\d+\.fp$""")
        fun dirFor(ctx: android.content.Context) = File(ctx.filesDir, "templates")
        fun forContext(ctx: android.content.Context) = TemplateStore(dirFor(ctx))
    }
}
