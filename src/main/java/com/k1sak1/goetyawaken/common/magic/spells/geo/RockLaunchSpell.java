package com.k1sak1.goetyawaken.common.magic.spells.geo;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.Polarice3.Goety.common.magic.ChargingSpell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.particle.RingParticle;
import com.k1sak1.goetyawaken.common.compat.ModLoadedUtil;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.projectiles.RockClusterEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import com.k1sak1.goetyawaken.common.particle.RingParticleData;
import com.k1sak1.goetyawaken.common.particle.RingBehavior;

public class RockLaunchSpell extends ChargingSpell {
    private BlockPos selectedBlockPos;
    private BlockState selectedBlockState;
    private Entity cachedTarget;

    @Override
    public int defaultSoulCost() {
        return Config.ROCK_LAUNCH_FOCUS_SOUL_COST.get();
    }

    @Override
    public int defaultCastUp() {
        return Config.ROCK_LAUNCH_FOCUS_CAST_UP.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return Config.ROCK_LAUNCH_FOCUS_SPELL_COOLDOWN.get();
    }

    @Override
    public int Cooldown() {
        return 30;
    }

    @Override
    public int Cooldown(LivingEntity caster, ItemStack staff, int shots) {
        if (CuriosFinder.hasCurio(caster, ModItems.RING_OF_FORCE.get()) && CuriosFinder.hasGeoSet(caster)) {
            return this.rightStaff(staff) ? 10 : 15;
        }

        if (CuriosFinder.hasCurio(caster, ModItems.RING_OF_FORCE.get())) {
            return this.rightStaff(staff) ? 15 : 20;
        }
        return this.rightStaff(staff) ? 20 : 30;
    }

    @Override
    public int shotsNumber(LivingEntity caster, ItemStack staff) {
        if (CuriosFinder.hasGeoSet(caster)) {
            return 64;
        }
        return 32;
    }

    @Override
    public SoundEvent CastingSound(LivingEntity caster) {
        return ModSounds.PREPARE_SPELL.get();
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.GEOMANCY;
    }

    @Override
    public List<Enchantment> acceptedEnchantments() {
        List<Enchantment> list = new ArrayList<>();
        list.add(ModEnchantments.POTENCY.get());
        list.add(ModEnchantments.VELOCITY.get());
        list.add(ModEnchantments.RANGE.get());
        list.add(ModEnchantments.BURNING.get());
        list.add(ModEnchantments.RADIUS.get());
        return list;
    }

    @Override
    public void startSpell(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        this.cachedTarget = this.getTarget(caster);
        if (this.cachedTarget == null) {
            this.refreshCachedTarget(worldIn, caster);
        }
        this.selectBlock(worldIn, caster, staff);
    }

    @Override
    public void useSpell(ServerLevel worldIn, LivingEntity caster, ItemStack staff, int castTime, SpellStat spellStat) {
        if (this.selectedBlockPos == null || this.selectedBlockState == null || this.selectedBlockState.isAir()
                || !this.selectedBlockPos.closerThan(caster.blockPosition(), this.getSelectRange(caster) + 2)) {
            this.selectBlock(worldIn, caster, staff);
        }
        if (this.selectedBlockPos == null || this.selectedBlockState == null || this.selectedBlockState.isAir()) {
            return;
        }
        boolean necroStaff = staff.getItem() instanceof DarkWand darkWand
                && darkWand.getSpellType() == SpellType.NECROMANCY;
        if (!this.isSelectable(this.selectedBlockState, necroStaff)) {
            this.selectBlock(worldIn, caster, staff);
            if (this.selectedBlockPos == null || this.selectedBlockState == null
                    || !this.isSelectable(this.selectedBlockState, necroStaff)) {
                return;
            }
        }
        BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK, this.selectedBlockState);
        double spread = this.rightStaff(staff) ? 3.0D : 1.5D;
        int count = this.rightStaff(staff) ? 12 : 6;
        for (int i = 0; i < count; ++i) {
            worldIn.sendParticles(option,
                    this.selectedBlockPos.getX() + 0.5D + (worldIn.random.nextDouble() - 0.5D) * spread,
                    this.selectedBlockPos.getY() + 0.5D + (worldIn.random.nextDouble() - 0.5D) * spread,
                    this.selectedBlockPos.getZ() + 0.5D + (worldIn.random.nextDouble() - 0.5D) * spread,
                    1, (worldIn.random.nextDouble() - 0.5D) * 0.1D, (worldIn.random.nextDouble() - 0.5D) * 0.1D,
                    (worldIn.random.nextDouble() - 0.5D) * 0.1D, 0.02D);
        }
    }

    @Override
    public void stopSpell(ServerLevel worldIn, LivingEntity caster, ItemStack staff, ItemStack focus, int castTime,
            SpellStat spellStat) {
        this.cachedTarget = null;
    }

    @Override
    public void SpellResult(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        int potency = spellStat.getPotency();
        float velocity = spellStat.getVelocity();
        int burning = spellStat.getBurning();
        float radiusBonus = 0.0F;
        boolean forceRing = CuriosFinder.hasCurio(caster, ModItems.RING_OF_FORCE.get());
        if (forceRing) {
            velocity += 3;
        }
        if (CuriosFinder.hasGeoSet(caster)) {
            potency += 1;
        }
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            velocity += WandUtil.getLevels(ModEnchantments.VELOCITY.get(), caster) / 3.0F;
            burning += WandUtil.getLevels(ModEnchantments.BURNING.get(), caster);
            radiusBonus = WandUtil.getLevels(ModEnchantments.RADIUS.get(), caster) * 0.5F;
        }
        SpellType staffType = null;
        if (staff.getItem() instanceof DarkWand darkWand) {
            staffType = darkWand.getSpellType();
        }
        boolean rightStaff = this.rightStaff(staff);
        boolean necroStaff = staffType == SpellType.NECROMANCY;
        if (staffType == SpellType.NETHER) {
            burning += 1;
        }
        if (staffType != SpellType.FROST && worldIn.getBiome(caster.blockPosition()).is(BiomeTags.IS_NETHER)) {
            burning += 1;
        }
        boolean frostMode = false;
        if (this.selectedBlockPos == null || this.selectedBlockState == null) {
            this.selectBlock(worldIn, caster, staff);
        }
        if (this.selectedBlockPos == null || this.selectedBlockState == null || this.selectedBlockState.isAir()
                || !this.isSelectable(this.selectedBlockState, necroStaff)
                || !this.selectedBlockPos.closerThan(caster.blockPosition(), this.getSelectRange(caster) + 2)) {
            return;
        }
        BlockPos centerPos = this.selectedBlockPos;
        BlockState centerState = this.selectedBlockState;
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        blocks.put(BlockPos.ZERO, centerState);
        boolean necroMode = this.isNecroBlock(centerState);
        if (necroStaff || this.isSculkBiome(worldIn, caster)) {
            necroMode = true;
        }
        if (rightStaff) {
            Direction[] directions = { Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST,
                    Direction.DOWN };
            for (Direction dir : directions) {
                BlockPos adj = centerPos.relative(dir);
                BlockState adjState = worldIn.getBlockState(adj);
                if (this.isSelectable(adjState, necroStaff)) {
                    blocks.put(new BlockPos(dir.getStepX(), dir.getStepY(), dir.getStepZ()), adjState);
                    if (this.isNecroBlock(adjState)) {
                        necroMode = true;
                    }
                }
            }
        }
        if (blocks.isEmpty()) {
            return;
        }
        frostMode = staffType == SpellType.FROST
                || worldIn.getBiome(caster.blockPosition()).is(Tags.Biomes.IS_COLD)
                || blocks.values().stream().anyMatch(this::isFrostBlock);
        boolean stormMode = staffType == SpellType.STORM || worldIn.isThundering();
        boolean windMode = staffType == SpellType.WIND;
        boolean wildMode = staffType == SpellType.WILD
                || worldIn.getBiome(caster.blockPosition()).is(Tags.Biomes.IS_SWAMP);
        boolean potatoStaff = staff.getItem() == com.k1sak1.goetyawaken.common.items.ModItems.POTATO_STAFF.get();
        boolean tracking = CuriosFinder.hasGeoSet(caster)
                && CuriosFinder.hasCurio(caster, ModItems.RING_OF_FORCE.get());
        this.refreshCachedTarget(worldIn, caster);
        Entity target = this.cachedTarget;
        float extraDamage = (float) potency;
        float maxSpeed = velocityToSpeed(velocity);
        int riseHeight = this.findRiseHeight(worldIn, centerPos);
        RockClusterEntity cluster = new RockClusterEntity(ModEntityType.ROCK_CLUSTER.get(), worldIn, caster);
        cluster.moveTo(centerPos.getX() + 0.5D, centerPos.getY() + 1.0D, centerPos.getZ() + 0.5D);
        cluster.startCluster(blocks, caster, extraDamage, burning, frostMode, necroMode, stormMode, windMode,
                wildMode, potatoStaff, tracking, rightStaff, maxSpeed, riseHeight, target, radiusBonus);
        if (forceRing) {
            cluster.setPhaseDurations(10, 5);
        }
        if (worldIn.addFreshEntity(cluster)) {
            ColorUtil blockColor = new ColorUtil(centerState.getMapColor(worldIn, centerPos).col);
            float ringRadius = rightStaff ? 3.0F : 1.5F;
            worldIn.sendParticles(new RingParticleData(0.0F, (float) Math.PI / 2.0F, 40,
                    blockColor.red, blockColor.green, blockColor.blue, 0.6F, ringRadius * 10.0F, false,
                    RingBehavior.GROW),
                    centerPos.getX() + 0.5D, centerPos.getY() + 1.05D, centerPos.getZ() + 0.5D,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
            worldIn.playSound(null, centerPos, centerState.getSoundType().getBreakSound(), SoundSource.BLOCKS, 1.0F,
                    0.8F + worldIn.random.nextFloat() * 0.4F);
            BlockPos footPos = caster.blockPosition().below();
            BlockState footState = worldIn.getBlockState(footPos);
            ColorUtil footColor = footState.isAir()
                    ? new ColorUtil(0xD2A84C)
                    : new ColorUtil(footState.getMapColor(worldIn, footPos).col);
            worldIn.sendParticles(new RingParticleData(0.0F, (float) Math.PI / 2.0F, 80,
                    footColor.red, footColor.green, footColor.blue, 0.6F, 120.0F, false,
                    RingBehavior.GROW),
                    caster.getX(), caster.getY() + 0.05D, caster.getZ(),
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
            this.selectBlock(worldIn, caster, staff);
        }
    }

    private float velocityToSpeed(float velocity) {
        if (velocity <= 10.0F) {
            return 0.85F + 0.03F * velocity;
        } else {
            return 1.15F + 0.20F * (1.0F - (float) Math.exp(-(velocity - 10.0F) / 8.0F));
        }
    }

    private boolean isSculkBiome(ServerLevel worldIn, LivingEntity caster) {
        BlockPos blockPos = caster.blockPosition();
        if (!ModLoadedUtil.isModLoaded(ModLoadedUtil.DEEPER_DARKER)) {
            return worldIn.getBiome(blockPos).is(Biomes.DEEP_DARK);
        } else {
            return worldIn.getBiome(blockPos).is(Biomes.DEEP_DARK)
                    || worldIn
                            .dimension() == com.kyanite.deeperdarker.world.otherside.OthersideDimension.OTHERSIDE_LEVEL;
        }
    }

    private int findRiseHeight(ServerLevel worldIn, BlockPos centerPos) {
        List<Integer> candidates = new ArrayList<>(List.of(3, 4, 5, 6));
        for (int i = candidates.size() - 1; i > 0; --i) {
            int j = worldIn.random.nextInt(i + 1);
            java.util.Collections.swap(candidates, i, j);
        }
        int fallback = 3;
        for (int height : candidates) {
            int targetY = centerPos.getY() + 1 + height;
            if (targetY >= worldIn.getMinBuildHeight() && targetY < worldIn.getMaxBuildHeight()
                    && worldIn.getBlockState(new BlockPos(centerPos.getX(), targetY, centerPos.getZ())).isAir()) {
                return height;
            }
            fallback = height;
        }
        return fallback;
    }

    private void refreshCachedTarget(ServerLevel worldIn, LivingEntity caster) {
        LivingEntity lookedTarget = this.getTarget(caster);
        if (lookedTarget != null && lookedTarget.isAlive() && !MobUtil.areAllies(caster, lookedTarget)) {
            this.cachedTarget = lookedTarget;
            return;
        }
        if (this.cachedTarget != null && this.cachedTarget.isAlive() && !(this.cachedTarget instanceof Marker)) {
            return;
        }
        HitResult hitResult = this.rayTrace(worldIn, caster, 32, 3.0D);
        Vec3 aimPos;
        if (hitResult instanceof BlockHitResult blockHitResult) {
            aimPos = blockHitResult.getLocation();
        } else {
            aimPos = caster.getEyePosition().add(caster.getLookAngle().scale(32.0D));
        }
        if (this.cachedTarget instanceof Marker marker) {
            marker.setPos(aimPos.x, aimPos.y, aimPos.z);
        } else {
            Marker marker = new Marker(EntityType.MARKER, worldIn);
            marker.setPos(aimPos.x, aimPos.y, aimPos.z);
            worldIn.addFreshEntity(marker);
            this.cachedTarget = marker;
        }
    }

    private void selectBlock(ServerLevel worldIn, LivingEntity caster, ItemStack staff) {
        int range = this.getSelectRange(caster);
        boolean necroStaff = staff.getItem() instanceof DarkWand darkWand
                && darkWand.getSpellType() == SpellType.NECROMANCY;
        BlockPos exclude = this.selectedBlockPos;
        BlockPos found = null;
        if (necroStaff) {
            found = this.findRandomBlock(worldIn, caster, range, this::isNecroBlock, true, exclude);
            if (found == null) {
                found = this.findRandomBlock(worldIn, caster, range, this::isNecroBlock, false, exclude);
            }
        }
        if (found == null) {
            found = this.findRandomBlock(worldIn, caster, range, this::isRockLike, true, exclude);
            if (found == null) {
                found = this.findRandomBlock(worldIn, caster, range, this::isRockLike, false, exclude);
            }
        }
        if (found != null) {
            this.selectedBlockPos = found;
            this.selectedBlockState = worldIn.getBlockState(found);
        } else {
            this.selectedBlockPos = null;
            this.selectedBlockState = null;
        }
    }

    private BlockPos findRandomBlock(ServerLevel worldIn, LivingEntity caster, int range,
            Predicate<BlockState> predicate, boolean surfaceOnly, BlockPos exclude) {
        BlockPos casterPos = caster.blockPosition();
        for (int i = 0; i < 32; ++i) {
            double dx = (worldIn.random.nextDouble() * 2.0D - 1.0D) * range;
            double dy = (worldIn.random.nextDouble() * 2.0D - 1.0D) * range;
            double dz = (worldIn.random.nextDouble() * 2.0D - 1.0D) * range;
            if (dx * dx + dy * dy + dz * dz > (double) (range * range)) {
                continue;
            }
            BlockPos pos = casterPos.offset((int) Math.round(dx), (int) Math.round(dy), (int) Math.round(dz));
            if (pos.equals(exclude) || !worldIn.isLoaded(pos)) {
                continue;
            }
            BlockState state = worldIn.getBlockState(pos);
            if (state.isAir() || !predicate.test(state)) {
                continue;
            }
            if (surfaceOnly && !worldIn.getBlockState(pos.above()).isAir()) {
                continue;
            }
            return pos;
        }
        return null;
    }

    private int getSelectRange(LivingEntity caster) {
        int range = 8;
        if (WandUtil.enchantedFocus(caster)) {
            range += WandUtil.getLevels(ModEnchantments.RANGE.get(), caster);
        }
        if (CuriosFinder.hasGeoSet(caster)) {
            range += 6;
        }
        return range;
    }

    private boolean isSelectable(BlockState state, boolean necroStaff) {
        return necroStaff ? this.isRockLike(state) || this.isNecroBlock(state) : this.isRockLike(state);
    }

    private boolean isRockLike(BlockState state) {
        return state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.BASE_STONE_NETHER)
                || state.is(BlockTags.STONE_ORE_REPLACEABLES)
                || state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)
                || state.is(Tags.Blocks.STONE)
                || state.is(Tags.Blocks.END_STONES)
                || state.is(Tags.Blocks.OBSIDIAN)
                || state.is(Tags.Blocks.SANDSTONE)
                || state.is(TagKey.create(Registries.BLOCK, new ResourceLocation("forge", "marble")))
                || state.is(Blocks.NETHERRACK)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.MOSSY_COBBLESTONE)
                || state.is(Blocks.END_STONE)
                || state.is(Blocks.MAGMA_BLOCK)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.DRIPSTONE_BLOCK)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.RED_SANDSTONE)
                || state.is(Blocks.BASALT)
                || state.is(Blocks.BLACKSTONE)
                || state.is(Blocks.TERRACOTTA)
                || state.is(Blocks.WHITE_TERRACOTTA)
                || state.is(Blocks.ORANGE_TERRACOTTA)
                || state.is(Blocks.MAGENTA_TERRACOTTA)
                || state.is(Blocks.LIGHT_BLUE_TERRACOTTA)
                || state.is(Blocks.YELLOW_TERRACOTTA)
                || state.is(Blocks.LIME_TERRACOTTA)
                || state.is(Blocks.PINK_TERRACOTTA)
                || state.is(Blocks.GRAY_TERRACOTTA)
                || state.is(Blocks.LIGHT_GRAY_TERRACOTTA)
                || state.is(Blocks.CYAN_TERRACOTTA)
                || state.is(Blocks.PURPLE_TERRACOTTA)
                || state.is(Blocks.BLUE_TERRACOTTA)
                || state.is(Blocks.BROWN_TERRACOTTA)
                || state.is(Blocks.GREEN_TERRACOTTA)
                || state.is(Blocks.RED_TERRACOTTA)
                || state.is(Blocks.BLACK_TERRACOTTA)
                || state.is(Blocks.ICE)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.SNOW_BLOCK);
    }

    private boolean isFrostBlock(BlockState state) {
        return state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.SNOW_BLOCK);
    }

    private boolean isNecroBlock(BlockState state) {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return state.is(BlockTags.SOUL_FIRE_BASE_BLOCKS)
                || state.is(Blocks.SCULK)
                || state.is(Blocks.SCULK_CATALYST)
                || state.is(Blocks.SCULK_SENSOR)
                || state.is(Blocks.SCULK_SHRIEKER)
                || state.is(Blocks.SCULK_VEIN)
                || state.is(Blocks.BONE_BLOCK)
                || state.is(com.Polarice3.Goety.common.blocks.ModBlocks.SKULL_PILE.get())
                || (key != null && key.getNamespace().equals("goety") && key.getPath().startsWith("haunted"));
    }
}
