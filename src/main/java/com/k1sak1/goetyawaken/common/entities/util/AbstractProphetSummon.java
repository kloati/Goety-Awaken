package com.k1sak1.goetyawaken.common.entities.util;

import com.Polarice3.Goety.client.particles.WindGatherParticleOption;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.k1sak1.goetyawaken.init.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;

public abstract class AbstractProphetSummon extends Entity {

    public static final int SUMMON_TICKS = 240;

    protected AbstractProphetSummon(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    protected abstract void spawnSummon(ServerLevel serverLevel);

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount == 60) {
            this.playSound(SoundEvents.AMBIENT_NETHER_WASTES_MOOD.get(), 1.0F, 1.0F);
        }
        if (this.tickCount == 120) {
            this.playSound(ModSounds.PROPHET_IDLE.get(), 1.0F, 1.0F);
        }
        if (this.tickCount == 200) {
            this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 1.0F, 1.0F);
        }
        if (this.level().isClientSide) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) this.level();
        if (serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
            this.discard();
            return;
        }
        for (int i = 0; i < 2; ++i) {
            serverLevel.sendParticles(ParticleTypes.PORTAL, this.getRandomX(0.5D), this.getRandomY() + 1.0D,
                    this.getRandomZ(0.5D), 0, (serverLevel.random.nextDouble() - 0.5D) * 2.0D,
                    -serverLevel.random.nextDouble(), (serverLevel.random.nextDouble() - 0.5D) * 2.0D, 0.5D);
        }
        if (serverLevel.dimension() == Level.NETHER) {
            ServerParticleUtil.gatheringParticles(ParticleTypes.ENCHANT, this, serverLevel);
        }
        float progress = Mth.clamp(this.tickCount / (float) SUMMON_TICKS, 0.0F, 1.0F);
        int interval = Mth.lerpInt(progress, 8, 2);
        int width = Mth.lerpInt(progress, 8, 15);
        float height = Mth.lerp(progress, 0.3F, 0.9F);
        if (this.tickCount % interval == 0) {
            double dx = (this.random.nextDouble() * 3 + 2) * (this.random.nextBoolean() ? 1 : -1);
            double dz = (this.random.nextDouble() * 3 + 2) * (this.random.nextBoolean() ? 1 : -1);
            serverLevel.sendParticles(new WindGatherParticleOption(
                    new ColorUtil(this.random.nextInt(3) == 0 ? ChatFormatting.DARK_RED : ChatFormatting.BLACK),
                    width, height, 90, this.getId()),
                    this.getX() + dx, this.getY() + this.getBbHeight(), this.getZ() + dz, 1, 0.0D, 0.0D, 0.0D,
                    0.0D);
        }
        if (this.tickCount >= 160) {
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.5D), this.getRandomY() + 1.0D,
                    this.getRandomZ(0.5D), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (this.tickCount >= SUMMON_TICKS) {
            for (int i = 0; i < 200; ++i) {
                float radius = this.random.nextFloat() * 4.0F;
                float angle = this.random.nextFloat() * ((float) Math.PI * 2F);
                double dx = Mth.cos(angle) * radius;
                double dy = 0.01D + this.random.nextDouble() * 0.5D;
                double dz = Mth.sin(angle) * radius;
                serverLevel.sendParticles(ParticleTypes.FLAME, this.getX() + dx * 0.1D, this.getY() + 0.3D,
                        this.getZ() + dz * 0.1D, 0, dx, dy, dz, 0.5F);
            }
            this.spawnSummon(serverLevel);
            this.discard();
        }
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean isInvulnerable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return false;
    }

    @Override
    public boolean ignoreExplosion() {
        return true;
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
    }
}
