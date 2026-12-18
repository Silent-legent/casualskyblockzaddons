package com.cbza.net.feature.general

import com.cbza.net.utility.getPlayerNames
import com.google.gson.JsonParser

object NameSuggest {

    fun matchNames(prefix: String, names: Collection<String>): List<String> {
        val filter = names.filter { it.startsWith(prefix, ignoreCase = true) }
        return filter
    }
}

enum class NameSource { PARTY, TABLIST, RECENT, NPC }

object NpcNames {
    @Volatile
    var names: List<String> = emptyList()

    fun loadBundled() {
        val text = NpcNames::class.java.getResourceAsStream("/npcs.json")
            ?.bufferedReader()
            ?.readText()
            ?: return

        try {
            names = JsonParser.parseString(text).asJsonObject.getAsJsonArray("npcs").map { it.asString }
        } catch (e: Exception) { }
    }
}

data class ParsedInput(val command: String, val prefix: String)
val commandSources: Map<String, List<NameSource>> = mapOf(
    "party"           to listOf(NameSource.PARTY, NameSource.TABLIST),
    "party kick"      to listOf(NameSource.PARTY, NameSource.TABLIST),
    "party transfer"  to listOf(NameSource.RECENT, NameSource.TABLIST),
    "party invite"    to listOf(NameSource.RECENT, NameSource.TABLIST),
    "guild invite"    to listOf(NameSource.RECENT, NameSource.TABLIST, NameSource.PARTY),
    "msg"             to listOf(NameSource.RECENT),
    "call"            to listOf(NameSource.NPC),
)

fun parseInput(text: String): ParsedInput {
    val words = text.removePrefix("/").split(" ")
    val prefix = words.last()
    val command = words.dropLast(1).joinToString(" ")
    return ParsedInput(command , prefix)
}

// Fake data for now. Later, each of these gets its real source (tablist, chat, saved file...).
fun namesFor(source: NameSource): List<String> = when (source) {
    NameSource.PARTY   -> listOf("FooBar", "Alice")
    NameSource.TABLIST -> getPlayerNames()
    NameSource.RECENT  -> listOf("Fonzie")
    NameSource.NPC     -> NpcNames.names
}

fun suggest(text: String): List<String> {
    val parsed = parseInput(text)
    val sources = commandSources[parsed.command] ?: return emptyList()
    val allNames = sources.flatMap { namesFor(it) }
    return NameSuggest.matchNames( parsed.prefix, allNames ).distinct().take(10)
}