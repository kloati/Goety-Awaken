package com.k1sak1.goetyawaken.common.entities.util;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ally.illager.ProphetServant;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.UUID;
import java.util.function.Predicate;

public class SummonProphetServant extends AbstractProphetSummon implements IOwned {

    @Nullable
    private UUID ownerUUID;
    @Nullable
    private Entity cachedOwner;

    public SummonProphetServant(EntityType<?> type, Level level) {
        super(type, level);
    }

    public void setOwner(@Nullable Entity owner) {
        if (owner != null) {
            this.ownerUUID = owner.getUUID();
            this.cachedOwner = owner;
        }
    }

    @Nullable
    public Entity getOwner() {
        if (this.cachedOwner != null && !this.cachedOwner.isRemoved()) {
            return this.cachedOwner;
        } else if (this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
            this.cachedOwner = serverLevel.getEntity(this.ownerUUID);
            return this.cachedOwner;
        } else {
            return null;
        }
    }

    @Override
    public LivingEntity getTrueOwner() {
        Entity owner = this.getOwner();
        return owner instanceof LivingEntity living ? living : null;
    }

    @Override
    public UUID getOwnerId() {
        return this.ownerUUID;
    }

    @Override
    public void setOwnerId(@Nullable UUID uuid) {
        this.ownerUUID = uuid;
    }

    private boolean hostile = false;

    @Override
    public void setHostile(boolean hostile) {
        this.hostile = hostile;
    }

    @Override
    public boolean isHostile() {
        return this.hostile;
    }

    @Override
    public Predicate<Entity> summonPredicate() {
        return entity -> entity instanceof ProphetServant;
    }

    @Override
    public int getSummonLimit(LivingEntity owner) {
        return Config.prophetServantLimit;
    }

    @Override
    protected void spawnSummon(ServerLevel serverLevel) {
        if (!(this.getTrueOwner() instanceof Player player)) {
            return;
        }
        ProphetServant prophet = new ProphetServant(ModEntityType.PROPHET_SERVANT.get(), serverLevel);
        prophet.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
        MobUtil.summonTame(prophet, player);
        prophet.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(this.blockPosition()),
                MobSpawnType.MOB_SUMMONED, null, null);
        serverLevel.addFreshEntity(prophet);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.hasUUID("Owner")) {
            this.ownerUUID = compound.getUUID("Owner");
            this.cachedOwner = null;
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        if (this.ownerUUID != null) {
            compound.putUUID("Owner", this.ownerUUID);
        }
    }
}
