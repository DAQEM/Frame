package com.daqem.knot.fabric.registry.client;

import com.daqem.knot.registry.client.BlockEntityRendererRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Objects;
import java.util.function.Supplier;

public class FabricBlockEntityRendererRegistry implements BlockEntityRendererRegistry {

    @Override
    public <T extends BlockEntity, S extends BlockEntityRenderState> void bind(Supplier<? extends BlockEntityType<? extends T>> type, BlockEntityRendererProvider<T, S> provider) {
        BlockEntityType<? extends T> blockEntityType = type.get();
        Identifier key = Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntityType), () -> "Unregistered block entity type: " + blockEntityType);
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, key, provider);
    }
}