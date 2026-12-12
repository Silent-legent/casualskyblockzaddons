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
        "ability_announcer"  to MiningAbilityTracker::render,
        "ChatSorting" to ::render,
        "puff_kill_announcer" to PuffKillAnnouncer::render,
        "commission_display" to CommissionsDisplay::render,
        "shaft_pity" to ShaftPity::render,
        "nucleus_map"        to NucleusMap::render,
        "player_inventory" to InventoryHudOverlay::render,
        "Pest_Timer" to PestKillTimer::render,
    )

    fun renderAll(graphics: RenderContext) {
        for (name in ModConfig.get().misc.hudLayerOrder) {
            renderers[name]?.invoke(graphics)
        }
    }
}