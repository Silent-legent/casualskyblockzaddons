package com.cbza.net.feature.general

import com.cbza.net.api.cushion.ChatScreen
import com.cbza.net.api.cushion.RenderContext
import com.cbza.net.api.cushion.mc
import com.cbza.net.api.cushion.screen
import com.cbza.net.config.config
import com.cbza.net.utility.ColorCatalog
import com.cbza.net.utility.chat.rebuildChat
import net.minecraft.ChatFormatting
import net.minecraft.util.ARGB
import kotlin.text.startsWith

var currentChannel = ChatSorting.ALL

enum class ChatSorting {
    ALL() {},
    PARTY() {},
    GUILD() {},
    COOP() {},
    PRIVATE() {},
    SYSTEM() {}
}

fun getChannel(message: String): ChatSorting {
    val clean = ChatFormatting.stripFormatting(message) ?: message
    if (clean.startsWith("Party > ") || clean.startsWith("P >")) { return ChatSorting.PARTY } // compatible with Stella
    if (clean.startsWith("Guild > ") || clean.startsWith("G >")) { return ChatSorting.GUILD } // compatible with Stella
    if (clean.startsWith("Co-op > ")) { return ChatSorting.COOP}
    if (clean.startsWith("To ") || clean.startsWith("From ")) { return ChatSorting.PRIVATE }

    return ChatSorting.SYSTEM
}

    fun setChannel(channel: ChatSorting) {
        if (!config.general.chatSorting) {
            currentChannel = ChatSorting.ALL
            rebuildChat()
            return
        }
        currentChannel = channel
        rebuildChat()
    }

fun cycleChannelUp() {
    val tabs = ChatSorting.entries.filter { it != ChatSorting.SYSTEM }
    val position = tabs.indexOf(currentChannel)
    val up = (position + 1) % tabs.size
    setChannel(tabs[up])
}

fun cycleChannelDown() {
    val tabs = ChatSorting.entries.filter { it != ChatSorting.SYSTEM }
    val position = tabs.indexOf(currentChannel)
    val down = (position - 1).mod(tabs.size)
    setChannel(tabs[down])
}

fun cycleChannelBack() {
    setChannel(ChatSorting.ALL)
}

private fun isInChatUi(): Boolean {
    return mc.level != null && screen is ChatScreen
}

fun render(graphics: RenderContext) {
        if (!config.general.chatSorting) return
        if (!isInChatUi()) return

        val startX = config.general.currentChatPos.x
        val startY = config.general.currentChatPos.y
        val scale = config.general.currentChatPos.scale

        val label = when (currentChannel) {
            ChatSorting.ALL -> "All Chat"
            ChatSorting.PARTY -> "Party Chat"
            ChatSorting.GUILD -> "Guild Chat"
            ChatSorting.COOP -> "Coop Chat"
            ChatSorting.PRIVATE -> "Private Chat"
            ChatSorting.SYSTEM -> "System Chat"
        }

        graphics.pose().pushMatrix()
        graphics.pose().scale(scale, scale)

        val ux = (startX / scale).toInt()
        val uy = (startY / scale).toInt()

        graphics.text(mc.font, label, ux, uy, ARGB.opaque(ColorCatalog.GREEN), true)

        graphics.pose().popMatrix()
    }