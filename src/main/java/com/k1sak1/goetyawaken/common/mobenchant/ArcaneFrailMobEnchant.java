package com.k1sak1.goetyawaken.common.mobenchant;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken")
public class ArcaneFrailMobEnchant {

    private static final float MAGIC_PERCENT_PER_LEVEL = 0.20F;

    private static final TagKey<DamageType> FORGE_IS_MAGIC = TagKey.create(Registries.DAMAGE_TYPE,
            new ResourceLocation("forge", "is_magic"));

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || event.getAmount() <= 0.0F) {
            return;
        }
        if (!isMagicDamage(event.getSource())) {
            return;
        }
        MobEnchantCapability capability = MobEnchantEventHandler.getCapability(entity);
        if (capability == null) {
            return;
        }
        int level = capability.getMobEnchantLevel(MobEnchantType.ARCANE_FRAIL);
        if (level <= 0) {
            return;
        }
        event.setAmount(event.getAmount() * (1.0F + MAGIC_PERCENT_PER_LEVEL * level));
    }

    public static boolean isMagicDamage(DamageSource source) {
        return source.is(DamageTypeTags.WITCH_RESISTANT_TO) || source.is(FORGE_IS_MAGIC);
    }
}