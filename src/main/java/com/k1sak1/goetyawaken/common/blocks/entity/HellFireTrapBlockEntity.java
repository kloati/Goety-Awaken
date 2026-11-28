package com.k1sak1.goetyawaken.common.blocks.entity;

import com.Polarice3.Goety.common.blocks.entities.OwnedBlockEntity;
import com.Polarice3.Goety.common.entities.projectiles.Hellfire;
import com.Polarice3.Goety.init.ModSounds;
import com.k1sak1.goetyawaken.common.blocks.HellFireTrapBlock;
import com.k1sak1.goetyawaken.common.blocks.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class HellFireTrapBlockEntity extends OwnedBlockEntity {
    public int activated;
    public int ticks;
    public boolean firing;

    public HellFireTrapBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HELL_FIRE_TRAP.get(), pos, state);
    }

    public void fire() {
        if (!this.firing) {
            this.playSound(ModSounds.SUMMON_SPELL.get());
            this.ticks = 0;
            this.firing = true;
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, HellFireTrapBlockEntity blockEntity) {
        blockEntity.tick();
    }

    private void tick() {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        if (this.firing) {
            ++this.ticks;
        }
        if (this.ticks == 1) {
            this.activated = 20;
            BlockPos above = this.getBlockPos().above();
            Hellfire hellfire = new Hellfire(this.level, above.getX() + 0.5D, above.getY(), above.getZ() + 0.5D,
                    this.getTrueOwner());
            this.level.addFreshEntity(hellfire);
        }
        if (this.ticks >= 70) {
            this.firing = false;
            this.ticks = 0;
        }
        if (this.activated != 0) {
            --this.activated;
        }
        BlockState state = this.getBlockState();
        boolean powered = this.activated != 0;
        if (state.getValue(HellFireTrapBlock.POWERED) != powered) {
            this.level.setBlock(this.getBlockPos(), state.setValue(HellFireTrapBlock.POWERED, powered), 3);
        }
    }

    private void playSound(SoundEvent sound) {
        if (this.level != null) {
            this.level.playSound(null, this.worldPosition, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }
}
