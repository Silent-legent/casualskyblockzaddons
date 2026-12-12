package com.cbza.net.config

import com.cbza.net.api.cushion.MouseButtonEvent
import com.cbza.net.api.cushion.RenderContext
import com.cbza.net.api.cushion.isLeftClick
import com.cbza.net.api.cushion.isRightClick
import com.cbza.net.api.cushion.keyDisplayName
import com.cbza.net.api.cushion.mc
import com.cbza.net.api.cushion.screen
import com.cbza.net.utility.ColorCatalog
import com.cbza.net.utility.chat.ChatKeybinds
import com.cbza.net.utility.rendering.Render2D
import com.cbza.net.utility.rendering.Render2D.width
import java.awt.Color
import kotlin.math.roundToInt

abstract class Setting(val label: String) {
    var condition: () -> Boolean = { true }

    open fun charTyped(c: Char): Boolean = false
    open fun keyPressed(keyCode: Int): Boolean = false
    open fun onFocusLost() {}

    abstract fun draw(ctx: RenderContext, x: Int, y: Int, w: Int, h: Int, hovered: Boolean)
    abstract fun click(mouseX: Int, x: Int, w: Int)
    open fun drag(mouseX: Int, x: Int, w: Int) {}
    open fun drawOverlay(ctx: RenderContext, mouseX: Int, mouseY: Int) {}
    open fun overlayContains(mx: Int, my: Int): Boolean = false
    open fun overlayClick(mx: Int, my: Int) {}
    open fun scrolled(mx: Int, my: Int, amount: Double): Boolean = false
}

object SettingDraw {
    fun rowBackground(ctx: RenderContext, x: Int, y: Int, w: Int, h: Int, hovered: Boolean) {
        if (hovered) Render2D.drawRect(ctx, x, y, w, h, Color(ColorCatalog.UNSELECTED_HOVER, true))
        Render2D.drawRect(ctx, x, y, 2, h, Color(ColorCatalog.LINECOLOR, true))
    }

    fun text(ctx: RenderContext, text: String, x: Int, y: Int, h: Int) {
        Render2D.drawString(ctx, text, x, y + (h - 8) / 2, color = Color.WHITE, scale = 1f)
    }

    fun dot(ctx: RenderContext, x: Int, y: Int, size: Int, color: Color) {
        Render2D.drawRect(ctx, x + 1, y, size - 2, size, color)
        Render2D.drawRect(ctx, x, y + 1, size, size - 2, color)
    }

    fun label(ctx: RenderContext, str: String, x: Int, y: Int, maxW: Int) {
        var shown = str
        if (shown.width() > maxW) {
            while (shown.length > 1 && (shown + "...").width() > maxW) shown = shown.dropLast(1)
            shown += "..."
        }
        text(ctx, shown, x + 6, y, 12)
    }

    fun inputBoxBelow(ctx: RenderContext, x: Int, y: Int, w: Int, h: Int, active: Boolean, shown: String) {
        val boxH = 12
        val boxX = x + 6
        val boxW = w - 12
        val boxY = y + h - boxH - 2
        val border = if (active) ColorCatalog.LINECOLOR else 0xFF555555.toInt()
        Render2D.drawRect(ctx, boxX, boxY, boxW, boxH, Color(border, true))
        Render2D.drawRect(ctx, boxX + 1, boxY + 1, boxW - 2, boxH - 2, Color(ColorCatalog.UNSELECTED, true))
        text(ctx, shown, boxX + 3, boxY, boxH)
    }
}

class SpacerSetting : Setting("") {
    override fun click(mouseX: Int, x: Int, w: Int) {}
    override fun draw(ctx: RenderContext, x: Int, y: Int, w: Int, h: Int, hovered: Boolean) {}
}

class ToggleSetting(
    label: String,
    val getter: () -> Boolean,
    val setter: (Boolean) -> Unit
) : Setting(label) {

    override fun click(mouseX: Int, x: Int, w: Int) {
        setter(!getter())
    }

    override fun draw(ctx: RenderContext, x: Int, y: Int, w: Int, h: Int, hovered: Boolean) {
        SettingDraw.rowBackground(ctx, x, y, w, h, hovered)

        val on = getter()
        val pillW = 14
        val pillH = 7
        val pillX = x + w - pillW - 4
        val pillY = y + (h - pillH) / 2
        val pillColor = if (on) Color(ColorCatalog.LINECOLOR, true) else Color(0xFF555555.toInt(), true)

        SettingDraw.label(ctx, label, x, y + (h - 12) / 2, w - pillW - 14)

        SettingDraw.dot(ctx, pillX, pillY, pillH, pillColor)
        SettingDraw.dot(ctx, pillX + pillW - pillH, pillY, pillH, pillColor)
        Render2D.drawRect(ctx, pillX + pillH / 2, pillY, pillW - pillH, pillH, pillColor)

        val knobX = if (on) pillX + pillW - pillH + 1 else pillX + 1
        SettingDraw.dot(ctx, knobX, pillY + 1, pillH - 2, Color.WHITE)
    }
}

class IntInputSetting(
    label: String,
    val getter: () -> Int,
    val setter: (Int) -> Unit,
    private val min: Int,
    private val max: Int,
    private val unit: String = ""
) : Setting(label) {

    private var text = ""
    private var editing = false

    override fun click(mouseX: Int, x: Int, w: Int) {
        if (!editing) {
            editing = true
            text = getter().toString()
        }
    }

    override fun charTyped(c: Char): Boolean = editing

    override fun keyPressed(keyCode: Int): Boolean {
        if (!editing) return false
        when (keyCode) {
            42 -> text = text.dropLast(1)                       // Backspace
            40, 88 -> commit()                                      // Enter / numpad Enter
            41 -> editing = false                                   // Esc = cancel, no save
            in 30..38 -> addDigit('1' + (keyCode - 30))   // top row 1-9
            39 -> addDigit('0')                                 // top row 0
            in 89..97 -> addDigit('1' + (keyCode - 89))   // numpad 1-9
            98 -> addDigit('0')                                 // numpad 0
            86 -> if (text.isEmpty()) text = "-"                    // numpad minus
        }
        return true
    }

    private fun addDigit(c: Char) {
        if (text.length < 9) text += c
    }

    override fun onFocusLost() = commit()

    private fun commit() {
        if (!editing) return
        val value = text.toIntOrNull()
        if (value != null) {
            setter(value.coerceIn(min, max))
        }
        editing = false
    }

    override fun draw(ctx: RenderContext, x: Int, y: Int, w: Int, h: Int, hovered: Boolean) {
        SettingDraw.rowBackground(ctx, x, y, w, h, hovered)
        SettingDraw.label(ctx, label, x, y + 1, w - 12)
        val cursor = if ((System.currentTimeMillis() / 500) % 2 == 0L) "|" else ""
        val shown = if (editing) text + cursor else getter().toString() + unit
        SettingDraw.inputBoxBelow(ctx, x, y, w, h, editing, shown)
    }
}

class IntSliderSetting(
    label: String,
    val getter: () -> Int,
    val setter: (Int) -> Unit,
    private val min: Int,
    private val max: Int,
    private val step: Int,
    private val unit: String = ""
) : Setting(label) {

    private fun trackX(x: Int) = x + 6
    private fun trackW(w: Int) = w - 12

    override fun click(mouseX: Int, x: Int, w: Int) = setFromMouse(mouseX, x, w)
    override fun drag(mouseX: Int, x: Int, w: Int) = setFromMouse(mouseX, x, w)

    private fun setFromMouse(mouseX: Int, x: Int, w: Int) {
        val fraction = ((mouseX - trackX(x)).toFloat() / trackW(w)).coerceIn(0f, 1f)
        val raw = min + fraction * (max - min)
        val snapped = ((raw - min) / step).roundToInt() * step + min
        setter(snapped.coerceIn(min, max))
    }

    override fun draw(ctx: RenderContext, x: Int, y: Int, w: Int, h: Int, hovered: Boolean) {
        SettingDraw.rowBackground(ctx, x, y, w, h, hovered)

        val value = getter()
        val valueText = value.toString() + unit
        val vScale = 0.75f
        val valueW = (valueText.width() * vScale).toInt()
        val vx = x + w - valueW - 6
        val vy = y + 10
        SettingDraw.label(ctx, label, x, y + 1, w - valueW - 16)
        Render2D.drawString(ctx, valueText, (vx / vScale).toInt(), (vy / vScale).toInt(), color = Color.WHITE, scale = vScale)

        val fraction = ((value - min).toFloat() / (max - min)).coerceIn(0f, 1f)
        val tx = trackX(x)
        val tw = trackW(w)
        val ty = y + h - 8
        val fillW = (tw * fraction).toInt()

        Render2D.drawRect(ctx, tx, ty, tw, 2, Color(0xFF444444.toInt(), true))
        Render2D.drawRect(ctx, tx, ty, fillW, 2, Color(ColorCatalog.LINECOLOR, true))
        SettingDraw.dot(ctx, tx + fillW - 3, ty - 2, 6, Color.WHITE)
    }
}

class TextSetting(
    label: String,
    val getter: () -> String,
    val setter: (String) -> Unit,
    private val maxLength: Int = 24,
    private val allowed: (Char) -> Boolean = { !it.isISOControl() }
) : Setting(label) {

    private var text = ""
    private var editing = false

    override fun click(mouseX: Int, x: Int, w: Int) {
        if (!editing) {
            editing = true
            TextInputControl.start()
            text = getter()
        }
    }

    override fun charTyped(c: Char): Boolean {
        if (!editing) return false
        if (allowed(c) && text.length < maxLength) text += c
        return true
    }

    override fun keyPressed(keyCode: Int): Boolean {
        if (!editing) return false
        when (keyCode) {
            42 -> text = text.dropLast(1)                      // Backspace
            40, 88 -> commit()                                     // Enter / numpad Enter
            41 -> { editing = false; TextInputControl.stop() }     // Esc = cancel
        }
        return true
    }

    override fun onFocusLost() = commit()

    private fun commit() {
        if (!editing) return
        if (text.isNotBlank()) setter(text.trim())
        editing = false
        TextInputControl.stop()
    }

    override fun draw(ctx: RenderContext, x: Int, y: Int, w: Int, h: Int, hovered: Boolean) {
        SettingDraw.rowBackground(ctx, x, y, w, h, hovered)
        SettingDraw.label(ctx, label, x, y + 1, w - 12)
        val cursor = if ((System.currentTimeMillis() / 500) % 2 == 0L) "|" else ""
        var shown = if (editing) text + cursor else getter()
        while (shown.length > 1 && shown.width() > w - 18) shown = shown.drop(1)
        SettingDraw.inputBoxBelow(ctx, x, y, w, h, editing, shown)
    }
}

class KeybindSetting(
    label: String,
    val getter: () -> Int,
    val setter: (Int) -> Unit
) : Setting(label) {

    private var listening = false

    private fun startListening() {
        listening = true
        active = this
    }

    private fun stopListening() {
        listening = false
        if (active === this) active = null
    }

    override fun click(mouseX: Int, x: Int, w: Int) {
        startListening()
    }

    override fun keyPressed(keyCode: Int): Boolean {
        if (!listening) return false
        when (keyCode) {
            ESC -> {}
            BACKSPACE -> setter(0)
            else -> setter(keyCode)
        }
        if (keyCode != ESC) ModConfig.save()
        stopListening()
        return true
    }

    override fun charTyped(c: Char): Boolean = listening

    override fun onFocusLost() {
        stopListening()
    }

    override fun draw(ctx: RenderContext, x: Int, y: Int, w: Int, h: Int, hovered: Boolean) {
        SettingDraw.rowBackground(ctx, x, y, w, h, hovered)
        SettingDraw.label(ctx, label, x, y + 1, w - 12)
        SettingDraw.inputBoxBelow(ctx, x, y, w, h, listening, if (listening) "Press key" else keyName(getter()))
    }

    companion object {
        private const val ESC = 41
        private const val BACKSPACE = 42

        private var active: KeybindSetting? = null

        fun handleMouse(event: MouseButtonEvent): Boolean {
            val target = active ?: return false
            if (event.isLeftClick() || event.isRightClick()) return false
            target.setter(ChatKeybinds.MOUSE_OFFSET + event.button())
            ModConfig.save()
            target.stopListening()
            return true
        }

        fun cancelListening() {
            active?.stopListening()
        }

        fun keyName(code: Int): String = when (code) {
            in 4..29 -> keyDisplayName(code)
            in 30..38 -> ('1' + (code - 30)).toString()
            39 -> "0"
            in 58..69 -> "F${code - 57}"
            in 89..97 -> "Num${code - 88}"
            42 -> "Backspace"
            43 -> "Tab"
            44 -> "Space"
            53 -> "Grave"
            57 -> "Caps Lock"
            74 -> "Home"
            75 -> "Page Up"
            76 -> "Delete"
            77 -> "End"
            78 -> "Page Down"
            98 -> "Num0"
            40 -> "Enter"
            79 -> "Right"
            80 -> "Left"
            81 -> "Down"
            82 -> "Up"
            224 -> "LCtrl"
            225 -> "LShift"
            226 -> "LAlt"
            228 -> "RCtrl"
            229 -> "RShift"
            230 -> "RAlt"
            -1, 0 -> "None"
            in ChatKeybinds.MOUSE_OFFSET..(ChatKeybinds.MOUSE_OFFSET + 31) -> "Mouse ${code - ChatKeybinds.MOUSE_OFFSET}"
            else -> "Key $code"
        }
    }
}

class DropdownSetting(
    label: String,
    val getter: () -> String,
    val setter: (String) -> Unit,
    private val options: List<String>,
    private val swatch: (String) -> Int? = { null }
) : Setting(label) {

    companion object {
        private const val ITEM_H = 12
        private const val MAX_VISIBLE = 5
    }

    private var open = false
    private var scroll = 0

    private var cellX = 0
    private var cellY = 0
    private var cellW = 0
    private var cellH = 0

    private fun listX() = cellX + 6
    private fun listY() = cellY + cellH - 2
    private fun listW() = cellW - 12
    private fun visibleCount() = minOf(options.size, MAX_VISIBLE)
    private fun listH() = visibleCount() * ITEM_H
    private fun maxScroll() = (options.size - MAX_VISIBLE).coerceAtLeast(0)

    override fun click(mouseX: Int, x: Int, w: Int) {
        open = !open
        if (open) {
            // start scrolled so the current choice is visible
            val i = options.indexOf(getter()).coerceAtLeast(0)
            scroll = (i - MAX_VISIBLE + 1).coerceIn(0, maxScroll())
        }
    }

    override fun onFocusLost() { open = false }

    override fun charTyped(c: Char): Boolean = open

    override fun keyPressed(keyCode: Int): Boolean {
        if (!open) return false
        if (keyCode == 41) open = false     // Esc closes the list, not the screen
        return true
    }

    override fun overlayContains(mx: Int, my: Int): Boolean =
        open && mx in listX()..(listX() + listW()) && my in listY()..(listY() + listH() - 1)

    override fun overlayClick(mx: Int, my: Int) {
        val index = scroll + (my - listY()) / ITEM_H
        options.getOrNull(index)?.let { setter(it) }
        open = false
    }

    override fun scrolled(mx: Int, my: Int, amount: Double): Boolean {
        if (!overlayContains(mx, my)) return false
        scroll = (scroll + if (amount > 0) -1 else 1).coerceIn(0, maxScroll())
        return true
    }

    override fun draw(ctx: RenderContext, x: Int, y: Int, w: Int, h: Int, hovered: Boolean) {
        cellX = x; cellY = y; cellW = w; cellH = h

        SettingDraw.rowBackground(ctx, x, y, w, h, hovered)
        SettingDraw.label(ctx, label, x, y + 1, w - 12)
        SettingDraw.inputBoxBelow(ctx, x, y, w, h, open, "")

        val boxX = x + 6
        val boxY = y + h - 14
        val current = getter()
        var textX = boxX + 3
        val color = swatch(current)
        if (color != null) {
            Render2D.drawRect(ctx, boxX + 3, boxY + 2, 8, 8, Color(color, true))
            textX += 11
        }
        var shown = current
        val maxTextW = (w - 12) - (textX - boxX) - 12
        while (shown.length > 1 && shown.width() > maxTextW) shown = shown.dropLast(1)
        SettingDraw.text(ctx, shown, textX, boxY, 12)
        SettingDraw.text(ctx, "v", boxX + w - 12 - 9, boxY, 12)
    }

    override fun drawOverlay(ctx: RenderContext, mouseX: Int, mouseY: Int) {
        if (!open) return
        ctx.nextStratum()

        val lx = listX()
        val ly = listY()
        val lw = listW()
        Render2D.drawRect(ctx, lx - 1, ly - 1, lw + 2, listH() + 2, Color(ColorCatalog.LINECOLOR, true))
        Render2D.drawRect(ctx, lx, ly, lw, listH(), Color(ColorCatalog.UNSELECTED, true))

        val current = getter()
        for (i in 0 until visibleCount()) {
            val option = options[scroll + i]
            val iy = ly + i * ITEM_H
            val hovered = mouseX in lx..(lx + lw) && mouseY in iy until (iy + ITEM_H)
            if (hovered) Render2D.drawRect(ctx, lx, iy, lw, ITEM_H, Color(ColorCatalog.UNSELECTED_HOVER, true))
            if (option == current) Render2D.drawRect(ctx, lx, iy, 2, ITEM_H, Color(ColorCatalog.LINECOLOR, true))

            var textX = lx + 6
            val color = swatch(option)
            if (color != null) {
                Render2D.drawRect(ctx, textX, iy + 2, 8, 8, Color(color, true))
                textX += 11
            }
            SettingDraw.text(ctx, option, textX, iy, ITEM_H)
        }

        if (options.size > MAX_VISIBLE) {
            val barH = (listH() * MAX_VISIBLE / options.size).coerceAtLeast(6)
            val barY = ly + (listH() - barH) * scroll / maxScroll()
            Render2D.drawRect(ctx, lx + lw - 3, barY, 2, barH, Color(0xFF888888.toInt(), true))
        }
    }
}

object TextInputControl {
    fun start() = set(true)
    fun stop() = set(false)

    private fun set(focused: Boolean) {
        val s = screen ?: return
        mc.onTextInputFocusChange(s, focused)
    }
}