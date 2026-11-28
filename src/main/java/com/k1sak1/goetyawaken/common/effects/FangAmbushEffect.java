package com.k1sak1.goetyawaken.common.effects;

import com.Polarice3.Goety.common.entities.projectiles.Fangs;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Comparator;
import java.util.List;

public class FangAmbushEffect extends BaseEffect {
    private static final double SEARCH_RADIUS = 16.0D;

    public FangAmbushEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide()) {
            return;
        }

        List<Mob> enemies = entity.level().getEntitiesOfClass(Mob.class,
                entity.getBoundingBox().inflate(SEARCH_RADIUS),
                mob -> mob != entity && mob.isAlive() && mob.getTarget() == entity
                        && !MobUtil.areAllies(entity, mob));

        if (enemies.isEmpty()) {
            return;
        }

        Mob nearest = enemies.stream()
                .min(Comparator.comparingDouble(mob -> mob.distanceToSqr(entity)))
                .orElse(null);
        if (nearest == null) {
            return;
        }

        double groundY = findGroundY(entity.level(), entity);
        if (Double.isNaN(groundY)) {
            return;
        }

        float yaw = (float) (Mth.atan2(nearest.getZ() - entity.getZ(), nearest.getX() - entity.getX())
                * (180.0D / Math.PI)) - 90.0F;
        Fangs fang = new Fangs(entity.level(), entity.getX(), groundY, entity.getZ(), yaw, 0, entity);
        entity.level().addFreshEntity(fang);
    }

    private static double findGroundY(Level level, LivingEntity entity) {
        BlockPos origin = entity.blockPosition();
        for (int offset = 0; offset <= 4; offset++) {
            BlockPos pos = origin.below(offset);
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || !state.isFaceSturdy(level, pos, Direction.UP)) {
                continue;
            }
            double top = pos.getY() + state.getCollisionShape(level, pos).max(Direction.Axis.Y);
            if (top <= entity.getY() + 1.0E-4D) {
                return top;
            }
        }
        return Double.NaN;
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 5 == 0;
    }
}
