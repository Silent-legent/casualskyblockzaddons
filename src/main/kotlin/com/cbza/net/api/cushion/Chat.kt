package com.cbza.net.api.cushion

typealias ChatComponent = net.minecraft.network.chat.Component
typealias ChatHud = net.minecraft.client.gui.components.ChatComponent

val chat: ChatHud get() = /*? if >=26.2 {*/ /*mc.gui.hud.chat *//*?} else {*/ mc.gui.chat /*?}*/
// TODO 1: open cushion/chat.kt (your placeholder file) and add one top-level val there:
//   val chat: ChatComponent get() = ...
//   - on 26.2+ it's whatever your friend's file does: `hud.chat` on Gui, so mc.gui.hud.chat
//     (check with autocomplete that it exists)
//   - on 26.1 it's the old mc.gui.chat
//   hint: copy the shape of the `screen` line in your Cushion file, with the
//   `/*? if >=26.2 {*/ ... /*?} else {*/ ... /*?}*/` markers around the two halves.
//   Write it in the form that matches the version you're currently on; Stonecutter flips it for the others.

// TODO 2: in StoredMessage.kt:
//   - delete the zenith import AND the stonecutter comment line you made
//   - add `import com.cbza.net.api.cushion.chat`
//   - change `mc.gui.chat.` to `chat.` in rebuildChat()