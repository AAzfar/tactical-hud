package com.tacticalhud.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Moving learned portraits in and out of the app: zip backup / restore (to survive a reinstall
 * or share a trained set with a friend) and importing hero icon images as starting templates.
 */
object LearnedData {
    private const val MAX_ENTRY_BYTES = 64 * 1024
    private const val MAX_ENTRIES = 5000

    /** Writes every learned template into a zip. Returns how many were written. */
    fun backup(ctx: Context, out: OutputStream): Int {
        val files = TemplateStore.dirFor(ctx).listFiles { f -> TemplateStore.FILE_NAME.matches(f.name) }.orEmpty()
        ZipOutputStream(out.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry("README.txt"))
            zip.write("Tactical HUD learned portraits (${files.size} templates). Restore from the app's Learned menu.\n".toByteArray())
            zip.closeEntry()
            for (f in files) {
                zip.putNextEntry(ZipEntry("templates/${f.name}"))
                f.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
        return files.size
    }

    /**
     * Adds templates from a backup zip (existing ones are kept). Only plain template file names
     * are accepted, so a crafted zip cannot write anywhere else. Returns how many were added.
     */
    fun restore(ctx: Context, input: InputStream): Int {
        val dir = TemplateStore.dirFor(ctx).apply { mkdirs() }
        var added = 0
        var seen = 0
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val e = zip.nextEntry ?: break
                if (++seen > MAX_ENTRIES) break
                val name = e.name.substringAfterLast('/')
                if (e.isDirectory || !TemplateStore.FILE_NAME.matches(name)) continue
                val bytes = readCapped(zip) ?: continue
                val target = File(dir, name)
                if (!target.exists()) {
                    target.writeBytes(bytes)
                    // Drop anything that is not a valid fingerprint.
                    if (Fingerprint.read(target) == null) target.delete() else added++
                }
            }
        }
        return added
    }

    private fun readCapped(input: InputStream): ByteArray? {
        val buf = ByteArray(8192)
        val out = java.io.ByteArrayOutputStream()
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            out.write(buf, 0, n)
            if (out.size() > MAX_ENTRY_BYTES) return null
        }
        return out.toByteArray()
    }

    private fun normalize(s: String) = s.lowercase().replace(Regex("[^a-z0-9]"), "")

    /** Hero lookup (normalized id or name → id), read from the bundled HUD page so it never drifts. */
    fun knownHeroes(ctx: Context): Map<String, String> =
        parseHeroes(ctx.assets.open("index.html").bufferedReader().use { it.readText() })

    /** Pulls `{ id: "...", name: "..." }` hero entries out of the HUD page. */
    fun parseHeroes(html: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        Regex("""\{ id: "([a-z0-9]+)", name: "([^"]+)"""").findAll(html).forEach { m ->
            val (id, name) = m.destructured
            map[normalize(id)] = id
            map[normalize(name)] = id
        }
        return map
    }

    /** Hero id for an icon file name like "Yu Zhong.png", "x.borg_icon.webp" or "chang'e-portrait.jpg". */
    fun heroForFileName(fileName: String, heroes: Map<String, String>): String? {
        val base = normalize(fileName.substringBeforeLast('.'))
        heroes[base]?.let { return it }
        val trimmed = base.replace(Regex("(icon|portrait|avatar|head|square|mlbb|hero|\\d+)+$"), "")
            .replace(Regex("^(icon|portrait|avatar|hero|mlbb)+"), "")
        return heroes[trimmed]
    }

    class ImportResult(val imported: List<String>, val unknown: List<String>, val failed: List<String>)

    /** Turns each picked image into a learned template of [kind] ("pick" or "ban"). */
    fun importIcons(ctx: Context, uris: List<Uri>, kind: String): ImportResult {
        val heroes = knownHeroes(ctx)
        val store = TemplateStore.forContext(ctx)
        val imported = mutableListOf<String>()
        val unknown = mutableListOf<String>()
        val failed = mutableListOf<String>()
        for (uri in uris) {
            val name = displayName(ctx, uri) ?: uri.lastPathSegment ?: "?"
            val hero = heroForFileName(name, heroes)
            if (hero == null) {
                unknown += name
                continue
            }
            val bmp = decode(ctx, uri)
            if (bmp == null) {
                failed += name
                continue
            }
            val fp = Fingerprint.of(bmp)
            bmp.recycle()
            if (fp.isBlank) failed += name else {
                store.add(kind, hero, fp)
                imported += hero
            }
        }
        return ImportResult(imported, unknown, failed)
    }

    private fun displayName(ctx: Context, uri: Uri): String? =
        ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }

    /** Decodes at a small size and flattens transparency onto black (like the dark draft UI). */
    private fun decode(ctx: Context, uri: Uri): Bitmap? = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= 96 && bounds.outHeight / (sample * 2) >= 96) sample *= 2
        val raw = ctx.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        }
        raw?.let {
            val flat = Bitmap.createBitmap(it.width, it.height, Bitmap.Config.ARGB_8888)
            Canvas(flat).apply { drawColor(Color.BLACK); drawBitmap(it, 0f, 0f, null) }
            it.recycle()
            flat
        }
    } catch (_: Exception) {
        null
    }
}
