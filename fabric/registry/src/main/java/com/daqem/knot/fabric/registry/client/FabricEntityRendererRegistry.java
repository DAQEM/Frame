package com.daqem.knot.fabric.registry.client;

import com.daqem.knot.registry.client.EntityRendererRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.Objects;
import java.util.function.Supplier;

public class FabricEntityRendererRegistry implements EntityRendererRegistry {

    @Override
    public <T extends Entity> void register(Supplier<? extends EntityType<? extends T>> type, EntityRendererProvider<T> provider) {
        EntityType<? extends T> entityType = type.get();
        Identifier key = Objects.requireNonNull(BuiltInRegistries.ENTITY_TYPE.getKey(entityType), () -> "Unregistered entity type: " + entityType);
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, key, provider);
    }
}