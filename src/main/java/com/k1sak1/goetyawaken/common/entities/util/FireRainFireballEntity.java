package com.k1sak1.goetyawaken.common.entities.util;

import com.Polarice3.Goety.common.entities.projectiles.ModFireball;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class FireRainFireballEntity extends FireRainEntity {

    private static final double HEIGHT_MIN = 16.0D;
    private static final double HEIGHT_RANDOM = 6.0D;

    public FireRainFireballEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void spawnMissile() {
        double x = this.centerX;
        double z = this.centerZ;
        double y = this.centerY + HEIGHT_MIN;
        for (int attempt = 0; attempt < 6; ++attempt) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double distance = this.radius * Math.sqrt(this.random.nextDouble());
            x = this.centerX + Math.cos(angle) * distance;
            z = this.centerZ + Math.sin(angle) * distance;
            y = this.centerY + HEIGHT_MIN + this.random.nextDouble() * HEIGHT_RANDOM;
            if (this.level().isEmptyBlock(BlockPos.containing(x, y, z))) {
                break;
            }
        }
        LivingEntity owner = this.getOwnerEntity();
        ModFireball fireball = new ModFireball(this.level(), x, y, z, 0.0D, -1.0D, 0.0D);
        fireball.setDamage(this.arrowDamage);
        fireball.setDangerous(true);
        if (owner != null) {
            fireball.setOwner(owner);
        }
        this.level().addFreshEntity(fireball);
    }
}
