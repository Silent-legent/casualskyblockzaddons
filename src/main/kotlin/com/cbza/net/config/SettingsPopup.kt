package com.cbza.net.config

import com.cbza.net.api.cushion.RenderContext
import com.cbza.net.utility.ColorCatalog
import com.cbza.net.utility.rendering.Render2D
import com.cbza.net.utility.rendering.Render2D.width
import java.awt.Color

class SettingsPopup {

    companion object {
        private const val ROWS = 4
        private const val COLS = 3
        private const val COL_W = 120
        private const val ROW_H = 26
        private const val TITLE_H = 14
        private const val PAD = 6
        private const val CLOSE_W = 40
        private const val CLOSE_H = 12
    }

    private class Slot(val setting: Setting, val x: Int, val y: Int, val w: Int)

    private var feature: ConfigCategory.ToggleEntry? = null
    var x: Int
        get() = config.misc.popup.x
        private set(value) { config.misc.popup.x = value }
    var y: Int
        get() = config.misc.popup.y
        private set(value) { config.misc.popup.y = value }

    private var focused: Setting? = null
    private var draggingWindow = false
    private var grabX = 0
    private var grabY = 0
    private var activeSetting: Setting? = null
    private var activeX = 0
    private var activeW = 0

    private fun visible(): List<Setting> = (feature?.visibleSettings ?: emptyList()).take(ROWS * COLS)

    private fun columnCount(): Int = ((visible().size + ROWS - 1) / ROWS).coerceAtLeast(1)

    private fun width(): Int = COLS * COL_W + PAD * 2
    private fun height(): Int = TITLE_H + PAD + ROWS * ROW_H + PAD + CLOSE_H + PAD

    private fun slots(): List<Slot> =
        visible().mapIndexed { i, setting ->
            Slot(setting, x + PAD + (i / ROWS) * COL_W, y + TITLE_H + PAD + (i % ROWS) * ROW_H, COL_W - 6)
        }

    fun open(entry: ConfigCategory.ToggleEntry, screenW: Int, screenH: Int) {
        feature = entry
        activeSetting = null
        draggingWindow = false
    }

    fun close() {
        focus(null)
        feature = null
        activeSetting = null
        draggingWindow = false
    }
    private fun focus(setting: Setting?) {
        if (focused === setting) return
        focused?.onFocusLost()
        focused = setting
    }

    fun charTyped(c: Char): Boolean = focused?.charTyped(c) ?: false
    fun keyPressed(keyCode: Int): Boolean = focused?.keyPressed(keyCode) ?: false

    val openLabel: String? get() = feature?.label

    fun contains(mx: Int, my: Int): Boolean =
        feature != null && mx in x..(x + width()) && my in y..(y + height())

    fun mouseClicked(mx: Int, my: Int, leftClick: Boolean): Boolean {
        val f = focused
        if (f != null && f.overlayContains(mx, my)) {
            if (leftClick) {
                f.overlayClick(mx, my)
                ModConfig.save()
            }
            return true
        }

        if (!contains(mx, my)) {
            focus(null)
            return false
        }

        if (my < y + TITLE_H) {
            focus(null)
            draggingWindow = true
            grabX = mx - x
            grabY = my - y
            return true
        }

        val closeX = x + width() - PAD - CLOSE_W
        val closeY = y + height() - PAD - CLOSE_H
        if (mx in closeX..(closeX + CLOSE_W) && my in closeY..(closeY + CLOSE_H)) {
            close()
            return true
        }

        var hit = false
        if (leftClick) {
            for (slot in slots()) {
                if (mx in slot.x..(slot.x + slot.w) && my in slot.y..(slot.y + ROW_H)) {
                    hit = true
                    slot.setting.click(mx, slot.x, slot.w)
                    activeSetting = slot.setting
                    focus(slot.setting)
                    activeX = slot.x
                    activeW = slot.w
                    break
                }
            }
        }
        if (!hit) focus(null)
        return true
    }

    fun mouseDragged(mx: Int, my: Int, screenW: Int, screenH: Int): Boolean {
        if (draggingWindow) {
            x = (mx - grabX).coerceIn(0, (screenW - width()).coerceAtLeast(0))
            y = (my - grabY).coerceIn(0, (screenH - height()).coerceAtLeast(0))
            return true
        }
        val setting = activeSetting ?: return false
        setting.drag(mx, activeX, activeW)
        return true
    }

    fun mouseReleased(): Boolean {
        val used = draggingWindow || activeSetting != null
        if (activeSetting != null) ModConfig.save()   // save once on release, not on every drag tick
        draggingWindow = false
        activeSetting = null
        return used
    }

    fun mouseScrolled(mx: Int, my: Int, amount: Double): Boolean =
        focused?.scrolled(mx, my, amount) ?: false

    fun placeIfNeeded(screenW: Int, screenH: Int) {
        if (x >= 0 && y >= 0) return
        x = ((screenW - width()) / 2).coerceAtLeast(0)
        y = (screenH - height() - 10).coerceAtLeast(0)   // 10 = gap above the bottom edge
    }

    fun draw(ctx: RenderContext, mouseX: Int, mouseY: Int) {
        val f = feature ?: return
        val w = width()
        val h = height()

        Render2D.drawRect(ctx, x, y, w, h, Color(ColorCatalog.UNSELECTED, true))

        Render2D.drawRect(ctx, x, y, w, TITLE_H, Color(ColorCatalog.UNSELECTED_HOVER, true))
        SettingDraw.text(ctx, f.label, x + (w - f.label.width()) / 2, y, TITLE_H)

        for (slot in slots()) {
            val hovered = mouseX in slot.x..(slot.x + slot.w) && mouseY in slot.y..(slot.y + ROW_H)
            slot.setting.draw(ctx, slot.x, slot.y, slot.w, ROW_H, hovered)
        }

        val closeX = x + w - PAD - CLOSE_W
        val closeY = y + h - PAD - CLOSE_H
        val closeHovered = mouseX in closeX..(closeX + CLOSE_W) && mouseY in closeY..(closeY + CLOSE_H)
        val closeColor = if (closeHovered) ColorCatalog.SELECTED_HOVER else ColorCatalog.UNSELECTED_HOVER
        Render2D.drawRect(ctx, closeX, closeY, CLOSE_W, CLOSE_H, Color(closeColor, true))
        SettingDraw.text(ctx, "Close", closeX + (CLOSE_W - "Close".width()) / 2, closeY, CLOSE_H)
        focused?.drawOverlay(ctx, mouseX, mouseY)
    }
}