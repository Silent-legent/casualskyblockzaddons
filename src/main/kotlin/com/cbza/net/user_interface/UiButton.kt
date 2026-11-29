package com.cbza.net.user_interface

import com.cbza.net.api.cushion.RenderContext
import com.cbza.net.config.SettingDraw
import com.cbza.net.utility.ColorCatalog
import com.cbza.net.utility.rendering.Render2D
import com.cbza.net.utility.rendering.Render2D.width
import java.awt.Color

class UiButton(val label: String, var x: Int, var y: Int, val w: Int, val h: Int, val onClick: () -> Unit) {

    fun contains(mx: Int, my: Int): Boolean = mx in x..(x + w) && my in y..(y + h)

    fun click(mx: Int, my: Int): Boolean {
        if (contains(mx, my)) {
            onClick()
            return true
        }
        return false
    }

    fun draw(ctx: RenderContext, mouseX: Int, mouseY: Int) {
        val color = if (contains(mouseX, mouseY)) ColorCatalog.SELECTED_HOVER else ColorCatalog.UNSELECTED_HOVER
        Render2D.drawRect(ctx, x, y, w, h, Color(color, true))
        SettingDraw.text(ctx, label, x + (w - label.width()) / 2, y, h)
    }
}