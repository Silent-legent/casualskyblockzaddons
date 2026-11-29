package com.cbza.net.config

import com.cbza.net.api.cushion.RenderContext
import com.cbza.net.utility.ColorCatalog
import com.cbza.net.utility.rendering.Render2D
import com.cbza.net.utility.rendering.Render2D.width
import java.awt.Color
import kotlin.math.roundToInt

abstract class ConfigEntry(val label: String, val description: String) {
    var condition: () -> Boolean = { true }

    abstract fun draw(ctx: RenderContext, x: Int, y: Int, w: Int, h: Int, hovered: Boolean)
    abstract fun click(mouseX: Int, x: Int, w: Int)
    open fun drag(mouseX: Int, x: Int, w: Int) {}
}

class ToggleEntry(
    label: String,
    val getter: () -> Boolean,
    val setter: (Boolean) -> Unit,
    description: String = ""
) : ConfigEntry(label, description) {

    override fun click(mouseX: Int, x: Int, w: Int) {
        setter(!getter())
    }

    override fun draw(ctx: RenderContext, x: Int, y: Int, w: Int, h: Int, hovered: Boolean) {
        val enabled = getter()
        val color = when {
            enabled && hovered -> ColorCatalog.SELECTED_HOVER
            enabled -> ColorCatalog.SELECTED
            hovered -> ColorCatalog.UNSELECTED_HOVER
            else -> ColorCatalog.UNSELECTED
        }
        Render2D.drawRect(ctx, x, y, w, h, Color(color, true))
        if (enabled) Render2D.drawRect(ctx, x, y, 3, h, Color(ColorCatalog.LINECOLOR, true))
        RowDraw.centeredText(ctx, label, x, y, w, h, RowDraw.textScale(h))
    }
}

class IntSliderEntry(
    label: String,
    val getter: () -> Int,
    val setter: (Int) -> Unit,
    private val min: Int,
    private val max: Int,
    private val step: Int,
    description: String = ""
) : ConfigEntry(label, description) {

    override fun click(mouseX: Int, x: Int, w: Int) = setFromMouse(mouseX, x, w)
    override fun drag(mouseX: Int, x: Int, w: Int) = setFromMouse(mouseX, x, w)

    private fun setFromMouse(mouseX: Int, x: Int, w: Int) {
        val fraction = ((mouseX - x).toFloat() / w).coerceIn(0f, 1f)
        val raw = min + fraction * (max - min)
        val snapped = ((raw - min) / step).roundToInt() * step + min
        setter(snapped.coerceIn(min, max))
    }

    override fun draw(ctx: RenderContext, x: Int, y: Int, w: Int, h: Int, hovered: Boolean) {
        val value = getter()
        val fraction = ((value - min).toFloat() / (max - min)).coerceIn(0f, 1f)
        val fillW = (w * fraction).toInt()

        Render2D.drawRect(ctx, x, y, w, h, Color(if (hovered) ColorCatalog.UNSELECTED_HOVER else ColorCatalog.UNSELECTED, true))
        Render2D.drawRect(ctx, x, y, fillW, h, Color(if (hovered) ColorCatalog.SELECTED_HOVER else ColorCatalog.SELECTED, true))
        Render2D.drawRect(ctx, x + (fillW - 2).coerceAtLeast(0), y, 2, h, Color(ColorCatalog.LINECOLOR, true))
        RowDraw.centeredText(ctx, "$label: $value", x, y, w, h, RowDraw.textScale(h))
    }
}

object RowDraw {
    fun textScale(rowH: Int): Float = rowH / 15f

    fun centeredText(ctx: RenderContext, text: String, x: Int, y: Int, w: Int, h: Int, scale: Float) {
        val textY = y + (h - 6f * scale) / 2
        val textX = x + (w - text.width() * scale) / 2
        Render2D.drawString(ctx, text, (textX / scale).toInt(), (textY / scale).toInt(), color = Color.WHITE, scale = scale)
    }
}