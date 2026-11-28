package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.api.entities.ISpellEntity;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ally.SnowGolemServant;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.network.NetworkHooks;

public class SnowGolemSnowball extends Snowball implements ISpellEntity {
    public SnowGolemSnowball(EntityType<? extends SnowGolemSnowball> type, Level level) {
        super(type, level);
    }

    public SnowGolemSnowball(Level level, LivingEntity shooter) {
        super(ModEntityType.SNOW_GOLEM_SNOWBALL.get(), level);
        this.setOwner(shooter);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
    }

    @Override
    protected Item getDefaultItem() {
        return Items.SNOWBALL;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.level().isClientSide) {
            return;
        }
        Entity entity = result.getEntity();
        Entity owner = this.getOwner();
        float attack = owner instanceof SnowGolemServant golem
                ? (float) golem.getAttributeValue(Attributes.ATTACK_DAMAGE)
                : 0.0F;
        float damage = AttributesConfig.SnowGolemServantSnowballDamage.get().floatValue()
                + Math.max(0.0F, attack - 2.0F);
        if (entity.hurt(com.Polarice3.Goety.utils.ModDamageSource.noKnockbackDamageSource(this.level(),
                com.Polarice3.Goety.utils.ModDamageSource.INDIRECT_FREEZE, this, owner), damage)
                && entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0, false, false, true));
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
