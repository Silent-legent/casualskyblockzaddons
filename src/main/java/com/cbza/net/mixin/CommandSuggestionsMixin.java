package com.cbza.net.mixin;

import com.cbza.net.feature.general.NameSuggestKt;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.commands.SharedSuggestionProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Mixin(CommandSuggestions.class)
public abstract class CommandSuggestionsMixin {

    @Shadow @Final
    EditBox input;

    @WrapOperation(
            method = "updateCommandInfo",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/brigadier/CommandDispatcher;getCompletionSuggestions(Lcom/mojang/brigadier/ParseResults;I)Ljava/util/concurrent/CompletableFuture;"
            )
    )
    private CompletableFuture<Suggestions> cbza_addNameSuggestions(
            CommandDispatcher<SharedSuggestionProvider> dispatcher,
            ParseResults<SharedSuggestionProvider> parse,
            int cursor,
            Operation<CompletableFuture<Suggestions>> original
    ) {
        CompletableFuture<Suggestions> vanilla = original.call(dispatcher, parse, cursor);

        String full = input.getValue();
        String text = full.substring(0, Math.min(cursor, full.length())); // only what's left of the cursor
        List<String> names = NameSuggestKt.suggest(text);
        if (names.isEmpty()) return vanilla;

        // the part we replace = the last word (everything after the final space)
        SuggestionsBuilder builder = new SuggestionsBuilder(text, text.lastIndexOf(' ') + 1);
        for (String name : names) builder.suggest(name);
        CompletableFuture<Suggestions> ours = CompletableFuture.completedFuture(builder.build());

        return vanilla.thenCombine(ours, (a, b) -> Suggestions.merge(text, List.of(a, b)));
    }
}
