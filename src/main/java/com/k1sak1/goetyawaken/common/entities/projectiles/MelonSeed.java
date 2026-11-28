package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.ISpellEntity;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ally.SnowGolemServant;
import com.k1sak1.goetyawaken.utils.ModDamageSource;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkHooks;

import java.util.HashSet;
import java.util.Set;

public class MelonSeed extends ThrowableProjectile implements ISpellEntity {
    private final Set<Integer> hitEntities = new HashSet<>();

    public MelonSeed(EntityType<? extends MelonSeed> type, Level level) {
        super(type, level);
    }

    public MelonSeed(Level level, LivingEntity shooter) {
        super(ModEntityType.MELON_SEED.get(), shooter, level);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.level().isClientSide) {
            return;
        }
        Entity entity = result.getEntity();
        if (!this.hitEntities.add(entity.getId())) {
            return;
        }
        Entity owner = this.getOwner();
        float attack = owner instanceof SnowGolemServant golem
                ? (float) golem.getAttributeValue(Attributes.ATTACK_DAMAGE)
                : 0.0F;
        float damage = 1.0F + Math.max(0.0F, attack - 2.0F);
        if (entity.hurt(ModDamageSource.melonSeed(this, owner), damage)
                && entity instanceof LivingEntity living
                && owner instanceof SnowGolemServant golem
                && golem.isPowderBody()) {
            living.addEffect(new MobEffectInstance(GoetyEffects.SNOW_SKIN.get(), 100, 0, false, false, true));
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide && result.getType() == HitResult.Type.BLOCK) {
            this.discard();
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        if (this.hitEntities.contains(entity.getId())) {
            return false;
        }
        Entity owner = this.getOwner();
        if (owner != null) {
            if (entity == owner) {
                return false;
            }
            if (owner instanceof Mob mob && mob.getTarget() == entity) {
                return super.canHitEntity(entity);
            }
            if (MobUtil.areAllies(owner, entity)) {
                return false;
            }
            if (owner instanceof Enemy && entity instanceof Enemy) {
                return false;
            }
            if (entity instanceof Projectile projectile && projectile.getOwner() == owner) {
                return false;
            }
            if (entity instanceof IOwned owned0 && owner instanceof IOwned owned1) {
                return !MobUtil.ownerStack(owned0, owned1);
            }
        }
        return super.canHitEntity(entity);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
