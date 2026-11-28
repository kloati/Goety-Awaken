package com.k1sak1.goetyawaken.common.entities.ai.apostle;

import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.util.AdvancedLightningTrap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class ApostleLightningTrapHelper {

    private ApostleLightningTrapHelper() {
    }

    public static boolean spawn(ServerLevel level, Mob caster, IApostle apostle, double x, double y, double z) {
        if (!Config.apostleAdvancedLightningTrap) {
            return false;
        }
        BlockPos ground = findGround(level, x, y, z);
        if (ground == null) {
            return false;
        }
        int difficulty = apostle.difficultyLevel();
        AdvancedLightningTrap trap = new AdvancedLightningTrap(level, ground.getX() + 0.5D, ground.getY(),
                ground.getZ() + 0.5D);
        trap.setOwner(caster);
        trap.setDuration(40 + 2 * difficulty);
        trap.setDamage((float) (caster.getAttributeValue(Attributes.ATTACK_DAMAGE) + difficulty) * 1.25F);
        trap.setBlastRadius(3.0F + 0.3F * difficulty);
        trap.setChainMode(difficulty >= 3);
        trap.setLingeringMode(difficulty >= 4);
        return level.addFreshEntity(trap);
    }

    private static BlockPos findGround(ServerLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        int minBuildHeight = level.getMinBuildHeight();
        while (pos.getY() > minBuildHeight && !level.getBlockState(pos).blocksMotion()
                && level.getFluidState(pos).isEmpty()) {
            pos.move(Direction.DOWN);
        }
        if (pos.getY() <= minBuildHeight) {
            return null;
        }
        return pos.immutable().above();
    }
}
