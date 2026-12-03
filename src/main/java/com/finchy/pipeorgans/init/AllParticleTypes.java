package com.finchy.pipeorgans.init;

import com.finchy.pipeorgans.PipeOrgans;
import com.finchy.pipeorgans.content.particles.hauntedJet.HauntedJetParticleData;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Particle types; the client factories are registered in {@code client.PipeOrgansClientRegistry}. */
public class AllParticleTypes {

    public static final ParticleType<HauntedJetParticleData> HAUNTED_JET =
            register("haunted_jet", HauntedJetParticleData.CODEC, HauntedJetParticleData.STREAM_CODEC);

    private static <T extends ParticleOptions> ParticleType<T> register(
            String name, MapCodec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        ParticleType<T> type = new ParticleType<T>(false) {
            @Override
            public MapCodec<T> codec() {
                return codec;
            }

            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
                return streamCodec;
            }
        };
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, PipeOrgans.asResource(name), type);
    }

    public static void register() {
    }
}
