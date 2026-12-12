package com.cbza.net.utility.chat

import com.cbza.net.api.cushion.KeyEvent
import com.cbza.net.api.cushion.MouseButtonEvent
import com.cbza.net.config.config
import com.cbza.net.feature.general.ChatSorting
import com.cbza.net.feature.general.currentChannel
import com.cbza.net.feature.general.cycleChannelBack
import com.cbza.net.feature.general.cycleChannelDown
import com.cbza.net.feature.general.cycleChannelUp
import com.cbza.net.utility.chat.ChatKeybinds.MOUSE_OFFSET
import com.cbza.net.utility.chat.ChatKeybinds.handleCode

object ChatKeybinds {
    const val MOUSE_OFFSET = 1000

    @JvmStatic
    fun handleKey(event: KeyEvent): Boolean = handleCode(event.key())

    @JvmStatic
    fun handleMouse(event: MouseButtonEvent): Boolean {
        val button = event.button()
        if (button == 1 || button == 3) return false
        return handleCode(MOUSE_OFFSET + button)
    }

    private fun handleCode(code: Int): Boolean {
        if (!config.general.chatSorting) return false
        if (code <= 0) return false

        when (code) {
            config.general.cycleKeyUp -> cycleChannelUp()
            config.general.cycleKeyDown -> cycleChannelDown()
            config.general.cycleKeyBack -> cycleChannelBack()
            else -> return false
        }
        return true
    }

    @JvmStatic
    fun applyForcedPrefix(message: String): String {
        if (!config.general.chatSorting || !config.general.forceChatChannel) return message
        if (message.startsWith("/")) return message
        val prefix = when (currentChannel) {
            ChatSorting.ALL -> null
            ChatSorting.PARTY -> "/pc "
            ChatSorting.GUILD -> "/gc "
            ChatSorting.COOP -> "/cc "
            ChatSorting.PRIVATE -> null
            ChatSorting.SYSTEM -> null
        } ?: return message
        return prefix + message
    }
}