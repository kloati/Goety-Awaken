package com.k1sak1.goetyawaken.common.blocks.entity;

import com.k1sak1.goetyawaken.common.blocks.ModBlockEntities;
import com.k1sak1.goetyawaken.common.blocks.ModBlocks;
import com.k1sak1.goetyawaken.common.blocks.NetherReactorCoreBlock;
import com.k1sak1.goetyawaken.common.world.NetherSpireBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class NetherReactorCoreBlockEntity extends BlockEntity {
    private static final Item[] LOOT = {
            Items.GLOWSTONE_DUST,
            Items.QUARTZ,
            Items.CACTUS,
            Items.SUGAR_CANE,
            Items.BROWN_MUSHROOM,
            Items.RED_MUSHROOM,
            Items.PUMPKIN_SEEDS,
            Items.MELON_SEEDS,
            Items.BOWL,
            Items.BOOK,
            Items.OAK_DOOR,
            Items.RED_BED
    };

    private int progress;
    private boolean hasFinished;
    private boolean isInitialized;

    public NetherReactorCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NETHER_REACTOR_CORE.get(), pos, state);
    }

    public void startReaction() {
        this.progress = 0;
        this.hasFinished = false;
        this.isInitialized = true;
        this.setChanged();
    }

    public void tick() {
        if (!(this.level instanceof ServerLevel server)) {
            return;
        }
        this.syncFlags();
        BlockState state = this.getBlockState();
        if (!(state.getBlock() instanceof NetherReactorCoreBlock)
                || state.getValue(NetherReactorCoreBlock.STATE) != NetherReactorCoreBlock.ReactorState.ACTIVE) {
            return;
        }
        this.progress++;
        this.runStage(server);
        this.setChanged();
    }

    private void syncFlags() {
        BlockState state = this.getBlockState();
        if (!(state.getBlock() instanceof NetherReactorCoreBlock)) {
            return;
        }
        NetherReactorCoreBlock.ReactorState reactorState = state.getValue(NetherReactorCoreBlock.STATE);
        boolean changed = false;
        if (reactorState == NetherReactorCoreBlock.ReactorState.DEPLETED) {
            if (!this.isInitialized) {
                this.isInitialized = true;
                changed = true;
            }
            if (!this.hasFinished) {
                this.hasFinished = true;
                changed = true;
            }
            if (this.progress != 0) {
                this.progress = 0;
                changed = true;
            }
        } else if (reactorState == NetherReactorCoreBlock.ReactorState.ACTIVE) {
            if (!this.isInitialized) {
                this.isInitialized = true;
                changed = true;
            }
            if (this.hasFinished) {
                this.hasFinished = false;
                changed = true;
            }
        } else {
            if (this.isInitialized) {
                this.isInitialized = false;
                changed = true;
            }
            if (this.hasFinished) {
                this.hasFinished = false;
                changed = true;
            }
            if (this.progress != 0) {
                this.progress = 0;
                changed = true;
            }
        }
        if (changed) {
            this.setChanged();
        }
    }

    private void runStage(ServerLevel level) {
        switch (this.progress) {
            case 40 -> this.glow(level, NetherReactorCoreBlock.basePlus(this.worldPosition));
            case 60 -> this.glow(level, NetherReactorCoreBlock.middleCorners(this.worldPosition));
            case 80 -> this.glow(level, NetherReactorCoreBlock.topPlus(this.worldPosition));
            case 140 -> this.glow(level, NetherReactorCoreBlock.baseCorners(this.worldPosition));
            case 200 -> {
                this.spawnItems(level, 15);
                this.spawnPigmen(level, 2);
            }
            case 260 -> {
                this.spawnItems(level, 15);
                this.spawnPigmen(level, 2);
            }
            case 400 -> this.spawnItems(level, 15);
            case 440 -> this.spawnItems(level, level.random.nextInt(36));
            case 500 -> this.spawnItems(level, level.random.nextInt(41));
            case 600 -> this.spawnItems(level, level.random.nextInt(33));
            case 680 -> this.spawnItems(level, level.random.nextInt(21));
            case 720 -> this.spawnItems(level, level.random.nextInt(25));
            case 760 -> this.spawnItems(level, level.random.nextInt(37));
            case 800 -> this.spawnItems(level, level.random.nextInt(21));
            case 860 -> this.obsidian(level, NetherReactorCoreBlock.topPlus(this.worldPosition));
            case 880 -> this.obsidian(level, NetherReactorCoreBlock.middleCorners(this.worldPosition));
            case 900 -> {
                this.obsidian(level, NetherReactorCoreBlock.basePlus(this.worldPosition));
                this.obsidian(level, NetherReactorCoreBlock.baseCorners(this.worldPosition));
                this.finish(level);
            }
            default -> {
            }
        }
        if (this.progress % 10 == 0) {
            this.angerPigmen(level);
        }
    }

    private void glow(ServerLevel level, List<BlockPos> positions) {
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            if (state.is(NetherReactorCoreBlock.REACTOR_BASE) || state.is(Blocks.GOLD_BLOCK)) {
                level.setBlock(pos, ModBlocks.GLOWING_OBSIDIAN.get().defaultBlockState(), 3);
            }
        }
    }

    private void obsidian(ServerLevel level, List<BlockPos> positions) {
        for (BlockPos pos : positions) {
            if (level.getBlockState(pos).is(ModBlocks.GLOWING_OBSIDIAN.get())) {
                level.setBlock(pos, Blocks.OBSIDIAN.defaultBlockState(), 3);
            }
        }
    }

    private void spawnItems(ServerLevel level, int count) {
        for (int i = 0; i < count; i++) {
            BlockPos spot = this.findSpot(level, 3.5D, 7.0D, false);
            if (spot == null) {
                continue;
            }
            ItemStack stack = this.rollLoot(level.random);
            level.addFreshEntity(new ItemEntity(level, spot.getX() + 0.5D, spot.getY() + 0.5D,
                    spot.getZ() + 0.5D, stack));
        }
    }

    private ItemStack rollLoot(RandomSource random) {
        Item item = LOOT[random.nextInt(LOOT.length)];
        int count = item == Items.QUARTZ ? 4 : item == Items.GLOWSTONE_DUST ? 3 : 1;
        return new ItemStack(item, count);
    }

    private void spawnPigmen(ServerLevel level, int count) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        for (int i = 0; i < count; i++) {
            BlockPos spot = this.findSpot(level, 3.5D, 6.5D, true);
            if (spot == null) {
                continue;
            }
            ZombifiedPiglin piglin = EntityType.ZOMBIFIED_PIGLIN.create(level);
            if (piglin == null) {
                continue;
            }
            piglin.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                    level.random.nextFloat() * 360.0F, 0.0F);
            piglin.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_SWORD));
            level.addFreshEntity(piglin);
        }
    }

    private void angerPigmen(ServerLevel level) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        AABB area = new AABB(this.worldPosition).inflate(8.0D, 4.0D, 8.0D);
        for (ZombifiedPiglin piglin : level.getEntitiesOfClass(ZombifiedPiglin.class, area)) {
            if (piglin.getTarget() != null && piglin.getTarget().isAlive()) {
                continue;
            }
            Player player = level.getNearestPlayer(piglin, 4.0D);
            if (player == null || player.isCreative() || player.isSpectator()) {
                continue;
            }
            piglin.setTarget(player);
            piglin.setPersistentAngerTarget(player.getUUID());
            piglin.setRemainingPersistentAngerTime(50);
        }
    }

    private BlockPos findSpot(ServerLevel level, double minRadius, double maxRadius, boolean tall) {
        for (int attempt = 0; attempt < 8; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double radius = minRadius + level.random.nextDouble() * (maxRadius - minRadius);
            double x = this.worldPosition.getX() + 0.5D + Math.cos(angle) * radius;
            double z = this.worldPosition.getZ() + 0.5D + Math.sin(angle) * radius;
            BlockPos feet = BlockPos.containing(x, this.worldPosition.getY() - 1.0D, z);
            if (!level.getBlockState(feet).isAir()) {
                continue;
            }
            if (tall && !level.getBlockState(feet.above()).isAir()) {
                continue;
            }
            return feet;
        }
        return null;
    }

    private void finish(ServerLevel level) {
        BlockState state = this.getBlockState();
        if (state.getBlock() instanceof NetherReactorCoreBlock
                && state.getValue(NetherReactorCoreBlock.STATE) == NetherReactorCoreBlock.ReactorState.ACTIVE) {
            level.setBlock(this.worldPosition,
                    state.setValue(NetherReactorCoreBlock.STATE, NetherReactorCoreBlock.ReactorState.DEPLETED), 3);
        }
        this.isInitialized = true;
        this.hasFinished = true;
        this.progress = 0;
        NetherSpireBuilder.decay(level, this.worldPosition, level.random);
        this.setChanged();
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Progress")) {
            this.progress = tag.getInt("Progress");
        } else if (tag.contains("Age")) {
            this.progress = tag.getInt("Age");
        }
        this.hasFinished = tag.getBoolean("HasFinished");
        this.isInitialized = tag.getBoolean("IsInitialized");
        BlockState state = this.getBlockState();
        if (state.getBlock() instanceof NetherReactorCoreBlock) {
            NetherReactorCoreBlock.ReactorState reactorState = state.getValue(NetherReactorCoreBlock.STATE);
            if (!tag.contains("IsInitialized")) {
                this.isInitialized = reactorState != NetherReactorCoreBlock.ReactorState.IDLE;
            }
            if (!tag.contains("HasFinished")) {
                this.hasFinished = reactorState == NetherReactorCoreBlock.ReactorState.DEPLETED;
            }
            if (!tag.contains("Progress") && !tag.contains("Age")) {
                this.progress = 0;
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Progress", this.progress);
        tag.putBoolean("HasFinished", this.hasFinished);
        tag.putBoolean("IsInitialized", this.isInitialized);
    }
}
