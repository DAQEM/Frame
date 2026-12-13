package com.daqem.knot.events.mixin.client;

import com.daqem.knot.events.client.ClientScreenEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Inject(method = "extractLabels(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("RETURN"))
    private void knot$onRenderForeground(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ClientScreenEvent.RENDER_CONTAINER_FOREGROUND.invoker().onRenderForeground(
                (AbstractContainerScreen<?>) (Object) this,
                graphics,
                graphics.mouseX(),
                graphics.mouseY()
        );
    }
}