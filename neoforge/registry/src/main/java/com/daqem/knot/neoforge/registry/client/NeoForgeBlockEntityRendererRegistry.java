package com.daqem.knot.neoforge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.BlockEntityRendererRegistry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class NeoForgeBlockEntityRendererRegistry implements BlockEntityRendererRegistry {

    private static final Map<Supplier<? extends BlockEntityType<?>>, BlockEntityRendererProvider<?, ?>> PENDING_BINDINGS = new ConcurrentHashMap<>();

    @Override
    public <T extends BlockEntity, S extends BlockEntityRenderState> void bind(Supplier<? extends BlockEntityType<? extends T>> type, BlockEntityRendererProvider<T, @NotNull S> provider) {
        PENDING_BINDINGS.put(type, provider);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(RegisterEvent event) {
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> {
            PENDING_BINDINGS.forEach((typeSupplier, provider) -> {
                BlockEntityType<?> type = typeSupplier.get();
                Identifier key = Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), () -> "Unregistered block entity type: " + type);
                helper.register(key, provider);
            });
            PENDING_BINDINGS.clear();
        });
    }
}