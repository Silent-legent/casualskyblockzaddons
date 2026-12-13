package com.cbza.net.config

import com.cbza.net.api.cushion.RenderContext
import com.cbza.net.feature.farming.PestKillTimer
import com.cbza.net.feature.general.InventoryHudOverlay
import com.cbza.net.feature.general.render
import com.cbza.net.feature.mining.general.CommissionsDisplay
import com.cbza.net.feature.mining.general.MiningAbilityTracker
import com.cbza.net.feature.mining.hollows.map.NucleusMap
import com.cbza.net.feature.mining.shafts.ShaftPity
import com.cbza.net.feature.rift.PuffKillAnnouncer

object HudLayers {
    private val renderers: Map<String, (RenderContext) -> Unit> = mapOf(
        "abilityAnnouncer"  to MiningAbilityTracker::render,
        "ChatSorting"       to ::render,
        "puffKillAnnouncer" to PuffKillAnnouncer::render,
        "CommissionDisplay" to CommissionsDisplay::render,
        "ShaftPity"         to ShaftPity::render,
        "NucleusMap"        to NucleusMap::render,
        "PlayerInventory"  to InventoryHudOverlay::render,
        "PestTimer"        to PestKillTimer::render,
    )

    fun renderAll(graphics: RenderContext) {
        for (name in ModConfig.get().misc.hudLayerOrder) {
            renderers[name]?.invoke(graphics)
        }
    }
}