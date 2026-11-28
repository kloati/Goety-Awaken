package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.projectiles.SpellHurtingProjectile;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ai.cursechanter.ICursechanter;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkHooks;

public class CursechanterPage extends SpellHurtingProjectile implements ItemSupplier {

    public CursechanterPage(EntityType<? extends AbstractHurtingProjectile> type, Level level) {
        super(type, level);
    }

    public CursechanterPage(Level level, LivingEntity shooter, double x, double y, double z) {
        super(ModEntityType.CURSECHANTER_PAGE.get(), shooter, x, y, z, level);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide) {
            return;
        }
        Entity target = result.getEntity();
        Entity owner = this.getOwner();
        float damage = ICursechanter.RANGED_BASE_DAMAGE;
        boolean hurt;
        if (owner instanceof LivingEntity livingOwner) {
            if (livingOwner.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
                damage += (float) livingOwner.getAttributeValue(Attributes.ATTACK_DAMAGE) / 2.0F;
            }
            hurt = target.hurt(target.damageSources().mobProjectile(this, livingOwner), damage);
        } else {
            hurt = target.hurt(target.damageSources().magic(), damage);
        }
        if (hurt && target instanceof LivingEntity livingTarget) {
            livingTarget.addEffect(new MobEffectInstance(GoetyEffects.CURSED.get(), 80, 0, false, false));
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level().isClientSide) {
            return;
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            ItemParticleOption particle = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.PAPER));
            serverLevel.sendParticles(particle, this.getX(), this.getY(), this.getZ(),
                    8, 0.1D, 0.1D, 0.1D, 0.05D);
        }
        this.discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 100) {
            this.discard();
        }
    }

    @Override
    public void trailParticle() {
        if (this.level().isClientSide && this.tickCount % 2 == 0) {
            this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(), this.getZ(),
                    0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(Items.PAPER);
    }

    @Override
    public float getGravity() {
        return 0.0F;
    }

    @Override
    protected float getInertia() {
        return 0.99F;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        Entity owner = this.getOwner();
        if (target == owner) {
            return false;
        }
        if (owner != null && MobUtil.areAllies(owner, target)) {
            return false;
        }
        return super.canHitEntity(target);
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
