package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.api.entities.ISpellEntity;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.projectiles.IceSpear;
import com.Polarice3.Goety.config.SpellConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

import java.util.HashSet;
import java.util.Set;

public class GolemIceSpear extends IceSpear implements ISpellEntity {
    private final Set<Integer> hitEntities = new HashSet<>();

    public GolemIceSpear(LivingEntity shooter, Level level) {
        super(shooter, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount >= 100) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.level().isClientSide) {
            return;
        }
        Entity entity = result.getEntity();
        if (this.hitEntities.contains(entity.getId())) {
            return;
        }
        if (this.hitEntities.size() >= this.getPierceLevel() + 1) {
            this.discard();
            return;
        }
        this.hitEntities.add(entity.getId());
        Entity owner = this.getOwner();
        float damage = SpellConfig.IceSpikeDamage.get().floatValue() * WandUtil.damageMultiply()
                + this.getExtraDamage();
        boolean hit;
        if (owner instanceof LivingEntity livingOwner) {
            hit = entity.hurt(ModDamageSource.iceSpike(this, livingOwner), damage);
            if (hit && entity.isAlive()) {
                this.doEnchantDamageEffects(livingOwner, entity);
            }
        } else {
            hit = entity.hurt(ModDamageSource.iceSpike(this, this), damage);
        }
        if (!hit || !(entity instanceof LivingEntity livingEntity)) {
            return;
        }
        livingEntity.addEffect(new MobEffectInstance(GoetyEffects.FREEZING.get(),
                MathHelper.secondsToTicks(3 + livingEntity.getRandom().nextInt(2))));
        this.playSound(ModSounds.ICE_SPIKE_HIT.get(), 1.0F,
                1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
        if (livingEntity.level() instanceof ServerLevel serverLevel) {
            ServerParticleUtil.addParticlesAroundSelf(serverLevel,
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()),
                    livingEntity);
        }
        if (this.getPierceLevel() <= 0) {
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        this.hitEntities.clear();
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && !this.hitEntities.contains(entity.getId());
    }
}
