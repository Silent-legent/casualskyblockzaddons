package com.cbza.net.api.cushion

typealias CharacterEvent = net.minecraft.client.input.CharacterEvent
typealias MouseButtonEvent = net.minecraft.client.input.MouseButtonEvent
typealias KeyEvent = net.minecraft.client.input.KeyEvent

fun MouseButtonEvent.isLeftClick(): Boolean = button() == LEFT_MOUSE
fun MouseButtonEvent.isRightClick(): Boolean = button() == RIGHT_MOUSE

private const val LEFT_MOUSE = 1
private const val RIGHT_MOUSE = 3