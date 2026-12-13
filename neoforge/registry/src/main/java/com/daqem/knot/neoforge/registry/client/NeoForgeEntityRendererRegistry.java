package com.daqem.knot.neoforge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.EntityRendererRegistry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class NeoForgeEntityRendererRegistry implements EntityRendererRegistry {

    private static final Map<Supplier<? extends EntityType<?>>, EntityRendererProvider<?>> RENDERERS = new ConcurrentHashMap<>();

    @Override
    public <T extends Entity> void register(Supplier<? extends EntityType<? extends T>> type, EntityRendererProvider<T> provider) {
        RENDERERS.put(type, provider);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(RegisterEvent event) {
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
            RENDERERS.forEach((typeSupplier, provider) -> {
                EntityType<?> type = typeSupplier.get();
                Identifier key = Objects.requireNonNull(BuiltInRegistries.ENTITY_TYPE.getKey(type), () -> "Unregistered entity type: " + type);
                helper.register(key, provider);
            });
            RENDERERS.clear();
        });
    }
}