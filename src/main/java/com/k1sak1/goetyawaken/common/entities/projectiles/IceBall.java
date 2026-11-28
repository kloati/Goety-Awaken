package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.api.entities.ISpellEntity;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.items.ModItems;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.network.NetworkHooks;

public class IceBall extends Snowball implements ISpellEntity {
    private static final float DAMAGE = 4.0F;
    private static final int FREEZING_TICKS = 100;
    private float extraDamage;

    public IceBall(EntityType<? extends IceBall> type, Level level) {
        super(type, level);
    }

    public IceBall(Level level, LivingEntity shooter) {
        super(ModEntityType.ICE_BALL.get(), level);
        this.setOwner(shooter);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
    }

    public IceBall(Level level, double x, double y, double z) {
        super(ModEntityType.ICE_BALL.get(), level);
        this.setPos(x, y, z);
    }

    public void setExtraDamage(float extraDamage) {
        this.extraDamage = extraDamage;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ICE_BALL.get();
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            ItemParticleOption particle = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(ModItems.ICE_BALL.get()));
            for (int i = 0; i < 8; ++i) {
                this.level().addParticle(particle, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            }
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.level().isClientSide) {
            return;
        }
        Entity entity = result.getEntity();
        if (this.isOnFire() && entity instanceof MinecartTNT minecart) {
            double speed = minecart.getDeltaMovement().horizontalDistanceSqr();
            float radius = (float) (4.0D + this.random.nextDouble() * 1.5D * speed);
            minecart.level().explode(minecart, null, null, minecart.getX(), minecart.getY(), minecart.getZ(),
                    radius, false, Level.ExplosionInteraction.TNT);
            minecart.discard();
        }
        if (entity.hurt(this.damageSources().thrown(this, this.getOwner()), DAMAGE + this.extraDamage)
                && entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(GoetyEffects.FREEZING.get(), FREEZING_TICKS, 0, false, false,
                    true));
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        if (!super.canHitEntity(entity)) {
            return false;
        }
        Entity owner = this.getOwner();
        if (owner == null) {
            return true;
        }
        if (entity == owner) {
            return false;
        }
        return !MobUtil.areAllies(owner, entity);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
