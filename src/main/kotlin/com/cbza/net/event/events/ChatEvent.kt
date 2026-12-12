package com.cbza.net.event.events

import com.cbza.net.api.cushion.ChatComponent
import com.cbza.net.event.CancellableEvent

class ChatEvent @JvmOverloads constructor(
    val component: ChatComponent,
    val text: String = component.string,
    override var isCancelled: Boolean = false
) : CancellableEvent