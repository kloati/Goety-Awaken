package com.k1sak1.goetyawaken.utils;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.AbstractSkeletonServant;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.SkeletonServant;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.WitherSkeletonServant;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieServant;
import com.Polarice3.Goety.common.entities.hostile.servants.Inferno;
import com.Polarice3.Goety.common.entities.util.SummonCircle;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.Prophet;
import com.k1sak1.goetyawaken.common.entities.util.EmergingUndead;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class ProphetSummonHelper {

    private static final double[] WAVE_RADIUS = { 3.0D, 4.0D, 5.0D };

    private ProphetSummonHelper() {
    }

    public static void performSummonWave(IProphet prophet, int wave) {
        Mob prophetMob = prophet.prophetMob();
        if (!(prophetMob.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        int difficulty = prophet.prophetDifficultyLevel();
        if (wave == 3) {
            if (difficulty < 4) {
                return;
            }
            summonInferno(serverLevel, prophet, difficulty);
            return;
        }
        if (wave == 1 && difficulty < 3) {
            return;
        }
        int count;
        if (wave == 2) {
            count = 4;
        } else {
            count = 2;
        }
        double radius = WAVE_RADIUS[wave];
        int summonColor = prophet.prophetIsSecondPhase() ? 0xDC143C : 0xFFD700;
        double baseAngle = wave * 0.7D + prophetMob.getRandom().nextDouble() * 0.4D;
        for (int i = 0; i < count; ++i) {
            double angle = baseAngle + i * (Math.PI * 2.0D / count);
            double x = prophetMob.getX() + Math.cos(angle) * radius;
            double z = prophetMob.getZ() + Math.sin(angle) * radius;
            BlockPos ground = Prophet.findGround(serverLevel, x, prophetMob.getY() + 1.0D, z);
            LivingEntity servant = createServantForWave(serverLevel, prophet, wave, ground);
            if (servant == null) {
                continue;
            }
            float yaw = (float) Math.toDegrees(Math.atan2(-(prophetMob.getX() - ground.getX() - 0.5D),
                    prophetMob.getZ() - ground.getZ() - 0.5D));
            servant.moveTo(ground.getX() + 0.5D, ground.getY(), ground.getZ() + 0.5D, yaw, 0.0F);
            if (servant instanceof IOwned owned) {
                owned.setTrueOwner(prophetMob);
                owned.setLimitedLife(30 * (45 + prophetMob.getRandom().nextInt(90)));
            }
            if (servant instanceof Mob mob) {
                mob.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(servant.blockPosition()),
                        MobSpawnType.MOB_SUMMONED, null, null);
            }
            if (servant instanceof Summoned summoned) {
                summoned.setUpgraded(true);
            }
            if (servant instanceof AbstractSkeletonServant skeleton) {
                skeleton.reassessWeaponGoal();
            }
            applyDifficultyBuffs(servant, difficulty);
            EmergingUndead.spawn(serverLevel, servant, ground.getX() + 0.5D, ground.getY(),
                    ground.getZ() + 0.5D, yaw);
            ServerParticleUtil.summonUndeadParticles(serverLevel, servant, new ColorUtil(summonColor), summonColor, 0xFFFFFF);
        }
        prophetMob.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.5F, 0.7F + wave * 0.1F);
    }

    private static LivingEntity createServantForWave(ServerLevel level, IProphet prophet, int wave, BlockPos pos) {
        Mob prophetMob = prophet.prophetMob();
        EntityType<?> type;
        if (wave == 2) {
            type = ModEntityType.ZOMBIE_VILLAGER_SERVANT.get();
        } else if (wave == 1) {
            if (prophetMob.getRandom().nextBoolean()) {
                ZombieServant temp = new ZombieServant(ModEntityType.ZOMBIE_SERVANT.get(), level);
                type = temp.getVariant(level, pos);
            } else {
                SkeletonServant temp = new SkeletonServant(ModEntityType.SKELETON_SERVANT.get(), level);
                type = temp.getVariant(null, level, pos);
            }
        } else {
            type = prophetMob.getRandom().nextBoolean()
                    ? ModEntityType.ZPIGLIN_SERVANT.get()
                    : ModEntityType.WITHER_SKELETON_SERVANT.get();
        }
        Entity entity = type.create(level);
        if (entity instanceof LivingEntity living) {
            return living;
        }
        return null;
    }

    private static void summonInferno(ServerLevel level, IProphet prophet, int difficulty) {
        Mob prophetMob = prophet.prophetMob();
        double angle = prophetMob.getRandom().nextDouble() * Math.PI * 2.0D;
        double x = prophetMob.getX() + Math.cos(angle) * 4.0D;
        double z = prophetMob.getZ() + Math.sin(angle) * 4.0D;
        BlockPos ground = Prophet.findGround(level, x, prophetMob.getY() + 1.0D, z);
        Inferno inferno = new Inferno(ModEntityType.INFERNO.get(), level);
        inferno.moveTo(ground.getX() + 0.5D, ground.getY(), ground.getZ() + 0.5D, 0.0F, 0.0F);
        inferno.setTrueOwner(prophetMob);
        inferno.setLimitedLife(30 * (45 + prophetMob.getRandom().nextInt(90)));
        if (difficulty >= 5) {
            inferno.setUpgraded(true);
        }
        SummonCircle summonCircle = new SummonCircle(level, ground, inferno, true, true, prophetMob);
        level.addFreshEntity(summonCircle);
        prophetMob.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.5F, 0.6F);
    }

    private static void applyDifficultyBuffs(LivingEntity entity, int difficulty) {
        if (!(entity instanceof Mob mob)) {
            return;
        }
        if (entity instanceof WitherSkeletonServant) {
            ItemStack weapon = new ItemStack(entity.getRandom().nextBoolean() ? Items.BOW : Items.IRON_SWORD);
            entity.setItemSlot(EquipmentSlot.MAINHAND, weapon);
            mob.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            applyEliteBuffs(entity, mob, difficulty);
            return;
        }
        if (difficulty < 2) {
            return;
        }
        boolean zombieLike = entity instanceof ZombieServant;
        boolean skeletonLike = entity instanceof AbstractSkeletonServant;
        if (!zombieLike && !skeletonLike) {
            return;
        }
        if (entity.getMainHandItem().isEmpty()) {
            ItemStack weapon = new ItemStack(skeletonLike ? Items.BOW : Items.IRON_SWORD);
            entity.setItemSlot(EquipmentSlot.MAINHAND, weapon);
            mob.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        }
        applyEliteBuffs(entity, mob, difficulty);
    }

    private static void applyEliteBuffs(LivingEntity entity, Mob mob, int difficulty) {
        if (difficulty < 3) {
            return;
        }
        if (entity.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            entity.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            mob.setDropChance(EquipmentSlot.HEAD, 0.0F);
        }
        for (EquipmentSlot slot : new EquipmentSlot[] { EquipmentSlot.MAINHAND, EquipmentSlot.HEAD }) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (!stack.isEmpty() && !stack.isEnchanted()) {
                ItemStack enchanted = EnchantmentHelper.enchantItem(entity.getRandom(), stack,
                        20 + entity.getRandom().nextInt(20), true);
                entity.setItemSlot(slot, enchanted);
                mob.setDropChance(slot, 0.0F);
            }
        }
    }
}
