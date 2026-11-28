package com.k1sak1.goetyawaken.common.entities.ally.illager;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.Polarice3.Goety.common.entities.vehicle.ModBoat;
import com.Polarice3.Goety.common.entities.vehicle.ModChestBoat;
import com.Polarice3.Goety.common.items.ModBoatItem;
import com.k1sak1.goetyawaken.common.entities.ai.angler.AnglerStorage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public final class AnglerBoats {
    private static final String CHEST_BOAT_SUFFIX = "_chest_boat";
    private static final String CHEST_RAFT_SUFFIX = "_chest_raft";
    private static final String BOAT_SUFFIX = "_boat";
    private static final String RAFT_SUFFIX = "_raft";

    private AnglerBoats() {
    }

    public static boolean isBoatItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof BoatItem || stack.getItem() instanceof ModBoatItem) {
            return true;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null && hasBoatSuffix(id.getPath());
    }

    public static boolean isChestBoatItem(ItemStack stack) {
        if (!isBoatItem(stack)) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null && hasChestSuffix(id.getPath());
    }

    public static boolean isPlaceableBoatItem(ItemStack stack) {
        return keyOf(stack) != null;
    }

    @Nullable
    public static Container boatCargo(@Nullable Entity entity) {
        return entity instanceof Boat boat && boat instanceof Container container ? container : null;
    }

    public static boolean hasBoatItem(Container container) {
        for (int i = 0; i < container.getContainerSize(); ++i) {
            if (isBoatItem(container.getItem(i))) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasPlaceableBoat(Container container) {
        for (int i = 0; i < container.getContainerSize(); ++i) {
            if (isPlaceableBoatItem(container.getItem(i))) {
                return true;
            }
        }
        return false;
    }

    public static boolean holdsBoatItem(AnglerServant angler) {
        return isBoatItem(angler.getOffhandItem()) || hasBoatItem(angler.getInventory())
                || hasBoatItem(angler.getCatchBox());
    }

    public static boolean hasPlaceableBoatItemInInventory(AnglerServant angler) {
        return isPlaceableBoatItem(angler.getOffhandItem()) || hasPlaceableBoat(angler.getInventory())
                || hasPlaceableBoat(angler.getCatchBox());
    }

    public static boolean canHoldBoatItem(AnglerServant angler, ItemStack stack) {
        return holdSim(angler).add(stack.copyWithCount(1), 0);
    }

    public static ItemStack insertBoatItem(AnglerServant angler, ItemStack stack) {
        ItemStack remaining = stack.copy();
        if (!remaining.isEmpty()) {
            remaining = AnglerStorage.insertInto(angler.getInventory(), remaining);
            angler.getInventory().setChanged();
        }
        if (!remaining.isEmpty() && angler.getOffhandItem().isEmpty()) {
            angler.setItemSlot(EquipmentSlot.OFFHAND, remaining.copy());
            remaining = ItemStack.EMPTY;
        }
        angler.storage.invalidateStats();
        return remaining;
    }

    private static AnglerStorage.TransferSim holdSim(AnglerServant angler) {
        SimpleContainer offhand = new SimpleContainer(1);
        offhand.setItem(0, angler.getOffhandItem().copy());
        return new AnglerStorage.TransferSim(angler.getInventory(), offhand);
    }

    public static boolean takeBoatItem(Container container, AnglerServant angler) {
        int index = -1;
        for (int pass = 0; pass < 2 && index < 0; ++pass) {
            for (int i = 0; i < container.getContainerSize(); ++i) {
                ItemStack stack = container.getItem(i);
                boolean match = pass == 0 ? isChestBoatItem(stack) : isPlaceableBoatItem(stack);
                if (match && isPlaceableBoatItem(stack)) {
                    index = i;
                    break;
                }
            }
        }
        if (index < 0) {
            return false;
        }
        ItemStack host = container.getItem(index);
        if (!canHoldBoatItem(angler, host)) {
            return false;
        }
        ItemStack taken = host.split(1);
        ItemStack remaining = insertBoatItem(angler, taken);
        if (!remaining.isEmpty()) {
            host.grow(remaining.getCount());
            container.setChanged();
            return false;
        }
        container.setChanged();
        angler.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
        return true;
    }

    public static boolean depositBoatItem(Container container, AnglerServant angler) {
        BoatSource source = findBoatSource(angler);
        if (source == null) {
            return false;
        }
        ItemStack remaining = AnglerStorage.insertInto(container, source.stack.copyWithCount(1));
        if (!remaining.isEmpty()) {
            return false;
        }
        source.consumeOne(angler);
        container.setChanged();
        angler.storage.invalidateStats();
        angler.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 0.8F);
        return true;
    }

    @Nullable
    public static Boat placeBoat(AnglerServant angler, BlockPos waterPos) {
        BoatSource source = findBoatSource(angler);
        if (source == null) {
            return null;
        }
        BoatKey key = keyOf(source.stack);
        if (key == null) {
            return null;
        }
        Boat boat = createBoat(angler.level(), key, waterPos, angler.getYRot());
        if (boat == null || !angler.level().noCollision(boat, boat.getBoundingBox())) {
            return null;
        }
        source.consumeOne(angler);
        angler.level().addFreshEntity(boat);
        angler.storage.invalidateStats();
        return boat;
    }

    @Nullable
    private static Boat createBoat(Level level, BoatKey key, BlockPos waterPos, float yRot) {
        double x = waterPos.getX() + 0.5D;
        double y = waterPos.getY() + 0.875D;
        double z = waterPos.getZ() + 0.5D;
        if (key.goety) {
            ModBoat.Type type = goetyType(key.type);
            if (type == null) {
                return null;
            }
            ModBoat boat = key.chest ? new ModChestBoat(level, x, y, z) : new ModBoat(level, x, y, z);
            boat.setType(type);
            boat.setYRot(yRot);
            return boat;
        }
        Boat.Type type = vanillaType(key.type);
        if (type == null) {
            return null;
        }
        Boat boat = key.chest ? new ChestBoat(level, x, y, z) : new Boat(level, x, y, z);
        boat.setVariant(type);
        boat.setYRot(yRot);
        return boat;
    }

    @Nullable
    private static BoatSource findBoatSource(AnglerServant angler) {
        for (int pass = 0; pass < 2; ++pass) {
            ItemStack offhand = angler.getOffhandItem();
            if (matchesPass(offhand, pass)) {
                return new BoatSource(null, -1, offhand);
            }
            Container inventory = angler.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); ++i) {
                ItemStack stack = inventory.getItem(i);
                if (matchesPass(stack, pass)) {
                    return new BoatSource(inventory, i, stack);
                }
            }
            Container catchBox = angler.getCatchBox();
            for (int i = 0; i < catchBox.getContainerSize(); ++i) {
                ItemStack stack = catchBox.getItem(i);
                if (matchesPass(stack, pass)) {
                    return new BoatSource(catchBox, i, stack);
                }
            }
        }
        return null;
    }

    private static boolean matchesPass(ItemStack stack, int pass) {
        if (pass == 0) {
            return isPlaceableBoatItem(stack) && isChestBoatItem(stack);
        }
        return isPlaceableBoatItem(stack);
    }

    public static boolean isCollectableBoat(Boat boat) {
        if (boat.isRemoved() || !boat.getPassengers().isEmpty()) {
            return false;
        }
        if (boat instanceof ContainerEntity container && container.getLootTable() != null) {
            return false;
        }
        ItemStack drop = new ItemStack(boat.getDropItem());
        return isBoatItem(drop);
    }

    public static boolean collectBoat(AnglerServant angler, Boat boat) {
        if (angler.level().isClientSide || !isCollectableBoat(boat)) {
            return false;
        }
        if (!angler.level().getEntitiesOfClass(Player.class, boat.getBoundingBox().inflate(3.0D)).isEmpty()) {
            return false;
        }
        ItemStack drop = new ItemStack(boat.getDropItem());
        Container cargo = boatCargo(boat);
        List<ItemStack> payload = new ArrayList<>();
        if (cargo != null) {
            for (int i = 0; i < cargo.getContainerSize(); ++i) {
                ItemStack stack = cargo.getItem(i);
                if (!stack.isEmpty()) {
                    payload.add(stack.copy());
                }
            }
        }
        SimpleContainer offhand = new SimpleContainer(1);
        offhand.setItem(0, angler.getOffhandItem().copy());
        AnglerStorage.TransferSim sim = new AnglerStorage.TransferSim(angler.getCatchBox(), angler.getInventory(), offhand);
        for (ItemStack stack : payload) {
            if (!sim.add(stack, 0, 2)) {
                return false;
            }
        }
        if (!sim.add(drop, 1, 3)) {
            return false;
        }
        if (cargo != null) {
            for (int i = 0; i < cargo.getContainerSize(); ++i) {
                ItemStack stack = cargo.getItem(i);
                if (stack.isEmpty()) {
                    continue;
                }
                ItemStack leftover = AnglerStorage.spreadInto(stack, angler.getCatchBox(), angler.getInventory());
                cargo.setItem(i, leftover.isEmpty() ? ItemStack.EMPTY : leftover);
            }
            cargo.setChanged();
        }
        ItemStack dropStack = drop.copy();
        ItemStack leftover = AnglerStorage.spreadInto(dropStack, angler.getInventory());
        if (!leftover.isEmpty() && angler.getOffhandItem().isEmpty()) {
            angler.setItemSlot(EquipmentSlot.OFFHAND, leftover.copy());
            leftover = ItemStack.EMPTY;
        }
        if (!leftover.isEmpty()) {
            angler.spawnAtLocation(leftover);
        }
        angler.storage.invalidateStats();
        boat.discard();
        return true;
    }

    @Nullable
    private static BoatKey keyOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        Item item = stack.getItem();
        boolean vanilla = item instanceof BoatItem;
        boolean goety = item instanceof ModBoatItem;
        if (!vanilla && !goety) {
            return null;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        if (id == null) {
            return null;
        }
        String path = id.getPath();
        boolean chest;
        String name;
        if (path.endsWith(CHEST_BOAT_SUFFIX)) {
            chest = true;
            name = path.substring(0, path.length() - CHEST_BOAT_SUFFIX.length());
        } else if (path.endsWith(CHEST_RAFT_SUFFIX)) {
            chest = true;
            name = path.substring(0, path.length() - CHEST_RAFT_SUFFIX.length());
        } else if (path.endsWith(BOAT_SUFFIX)) {
            chest = false;
            name = path.substring(0, path.length() - BOAT_SUFFIX.length());
        } else if (path.endsWith(RAFT_SUFFIX)) {
            chest = false;
            name = path.substring(0, path.length() - RAFT_SUFFIX.length());
        } else {
            return null;
        }
        if (name.isEmpty()) {
            return null;
        }
        if (vanilla) {
            if (!"minecraft".equals(id.getNamespace()) || vanillaType(name) == null) {
                return null;
            }
        } else if (goetyType(name) == null) {
            return null;
        }
        return new BoatKey(chest, name, goety);
    }

    private static boolean hasBoatSuffix(String path) {
        return path.endsWith(BOAT_SUFFIX) || path.endsWith(RAFT_SUFFIX);
    }

    private static boolean hasChestSuffix(String path) {
        return path.endsWith(CHEST_BOAT_SUFFIX) || path.endsWith(CHEST_RAFT_SUFFIX);
    }

    @Nullable
    public static Boat.Type vanillaType(String name) {
        for (Boat.Type type : Boat.Type.values()) {
            if (type.getSerializedName().equals(name)) {
                return type;
            }
        }
        return null;
    }

    @Nullable
    public static ModBoat.Type goetyType(String name) {
        for (ModBoat.Type type : ModBoat.Type.values()) {
            if (type.getSerializedName().equals(name)) {
                return type;
            }
        }
        return null;
    }

    public static void steer(Boat boat, Vec3 dest, @Nullable Entity driver) {
        if (driver != null && boat.getFirstPassenger() != driver) {
            return;
        }
        double dx = dest.x - boat.getX();
        double dz = dest.z - boat.getZ();
        if (dx * dx + dz * dz <= 1.0D) {
            return;
        }
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        boat.setYRot(Mth.approachDegrees(boat.getYRot(), yaw, 8.0F));
        float rad = -boat.getYRot() * ((float) Math.PI / 180.0F);
        boat.setDeltaMovement(boat.getDeltaMovement().add(Mth.sin(rad) * 0.04D, 0.0D, Mth.cos(rad) * 0.04D));
        if (boat.level() instanceof ServerLevel serverLevel) {
            if (boat.tickCount % 5 == 0) {
                serverLevel.sendParticles(ParticleTypes.SPLASH, boat.getX(), boat.getY() + 0.1D, boat.getZ(), 2,
                        0.3D, 0.0D, 0.3D, 0.0D);
            }
            if (boat.tickCount % 10 == 0) {
                serverLevel.playSound(null, boat.getX(), boat.getY(), boat.getZ(), SoundEvents.BOAT_PADDLE_WATER,
                        SoundSource.NEUTRAL, 0.4F, 0.9F + boat.level().random.nextFloat() * 0.2F);
            }
        }
    }

    @Nullable
    public static BlockPos standableNear(Level level, BlockPos waterPos) {
        for (int dy = 0; dy >= -1; --dy) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos side = waterPos.relative(direction).offset(0, dy, 0);
                if (isStandable(level, side)) {
                    return side;
                }
            }
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos side = waterPos.relative(direction).above();
            if (isStandable(level, side)) {
                return side;
            }
        }
        return null;
    }

    public static boolean hasLandAdjacent(Level level, BlockPos waterPos) {
        return standableNear(level, waterPos) != null;
    }

    @Nullable
    public static BlockPos findShore(Level level, BlockPos anchor, int range) {
        BlockPos bestPos = null;
        double bestDist = Double.MAX_VALUE;
        for (int r = 1; r <= range; ++r) {
            for (int dx = -r; dx <= r; ++dx) {
                for (int dz = -r; dz <= r; ++dz) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) {
                        continue;
                    }
                    for (int dy = -2; dy <= 2; ++dy) {
                        BlockPos pos = anchor.offset(dx, dy, dz);
                        if (!isStandable(level, pos)) {
                            continue;
                        }
                        double dist = pos.distSqr(anchor);
                        if (dist < bestDist) {
                            bestDist = dist;
                            bestPos = pos;
                        }
                    }
                }
            }
            if (bestPos != null) {
                return bestPos;
            }
        }
        return bestPos;
    }

    private static boolean isStandable(Level level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) {
            return false;
        }
        if (!level.getBlockState(pos).isFaceSturdy(level, pos, Direction.UP)) {
            return false;
        }
        BlockPos above = pos.above();
        return level.getBlockState(above).getCollisionShape(level, above).isEmpty()
                && level.getBlockState(above.above()).getCollisionShape(level, above.above()).isEmpty();
    }

    @Nullable
    public static BlockPos findDock(Level level, BlockPos near, int range) {
        for (int r = 1; r <= range; ++r) {
            for (int dx = -r; dx <= r; ++dx) {
                for (int dz = -r; dz <= r; ++dz) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) {
                        continue;
                    }
                    for (int dy = -1; dy <= 1; ++dy) {
                        BlockPos pos = near.offset(dx, dy, dz);
                        if (!level.hasChunkAt(pos) || !level.getFluidState(pos).is(FluidTags.WATER)) {
                            continue;
                        }
                        if (!hasBoatRoom(level, pos) || !hasLandAdjacent(level, pos)) {
                            continue;
                        }
                        return pos;
                    }
                }
            }
        }
        return null;
    }

    @Nullable
    public static BlockPos findBoatSpot(Level level, BlockPos origin, int range) {
        for (int r = 1; r <= range; ++r) {
            for (int dx = -r; dx <= r; ++dx) {
                for (int dz = -r; dz <= r; ++dz) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) {
                        continue;
                    }
                    for (int dy = -1; dy <= 1; ++dy) {
                        BlockPos pos = origin.offset(dx, dy, dz);
                        if (!level.hasChunkAt(pos) || !level.getFluidState(pos).is(FluidTags.WATER)) {
                            continue;
                        }
                        if (!level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) {
                            continue;
                        }
                        if (!hasBoatRoom(level, pos)) {
                            continue;
                        }
                        return pos;
                    }
                }
            }
        }
        return null;
    }

    public static boolean hasBoatRoom(Level level, BlockPos waterPos) {
        double x = waterPos.getX() + 0.5D;
        double y = waterPos.getY() + 0.875D;
        double z = waterPos.getZ() + 0.5D;
        AABB box = new AABB(x - 0.7D, y, z - 0.7D, x + 0.7D, y + 0.6D, z + 0.7D);
        return level.noCollision(box);
    }

    private static final class BoatKey {
        private final boolean chest;
        private final String type;
        private final boolean goety;

        private BoatKey(boolean chest, String type, boolean goety) {
            this.chest = chest;
            this.type = type;
            this.goety = goety;
        }
    }

    private static final class BoatSource {
        @Nullable
        private final Container container;
        private final int slot;
        private final ItemStack stack;

        private BoatSource(@Nullable Container container, int slot, ItemStack stack) {
            this.container = container;
            this.slot = slot;
            this.stack = stack;
        }

        private void consumeOne(AnglerServant angler) {
            this.stack.shrink(1);
            if (this.container == null) {
                angler.setItemSlot(EquipmentSlot.OFFHAND, this.stack.isEmpty() ? ItemStack.EMPTY : this.stack);
            } else {
                this.container.setItem(this.slot, this.stack.isEmpty() ? ItemStack.EMPTY : this.stack);
                this.container.setChanged();
            }
        }
    }
}
