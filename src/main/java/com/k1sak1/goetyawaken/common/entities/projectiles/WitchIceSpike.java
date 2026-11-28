package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.projectiles.IceSpike;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;

public class WitchIceSpike extends IceSpike {

    private int groundTicks;

    public WitchIceSpike(EntityType<? extends WitchIceSpike> type, Level level) {
        super(type, level);
        this.pickup = Pickup.DISALLOWED;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.level().isClientSide) {
            return;
        }
        Entity entity = result.getEntity();
        Entity owner = this.getOwner();
        if (entity == owner || (owner instanceof LivingEntity livingOwner && entity instanceof LivingEntity
                && MobUtil.areAllies(livingOwner, entity))) {
            return;
        }
        boolean hurt = entity.hurt(ModDamageSource.iceSpike(this, owner), this.getExtraDamage());
        if (hurt && entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(GoetyEffects.FREEZING.get(), 60));
            this.playSound(com.Polarice3.Goety.init.ModSounds.ICE_SPIKE_HIT.get(), 1.0F,
                    1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
            if (this.level() instanceof ServerLevel server) {
                ServerParticleUtil.addParticlesAroundSelf(server,
                        new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), living);
            }
            this.discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.inGround) {
            this.groundTicks++;
            if (this.groundTicks >= 40) {
                this.discard();
            }
        }
    }
}
