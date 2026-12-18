package com.cbza.net.config

import com.cbza.net.api.cushion.CharacterEvent
import com.cbza.net.user_interface.CategoryPanel
import com.cbza.net.user_interface.CategoryPanel.rowY
import com.cbza.net.api.cushion.RenderContext
import com.cbza.net.api.cushion.Screen
import com.cbza.net.api.cushion.MouseButtonEvent
import com.cbza.net.api.cushion.ChatComponent
import com.cbza.net.api.cushion.KeyEvent
import com.cbza.net.api.cushion.isRightClick
import com.cbza.net.api.cushion.isLeftClick
import com.cbza.net.api.cushion.setScreen
import com.cbza.net.user_interface.UiButton
import com.cbza.net.utility.ColorCatalog
import com.cbza.net.utility.chat.rebuildChat

class ConfigScreen(parent: Screen?) : Screen(ChatComponent.literal("CasualSkyblockzAddons")) {

	private val categories = mutableListOf<ConfigCategory>()
	private val openCategories = mutableSetOf<Int>()
	private val panels = mutableListOf<PanelState>()
	private val drawOrder = mutableListOf<Int>()
	private val popup = SettingsPopup()
	private val editorButton = UiButton("Ui editor", 0, 0, 60, 14) {
		setScreen(HudEditorScreen())
	}

	private var hoveredKey: String? = null
	private var hoverStartTime: Long = 0L
	private var draggingPanel: Int? = null
	private var grabOffsetX = 0
	private var grabOffsetY = 0
	private var dragMoved: Boolean = false

	companion object {
		private const val HOVER_DELAY_MS = 1000L
		private const val DESC_BG_COLOR: Int = 0xE0101010.toInt()
		private const val DESC_BORDER_COLOR: Int = 0xFF555555.toInt()
		private const val DESC_TEXT_COLOR: Int = 0xFFFFFFFF.toInt()
		private const val DESC_PADDING = 4
		private const val DESC_MAX_WIDTH = 150

		private const val PANEL_X = 5
		private const val PANEL_Y = 10
		private const val PANEL_WIDTH = 80

		private fun panelWidth(panel: PanelState): Int = (80 * panel.scale).toInt()

		private fun rowHeight(panel: PanelState): Int = (10 * panel.scale).toInt()

		private fun titleHeight(panel: PanelState): Int = (12 * panel.scale).toInt()
	}

	override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
		if (KeybindSetting.handleMouse(event)) return true

		val clickX = event.x.toInt()
		val clickY = event.y.toInt()

		if (popup.mouseClicked(clickX, clickY, event.isLeftClick())) {
			rememberPopup()
			return true
		}
		if (event.isLeftClick() && editorButton.click(clickX, clickY)) return true

		for (col in drawOrder.reversed()) {
			if (col !in openCategories) continue
			val panel = panels[col]
			if (clickX in panel.x..(panel.x + panelWidth(panel)) && clickY in panel.y..(panel.y + titleHeight(panel))) {
				drawOrder.remove(col)
				draggingPanel = col
				grabOffsetX = clickX - panel.x
				grabOffsetY = clickY - panel.y
				dragMoved = false
				drawOrder.add(col)
				return true
			}
			if (!panel.folded) {
				for (row in categories[col].entries.indices) {
					val top = rowY(panel.y, row, titleHeight(panel), rowHeight(panel))
					if (clickX in panel.x..(panel.x + panelWidth(panel)) && clickY in top..(top + rowHeight(panel))) {
						val entry = categories[col].entries[row]
						if (event.isRightClick()) {
							if (entry.settings.isNotEmpty()) {
								popup.open(entry, width, height)
								rememberPopup()
							}
						} else {
							entry.setter(!entry.getter())
							ModConfig.save()
						}
						return true
					}
				}
			}
		}
		return super.mouseClicked(event, doubleClick)
	}

	override fun charTyped(event: CharacterEvent): Boolean {
		if (popup.charTyped(event.codepoint().toChar())) return true
		return super.charTyped(event)
	}

	override fun keyPressed(event: KeyEvent): Boolean {
		if (popup.keyPressed(event.key())) return true
		return super.keyPressed(event)
	}

	override fun mouseDragged(event: MouseButtonEvent, dx: Double, dy: Double): Boolean {
		if (popup.mouseDragged(event.x.toInt(), event.y.toInt(), width, height)) return true

		val index = draggingPanel ?: return super.mouseDragged(event, dx, dy)
		val panel = panels[index]

		val wantedX = event.x.toInt() - grabOffsetX
		val wantedY = event.y.toInt() - grabOffsetY
		val maxX = (width - panelWidth(panel)).coerceAtLeast(0)
		val maxY = (height - titleHeight(panel)).coerceAtLeast(0)

		panel.x = wantedX.coerceIn(0, maxX)
		panel.y = wantedY.coerceIn(0, maxY)
		dragMoved = true
		return true
	}

	override fun mouseReleased(event: MouseButtonEvent): Boolean {
		if (popup.mouseReleased()) {
			rememberPopup()
			return true
		}

		val index = draggingPanel ?: return super.mouseReleased(event)
		val panel = panels[index]

		if (!dragMoved) {
			panel.folded = !panel.folded
		}

		ModConfig.get().misc.panelOrder = drawOrder.map { categories[it].name }.toMutableList()
		ModConfig.save()
		draggingPanel = null

		return true
	}

	override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
		if (popup.mouseScrolled(mouseX.toInt(), mouseY.toInt(), scrollY)) return true
		if (popup.contains(mouseX.toInt(), mouseY.toInt())) return true

		val delta = scrollY.toFloat() * 0.1f

		val index = panelAt(mouseX.toInt(), mouseY.toInt())
			?: return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)

		val panel = panels[index]

		panel.scale = (panel.scale + delta).coerceIn(0.3f, 3.0f)

		ModConfig.save()
		return true
	}

	init {
		buildCategories()
	}

	private fun buildCategories() {

        val mod = ConfigCategory("Mod")
			.toggle(
				"Reset config UI",
				{ false },
				{ resetLayout() },
				"Resets the config UI placement and scale."
			)
            .toggle(
				"Themes",
				config.mod::themes,
				"Settings for custom themes"
			)
            .dropdown("Config theme", config.mod::configTheme, ColorCatalog.CONFIG_UI)

			.toggle("Test", config.mod::theme, "Showcase of every setting element")
			.intSetting("intSetting", config.mod::testSlider, 0, 60, unit = " U")
			.intSetting("with step", config.mod::testSliderStep, 0, 60, 5, unit = " U")
			.intInput("intInput", config.mod::testInput, 0, 100)
			.keybind("keybind", config.mod::testKeybind)
			.textInput("textInput", config.mod::testText, 15)
			.toggleSetting("toggleSetting", config.mod::testToggle)
			.dropdown("dropdown", config.mod::testDropdown, listOf("This", "Is", "A", "Dropdown"))
			.spacer(1)
			.dropdown("accent", config.mod::testAccent, ColorCatalog.ACCENTS.keys.toList()) { name ->
				ColorCatalog.ACCENTS[name]
			}

		val general = ConfigCategory("General")
			.toggle(
				"Rarity Backgrounds",
				config.general::showRarityBackgrounds,
				"Colors item backgrounds based on their rarity."
			)
			.intSetting("Color memory", config.general::rarityBackgroundTolerance, 0, 60, unit = " T")
			.toggleSetting("show in hotbar", config.general::showRarityHotbar)

			.toggle(
				"Inventory overlay",
				config.general::playerInventory,
				"Overlays your inventory's content outside the inventory."
			)
			.toggle(
				"Action Bar stats",
				config.general::hideActionBarStats,
				"Removes the stats in your action bar."
			)
			.toggle(
				"Chat Sorting",
				config.general::chatSorting,
				"Allows u to view only specific chats."
			)
			.intSetting("MaxHistory", config.general::maxHistory, 100, 1000, 50, unit = " M")
			.toggleSetting("Server Message", config.general::systemMessages, onChange = { rebuildChat() })
			.toggleSetting("Force Chat", config.general::forceChatChannel)
			.spacer(1)
			.keybind("Cycle Up", config.general::cycleKeyUp)
			.keybind("Cycle Down", config.general::cycleKeyDown)
			.keybind("Show All", config.general::cycleKeyBack)

		val dungeons = ConfigCategory("Dungeons")
			.toggle(
				"Mimic Chest",
				config.dungeons::mimicChest,
				"Outlines the mimic chest inside Dungeons."
			)
			.intSetting("Scan radius", config.dungeons::mimicChestRadius, 4, 32, unit = " B")
			.intSetting("Check Interval", config.dungeons::mimicChestCheckTimer,0, 60, unit = " T" )

		val farming = ConfigCategory("Farming")
			.toggle(
				"Pest Kill Timer",
				config.farming::PestKillTimer,
				"Shows a popup when Pests nearly spawn"
			)
			.intSetting("Pest cooldown", config.farming::spawnIntervalSeconds,0, 600, 5, unit = " s" )

		val mining = ConfigCategory("Mining")
			.toggle(
				"Ability Announcer",
				config.mining::miningAbilityAnnouncer,
				"Shows a popup and sound when your pickaxe ability is ready."
			)
			.toggle(
				"Ping Glide",
				config.mining::pingGlide,
				"Outlines your block and shows when it's safe to move without losing progress"
			)
			.toggle(
				"Chest Solver",
				config.mining::powderChestSolver,
				"Highlights the exact point to look while opening PowderChests."
			)
			.toggle(
				"Nucleus Map",
				config.mining::nucleusMap,
				"Shows a mini-map of Crystal Hollows."
			)
			.toggle(
				"Commission Display",
				config.mining::commissionsDisplay,
				"Show your curent commissions and there progression."
			)
			.toggle(
				"Shaft Pity Display",
				config.mining::shaftPity,
				"Shows your pity progression for spawning shafts."
			)
		val rift = ConfigCategory("Rift")
			.toggle(
				"Puff Kill Announcer",
				config.rift::puffKillAnnouncer,
				"Shows when to kill your puffs."
			)

		categories.add(mod)
		categories.add(general)
		categories.add(mining)
		categories.add(dungeons)
		categories.add(farming)
		// slayers
		// fishing
		// foraging
		categories.add(rift)

		for (col in categories.indices) {
			val defaultX = PANEL_X + col * (PANEL_WIDTH + 5)
			val state = config.misc.panels.getOrPut(categories[col].name) { PanelState(defaultX, PANEL_Y) }
			panels.add(state)
		}
		drawOrder.addAll(categories.indices)
		drawOrder.sortBy { config.misc.panelOrder.indexOf(categories[it].name) }
		openCategories.addAll(categories.indices)

		val savedLabel = config.misc.popup.feature
		if (savedLabel != null) {
			val entry = categories.flatMap { it.entries }.firstOrNull { it.label == savedLabel }
			if (entry != null) {
				popup.open(entry, width, height)
			}
		}

	}

	private fun rememberPopup() {
		config.misc.popup.feature = popup.openLabel
		ModConfig.save()
	}

	private fun resetLayout() {
		for (col in categories.indices) {
			val p = panels[col]
			p.x = PANEL_X + col * (PANEL_WIDTH + 5)
			p.y = PANEL_Y
			p.folded = false
			p.scale = 1f
		}

		drawOrder.clear()
		drawOrder.addAll(categories.indices)
		config.misc.panelOrder = drawOrder.map { categories[it].name }.toMutableList()

		config.misc.popup.x = -1
		config.misc.popup.y = -1

		ModConfig.save()
	}

	private fun panelAt(x: Int, y: Int): Int? {

		for (col in drawOrder.reversed()) {
			if (col !in openCategories) continue
			val panel = panels[col]
			val panelHeight = if (panel.folded) titleHeight(panel)  else titleHeight(panel) + categories[col].entries.size * rowHeight(panel)
			if (x in panel.x..(panel.x + panelWidth(panel)) && y in panel.y..(panel.y + panelHeight)) return col
		}
		return null
	}

	override fun extractRenderState(context: RenderContext, mouseX: Int, mouseY: Int, delta: Float) {
		editorButton.x = width - editorButton.w - 5
		editorButton.y = height - editorButton.h - 5

		context.fillGradient(0, 0, width, height, 0x60101010, 0x60151515)

		val hoveredPanel = if (popup.contains(mouseX, mouseY)) null else panelAt(mouseX, mouseY)

		var currentHoverKey: String? = null
		var currentHoverDescription: String? = null
		var currentHoverX = 0
		var currentHoverY = 0

		for (col in drawOrder) {
			val category = categories[col]
			val panel = panels[col]

			if (col !in openCategories || panel.folded || col != hoveredPanel) continue

			for (row in categories[col].entries.indices) {
				val top = rowY(panel.y, row, titleHeight(panel), rowHeight(panel))

				if (mouseX in panel.x..(panel.x + panelWidth(panel)) && mouseY in top..(top + rowHeight(panel))) {
					val entry = categories[col].entries[row]

					if (entry.description.isNotEmpty()) {
						currentHoverKey = category.name + ":" + entry.label
						currentHoverDescription = entry.description
						currentHoverX = panel.x + panelWidth(panel) + 5
						currentHoverY = top
					}
				}
			}
		}

		if (currentHoverKey != hoveredKey) {
			hoveredKey = currentHoverKey
			hoverStartTime = System.currentTimeMillis()
		}

		super.extractRenderState(context, mouseX, mouseY, delta)

		for (col in drawOrder ) {
			val panel = panels[col]
			CategoryPanel.draw(context, categories[col], panel.x, panel.y, panelWidth(panel), titleHeight(panel), rowHeight(panel) , panel.folded, mouseX, mouseY, col == hoveredPanel)
		}

		editorButton.draw(context, mouseX, mouseY)
		popup.placeIfNeeded(width, height)
		popup.draw(context, mouseX, mouseY)
		popup.draw(context, mouseX, mouseY)

		if (currentHoverKey != null && currentHoverDescription != null) {
			val elapsed = System.currentTimeMillis() - hoverStartTime
			if (elapsed >= HOVER_DELAY_MS) {
				context.nextStratum()
				drawDescriptionBox(context, currentHoverDescription, currentHoverX, currentHoverY)
			}
		}
	}

	private fun drawDescriptionBox(context: RenderContext, description: String, x: Int, y: Int) {
		val wrappedLines = this.font.split(ChatComponent.literal(description), DESC_MAX_WIDTH)

		var textWidth = 0
		for (line in wrappedLines) {
			val w = this.font.width(line)
			if (w > textWidth) textWidth = w
		}

		val lineHeight = 9
		val textHeight = wrappedLines.size * lineHeight

		val boxWidth = textWidth + DESC_PADDING * 2
		val boxHeight = textHeight + DESC_PADDING * 2

		val boxX = if (x + boxWidth > width) (width - boxWidth).coerceAtLeast(0) else x
		val boxY = y

		context.fill(boxX, boxY, boxX + boxWidth, boxY + boxHeight, DESC_BG_COLOR)
		context.fill(boxX, boxY, boxX + boxWidth, boxY + 1, DESC_BORDER_COLOR)
		context.fill(boxX, boxY + boxHeight - 1, boxX + boxWidth, boxY + boxHeight, DESC_BORDER_COLOR)
		context.fill(boxX, boxY, boxX + 1, boxY + boxHeight, DESC_BORDER_COLOR)
		context.fill(boxX + boxWidth - 1, boxY, boxX + boxWidth, boxY + boxHeight, DESC_BORDER_COLOR)

		var lineY = boxY + DESC_PADDING
		for (line in wrappedLines) {
			context.text(this.font, line, boxX + DESC_PADDING, lineY, DESC_TEXT_COLOR, false)
			lineY += lineHeight
		}
	}

	override fun isPauseScreen(): Boolean = false

	override fun onClose() {
		KeybindSetting.cancelListening()
		super.onClose()
	}
}
class PanelState(var x: Int = 0, var y: Int = 0, var folded: Boolean = false, var scale: Float = 1f)
class PopupState(var feature: String? = null, var x: Int = -1, var y: Int = -1)