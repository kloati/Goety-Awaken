package com.k1sak1.goetyawaken.common.events;

import com.k1sak1.goetyawaken.init.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class FoodEffectEvents {
    private static final String TEARFUL_BLAST_READY = "goetyawaken_tearful_blast_ready";
    private static final int TEARFUL_BLAST_COOLDOWN = 60;

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || event.getAmount() <= 0.0F) {
            return;
        }

        MobEffectInstance effect = entity.getEffect(ModEffects.TEARFUL_BLAST.get());
        if (effect == null) {
            return;
        }

        long gameTime = entity.level().getGameTime();
        CompoundTag data = entity.getPersistentData();
        if (gameTime < data.getLong(TEARFUL_BLAST_READY)) {
            return;
        }

        int amplifier = effect.getAmplifier();
        float chance = Math.min(0.6F, 0.2F + 0.1F * amplifier);
        if (entity.getRandom().nextFloat() >= chance) {
            return;
        }

        data.putLong(TEARFUL_BLAST_READY, gameTime + TEARFUL_BLAST_COOLDOWN);
        float radius = Math.min(4.0F, 2.0F + 0.5F * amplifier);
        float damage = 4.0F + 2.0F * amplifier;
        detonate(entity, radius, damage);
    }

    private static void detonate(LivingEntity source, float radius, float damage) {
        if (!(source.level() instanceof ServerLevel level)) {
            return;
        }

        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, source.getX(), source.getY() + 0.2D, source.getZ(), 1,
                0.0D, 0.0D, 0.0D, 0.0D);
        level.playSound(null, source.getX(), source.getY(), source.getZ(), SoundEvents.GENERIC_EXPLODE,
                SoundSource.PLAYERS, 1.0F, 1.0F);

        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                source.getBoundingBox().inflate(radius),
                target -> target != source && target.isAlive())) {
            Vec3 offset = target.position().subtract(source.position());
            if (offset.lengthSqr() > radius * radius) {
                continue;
            }
            target.hurt(source.damageSources().explosion(source, source), damage);
            if (offset.lengthSqr() > 1.0E-4D) {
                Vec3 push = offset.normalize().scale(0.5D);
                target.push(push.x, 0.4D, push.z);
            }
        }
    }
}
