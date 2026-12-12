package com.cbza.net.api.cushion

import com.mojang.blaze3d.platform.InputConstants

fun keyDisplayName(code: Int): String = InputConstants.UNKNOWN.type.getOrCreate(code).displayName.string