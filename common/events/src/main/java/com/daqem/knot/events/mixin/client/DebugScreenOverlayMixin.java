package com.daqem.knot.events.mixin.client;

import com.daqem.knot.events.client.ClientHudEvent;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugGroupContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenOverlayMixin {

    @Inject(
            method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/debug/DebugColumn;newFrame()V",
                    ordinal = 0
            )
    )
    private void knot$onRenderLines(
            GuiGraphicsExtractor graphics,
            CallbackInfo ci,
            @Local(ordinal = 0) DebugGroupContents leftPriority,
            @Local(ordinal = 1) DebugGroupContents rightPriority
    ) {
        ClientHudEvent.DEBUG_TEXT_LEFT.invoker().onGatherDebugText(leftPriority.lines());
        ClientHudEvent.DEBUG_TEXT_RIGHT.invoker().onGatherDebugText(rightPriority.lines());
    }
}