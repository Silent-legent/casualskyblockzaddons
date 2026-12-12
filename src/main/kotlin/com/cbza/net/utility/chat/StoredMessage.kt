package com.cbza.net.utility.chat

import com.cbza.net.api.cushion.ChatComponent
import com.cbza.net.api.cushion.chat
import com.cbza.net.config.config
import com.cbza.net.api.cushion.KeyEvent

import com.cbza.net.event.EventBus
import com.cbza.net.event.events.ChatEvent
import com.cbza.net.event.events.ServerJoinEvent
import com.cbza.net.feature.general.ChatSorting
import com.cbza.net.feature.general.currentChannel
import com.cbza.net.feature.general.cycleChannelBack
import com.cbza.net.feature.general.cycleChannelDown
import com.cbza.net.feature.general.cycleChannelUp
import com.cbza.net.feature.general.getChannel

var rebuilding = false

data class StoredMessage(val text: String, val channel: ChatSorting, val component: ChatComponent) {}
object ChatHistory {
    init {
        EventBus.subscribe<ChatEvent> { event ->
            if (!rebuilding) {
                val stored = addMessage(event.component)
                if (!isVisible(stored)) event.isCancelled = true
            }
        }
        EventBus.subscribe<ServerJoinEvent> {
            cycleChannelBack()
        }
    }
}

val history = mutableListOf<StoredMessage>()

fun addMessage(component: ChatComponent): StoredMessage {
    val text = component.string
    val message = StoredMessage(text, getChannel(text), component)
    history.add(message)
    if (history.size > config.general.maxHistory) {
        history.removeFirst()
    }
    return message
}

fun isVisible(message: StoredMessage): Boolean {
    if (currentChannel == ChatSorting.ALL) return true
    if (message.channel == ChatSorting.PRIVATE) return true
    if (message.channel == ChatSorting.SYSTEM && config.general.systemMessages) return true
    return message.channel == currentChannel
}

fun visibleMessages(): List<StoredMessage> {
    return history.filter { isVisible(it) }
}

fun rebuildChat() {
    rebuilding = true
    try {
        chat.clearMessages(false)
        for (stored in visibleMessages()) {
            chat.addClientSystemMessage(stored.component)
        }
    } finally {
        rebuilding = false
    }
}
