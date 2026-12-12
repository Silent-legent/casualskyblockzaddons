package com.cbza.net.config

import com.cbza.net.feature.general.InventoryHudOverlay
import com.cbza.net.feature.general.InventoryHudOverlay.COLUMS
import com.cbza.net.feature.general.InventoryHudOverlay.ROWS
import com.cbza.net.feature.general.InventoryHudOverlay.SLOT_SIZE
import com.cbza.net.feature.general.InventoryHudOverlay.MARGIN
import com.cbza.net.feature.mining.general.CommissionsDisplay
import com.cbza.net.feature.mining.hollows.map.NucleusMap
import com.cbza.net.utility.ColorCatalog
import com.cbza.net.utility.rendering.Render2D
import com.cbza.net.api.cushion.RenderContext
import com.cbza.net.api.cushion.Screen
import com.cbza.net.api.cushion.MouseButtonEvent
import com.cbza.net.api.cushion.Minecraft
import com.cbza.net.api.cushion.KeyEvent
import com.cbza.net.api.cushion.ChatComponent
import com.cbza.net.api.cushion.Identifier
import com.cbza.net.api.cushion.isLeftClick
import com.cbza.net.user_interface.UiButton

import net.minecraft.util.ARGB

private class HudElement(
    val name: String,
    val position: () -> ModConfig.HudPosition,
    val enabled: () -> Boolean,
    val previewText: String,
    val color: Int
)

private val textElements = listOf(
    HudElement(
        "ChatSorting",
        { config.general.currentChatPos },
        { config.general.chatSorting },
        "All Chat",
        ColorCatalog.GREEN
    ),
    HudElement(
        "abilityAnnouncer",
        { config.mining.miningAbilityAnnouncerPos },
        { config.mining.miningAbilityAnnouncer},
        "Maniac Miner Ready",
        ColorCatalog.GREEN
    ),
    HudElement(
        "ShaftPity",
        { config.mining.shaftPityPos },
        { config.mining.shaftPity },
        "§fGlacite Mineshafts:§f §7289§f/§a2,000",
        ColorCatalog.WHITE
    ),
    HudElement(
        "PestTimer",
        { config.farming.pestKillTimerPos },
        { config.farming.PestKillTimer },
        "Pest Spawning",
        ColorCatalog.RED
    ),
    HudElement(
        "puffKillAnnouncer",
        { config.rift.puffKillAnnouncerPos },
        { config.rift.puffKillAnnouncer },
        "Kill Puff!",
        ColorCatalog.RED
    )
)

class HudEditorScreen : Screen(ChatComponent.literal("HUD Editor")) {

    private data class HudBounds(val x: Int, val y: Int, val w: Int, val h: Int) {
        fun contains(mx: Int, my: Int): Boolean = mx in x..(x + w) && my in y..(y + h)
    }

    private val resetButton = UiButton("Reset positions", 0, 0, 100, 14) {
        resetPositions()
    }

    private fun reset(pos: ModConfig.HudPosition, default: ModConfig.HudPosition) {
        pos.x = default.x
        pos.y = default.y
        pos.scale = default.scale
    }

    private fun resetPositions() {
        val defaults = ModConfig()
        config.misc.hudLayerOrder = defaults.misc.hudLayerOrder

        reset(config.general.playerInventoryPos, defaults.general.playerInventoryPos)
        reset(config.general.currentChatPos, defaults.general.currentChatPos)
        reset(config.mining.nucleusMapPos, defaults.mining.nucleusMapPos)
        reset(config.mining.miningAbilityAnnouncerPos, defaults.mining.miningAbilityAnnouncerPos)
        reset(config.mining.commissionDisplayPos, defaults.mining.commissionDisplayPos)
        reset(config.mining.shaftPityPos, defaults.mining.shaftPityPos)
        reset(config.farming.pestKillTimerPos, defaults.farming.pestKillTimerPos)
        reset(config.rift.puffKillAnnouncerPos, defaults.rift.puffKillAnnouncerPos)

        ModConfig.save()
    }

    private fun positionFor(name: String): ModConfig.HudPosition? {
        val element = textElements.find { it.name == name }
        if (element != null) {
            return element.position()
        }
        return when (name) {

            "PlayerInventory" -> config.general.playerInventoryPos
            "NucleusMap" -> config.mining.nucleusMapPos
            "CommissionDisplay" -> config.mining.commissionDisplayPos

            else -> null
        }
    }


    private fun getBounds(name: String): HudBounds? {
        val element = textElements.find { it.name == name }
        if (element != null) {
            val text = element.previewText
            val pos = element.position()

            val scale = pos.scale
            val w = (this.font.width(text) * scale).toInt()
            val h = (10 * scale).toInt()
            val x = if (pos.x == -1) (width - w) / 2 else pos.x
            val y = if (pos.y == -1) height / 3 else pos.y
            return HudBounds(x, y, w, h)
        }

        return when (name) {
            "PlayerInventory" -> {
                val scale = config.general.playerInventoryPos.scale
                val inventorysizeWidth = ((COLUMS * SLOT_SIZE + MARGIN) * scale).toInt()
                val inventorySizeHight = ((ROWS * SLOT_SIZE + MARGIN) * scale).toInt()
                val (x, y) = InventoryHudOverlay.getDefaultPosition()
                HudBounds(x, y, inventorysizeWidth, inventorySizeHight)
            }
            "NucleusMap" -> {
                val mapSize = (100 * config.mining.nucleusMapPos.scale).toInt()
                HudBounds(config.mining.nucleusMapPos.x, config.mining.nucleusMapPos.y, mapSize, mapSize)
            }
            "CommissionDisplay" -> {
                val fakeCommissions = listOf(
                    "Sludge slayer: 74.5% ",
                    "Yog slayer: 25%",
                    "Boss corleon slayer: DONE",
                    "Amber Crystal Hunter: 0%"
                )
                val scale = config.mining.commissionDisplayPos.scale
                val lineHeight = 10
                val w = (fakeCommissions.maxOf { this.font.width(it) } * scale).toInt()
                val h = (fakeCommissions.size * lineHeight * scale).toInt()
                val x = if (config.mining.commissionDisplayPos.x == -1) (width - w) / 2 else config.mining.commissionDisplayPos.x
                val y = if (config.mining.commissionDisplayPos.y == -1) height / 3 else config.mining.commissionDisplayPos.y
                HudBounds(x, y, w, h)
            }
            else -> null
        }
    }

    private val textureId = Identifier.fromNamespaceAndPath("casualskyblockzaddons", "textures/nucleus_map.png")
    private val arrowId = Identifier.fromNamespaceAndPath("casualskyblockzaddons", "textures/player_arrow.png")

    private var lastMouseX = 0
    private var lastMouseY = 0

    private var draggingElement: String? = null
    private var dragOffsetX = 0
    private var dragOffsetY = 0

    override fun isPauseScreen(): Boolean = false

    override fun extractRenderState(context: RenderContext, mouseX: Int, mouseY: Int, delta: Float) {
        resetButton.x = width / 2 - 50
        resetButton.y = height - 30

        context.fillGradient(0, 0, width, height, 0x90101010.toInt(), 0x90151515.toInt())

        lastMouseX = mouseX
        lastMouseY = mouseY

        for (name in config.misc.hudLayerOrder) {
            val bounds = getBounds(name) ?: continue
            val element = textElements.find { it.name == name }

            if (element != null) {
                if (element.enabled()) {
                    val scale = element.position().scale
                    val text = element.previewText
                    val color = element.color

                    drawEditorBox(context, bounds.x, bounds.y, bounds.w, bounds.h)

                    context.pose().pushMatrix()
                    context.pose().scale(scale, scale)
                    context.text(this.font, text, (bounds.x / scale).toInt(), (bounds.y / scale).toInt(), ARGB.opaque(color), true)
                    context.pose().popMatrix()
                }
                continue
            }

            when (name) {
                "PlayerInventory" -> {
                    if (config.general.playerInventory) {
                        val player = Minecraft.getInstance().player ?: continue
                        val scale = config.general.playerInventoryPos.scale

                        drawEditorBox(context, bounds.x, bounds.y, bounds.w, bounds.h)

                        context.pose().pushMatrix()
                        context.pose().translate(bounds.x.toFloat(), bounds.y.toFloat())
                        context.pose().scale(scale, scale)

                        context.fill(0, 0, COLUMS * SLOT_SIZE + MARGIN, ROWS * SLOT_SIZE + MARGIN, ColorCatalog.TRANSLUCENT_BLACK)

                        for (row in 0 until ROWS) {
                            for (col in 0 until COLUMS) {
                                val slotIndex = 9 + (row * COLUMS) + col
                                val stack = player.inventory.getItem(slotIndex)

                                val slotX = col * SLOT_SIZE + MARGIN
                                val slotY = row * SLOT_SIZE + MARGIN

                                context.item(stack, slotX, slotY, 0)
                                context.itemDecorations(this.font, stack, slotX, slotY)
                            }
                        }

                        context.pose().popMatrix()
                    }
                }
                // --- Mining ---
                "NucleusMap" -> {
                    if (config.mining.nucleusMap) {
                        drawEditorBox(context, bounds.x, bounds.y, bounds.w, bounds.h)

                        Render2D.drawImage(context, textureId, bounds.x, bounds.y, bounds.w, bounds.h)

                        // Fake POI dots using real colors and real sizes scaled with the map
                        val fakePoiOrder = listOf("Jungle Temple", "Mines of Divan", "Goblin Queen's Den")
                        val fakeOffsets = listOf(Pair(0.25, 0.25), Pair(0.75, 0.25), Pair(0.25, 0.75))
                        for (i in fakePoiOrder.indices) {
                            val poiName = fakePoiOrder[i]
                            val color = NucleusMap.poiColors[poiName] ?: continue
                            val size = ((NucleusMap.poiSizes[poiName] ?: 6) * config.mining.nucleusMapPos.scale).toInt()
                            val (offX, offY) = fakeOffsets[i]
                            val px = bounds.x + (bounds.w * offX).toInt()
                            val py = bounds.y + (bounds.h * offY).toInt()
                            context.fill(px - size / 2, py - size / 2, px + size / 2, py + size / 2, color)
                        }

                        val centerX = bounds.x + bounds.w / 2
                        val centerY = bounds.y + bounds.h / 2
                        val arrowSize = (9 * config.mining.nucleusMapPos.scale).toInt().coerceAtLeast(3)
                        context.pose().pushMatrix()
                        context.pose().translate(centerX.toFloat(), centerY.toFloat())
                        context.pose().translate(-(arrowSize / 2).toFloat(), -(arrowSize / 2).toFloat())
                        Render2D.drawImage(context, arrowId, 0, 0, arrowSize, arrowSize)
                        context.pose().popMatrix()
                    }
                }
                "CommissionDisplay" -> {
                    if (config.mining.commissionsDisplay) {
                        val fakeCommissions = listOf(
                            "Sludge slayer: 74.5% ",
                            "Yog slayer: 25%",
                            "Boss corleon slayer: DONE",
                            "Amber Crystal Hunter: 0%"
                        )
                        val scale = config.mining.commissionDisplayPos.scale
                        val lineHeight = 10
                        val nameColor = ColorCatalog.WHITE

                        drawEditorBox(context, bounds.x, bounds.y, bounds.w, bounds.h)

                        context.pose().pushMatrix()
                        context.pose().scale(scale, scale)

                        val ux = (bounds.x / scale).toInt()
                        val uy = (bounds.y / scale).toInt()

                        for ((index, line) in fakeCommissions.withIndex()) {
                            val match = CommissionsDisplay.commissionPattern.find(line) ?: continue
                            val lineName = match.groupValues[1]
                            val value = match.groupValues[2]

                            val lineY = uy + (index * lineHeight)
                            val namePrefix = "$lineName: "

                            context.text(this.font, namePrefix, ux, lineY, nameColor, true)
                            val valueX = ux + this.font.width(namePrefix)
                            val progress: Float = if (value == "DONE") {
                                1f
                            } else {
                                val number = value.removeSuffix("%").toFloatOrNull() ?: 0f
                                number / 100f
                            }
                            val valueColor = ColorCatalog.lerpColor(ColorCatalog.RED, ColorCatalog.GREEN, progress)
                            context.text(this.font, value, valueX, lineY, valueColor, true)
                        }
                        context.pose().popMatrix()
                    }
                }
            }
        }

        context.text(this.font, "Drag to move, scroll to resize. Hover + Shift/Ctrl to reorder layers. ESC to close and save.", 10, height - 40, 0xFFFFFFFF.toInt(), true)
        resetButton.draw(context, mouseX, mouseY)

        super.extractRenderState(context, mouseX, mouseY, delta)
    }

    private fun elementAt(mx: Int, my: Int): String? {
        return HudLayerManager.hitOrder().firstOrNull { name ->
            getBounds(name)?.contains(mx, my) == true
        }
    }

    private fun drawEditorBox(context: RenderContext, x: Int, y: Int, w: Int, h: Int) {
        context.fill(x - 1, y - 1, x + w + 1, y, 0x80FFFFFF.toInt())
        context.fill(x - 1, y + h, x + w + 1, y + h + 1, 0x80FFFFFF.toInt())
        context.fill(x - 1, y, x, y + h, 0x80FFFFFF.toInt())
        context.fill(x + w, y, x + w + 1, y + h, 0x80FFFFFF.toInt())
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        val target = draggingElement ?: elementAt(lastMouseX, lastMouseY)

        if (target != null) {
            if (event.hasShiftDown()) {
                HudLayerManager.moveLayer(target, up = true)
            } else if (event.hasControlDown()) {
                HudLayerManager.moveLayer(target, up = false)
            }
        }

        return super.keyPressed(event)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {

        val mx = event.x().toInt()
        val my = event.y().toInt()
        if (event.isLeftClick() && resetButton.click(mx, my)) return true

        for (name in HudLayerManager.hitOrder()) {
            val bounds = getBounds(name) ?: continue
            if (bounds.contains(mx, my)) {
                val pos = positionFor(name) ?: continue
                pos.x = bounds.x
                pos.y = bounds.y

                draggingElement = name
                dragOffsetX = mx - bounds.x
                dragOffsetY = my - bounds.y

                return true
            }
        }
        return super.mouseClicked(event, doubleClick)
    }

    override fun mouseDragged(event: MouseButtonEvent, dragX: Double, dragY: Double): Boolean {
        val mx = event.x().toInt()
        val my = event.y().toInt()
        val pos = positionFor(draggingElement ?: return true) ?: return true

        pos.x = mx - dragOffsetX
        pos.y = my - dragOffsetY

        return true
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        draggingElement = null
        return super.mouseReleased(event)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        val mx = mouseX.toInt()
        val my = mouseY.toInt()

        val target = elementAt(mx, my) ?: return false
        val delta = scrollY.toFloat() * 0.1f

        val pos = positionFor(target) ?: return true
        val min = when (target) {
            "PlayerInventory" -> 0.5f
            "ChatSorting" -> 0.5f
            "NucleusMap" -> 0.3f
            else -> 1.0f
        }
        val max = if (target == "NucleusMap") 3.0f else 6.0f

        pos.scale = (pos.scale + delta).coerceIn( min, max )

        return true
    }

    override fun onClose() {
        ModConfig.save()
        super.onClose()
    }
}