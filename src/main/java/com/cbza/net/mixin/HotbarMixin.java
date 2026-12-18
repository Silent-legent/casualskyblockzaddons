package com.cbza.net.mixin;

import com.cbza.net.feature.general.RarityBackground;

//? if >=26.2 {
/*import net.minecraft.client.gui.Hud;
 *///?} else {
import net.minecraft.client.gui.Gui;
//?}

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.2 {
/*@Mixin(Hud.class)
 *///?} else {
@Mixin(Gui.class)
//?}
public class HotbarMixin {

    @Inject(method = "extractItemHotbar", at = @At("HEAD"))
    private void cbza$hotbarStart(CallbackInfo ci) {
        RarityBackground.drawingHotbar = true;
    }

    @Inject(method = "extractItemHotbar", at = @At("RETURN"))
    private void cbza$hotbarEnd(CallbackInfo ci) {
        RarityBackground.drawingHotbar = false;
    }
}