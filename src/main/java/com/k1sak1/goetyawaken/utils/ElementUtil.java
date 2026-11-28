package com.k1sak1.goetyawaken.utils;

import com.Polarice3.Goety.utils.BlockFinder;
import com.k1sak1.goetyawaken.common.compat.ModLoadedUtil;
import com.k1sak1.goetyawaken.common.world.structures.ModStructureTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraftforge.common.Tags;

public final class ElementUtil {

    private ElementUtil() {
    }

    public static SeismicElement environmentElement(ServerLevel worldIn, LivingEntity caster) {
        if (worldIn.isThundering()) {
            return SeismicElement.STORM;
        }
        if (worldIn.getBiome(caster.blockPosition()).is(Tags.Biomes.IS_MOUNTAIN)) {
            return SeismicElement.WIND;
        }
        if (worldIn.getBiome(caster.blockPosition()).is(BiomeTags.IS_NETHER)) {
            return SeismicElement.NETHER;
        }
        if (worldIn.getBiome(caster.blockPosition()).is(Tags.Biomes.IS_COLD)
                && !worldIn.getBiome(caster.blockPosition()).is(BiomeTags.IS_END)) {
            return SeismicElement.FROST;
        }
        if (caster.isInWater()) {
            return SeismicElement.ABYSS;
        }
        if (isSculkBiome(worldIn, caster)) {
            return SeismicElement.NECRO;
        }
        if (worldIn.getBiome(caster.blockPosition()).is(Tags.Biomes.IS_SWAMP)) {
            return SeismicElement.WILD;
        }
        if (worldIn.getBiome(caster.blockPosition()).is(BiomeTags.IS_END)) {
            return SeismicElement.VOID;
        }
        if (BlockFinder.findStructure(worldIn, caster, BuiltinStructures.WOODLAND_MANSION)
                || BlockFinder.findStructure(worldIn, caster, ModStructureTags.OMINOUS_CASTLE)) {
            return SeismicElement.ILL;
        }
        return SeismicElement.NONE;
    }

    private static boolean isSculkBiome(ServerLevel worldIn, LivingEntity caster) {
        BlockPos blockPos = caster.blockPosition();
        if (!ModLoadedUtil.isModLoaded(ModLoadedUtil.DEEPER_DARKER)) {
            return worldIn.getBiome(blockPos).is(Biomes.DEEP_DARK);
        } else {
            return worldIn.getBiome(blockPos).is(Biomes.DEEP_DARK)
                    || worldIn
                            .dimension() == com.kyanite.deeperdarker.world.otherside.OthersideDimension.OTHERSIDE_LEVEL;
        }
    }
}
