package com.daqem.knot.neoforge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.ParticleProviderRegistry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class NeoForgeParticleProviderRegistry implements ParticleProviderRegistry {

    private static final List<Registration<?>> REGISTRATIONS = new ArrayList<>();

    @Override
    public <T extends ParticleOptions> void register(ParticleType<@NotNull T> type, ParticleProvider<@NotNull T> provider) {
        REGISTRATIONS.add(new Registration<>(type, provider, null));
    }

    @Override
    public <T extends ParticleOptions> void register(ParticleType<@NotNull T> type, SpriteParticleProvider<@NotNull T> provider) {
        REGISTRATIONS.add(new Registration<>(type, null, provider));
    }

    @SubscribeEvent
    public static void onRegisterParticles(RegisterEvent event) {
        event.register(ClientRegistries.PARTICLE_PROVIDER, helper -> {
            for (Registration<?> reg : REGISTRATIONS) {
                registerParticle(helper, reg);
            }
            REGISTRATIONS.clear();
        });
    }

    private static <T extends ParticleOptions> void registerParticle(RegisterEvent.RegisterHelper<ParticleProvider<?>> helper, Registration<T> reg) {
        Identifier key = Objects.requireNonNull(BuiltInRegistries.PARTICLE_TYPE.getKey(reg.type()), () -> "Unregistered particle type: " + reg.type());
        if (reg.provider() != null) {
            helper.register(key, reg.provider());
        } else if (reg.spriteProvider() != null) {
            helper.register(key, ParticleResources.instantiateSpriteParticleRegistration(reg.type(), spriteSet -> reg.spriteProvider().create(spriteSet)));
        }
    }

    private record Registration<T extends ParticleOptions>(
            ParticleType<@NotNull T> type,
            @Nullable ParticleProvider<@NotNull T> provider,
            @Nullable SpriteParticleProvider<@NotNull T> spriteProvider
    ) {
    }
}