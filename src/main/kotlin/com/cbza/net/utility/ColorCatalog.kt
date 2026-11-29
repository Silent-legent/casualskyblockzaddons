package com.cbza.net.utility

import com.cbza.net.config.config

object ColorCatalog {

    class Theme(
        val unselected: Int,
        val selected: Int,
        val unselectedHover: Int,
        val selectedHover: Int,
        val line: Int
    )

    val CONFIG_THEMES: LinkedHashMap<String, Theme> = linkedMapOf(
        "Mint" to Theme(
            unselected = 0xFF1A1A1A.toInt(),
            selected = 0xFF162E26.toInt(),
            unselectedHover = 0xFF2A2A2A.toInt(),
            selectedHover = 0xFF1E3A30.toInt(),
            line = 0xFF1D9E75.toInt()
        ),
        "Sky" to Theme(
            unselected = 0xFF1A1A1A.toInt(),
            selected = 0xFF16262E.toInt(),
            unselectedHover = 0xFF2A2A2A.toInt(),
            selectedHover = 0xFF1E303A.toInt(),
            line = 0xFF3B9DFF.toInt()
        ),
    )

    val CONFIG_UI: List<String> get() = CONFIG_THEMES.keys.toList()   // feeds the dropdown

    // fun theme(name: String): Theme = UI_THEME[name] ?: UI_THEME.values.first()

    val ACCENTS: LinkedHashMap<String, Int> = linkedMapOf(
        "Mint" to 0xFF1BA37A.toInt(),
        "Sky" to 0xFF3B9DFF.toInt(),
        "Sunset" to 0xFFFF7A45.toInt(),
        "Violet" to 0xFF9B6BFF.toInt(),
        "Rose" to 0xFFFF5C8A.toInt(),
        "Gold" to 0xFFFFC53D.toInt()
    )

    fun accent(name: String): Int = ACCENTS[name] ?: ACCENTS.values.first()

    private val current: Theme
        get() = CONFIG_THEMES[config.mod.configTheme] ?: CONFIG_THEMES.values.first()

    val UNSELECTED: Int get() = current.unselected
    val SELECTED: Int get() = current.selected
    val UNSELECTED_HOVER: Int get() = current.unselectedHover
    val SELECTED_HOVER: Int get() = current.selectedHover
    val LINECOLOR: Int get() = current.line



    // Solid
    const val BLACK = 0xFF000000.toInt()
    const val WHITE = 0xFFFFFFFF.toInt()
    const val RED = 0xFFFF0000.toInt()
    const val GREEN = 0xFF00FF00.toInt()
    const val BLUE = 0xFF0000FF.toInt()
    const val ORANGE = 0xFFFFA500.toInt()
    const val YELLOW = 0xFFFFFF00.toInt()
    const val PURPLE = 0xFFAA00FF.toInt()
    const val CYAN = 0xFF00FFFF.toInt()
    const val MAGENTA = 0xFFFF00FF.toInt()
    const val GRAY = 0xFF808080.toInt()
    const val BROWN = 0xFFA52A2A.toInt()
    const val PINK = 0xFFFFC0CB.toInt()
    const val NAVY_BLUE = 0xFF000080.toInt()
    const val DARK_GREEN = 0xFF008000.toInt()
    const val DARK_RED = 0xFF800000.toInt()

    // 38% Translucent
    const val TRANSLUCENT_DARK_RED = 0x60AA0000.toInt()
    const val TRANSLUCENT_LIGHT_RED = 0x60FF5555.toInt()
    const val TRANSLUCENT_CYAN = 0x6055FFFF.toInt()
    const val TRANSLUCENT_LIGHT_MAGENTA = 0x60FF55FF.toInt()
    const val TRANSLUCENT_GOLD = 0x60FFAA00.toInt()
    const val TRANSLUCENT_DARK_PURPLE = 0x60AA00AA.toInt()
    const val TRANSLUCENT_LIGHT_BLUE = 0x605555FF.toInt()
    const val TRANSLUCENT_LIGHT_GREEN = 0x6055FF55.toInt()
    const val TRANSLUCENT_WHITE = 0x60FFFFFF.toInt()
    const val TRANSLUCENT_BLACK = 0x60000000.toInt()

    /**
     * Interpolates smoothly between two ARGB colors (including alpha channel).
     * @param fraction 0.0f returns 'from', 1.0f returns 'to'.
     */
    fun lerpColor(from: Int, to: Int, fraction: Float): Int {
        val f = fraction.coerceIn(0f, 1f)

        val fa = (from ushr 24) and 0xFF
        val fr = (from ushr 16) and 0xFF
        val fg = (from ushr 8) and 0xFF
        val fb = from and 0xFF

        val ta = (to ushr 24) and 0xFF
        val tr = (to ushr 16) and 0xFF
        val tg = (to ushr 8) and 0xFF
        val tb = to and 0xFF

        val a = (fa + (ta - fa) * f).toInt()
        val r = (fr + (tr - fr) * f).toInt()
        val g = (fg + (tg - fg) * f).toInt()
        val b = (fb + (tb - fb) * f).toInt()

        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    /**
     * Overrides the alpha channel of an ARGB color.
     * @param alpha Int value between 0 (transparent) and 255 (opaque).
     */
    fun withAlpha(color: Int, alpha: Int): Int {
        val a = alpha.coerceIn(0, 255)
        return (color and 0x00FFFFFF) or (a shl 24)
    }

    /**
     * Overrides the alpha channel of an ARGB color using a float percentage (0.0f - 1.0f).
     */
    fun withAlpha(color: Int, alphaFloat: Float): Int {
        return withAlpha(color, (alphaFloat.coerceIn(0f, 1f) * 255).toInt())
    }
}