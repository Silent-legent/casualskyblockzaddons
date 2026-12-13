package com.cbza.net.feature.mining.shafts

import com.cbza.net.config.config
import com.cbza.net.api.cushion.RenderContext
import com.cbza.net.api.cushion.mc
import com.cbza.net.utility.ColorCatalog
import com.cbza.net.utility.TabListReader
import net.minecraft.util.ARGB
import tech.thatgravyboat.skyblockapi.api.location.SkyBlockAreas

object ShaftPity {

    fun render(graphics: RenderContext) {
        if (!config.mining.shaftPity) return
        if (!SkyBlockAreas.BASECAMP.inArea() && SkyBlockAreas.GLACITE_TUNNELS.inArea() && SkyBlockAreas.GREAT_LAKE.inArea()) return

        val pity = TabListReader.getShaftPity() ?: return

        val text = "§fGlacite Mineshafts:§f §7$pity§f/§a2,000"

        val startX = config.mining.shaftPityPos.x
        val startY = config.mining.shaftPityPos.y
        val scale = config.mining.shaftPityPos.scale

        graphics.pose().pushMatrix()
        graphics.pose().scale(scale, scale)

        val ux = (startX / scale).toInt()
        val uy = (startY / scale).toInt()

        graphics.text(mc.font, text, ux, uy, ARGB.opaque(ColorCatalog.WHITE), true)

        graphics.pose().popMatrix()

    }
}