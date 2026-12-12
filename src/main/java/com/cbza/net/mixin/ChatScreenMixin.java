package com.cbza.net.mixin;

import com.cbza.net.utility.chat.ChatKeybinds;
import net.minecraft.client.gui.screens.ChatScreen;

import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.input.KeyEvent;

@Mixin(ChatScreen.class)
public class ChatScreenMixin {
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void cbza$onKeyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (ChatKeybinds.handleKey(event)) {
            cir.setReturnValue(true);
        }
    }
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void cbza$onMouseClicked(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (ChatKeybinds.handleMouse(event)) {
            cir.setReturnValue(true);
        }
    }
    @ModifyVariable(method = "handleChatInput", at = @At("HEAD"), argsOnly = true)
    private String cbza$forceChannel(String message) {
        return ChatKeybinds.applyForcedPrefix(message);
    }
}
