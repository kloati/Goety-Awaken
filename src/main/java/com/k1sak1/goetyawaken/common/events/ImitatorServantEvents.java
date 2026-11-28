package com.k1sak1.goetyawaken.common.events;

import com.k1sak1.goetyawaken.common.compat.ModLoadedUtil;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.ImitatorServant;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.ImitatorServantMorphCache;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ImitatorServantEvents {

    public static final String MORPH_TAG = "ImitatorServantMorph";

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        CompoundTag persistent = entity.getPersistentData();
        if (!persistent.contains(MORPH_TAG)) {
            return;
        }
        if (!ModLoadedUtil.isModLoaded(ModLoadedUtil.IMITATOR)) {
            return;
        }
        if (!(entity instanceof Mob mob) || mob.level().isClientSide) {
            return;
        }
        CompoundTag morphData = persistent.getCompound(MORPH_TAG);
        int time = morphData.getInt("Time") - 1;
        morphData.putInt("Time", time);
        float sharedHealth = morphData.getFloat("Health");
        if (sharedHealth != mob.getHealth()) {
            sharedHealth = mob.getHealth();
            morphData.putFloat("Health", sharedHealth);
        }
        float sharedMax = morphData.getFloat("MaxHealth");
        if (time > 0) {
            return;
        }
        if (sharedHealth <= 0.0F) {
            mob.discard();
            return;
        }
        if (!ImitatorServant.canConvertToServant(mob)) {
            morphData.putInt("Time", 1);
            return;
        }
        if (ImitatorServant.morphBack(mob, sharedHealth, sharedMax) == null) {
            mob.discard();
        }
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        if (event.isCanceled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        CompoundTag persistent = entity.getPersistentData();
        if (!persistent.contains(MORPH_TAG)) {
            return;
        }
        if (!ModLoadedUtil.isModLoaded(ModLoadedUtil.IMITATOR)) {
            return;
        }
        if (!(entity instanceof Mob mob) || mob.level().isClientSide) {
            return;
        }
        if (event.getAmount() < mob.getHealth()) {
            return;
        }
        if (!ImitatorServant.canConvertToServant(mob)) {
            return;
        }
        event.setCanceled(true);
        CompoundTag morphData = persistent.getCompound(MORPH_TAG);
        revealAndDie(mob, event.getSource(), mob.getHealth(), morphData.getFloat("MaxHealth"));
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.isCanceled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        CompoundTag persistent = entity.getPersistentData();
        if (!persistent.contains(MORPH_TAG)) {
            return;
        }
        if (!ModLoadedUtil.isModLoaded(ModLoadedUtil.IMITATOR)) {
            return;
        }
        if (!(entity instanceof Mob mob) || mob.level().isClientSide) {
            return;
        }
        CompoundTag morphData = persistent.getCompound(MORPH_TAG);
        float sharedHealth = morphData.getFloat("Health");
        float sharedMax = morphData.getFloat("MaxHealth");
        if (sharedHealth <= 0.0F) {
            event.setCanceled(true);
            mob.discard();
            return;
        }
        if (!ImitatorServant.canConvertToServant(mob)) {
            return;
        }
        event.setCanceled(true);
        revealAndDie(mob, event.getSource(), sharedHealth, sharedMax);
    }

    private static void revealAndDie(Mob mob, DamageSource source, float sharedHealth, float sharedMax) {
        ImitatorServant servant = ImitatorServant.morphBack(mob, sharedHealth, sharedMax);
        if (servant == null) {
            mob.discard();
            return;
        }
        if (!servant.hurt(source, Float.MAX_VALUE)) {
            servant.hurt(servant.damageSources().genericKill(), Float.MAX_VALUE);
        }
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        ImitatorServantMorphCache.invalidate();
    }
}
