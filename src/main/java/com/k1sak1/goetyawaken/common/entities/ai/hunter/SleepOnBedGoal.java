package com.k1sak1.goetyawaken.common.entities.ai.hunter;

import com.k1sak1.goetyawaken.common.entities.ally.Integration.HunterServant;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

public class SleepOnBedGoal extends MoveToBlockGoal {
    private final HunterServant servant;

    public SleepOnBedGoal(HunterServant servant, double speedModifier, int searchRange) {
        super(servant, speedModifier, searchRange);
        this.servant = servant;
    }

    @Override
    public boolean canUse() {
        return this.servant.getTarget() == null && this.servant.level().isNight() && !this.servant.isSleeping()
                && !this.servant.isCommanded() && !this.servant.isFollowing() && super.canUse();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isReachedTarget()) {
            this.servant.startSleeping(this.blockPos);
        }
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.hasProperty(BedBlock.PART) && state.is(BlockTags.BEDS)
                && state.getValue(BedBlock.PART) == BedPart.HEAD;
    }

    @Override
    public double acceptedDistance() {
        return 2.0D;
    }

    @Override
    protected int nextStartTick(net.minecraft.world.entity.PathfinderMob creature) {
        return reducedTickDelay(100 + creature.getRandom().nextInt(100));
    }
}
