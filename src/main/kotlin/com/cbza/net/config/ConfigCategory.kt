package com.cbza.net.config

import kotlin.reflect.KMutableProperty0

class ConfigCategory(val name: String) {
	val entries = mutableListOf<ToggleEntry>()

	fun toggle(
		label: String,
		property: KMutableProperty0<Boolean>,
		description: String = ""
	): ConfigCategory {
		entries.add(ToggleEntry(label, { property.get() }, { property.set(it) }, description))
		return this
	}

	fun toggle(
		label: String,
		getter: () -> Boolean,
		setter: (Boolean) -> Unit,
		description: String = ""
	): ConfigCategory {
		entries.add(ToggleEntry(label, getter, setter, description))
		return this
	}

	fun spacer(count: Int = 1): ConfigCategory {
		repeat(count) { entries.last().settings.add(SpacerSetting()) }
		return this
	}

	fun toggleSetting(label: String, property: KMutableProperty0<Boolean>, onChange: (() -> Unit)? = null): ConfigCategory {
		entries.last().settings.add(ToggleSetting(label, { property.get() }, { property.set(it); onChange?.invoke() }))
		return this
	}

	fun intSetting(label: String, property: KMutableProperty0<Int>, min: Int, max: Int, step: Int = 1, unit: String = ""): ConfigCategory {
		entries.last().settings.add(IntSliderSetting(label, { property.get() }, { property.set(it) }, min, max, step, unit))
		return this
	}

	fun intInput(label: String, property: KMutableProperty0<Int>, min: Int, max: Int, unit: String = ""): ConfigCategory {
		entries.last().settings.add(IntInputSetting(label, { property.get() }, { property.set(it) }, min, max, unit))
		return this
	}

	fun keybind(label: String, property: KMutableProperty0<Int>): ConfigCategory {
		entries.last().settings.add(KeybindSetting(label, { property.get() }, { property.set(it) }))
		return this
	}

	fun textInput(label: String, property: KMutableProperty0<String>, maxLength: Int = 24): ConfigCategory {
		entries.last().settings.add(TextSetting(label, { property.get() }, { property.set(it) }, maxLength))
		return this
	}

	fun dropdown(
		label: String,
		property: KMutableProperty0<String>,
		options: List<String>,
		swatch: (String) -> Int? = { null }
	): ConfigCategory {
		entries.last().settings.add(DropdownSetting(label, { property.get() }, { property.set(it) }, options, swatch))
		return this
	}

	fun visibleIf(condition: () -> Boolean): ConfigCategory {
		entries.last().settings.last().condition = condition
		return this
	}

	class ToggleEntry(
		val label: String,
		val getter: () -> Boolean,
		val setter: (Boolean) -> Unit,
		val description: String = ""
	) {
		val settings = mutableListOf<Setting>()

		val visibleSettings: List<Setting> get() = settings.filter { it.condition() }
	}
}