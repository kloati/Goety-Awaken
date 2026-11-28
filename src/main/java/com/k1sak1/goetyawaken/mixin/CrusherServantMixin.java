package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.ally.illager.CrusherServant;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.api.IArmorEnhanceable;
import com.k1sak1.goetyawaken.common.entities.ally.PaleGolemServant;
import com.k1sak1.goetyawaken.common.entities.ally.illager.RoyalguardServant;
import com.k1sak1.goetyawaken.common.entities.ally.illager.SoulBoundRoyalguardServant;
import com.k1sak1.goetyawaken.common.entities.ally.illager.TowerGuardServant;
import com.k1sak1.goetyawaken.common.entities.ally.undead.skeleton.SkeletonTowerGuardServant;
import com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieRoyalGuardServant;
import com.k1sak1.goetyawaken.utils.ArmorEnhancementHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

@Mixin(CrusherServant.class)
public class CrusherServantMixin implements IArmorEnhanceable {

    @Unique
    private static final EntityDataAccessor<Boolean> DATA_ARMOR_ENHANCEMENT = SynchedEntityData.defineId(CrusherServant.class, EntityDataSerializers.BOOLEAN);

    @Unique
    private static final UUID ARMOR_ENHANCEMENT_MODIFIER_UUID = UUID.fromString("5df81ebc-781c-40d2-858c-56185c6e7719");

    @Inject(method = "registerGoals", at = @At("TAIL"), remap = true)
    private void injectRepairShieldGoal(CallbackInfo ci) {
        CrusherServant self = (CrusherServant) (Object) this;
        self.goalSelector.addGoal(4, new RepairShieldGoal(self));
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"), remap = true)
    private void defineArmorEnhancementData(CallbackInfo ci) {
        ((CrusherServant) (Object) this).getEntityData().define(DATA_ARMOR_ENHANCEMENT, false);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"), remap = true)
    private void writeArmorEnhancementData(CompoundTag tag, CallbackInfo ci) {
        ArmorEnhancementHelper.writeToNbt(tag, this);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"), remap = true)
    private void readArmorEnhancementData(CompoundTag tag, CallbackInfo ci) {
        ArmorEnhancementHelper.readFromNbt(tag, this);
    }

    @Override
    @Unique
    public boolean hasArmorEnhancement() {
        return ((CrusherServant) (Object) this).getEntityData().get(DATA_ARMOR_ENHANCEMENT);
    }

    @Override
    @Unique
    public void setArmorEnhancement(boolean hasArmorEnhancement) {
        ArmorEnhancementHelper.setArmorEnhancement(((CrusherServant) (Object) this), DATA_ARMOR_ENHANCEMENT, ARMOR_ENHANCEMENT_MODIFIER_UUID, hasArmorEnhancement);
    }

    private static class RepairShieldGoal extends Goal {
        private static final int SEARCH_RADIUS = 16;
        private final CrusherServant crusher;

        public RepairShieldGoal(CrusherServant crusher) {
            this.crusher = crusher;
            this.setFlags(EnumSet.of(Goal.Flag.LOOK, Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!(this.crusher.level() instanceof ServerLevel)) {
                return false;
            }
            if (this.crusher.getTarget() != null && this.crusher.getTarget().isAlive()) {
                return false;
            }
            return !this.crusher.itemsInInv(this::isPaleSteelIngot).isEmpty()
                    && this.findShieldlessAlly() != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.findShieldlessAlly() != null
                    && !this.crusher.itemsInInv(this::isPaleSteelIngot).isEmpty();
        }

        @Override
        public void tick() {
            LivingEntity ally = this.findShieldlessAlly();
            if (ally == null) {
                return;
            }

            if (!this.crusher.isWithinDistance(ally, 2.5D)) {
                this.crusher.getNavigation().moveTo(ally.getX(), ally.getY(), ally.getZ(), 0.75F);
            } else {
                this.crusher.getNavigation().stop();
                Optional<ItemStack> ingotOpt = this.crusher.itemsInInv(this::isPaleSteelIngot).stream().findFirst();
                if (ingotOpt.isPresent()) {
                    ItemStack ingot = ingotOpt.get();
                    ingot.shrink(1);
                    this.crusher.getInventory().setChanged();

                    if (ally instanceof TowerGuardServant towerGuard) {
                        towerGuard.regenerateShield();
                    } else if (ally instanceof RoyalguardServant royalGuard) {
                        royalGuard.regenerateShield();
                    } else if (ally instanceof SoulBoundRoyalguardServant soulBoundRoyalGuard) {
                        soulBoundRoyalGuard.regenerateShield();
                    } else if (ally instanceof ZombieRoyalGuardServant zombieRoyalGuard) {
                        zombieRoyalGuard.regenerateShield();
                    } else if (ally instanceof SkeletonTowerGuardServant skeletonTowerGuard) {
                        skeletonTowerGuard.regenerateShield();
                    } else if (ally instanceof PaleGolemServant paleGolem) {
                        paleGolem.heal(paleGolem.getMaxHealth() * 0.20F);
                    }

                    this.crusher.level().playSound(null, ally.blockPosition(),
                            SoundEvents.ARMOR_EQUIP_GENERIC,
                            this.crusher.getSoundSource(), 1.0F, 1.0F);
                }
            }
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        private boolean isPaleSteelIngot(ItemStack stack) {
            return stack.is(ModItems.PALE_STEEL_INGOT.get());
        }

        private LivingEntity findShieldlessAlly() {
            return this.crusher.level().getEntitiesOfClass(
                    LivingEntity.class,
                    this.crusher.getBoundingBox().inflate(SEARCH_RADIUS),
                    entity -> {
                        if (entity == this.crusher) {
                            return false;
                        }
                        if (!MobUtil.areAllies(this.crusher, entity)) {
                            return false;
                        }
                        if (entity instanceof Mob mob && mob.getTarget() != null && mob.getTarget().isAlive()) {
                            return false;
                        }
                        if (entity instanceof TowerGuardServant towerGuard) {
                            return !towerGuard.hasShield() || towerGuard.isShieldHidden();
                        }
                        if (entity instanceof RoyalguardServant royalGuard) {
                            return !royalGuard.hasShield() || royalGuard.isShieldHidden();
                        }
                        if (entity instanceof SoulBoundRoyalguardServant soulBoundRoyalGuard) {
                            return !soulBoundRoyalGuard.hasShield() || soulBoundRoyalGuard.isShieldHidden();
                        }
                        if (entity instanceof ZombieRoyalGuardServant zombieRoyalGuard) {
                            return !zombieRoyalGuard.hasShield() || zombieRoyalGuard.isShieldHidden();
                        }
                        if (entity instanceof SkeletonTowerGuardServant skeletonTowerGuard) {
                            return !skeletonTowerGuard.hasShield() || skeletonTowerGuard.isShieldHidden();
                        }
                        if (entity instanceof PaleGolemServant paleGolem) {
                            return paleGolem.getHealth() < paleGolem.getMaxHealth();
                        }
                        return false;
                    }).stream().findFirst().orElse(null);
        }
    }
}
