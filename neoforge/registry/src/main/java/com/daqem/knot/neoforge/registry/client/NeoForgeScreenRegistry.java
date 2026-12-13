package com.daqem.knot.neoforge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.ScreenBinder;
import com.daqem.knot.registry.client.ScreenRegistry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class NeoForgeScreenRegistry implements ScreenRegistry {
    private static final Map<Supplier<? extends MenuType<?>>, ScreenBinder<?, ?>> BINDINGS = new HashMap<>();

    @Override
    public <T extends AbstractContainerMenu, U extends Screen & MenuAccess<@NotNull T>> void bind(
            Supplier<? extends MenuType<? extends @NotNull T>> menuType,
            ScreenBinder<T, U> screenBinder) {
        BINDINGS.put(menuType, screenBinder);
    }

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void onRegisterScreens(RegisterEvent event) {
        event.register(ClientRegistries.MENU_SCREEN, helper -> {
            BINDINGS.forEach((typeSupplier, binder) -> {
                MenuType<?> menuType = typeSupplier.get();
                Identifier key = Objects.requireNonNull(BuiltInRegistries.MENU.getKey(menuType), () -> "Unregistered menu type: " + menuType);
                helper.register(key, toConstructor((ScreenBinder) binder));
            });
            BINDINGS.clear();
        });
    }

    private static <T extends AbstractContainerMenu, U extends Screen & MenuAccess<@NotNull T>> MenuScreens.ScreenConstructor<T, U> toConstructor(ScreenBinder<T, U> binder) {
        return binder::create;
    }
}