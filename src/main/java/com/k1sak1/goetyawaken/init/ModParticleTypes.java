package com.k1sak1.goetyawaken.init;

import com.k1sak1.goetyawaken.common.particle.RingParticleData;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.particle.AltarGatherParticleOption;
import com.k1sak1.goetyawaken.common.particle.EyeGatherParticleOption;
import com.k1sak1.goetyawaken.common.particle.ProphetLightningParticleOption;
import com.k1sak1.goetyawaken.common.particle.RingParticle;
import com.k1sak1.goetyawaken.common.particle.SeismicGatherParticleOption;
import com.k1sak1.goetyawaken.common.particle.SeismicSquareParticleOption;
import com.k1sak1.goetyawaken.common.particle.SoulStreamParticleOption;
import com.k1sak1.goetyawaken.common.particle.SulfurScorchParticleOption;
import com.k1sak1.goetyawaken.common.particle.TyphoonElementParticleOption;
import com.k1sak1.goetyawaken.common.particle.TyphoonParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModParticleTypes {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister
            .create(ForgeRegistries.PARTICLE_TYPES, GoetyAwaken.MODID);

    public static final RegistryObject<ParticleType<RingParticleData>> RING = PARTICLE_TYPES
            .register("tower_guard_ring",
                    () -> new ParticleType<>(false, RingParticleData.DESERIALIZER) {
                        @Override
                        public com.mojang.serialization.Codec<RingParticleData> codec() {
                            return RingParticleData.CODEC(RING.get());
                        }
                    });

    public static final RegistryObject<ParticleType<SeismicSquareParticleOption>> SEISMIC_SQUARE = PARTICLE_TYPES
            .register("seismic_square",
                    () -> new ParticleType<>(true, SeismicSquareParticleOption.DESERIALIZER) {
                        @Override
                        public com.mojang.serialization.Codec<SeismicSquareParticleOption> codec() {
                            return SeismicSquareParticleOption.CODEC;
                        }
                    });

    public static final RegistryObject<ParticleType<SeismicGatherParticleOption>> SEISMIC_GATHER = PARTICLE_TYPES
            .register("seismic_gather",
                    () -> new ParticleType<>(true, SeismicGatherParticleOption.DESERIALIZER) {
                        @Override
                        public com.mojang.serialization.Codec<SeismicGatherParticleOption> codec() {
                            return SeismicGatherParticleOption.CODEC;
                        }
                    });

    public static final RegistryObject<ParticleType<EyeGatherParticleOption>> EYE_GATHER = PARTICLE_TYPES
            .register("eye_gather",
                    () -> new ParticleType<>(true, EyeGatherParticleOption.DESERIALIZER) {
                        @Override
                        public com.mojang.serialization.Codec<EyeGatherParticleOption> codec() {
                            return EyeGatherParticleOption.CODEC;
                        }
                    });

    public static final RegistryObject<ParticleType<AltarGatherParticleOption>> ALTAR_GATHER = PARTICLE_TYPES
            .register("altar_gather",
                    () -> new ParticleType<>(true, AltarGatherParticleOption.DESERIALIZER) {
                        @Override
                        public com.mojang.serialization.Codec<AltarGatherParticleOption> codec() {
                            return AltarGatherParticleOption.CODEC;
                        }
                    });

    public static final RegistryObject<ParticleType<SoulStreamParticleOption>> SOUL_STREAM = PARTICLE_TYPES
            .register("soul_stream",
                    () -> new ParticleType<>(true, SoulStreamParticleOption.DESERIALIZER) {
                        @Override
                        public com.mojang.serialization.Codec<SoulStreamParticleOption> codec() {
                            return SoulStreamParticleOption.CODEC;
                        }
                    });

    public static final RegistryObject<ParticleType<TyphoonParticleOption>> TYPHOON = PARTICLE_TYPES
            .register("typhoon",
                    () -> new ParticleType<>(true, TyphoonParticleOption.DESERIALIZER) {
                        @Override
                        public com.mojang.serialization.Codec<TyphoonParticleOption> codec() {
                            return TyphoonParticleOption.CODEC;
                        }
                    });

    public static final RegistryObject<ParticleType<TyphoonElementParticleOption>> TYPHOON_ELEMENT = PARTICLE_TYPES
            .register("typhoon_element",
                    () -> new ParticleType<>(true, TyphoonElementParticleOption.DESERIALIZER) {
                        @Override
                        public com.mojang.serialization.Codec<TyphoonElementParticleOption> codec() {
                            return TyphoonElementParticleOption.CODEC;
                        }
                    });

    public static final RegistryObject<ParticleType<SulfurScorchParticleOption>> SULFUR_SCORCH = PARTICLE_TYPES
            .register("sulfur_scorch",
                    () -> new ParticleType<>(false, SulfurScorchParticleOption.DESERIALIZER) {
                        @Override
                        public com.mojang.serialization.Codec<SulfurScorchParticleOption> codec() {
                            return SulfurScorchParticleOption.CODEC;
                        }
                    });

    public static final RegistryObject<SimpleParticleType> HAIL = PARTICLE_TYPES.register("hail",
            () -> new SimpleParticleType(false));

    public static final RegistryObject<ParticleType<ProphetLightningParticleOption>> PROPHET_LIGHTNING = PARTICLE_TYPES
            .register("prophet_lightning",
                    () -> new ParticleType<>(true, ProphetLightningParticleOption.DESERIALIZER) {
                        @Override
                        public com.mojang.serialization.Codec<ProphetLightningParticleOption> codec() {
                            return ProphetLightningParticleOption.CODEC;
                        }
                    });

}