package lv.konst.deathcounter

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import android.util.SizeF
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Draws the number as a picture.
 *
 * A launcher does not load an app's own font into a widget text (it inflates the layout in a
 * restricted context), so the number cannot be a TextView in the festive font. It is drawn here
 * instead and shown by an ImageView.
 *
 * Every digit sits in a cell as wide as the widest digit, so the digits stay in place while the
 * number ticks, and the size changes only when the number gets one digit longer.
 *
 * The state of the timer is told by the colours: warm marigold while it runs, cold white and
 * turquoise while it is frozen, dull and struck through while it is switched off.
 */
internal object CountPainter {

    // All proportions are in em (fractions of the text size).
    private const val GROUP_GAP = 0.26f
    private const val DEPTH = 0.075f
    private const val LIP = 0.022f
    private const val SHADOW_BLUR = 0.06f
    private const val SHADOW_DROP = 0.04f
    private const val TOP_MARGIN = 0.03f

    // The line through a switched-off number: thickness, dark edge around it, how far it reaches
    // past the digits, and how much each end is moved up or down to slant it.
    private const val STRIKE_WIDTH = 0.085f
    private const val STRIKE_EDGE = 0.045f
    private const val STRIKE_OVERHANG = 0.10f
    private const val STRIKE_SLANT = 0.07f

    /** Share of the box width the number may take. */
    private const val FILL = 0.96f

    // Text size limits in dp, and bitmap size limits in pixels.
    private const val MIN_SIZE = 12f
    private const val MAX_SIZE = 78f
    private const val MAX_WIDTH = 2000
    private const val MAX_HEIGHT = 700

    private var metrics: Metrics? = null

    /**
     * The number drawn for a box of [box] dp. The bitmap is as wide as the box and as high as
     * the digits need, so an ImageView with wrap_content height takes exactly that much room.
     */
    fun paint(context: Context, text: String, box: SizeF, state: Timer.State): Bitmap {
        val resources = context.resources
        val density = resources.displayMetrics.density
        val m = metrics ?: Metrics(context).also { metrics = it }
        val colors = Colors(resources, state)
        val width = (box.width * density).toInt().coerceIn(1, MAX_WIDTH)
        val maxHeight = (box.height * density).toInt().coerceIn(1, MAX_HEIGHT)

        val digits = text.count { it in '0'..'9' }
        val widthEm = digits * m.cell + (text.length - digits) * GROUP_GAP
        val heightEm = TOP_MARGIN + m.height + DEPTH + SHADOW_DROP + SHADOW_BLUR
        val size = min(width * FILL / widthEm, maxHeight / heightEm)
            .coerceIn(MIN_SIZE * density, MAX_SIZE * density)
        val height = ceil(heightEm * size).toInt().coerceIn(1, maxHeight)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val left = (width - widthEm * size) / 2f
        val baseline = (TOP_MARGIN - m.top) * size
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = m.paint.typeface
            textSize = size
        }

        // From back to front: soft shadow, depth, lip, face.
        val depth = max(1f, DEPTH * size)
        paint.color = colors.depth
        paint.setShadowLayer(SHADOW_BLUR * size, 0f, SHADOW_DROP * size, colors.shadow)
        drawDigits(canvas, text, left, baseline + depth, size, m, paint)
        paint.clearShadowLayer()
        var offset = depth - 1f
        while (offset > 0f) {
            drawDigits(canvas, text, left, baseline + offset, size, m, paint)
            offset -= 1f
        }
        paint.color = colors.lip
        drawDigits(canvas, text, left, baseline + max(1f, LIP * size), size, m, paint)
        paint.shader = LinearGradient(
            0f, baseline + m.top * size, 0f, baseline + m.bottom * size,
            colors.faceTop, colors.faceBottom, Shader.TileMode.CLAMP
        )
        drawDigits(canvas, text, left, baseline, size, m, paint)

        if (state == Timer.State.OFF) {
            val middle = baseline + (m.top + m.bottom) / 2f * size + depth / 2f
            val reach = (STRIKE_WIDTH + STRIKE_EDGE) * size / 2f
            val from = (left - STRIKE_OVERHANG * size).coerceAtLeast(reach)
            val to = (left + (widthEm + STRIKE_OVERHANG) * size).coerceAtMost(width - reach)
            val slant = STRIKE_SLANT * size
            val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
            }
            line.color = colors.strikeEdge
            line.strokeWidth = (STRIKE_WIDTH + STRIKE_EDGE) * size
            canvas.drawLine(from, middle + slant, to, middle - slant, line)
            line.color = colors.strike
            line.strokeWidth = STRIKE_WIDTH * size
            canvas.drawLine(from, middle + slant, to, middle - slant, line)
        }
        return bitmap
    }

    private fun drawDigits(
        canvas: Canvas, text: String, left: Float, baseline: Float, size: Float, m: Metrics,
        paint: Paint
    ) {
        var x = left
        for (c in text) {
            if (c in '0'..'9') {
                val advance = m.advance[c - '0']
                canvas.drawText(c.toString(), x + (m.cell - advance) / 2f * size, baseline, paint)
                x += m.cell * size
            } else {
                x += GROUP_GAP * size
            }
        }
    }

    /** Colours of the number for one state of the timer. */
    private class Colors(resources: Resources, state: Timer.State) {
        val faceTop: Int
        val faceBottom: Int
        val lip: Int
        val depth: Int
        val shadow = resources.getColor(R.color.count_drop_shadow, null)
        val strike = resources.getColor(R.color.hot_pink, null)
        val strikeEdge = resources.getColor(R.color.night_purple, null)

        init {
            fun color(id: Int) = resources.getColor(id, null)
            when (state) {
                Timer.State.RUNNING -> {
                    faceTop = color(R.color.count_face_top)
                    faceBottom = color(R.color.count_face_bottom)
                    lip = color(R.color.marigold_orange)
                    depth = color(R.color.hot_pink)
                }

                Timer.State.FROZEN -> {
                    faceTop = color(R.color.count_frozen_top)
                    faceBottom = color(R.color.count_frozen_bottom)
                    lip = color(R.color.turquoise)
                    depth = color(R.color.count_frozen_depth)
                }

                Timer.State.OFF -> {
                    faceTop = color(R.color.count_off_top)
                    faceBottom = color(R.color.count_off_bottom)
                    lip = color(R.color.count_off_depth)
                    depth = color(R.color.count_off_depth)
                }
            }
        }
    }

    /** Metrics of the digits of the number font, in em. */
    private class Metrics(context: Context) {

        val paint = Paint().apply {
            typeface = context.resources.getFont(R.font.lilita_one)
            textSize = PROBE_SIZE
        }

        /** Advance width of every digit, and of the widest one. */
        val advance = FloatArray(10) { paint.measureText(('0' + it).toString()) / PROBE_SIZE }
        val cell: Float = advance.max()

        /** Top (negative) and bottom of the digits relative to the baseline. */
        val top: Float
        val bottom: Float
        val height: Float

        init {
            val bounds = Rect()
            paint.getTextBounds(DIGITS, 0, DIGITS.length, bounds)
            top = bounds.top / PROBE_SIZE
            bottom = bounds.bottom / PROBE_SIZE
            height = bottom - top
        }

        private companion object {
            const val PROBE_SIZE = 200f
            const val DIGITS = "0123456789"
        }
    }
}
