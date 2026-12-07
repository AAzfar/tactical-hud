package com.tacticalhud.app

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** What the scanner saw in one slot during the last scan (shown while calibrating). */
/** [note] replaces the hero line when set (used by the draft marker: "draft ✓ 0.93"). */
class SlotDebug(val thumb: Bitmap?, val hero: String?, val score: Float, val blank: Boolean, val note: String? = null, val good: Boolean = false)

/**
 * Full-screen, mostly transparent overlay drawn on top of the live game.
 * One box per [Region]; the active one can be dragged / resized and is split into 5 slots.
 * Next to each slot it shows the captured thumbnail, best match and score from the live scanner.
 *
 * Everything except the thin box outline is drawn OUTSIDE the boxes, because with full-screen
 * capture this overlay is itself captured and would otherwise pollute the slot crops.
 * Boxes are kept in this view's pixel coordinates; the service converts them to screen fractions.
 */
@SuppressLint("ViewConstructor")
class CalibrationView(
    ctx: Context,
    initial: Map<String, RectF>,
    private val onBoxChanged: (regionId: String, box: RectF) -> Unit,
) : View(ctx) {
    val boxes: MutableMap<String, RectF> = initial.mapValues { RectF(it.value) }.toMutableMap()
    var activeId: String = HudPrefs.REGIONS.first().id
        set(value) {
            field = value
            invalidate()
        }
    var threshold: Float = HudPrefs.DEFAULT_THRESHOLD
        set(value) {
            field = value
            invalidate()
        }

    private var debug: Map<String, List<SlotDebug>> = emptyMap()

    private val density = resources.displayMetrics.density
    private val handleR = 16 * density
    private val minSize = 24 * density

    private val shade = Paint().apply { color = Color.argb(70, 0, 0, 0) }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val tick = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f * density }
    private val handle = Paint(Paint.ANTI_ALIAS_FLAG)
    private val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textSize = 11 * density; setShadowLayer(4f, 0f, 0f, Color.BLACK)
    }
    private val chip = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(215, 11, 15, 25) }
    private val thumbFrame = Paint().apply { style = Paint.Style.STROKE; strokeWidth = density; color = Color.GRAY }

    private enum class Drag { NONE, MOVE, TL, TR, BL, BR }
    private var drag = Drag.NONE
    private var lastX = 0f
    private var lastY = 0f

    private fun region(id: String) = HudPrefs.REGIONS.first { it.id == id }

    fun setDebug(d: Map<String, List<SlotDebug>>) {
        debug = d
        invalidate()
    }

    private fun cells(r: Region, box: RectF): List<RectF> = (0 until r.slots).map { i ->
        if (r.vertical) {
            val h = box.height() / r.slots
            RectF(box.left, box.top + h * i, box.right, box.top + h * (i + 1))
        } else {
            val w = box.width() / r.slots
            RectF(box.left + w * i, box.top, box.left + w * (i + 1), box.bottom)
        }
    }

    override fun onDraw(canvas: Canvas) {
        val active = boxes[activeId] ?: return
        // Dim everything except the active box.
        canvas.drawRect(0f, 0f, width.toFloat(), active.top, shade)
        canvas.drawRect(0f, active.bottom, width.toFloat(), height.toFloat(), shade)
        canvas.drawRect(0f, active.top, active.left, active.bottom, shade)
        canvas.drawRect(active.right, active.top, width.toFloat(), active.bottom, shade)

        for (r in HudPrefs.REGIONS) {
            val box = boxes[r.id] ?: continue
            val isActive = r.id == activeId
            stroke.color = if (isActive) r.color else Color.argb(110, Color.red(r.color), Color.green(r.color), Color.blue(r.color))
            stroke.strokeWidth = (if (isActive) 2f else 1f) * density
            canvas.drawRect(box, stroke)

            // Slot boundaries as short ticks on the outside of the box only.
            tick.color = stroke.color
            val cs = cells(r, box)
            for (i in 1 until cs.size) {
                if (r.vertical) {
                    val y = cs[i].top
                    canvas.drawLine(box.left - 8 * density, y, box.left, y, tick)
                    canvas.drawLine(box.right, y, box.right + 8 * density, y, tick)
                } else {
                    val x = cs[i].left
                    canvas.drawLine(x, box.top - 8 * density, x, box.top, tick)
                    canvas.drawLine(x, box.bottom, x, box.bottom + 8 * density, tick)
                }
            }
            if (!isActive) continue

            handle.color = r.color
            listOf(box.left to box.top, box.right to box.top, box.left to box.bottom, box.right to box.bottom)
                .forEach { (x, y) -> canvas.drawCircle(x, y, handleR * 0.55f, handle) }

            drawDebug(canvas, r, cs)
        }

        val r = region(activeId)
        val hint = if (r.kind == "marker") "Put the DRAFT MARKER on something that only the draft screen shows (e.g. the BAN/PICK banner)"
        else "Drag the ${r.label.uppercase()} box over its ${r.slots} slots · readout shows what the scanner sees"
        val hw = label.measureText(hint)
        canvas.drawRoundRect((width - hw) / 2f - 8 * density, 6 * density, (width + hw) / 2f + 8 * density, 26 * density, 6 * density, 6 * density, chip)
        canvas.drawText(hint, (width - hw) / 2f, 20 * density, label)
    }

    /** Thumbnail + best match + score next to every slot of the active box, outside the box. */
    private fun drawDebug(canvas: Canvas, r: Region, cs: List<RectF>) {
        val list = debug[r.id]
        val box = boxes[r.id] ?: return
        val thumb = 30 * density
        val gap = 10 * density
        val textW = 96 * density
        for ((i, cell) in cs.withIndex()) {
            val d = list?.getOrNull(i)
            val line1 = if (r.slots == 1) r.label else "${r.label.first()}${i + 1}"
            val line2: String
            val color: Int
            when {
                d == null -> { line2 = "no frame yet"; color = Color.GRAY }
                d.note != null -> { line2 = d.note; color = if (d.good) Color.rgb(52, 211, 153) else Color.rgb(245, 158, 11) }
                d.blank -> { line2 = "empty"; color = Color.GRAY }
                d.hero == null -> { line2 = "nothing learned"; color = Color.rgb(245, 158, 11) }
                d.score >= threshold -> { line2 = "${d.hero} ${"%.2f".format(d.score)} ✓"; color = Color.rgb(52, 211, 153) }
                else -> { line2 = "? ${d.hero} ${"%.2f".format(d.score)}"; color = Color.rgb(245, 158, 11) }
            }

            // Place the readout on whichever side of the box has more room.
            val left: Float
            val top: Float
            if (r.vertical) {
                val onLeft = box.left > width - box.right
                left = if (onLeft) box.left - gap - thumb - textW else box.right + gap
                top = cell.centerY() - thumb / 2
            } else {
                left = cell.left
                top = box.bottom + gap + i % 2 * (thumb + 4 * density) // stagger so labels don't overlap
            }
            val chipW = thumb + textW
            canvas.drawRoundRect(left, top, left + chipW, top + thumb, 5 * density, 5 * density, chip)
            val tRect = RectF(left, top, left + thumb, top + thumb)
            d?.thumb?.let { canvas.drawBitmap(it, null, tRect, null) }
            canvas.drawRect(tRect, thumbFrame)
            label.color = Color.WHITE
            canvas.drawText(line1, left + thumb + 5 * density, top + 12 * density, label)
            label.color = color
            canvas.drawText(line2, left + thumb + 5 * density, top + 25 * density, label)
            label.color = Color.WHITE
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val box = boxes[activeId] ?: return false
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                drag = pick(box, e.x, e.y)
                lastX = e.x; lastY = e.y
                return drag != Drag.NONE
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = e.x - lastX
                val dy = e.y - lastY
                lastX = e.x; lastY = e.y
                when (drag) {
                    Drag.MOVE -> box.offset(dx, dy)
                    Drag.TL -> { box.left = min(box.left + dx, box.right - minSize); box.top = min(box.top + dy, box.bottom - minSize) }
                    Drag.TR -> { box.right = max(box.right + dx, box.left + minSize); box.top = min(box.top + dy, box.bottom - minSize) }
                    Drag.BL -> { box.left = min(box.left + dx, box.right - minSize); box.bottom = max(box.bottom + dy, box.top + minSize) }
                    Drag.BR -> { box.right = max(box.right + dx, box.left + minSize); box.bottom = max(box.bottom + dy, box.top + minSize) }
                    Drag.NONE -> return false
                }
                clamp(box)
                onBoxChanged(activeId, RectF(box))
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> drag = Drag.NONE
        }
        return true
    }

    private fun pick(box: RectF, x: Float, y: Float): Drag {
        val r = handleR * 1.6f
        fun near(px: Float, py: Float) = abs(x - px) < r && abs(y - py) < r
        return when {
            near(box.left, box.top) -> Drag.TL
            near(box.right, box.top) -> Drag.TR
            near(box.left, box.bottom) -> Drag.BL
            near(box.right, box.bottom) -> Drag.BR
            box.contains(x, y) -> Drag.MOVE
            else -> Drag.NONE
        }
    }

    private fun clamp(box: RectF) {
        if (box.left < 0) box.offset(-box.left, 0f)
        if (box.top < 0) box.offset(0f, -box.top)
        if (box.right > width) box.offset(width - box.right, 0f)
        if (box.bottom > height) box.offset(0f, height - box.bottom)
    }
}
