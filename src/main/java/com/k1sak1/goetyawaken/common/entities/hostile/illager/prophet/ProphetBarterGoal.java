package com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet;

import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.WitchBarterHelper;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class ProphetBarterGoal extends Goal {

    private static final ResourceLocation LOOT_TABLE = new ResourceLocation("goetyawaken",
            "gameplay/prophet_bartering");

    private final Prophet prophet;
    private int progress = 100;

    public ProphetBarterGoal(Prophet prophet) {
        this.prophet = prophet;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        return !this.prophet.isDeadOrDying() && !this.prophet.isTransforming()
                && this.prophet.getOffhandItem().is(ModTags.Items.WITCH_CURRENCY);
    }

    @Override
    public boolean canContinueToUse() {
        return !this.prophet.isDeadOrDying() && this.prophet.getOffhandItem().is(ModTags.Items.WITCH_CURRENCY);
    }

    @Override
    public void start() {
        this.progress = 100;
        WitchBarterHelper.setTimer(this.prophet, 5);
        this.spawnParticles();
    }

    @Override
    public void tick() {
        this.prophet.setTarget(null);
        LivingEntity trader = WitchBarterHelper.getTrader(this.prophet);
        if (--this.progress > 0) {
            this.prophet.getNavigation().stop();
            if (trader != null && this.prophet.distanceTo(trader) <= 16.0F) {
                this.prophet.getLookControl().setLookAt(trader);
            }
        }
        if (this.progress <= 0) {
            Vec3 throwTarget = trader != null ? trader.position() : this.prophet.position();
            if (this.prophet.level() instanceof ServerLevel serverLevel) {
                float luck = this.prophet.getOffhandItem().is(ModTags.Items.WITCH_BETTER_CURRENCY) ? 1.0F : 0.0F;
                LootTable lootTable = serverLevel.getServer().getLootData().getLootTable(LOOT_TABLE);
                for (ItemStack stack : lootTable.getRandomItems(new LootParams.Builder(serverLevel)
                        .withParameter(LootContextParams.THIS_ENTITY, this.prophet)
                        .withParameter(LootContextParams.ORIGIN, this.prophet.position())
                        .withLuck(luck)
                        .create(LootContextParamSets.GIFT))) {
                    BehaviorUtils.throwItem(this.prophet, stack, throwTarget.add(0.0D, 1.0D, 0.0D));
                }
            }
            this.clearTrade();
        }
        if (this.prophet.hurtTime != 0 && this.prophet.getOffhandItem().is(ModTags.Items.WITCH_CURRENCY)) {
            this.prophet.spawnAtLocation(this.prophet.getOffhandItem());
            this.clearTrade();
        }
    }

    @Override
    public void stop() {
        if (this.prophet.getOffhandItem().is(ModTags.Items.WITCH_CURRENCY)) {
            this.prophet.spawnAtLocation(this.prophet.getOffhandItem());
        }
        this.clearTrade();
    }

    private void clearTrade() {
        this.prophet.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        WitchBarterHelper.setTimer(this.prophet, 5);
        WitchBarterHelper.setTrader(this.prophet, null);
    }

    private void spawnParticles() {
        if (!(this.prophet.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        for (int i = 0; i < 5; ++i) {
            double dx = this.prophet.getRandom().nextGaussian() * 0.02D;
            double dy = this.prophet.getRandom().nextGaussian() * 0.02D;
            double dz = this.prophet.getRandom().nextGaussian() * 0.02D;
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.prophet.getRandomX(1.0D),
                    this.prophet.getRandomY() + 1.0D, this.prophet.getRandomZ(1.0D), 0, dx, dy, dz, 0.5D);
        }
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
