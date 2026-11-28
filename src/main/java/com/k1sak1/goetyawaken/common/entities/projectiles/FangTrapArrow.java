package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.util.FangTrap;
import com.k1sak1.goetyawaken.common.items.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class FangTrapArrow extends AbstractArrow {

    private static final double ARROW_BASE_DAMAGE = 2.0D;
    private static final int GROUND_SEARCH = 10;
    private static final int FLAME_FULL_SECONDS = 100;

    private int flameSeconds;

    public FangTrapArrow(EntityType<? extends FangTrapArrow> type, Level level) {
        super(type, level);
        this.pickup = Pickup.DISALLOWED;
    }

    public FangTrapArrow(Level level, LivingEntity shooter) {
        super(ModEntityType.FANG_TRAP_ARROW.get(), shooter, level);
        this.pickup = Pickup.DISALLOWED;
    }

    public FangTrapArrow(Level level, double x, double y, double z) {
        super(ModEntityType.FANG_TRAP_ARROW.get(), x, y, z, level);
        this.pickup = Pickup.DISALLOWED;
    }

    @Override
    public void setSecondsOnFire(int seconds) {
        super.setSecondsOnFire(seconds);
        if (seconds > 0) {
            this.flameSeconds = seconds;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel serverLevel && !this.inGround) {
            Vec3 motion = this.getDeltaMovement();
            serverLevel.sendParticles(ParticleTypes.ENCHANT,
                    this.getX() - motion.x * 0.5D,
                    this.getY() + 0.1D - motion.y * 0.5D,
                    this.getZ() - motion.z * 0.5D,
                    2, 0.12D, 0.12D, 0.12D, 0.01D);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) {
            this.placeTrap(result.getBlockPos().above());
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide) {
            if (result.getEntity() instanceof LivingEntity living) {
                this.placeTrap(living.blockPosition().above());
            }
            this.discard();
        }
    }

    private void placeTrap(BlockPos start) {
        BlockPos pos = groundAt(this.level(), start);
        if (pos == null) {
            return;
        }
        FangTrap trap = new FangTrap(this.level(), pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        if (this.getOwner() instanceof LivingEntity owner) {
            trap.setOwner(owner);
        }
        float yaw = this.getYRot();
        trap.setYRot(yaw);
        trap.yRotO = yaw;
        trap.setBurning(this.flameLevel());
        trap.setExtraDamage(this.powerLevel());
        trap.setCloseAtAge(FangTrap.LIFETIME);
        this.level().addFreshEntity(trap);
    }

    private int flameLevel() {
        if (this.flameSeconds <= 0) {
            return 0;
        }
        return Math.max(1, this.flameSeconds / FLAME_FULL_SECONDS);
    }

    private int powerLevel() {
        double bonus = this.getBaseDamage() - ARROW_BASE_DAMAGE - 0.5D;
        return Math.max(0, Mth.floor(bonus / 0.5D + 0.5D));
    }

    private static BlockPos groundAt(Level level, BlockPos start) {
        BlockPos.MutableBlockPos pos = start.mutable();
        for (int i = 0; i < GROUND_SEARCH; i++) {
            BlockPos below = pos.below();
            if (level.isEmptyBlock(pos) && level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
                return pos.immutable();
            }
            pos.move(0, -1, 0);
        }
        return null;
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.FANG_TRAP_ARROW.get());
    }

    @Override
    public EntityType<?> getType() {
        return ModEntityType.FANG_TRAP_ARROW.get();
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
