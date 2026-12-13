package com.daqem.knot.events.mixin.common.entity.player;

import com.daqem.knot.events.common.entity.player.PlayerEvent;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public abstract class GrindstoneMenuMixin extends Slot {

    @Shadow protected abstract int getExperienceAmount(Level par1);

    public GrindstoneMenuMixin(Container container, int i, int j, int k, Slot.Section section) {
        super(container, i, j, k, section);
    }

    @Inject(
            method = "onTake",
            at = @At("HEAD")
    )
    private void onTake(Player player, ItemStack itemStack, CallbackInfo ci) {
        PlayerEvent.GRIND_ITEM.invoker().onGrindItem(player, itemStack, getExperienceAmount(player.level()));
    }
}
