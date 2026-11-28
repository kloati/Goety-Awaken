package com.k1sak1.goetyawaken.common.entities.ally.illager.train;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.api.entities.ally.illager.ITrainIllager;
import com.Polarice3.Goety.common.research.Research;
import com.Polarice3.Goety.utils.SEHelper;
import com.k1sak1.goetyawaken.common.ModIntegrationRegistry;
import com.k1sak1.goetyawaken.utils.AdvancedBlockFinder;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.blocks.ModBlocks;
import com.k1sak1.goetyawaken.common.compat.ModLoadedUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraftforge.registries.ForgeRegistries;
import com.Polarice3.Goety.common.items.ModItems;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class GoetyAwakenIllagerType implements ITrainIllager {

        private static final Map<String, Integer> BULWARK_REQUIREMENTS = Map.of(
                        "immersiveengineering:coke_oven", 1,
                        "immersiveengineering:alloy_smelter", 1,
                        "immersiveengineering:fermenter", 1,
                        "immersiveengineering:sheetmetal_steel", 16);

        private static final Map<String, Integer> COMMANDO_REQUIREMENTS = Map.of(
                        "immersiveengineering:coke_oven", 1,
                        "immersiveengineering:craftingtable", 1,
                        "immersiveengineering:metal_press", 1,
                        "immersiveengineering:workbench", 1,
                        "minecraft:target", 4,
                        "immersiveengineering:treated_wood_horizontal", 16);

        private static final Map<String, Integer> FUSILIER_REQUIREMENTS = Map.of(
                        "immersiveengineering:arc_furnace", 1,
                        "immersiveengineering:metal_press", 1,
                        "immersiveengineering:mixer", 1,
                        "immersiveengineering:bottling_machine", 1,
                        "immersiveengineering:workbench", 1,
                        "immersiveengineering:charging_station", 1,
                        "immersiveengineering:hempcrete", 16);

        @Override
        public boolean canSpawn(Level level, BlockPos blockPos, int range) {
                return this.getIllager(level, blockPos, range) != null;
        }

        @Override
        public boolean mobCanTrainTo(Mob mob, Level level, BlockPos blockPos, int range) {
                EntityType<?> entityType = this.getIllager(level, blockPos, range);
                if (entityType == ModEntityType.ENVIOKER_SERVANT.get()) {
                        return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.EVOKER_SERVANT.get();
                } else if (entityType == ModEntityType.ROYALGUARD_SERVANT.get()) {
                        return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER.get();
                } else if (entityType == ModEntityType.SOUL_BOUND_ROYALGUARD_SERVANT.get()) {
                        return (mob.getType().is(com.k1sak1.goetyawaken.init.ModTags.EntityTypes.ROYAL_GUARDS)
                                        || mob.getType().is(
                                                        com.k1sak1.goetyawaken.init.ModTags.EntityTypes.GOETY_ROYAL_GUARDS))
                                        && this.hasResearch(mob,
                                                        com.k1sak1.goetyawaken.common.research.ResearchList.ROYAL);
                } else if (entityType == ModEntityType.SORCERER_SERVANT.get()) {
                        if (mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER.get()) {
                                if (mob instanceof com.Polarice3.Goety.common.entities.ally.illager.Neollager neollager) {
                                        return neollager.isMagic();
                                }
                        } else if (mob.getType() == ModEntityType.SORCERER_SERVANT.get()) {
                                if (mob instanceof com.k1sak1.goetyawaken.common.entities.ally.illager.SorcererServant sorcerer) {
                                        int currentLevel = sorcerer.getSorcererLevel();
                                        switch (currentLevel) {
                                                case 1:
                                                        return checkSorcererLevel2Environment(level, blockPos, range);
                                                case 2:
                                                        return checkSorcererLevel3Environment(level, blockPos, range);
                                                case 3:
                                                        return checkSorcererLevel4Environment(level, blockPos, range);
                                                case 4:
                                                        return checkSorcererLevel5Environment(level, blockPos, range);
                                                case 5:
                                                        return false;
                                                default:
                                                        return false;
                                        }
                                }
                        }
                } else if (entityType == ModEntityType.ILLUSIONER_SERVANT.get()) {
                        if (mob instanceof com.Polarice3.Goety.common.entities.ally.illager.Neollager neollager) {
                                return neollager.isMagic();
                        }
                } else if (entityType == ModEntityType.CURSECHANTER_SERVANT.get()) {
                        return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.ENCHANTER_SERVANT
                                        .get()
                                        && this.hasResearch(mob,
                                                        com.k1sak1.goetyawaken.common.research.ResearchList.ROYAL);
                } else if (entityType == ModEntityType.PREACHER_SERVANT.get()) {
                        if (mob instanceof com.Polarice3.Goety.common.entities.ally.illager.Neollager neollager) {
                                return neollager.isMagic();
                        }
                } else if (ModLoadedUtil.isModLoaded(ModLoadedUtil.TAKES_A_PILLAGE)
                                && ModIntegrationRegistry.SKIRMISHER_SERVANT != null
                                && entityType == ModIntegrationRegistry.SKIRMISHER_SERVANT.get()) {
                        return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER.get();
                } else if (ModLoadedUtil.isModLoaded(ModLoadedUtil.TAKES_A_PILLAGE)
                                && ModIntegrationRegistry.ARCHER_SERVANT != null
                                && entityType == ModIntegrationRegistry.ARCHER_SERVANT.get()) {
                        return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER.get();
                } else if (ModLoadedUtil.isModLoaded(ModLoadedUtil.TAKES_A_PILLAGE)
                                && ModIntegrationRegistry.LEGIONER_SERVANT != null
                                && entityType == ModIntegrationRegistry.LEGIONER_SERVANT.get()) {
                        return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER.get();
                } else if (entityType == ModEntityType.ANGLER_SERVANT.get()) {
                        return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER.get();
                } else if (ModLoadedUtil.isModLoaded(ModLoadedUtil.HUNTERS_RETURN)
                                && ModIntegrationRegistry.HUNTER_SERVANT != null
                                && ModIntegrationRegistry.HUNTER_SERVANT.isPresent()
                                && entityType == ModIntegrationRegistry.HUNTER_SERVANT.get()) {
                        return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER
                                        .get()
                                        && this.hasResearch(mob,
                                                        com.Polarice3.Goety.common.research.ResearchList.MISTRAL);
                }
                return false;
        }

        @Override
        public boolean mobCanTrainToType(Mob mob, EntityType entityType) {
                if (entityType == null) {
                        return false;
                }
                if (entityType == ModEntityType.ENVIOKER_SERVANT.get()) {
                        return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.EVOKER_SERVANT.get();
                }
                if (entityType == ModEntityType.ROYALGUARD_SERVANT.get()) {
                        return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER.get();
                }
                if (entityType == ModEntityType.SOUL_BOUND_ROYALGUARD_SERVANT.get()) {
                        return (mob.getType().is(com.k1sak1.goetyawaken.init.ModTags.EntityTypes.ROYAL_GUARDS)
                                        || mob.getType().is(
                                                        com.k1sak1.goetyawaken.init.ModTags.EntityTypes.GOETY_ROYAL_GUARDS))
                                        && this.hasResearch(mob,
                                                        com.k1sak1.goetyawaken.common.research.ResearchList.ROYAL);
                }
                if (entityType == ModEntityType.SORCERER_SERVANT.get()) {
                        return this.isMagicNeollager(mob)
                                        || mob.getType() == ModEntityType.SORCERER_SERVANT.get();
                }
                if (entityType == ModEntityType.ILLUSIONER_SERVANT.get()
                                || entityType == ModEntityType.PREACHER_SERVANT.get()) {
                        return this.isMagicNeollager(mob);
                }
                if (entityType == ModEntityType.CURSECHANTER_SERVANT.get()) {
                        return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.ENCHANTER_SERVANT
                                        .get()
                                        && this.hasResearch(mob,
                                                        com.k1sak1.goetyawaken.common.research.ResearchList.ROYAL);
                }
                if (ModLoadedUtil.isModLoaded(ModLoadedUtil.TAKES_A_PILLAGE)) {
                        if (ModIntegrationRegistry.SKIRMISHER_SERVANT != null
                                        && entityType == ModIntegrationRegistry.SKIRMISHER_SERVANT.get()) {
                                return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER
                                                .get();
                        }
                        if (ModIntegrationRegistry.ARCHER_SERVANT != null
                                        && entityType == ModIntegrationRegistry.ARCHER_SERVANT.get()) {
                                return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER
                                                .get();
                        }
                        if (ModIntegrationRegistry.LEGIONER_SERVANT != null
                                        && entityType == ModIntegrationRegistry.LEGIONER_SERVANT.get()) {
                                return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER
                                                .get();
                        }
                }
                if (entityType == ModEntityType.ANGLER_SERVANT.get()) {
                        return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER.get();
                }
                if (ModLoadedUtil.isModLoaded(ModLoadedUtil.IMMERSIVE_ENGINEERING)) {
                        if (ModIntegrationRegistry.BULWARK_SERVANT != null
                                        && ModIntegrationRegistry.BULWARK_SERVANT.isPresent()
                                        && entityType == ModIntegrationRegistry.BULWARK_SERVANT.get()) {
                                return mob.getType() == ModEntityType.ROYALGUARD_SERVANT.get()
                                                || mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.ROYAL_GUARD_SERVANT
                                                                .get();
                        }
                        if (ModIntegrationRegistry.COMMANDO_SERVANT != null
                                        && ModIntegrationRegistry.COMMANDO_SERVANT.isPresent()
                                        && entityType == ModIntegrationRegistry.COMMANDO_SERVANT.get()) {
                                return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.PILLAGER_SERVANT
                                                .get();
                        }
                        if (ModIntegrationRegistry.FUSILIER_SERVANT != null
                                        && ModIntegrationRegistry.FUSILIER_SERVANT.isPresent()
                                        && entityType == ModIntegrationRegistry.FUSILIER_SERVANT.get()) {
                                return ModIntegrationRegistry.COMMANDO_SERVANT != null
                                                && ModIntegrationRegistry.COMMANDO_SERVANT.isPresent()
                                                && mob.getType() == ModIntegrationRegistry.COMMANDO_SERVANT.get();
                        }
                }
                if (ModLoadedUtil.isModLoaded(ModLoadedUtil.HUNTERS_RETURN)
                                && ModIntegrationRegistry.HUNTER_SERVANT != null
                                && ModIntegrationRegistry.HUNTER_SERVANT.isPresent()
                                && entityType == ModIntegrationRegistry.HUNTER_SERVANT.get()) {
                        return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER
                                        .get()
                                        && this.hasResearch(mob,
                                                        com.Polarice3.Goety.common.research.ResearchList.MISTRAL);
                }
                return true;
        }

        private boolean isMagicNeollager(Mob mob) {
                return mob.getType() == com.Polarice3.Goety.common.entities.ModEntityType.NEOLLAGER.get()
                                && mob instanceof com.Polarice3.Goety.common.entities.ally.illager.Neollager neollager
                                && neollager.isMagic();
        }

        private boolean hasResearch(Mob mob, Research research) {
                if (mob instanceof IServant servant) {
                        LivingEntity owner = servant.getTrueOwner();
                        if (owner instanceof Player player) {
                                return SEHelper.hasResearch(player, research);
                        }
                }
                return false;
        }

        @Override
        public EntityType<? extends Mob> getIllager(Level level, BlockPos blockPos, int range) {
                if (ModLoadedUtil.isModLoaded(ModLoadedUtil.IMMERSIVE_ENGINEERING)) {
                        EntityType<? extends Mob> immersiveIllager = this.getImmersiveIllager(level, blockPos, range);
                        if (immersiveIllager != null) {
                                return immersiveIllager;
                        }
                }
                if (ModLoadedUtil.isModLoaded(ModLoadedUtil.HUNTERS_RETURN)
                                && ModIntegrationRegistry.HUNTER_SERVANT != null
                                && ModIntegrationRegistry.HUNTER_SERVANT.isPresent()
                                && this.checkHunterEnvironment(level, blockPos, range)) {
                        return ModIntegrationRegistry.HUNTER_SERVANT.get();
                }
                if (AdvancedBlockFinder.getNearbyEnchantPower(level, blockPos, range, 96)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(ModBlocks.SOUL_RUBY_BLOCK.get()), range, 1)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.CURSED_BARS_BLOCK
                                                                                .get()),
                                                range, 28)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.SKULL_PILE
                                                                                .get()),
                                                range, 8)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState
                                                                .getBlock() instanceof com.k1sak1.goetyawaken.common.blocks.GorgeousUrnBlock,
                                                range, 4)) {
                        return ModEntityType.CURSECHANTER_SERVANT.get();
                } else if (AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                blockState -> blockState.is(ModBlocks.SOUL_RUBY_BLOCK.get()), range, 1)
                                && AdvancedBlockFinder.getNearbyEnchantPower(level, blockPos, range, 32)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState
                                                                .getBlock() instanceof com.Polarice3.Goety.common.blocks.TallSkullBlock
                                                                || blockState.getBlock() instanceof com.Polarice3.Goety.common.blocks.WallTallSkullBlock,
                                                range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.ENCHANTING_TABLE), range, 2)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.ROYAL_CARPET
                                                                                .get())
                                                                || blockState.is(
                                                                                com.Polarice3.Goety.common.blocks.ModBlocks.ROYAL_CARPET_CORNER
                                                                                                .get())
                                                                || blockState.is(
                                                                                com.Polarice3.Goety.common.blocks.ModBlocks.ROYAL_CARPET_EDGE
                                                                                                .get())
                                                                || blockState.is(
                                                                                com.Polarice3.Goety.common.blocks.ModBlocks.ROYAL_CARPET_INNER_CORNER
                                                                                                .get()),
                                                range, 32)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.GOLD_CANDELABRA
                                                                                .get()),
                                                range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState
                                                                .getBlock() instanceof com.k1sak1.goetyawaken.common.blocks.GorgeousUrnBlock,
                                                range, 8)) {
                        return ModEntityType.ENVIOKER_SERVANT.get();
                } else if (AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                blockState -> blockState
                                                .is(com.Polarice3.Goety.common.blocks.ModBlocks.PALE_STEEL_BLOCK.get()),
                                range,
                                8)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState
                                                                .is(com.Polarice3.Goety.common.blocks.ModBlocks.CURSED_METAL_BLOCK
                                                                                .get()),
                                                range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.GOLD_BLOCK),
                                                range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.SMITHING_TABLE), range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.ANVIL),
                                                range, 2)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(BlockTags.BANNERS),
                                                range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.OMINOUS_STONE_BRICKS_BLOCK
                                                                                .get()),
                                                range, 32)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.OMINOUS_BRAZIER_STATUE
                                                                                .get()),
                                                range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.OMINOUS_STATUE
                                                                                .get()),
                                                range, 4)) {
                        return ModEntityType.ROYALGUARD_SERVANT.get();
                } else if (checkSoulBoundRoyalguardEnvironment(level, blockPos, range)) {
                        return ModEntityType.SOUL_BOUND_ROYALGUARD_SERVANT.get();
                } else if (checkSorcererLevel1Environment(level, blockPos, range)) {
                        return ModEntityType.SORCERER_SERVANT.get();
                } else if (checkSorcererLevel2Environment(level, blockPos, range)) {
                        return ModEntityType.SORCERER_SERVANT.get();
                } else if (checkSorcererLevel3Environment(level, blockPos, range)) {
                        return ModEntityType.SORCERER_SERVANT.get();
                } else if (checkSorcererLevel4Environment(level, blockPos, range)) {
                        return ModEntityType.SORCERER_SERVANT.get();
                } else if (checkSorcererLevel5Environment(level, blockPos, range)) {
                        return ModEntityType.SORCERER_SERVANT.get();
                } else if (checkPreacherEnvironment(level, blockPos, range)) {
                        return ModEntityType.PREACHER_SERVANT.get();
                } else if (checkIllusionerEnvironment(level, blockPos, range)) {
                        return ModEntityType.ILLUSIONER_SERVANT.get();
                } else if (ModLoadedUtil.isModLoaded(ModLoadedUtil.TAKES_A_PILLAGE)
                                && checkSkirmisherEnvironment(level, blockPos, range)) {
                        return ModIntegrationRegistry.SKIRMISHER_SERVANT.get();
                } else if (ModLoadedUtil.isModLoaded(ModLoadedUtil.TAKES_A_PILLAGE)
                                && checkArcherEnvironment(level, blockPos, range)) {
                        return ModIntegrationRegistry.ARCHER_SERVANT.get();
                } else if (ModLoadedUtil.isModLoaded(ModLoadedUtil.TAKES_A_PILLAGE)
                                && checkLegionerEnvironment(level, blockPos, range)) {
                        return ModIntegrationRegistry.LEGIONER_SERVANT.get();
                } else if (checkAnglerEnvironment(level, blockPos, range)) {
                        return ModEntityType.ANGLER_SERVANT.get();
                }

                return null;
        }

        private EntityType<? extends Mob> getImmersiveIllager(Level level, BlockPos blockPos, int range) {
                if (!this.hasIeServantTypes()) {
                        return null;
                }
                Map<String, Integer> counts = this.countNearbyBlocks(level, blockPos, range);
                int blastFurnaces = counts.getOrDefault("immersiveengineering:blast_furnace", 0)
                                + counts.getOrDefault("immersiveengineering:advanced_blast_furnace", 0);
                if (this.matches(counts, FUSILIER_REQUIREMENTS)
                                && this.hasTrainingWeapon(level, blockPos, range, "railgun")) {
                        return ModIntegrationRegistry.FUSILIER_SERVANT.get();
                }
                if (blastFurnaces >= 1 && this.matches(counts, COMMANDO_REQUIREMENTS)
                                && this.hasTrainingWeapon(level, blockPos, range, "revolver")) {
                        return ModIntegrationRegistry.COMMANDO_SERVANT.get();
                }
                if (blastFurnaces >= 1 && this.matches(counts, BULWARK_REQUIREMENTS)
                                && this.hasTrainingWeapon(level, blockPos, range, "chemthrower")) {
                        return ModIntegrationRegistry.BULWARK_SERVANT.get();
                }
                return null;
        }

        private boolean hasIeServantTypes() {
                return ModIntegrationRegistry.BULWARK_SERVANT != null
                                && ModIntegrationRegistry.BULWARK_SERVANT.isPresent()
                                && ModIntegrationRegistry.COMMANDO_SERVANT != null
                                && ModIntegrationRegistry.COMMANDO_SERVANT.isPresent()
                                && ModIntegrationRegistry.FUSILIER_SERVANT != null
                                && ModIntegrationRegistry.FUSILIER_SERVANT.isPresent();
        }

        private boolean hasTrainingWeapon(Level level, BlockPos blockPos, int range, String itemPath) {
                Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("immersiveengineering", itemPath));
                return item != null && AdvancedBlockFinder.getNearbyPedestalsWithItem(level, blockPos,
                                stack -> stack.is(item), range, 1);
        }

        private Map<String, Integer> countNearbyBlocks(Level level, BlockPos blockPos, int range) {
                Map<String, Integer> counts = new HashMap<>();
                for (int i = -range; i <= range; ++i) {
                        for (int j = -range; j <= range; ++j) {
                                for (int k = -range; k <= range; ++k) {
                                        BlockState blockState = level.getBlockState(blockPos.offset(i, j, k));
                                        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(blockState.getBlock());
                                        if (id != null) {
                                                counts.merge(id.toString(), 1, Integer::sum);
                                        }
                                }
                        }
                }
                return counts;
        }

        private boolean matches(Map<String, Integer> counts, Map<String, Integer> required) {
                for (Map.Entry<String, Integer> entry : required.entrySet()) {
                        if (counts.getOrDefault(entry.getKey(), 0) < entry.getValue()) {
                                return false;
                        }
                }
                return true;
        }

        public static boolean checkSorcererLevelEnvironment(Level level, BlockPos blockPos, int range,
                        int sorcererLevel) {
                switch (sorcererLevel) {
                        case 1:
                                return checkSorcererLevel1Environment(level, blockPos, range);
                        case 2:
                                return checkSorcererLevel2Environment(level, blockPos, range);
                        case 3:
                                return checkSorcererLevel3Environment(level, blockPos, range);
                        case 4:
                                return checkSorcererLevel4Environment(level, blockPos, range);
                        case 5:
                                return checkSorcererLevel5Environment(level, blockPos, range);
                        default:
                                return false;
                }
        }

        private static boolean checkSorcererLevel1Environment(Level level, BlockPos blockPos, int range) {
                boolean level1Env = AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                blockState -> blockState.is(Blocks.STONE), range, 32)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.SOUL_CAMPFIRE), range, 2)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.CAMPFIRE),
                                                range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState
                                                                .getBlock() instanceof com.Polarice3.Goety.common.blocks.DarkAltarBlock,
                                                range, 4)
                                && checkPedestalsWithCores(level, blockPos, range)
                                && AdvancedBlockFinder.getNearbyNonEmptyCursedCages(level, blockPos, range, 1);

                return level1Env;
        }

        private static boolean checkSorcererLevel2Environment(Level level, BlockPos blockPos, int range) {
                boolean level2Env = checkSorcererLevel1Environment(level, blockPos, range)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.IRON_BLOCK),
                                                range, 24)
                                && AdvancedBlockFinder.getNearbyCauldrons(level, blockPos, "WATER", range, 1)
                                && AdvancedBlockFinder.getNearbyCauldrons(level, blockPos, "LAVA", range, 1)
                                && AdvancedBlockFinder.getNearbyCauldrons(level, blockPos, "POWDER_SNOW", range, 1)
                                && AdvancedBlockFinder.getNearbyCauldrons(level, blockPos, "VOID", range, 1)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.BUDDING_AMETHYST), range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.OVERGROWN_ROOTS
                                                                                .get()),
                                                range, 8)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.HONEY_BLOCK),
                                                range, 4);

                return level2Env;
        }

        private static boolean checkSorcererLevel3Environment(Level level, BlockPos blockPos, int range) {
                boolean level3Env = checkSorcererLevel2Environment(level, blockPos, range)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.GOLD_BLOCK),
                                                range, 20)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState
                                                                .is(com.Polarice3.Goety.common.blocks.ModBlocks.RESONANCE_CRYSTAL
                                                                                .get()),
                                                range, 1)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.BLUE_ICE),
                                                range, 16)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.LIGHTNING_ROD), range, 8);

                return level3Env;
        }

        private static boolean checkSorcererLevel4Environment(Level level, BlockPos blockPos, int range) {
                boolean level4Env = checkSorcererLevel3Environment(level, blockPos, range)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.EMERALD_BLOCK), range, 8)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.FLETCHING_TABLE), range, 2)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.SEA_LANTERN),
                                                range, 2)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.JADE_BLOCK
                                                                                .get()),
                                                range, 4);

                return level4Env;
        }

        private static boolean checkSorcererLevel5Environment(Level level, BlockPos blockPos, int range) {
                boolean level5Env = checkSorcererLevel4Environment(level, blockPos, range)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.DIAMOND_BLOCK), range, 8)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.REDSTONE_BLOCK), range, 16)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.MAGMA_BLOCK),
                                                range, 4);

                return level5Env;
        }

        private static boolean checkPedestalsWithCores(Level level, BlockPos blockPos, int range) {
                Function<ItemStack, Boolean> hungerCoreCheck = stack -> stack.getItem() == ModItems.HUNGER_CORE.get();
                Function<ItemStack, Boolean> animationCoreCheck = stack -> stack.getItem() == ModItems.ANIMATION_CORE
                                .get();
                Function<ItemStack, Boolean> mysticCoreCheck = stack -> stack.getItem() == ModItems.MYSTIC_CORE.get();
                Function<ItemStack, Boolean> windCoreCheck = stack -> stack.getItem() == ModItems.WIND_CORE.get();
                return AdvancedBlockFinder.getNearbyPedestalsWithItem(level, blockPos, hungerCoreCheck, range, 1)
                                && AdvancedBlockFinder.getNearbyPedestalsWithItem(level, blockPos, animationCoreCheck,
                                                range, 1)
                                && AdvancedBlockFinder.getNearbyPedestalsWithItem(level, blockPos, mysticCoreCheck,
                                                range, 1)
                                && AdvancedBlockFinder.getNearbyPedestalsWithItem(level, blockPos, windCoreCheck, range,
                                                1);
        }

        private boolean checkSoulBoundRoyalguardEnvironment(Level level, BlockPos blockPos, int range) {
                return AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                blockState -> blockState.is(BlockTags.BANNERS),
                                range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.SOUL_CANDLESTICK
                                                                                .get())
                                                                || blockState.is(ModBlocks.DARK_SOUL_CANDLE.get()),
                                                range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.DIAMOND_MOLD_BLOCK
                                                                                .get()),
                                                range, 8)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.ANIMATOR.get()),
                                                range, 1)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.OMINOUS_STONE_BRICKS_BLOCK
                                                                                .get()),
                                                range, 64)
                                && AdvancedBlockFinder.getNearbyNonEmptyCursedCages(level, blockPos, range, 4);
        }

        private boolean checkPreacherEnvironment(Level level, BlockPos blockPos, int range) {
                return AdvancedBlockFinder.getNearbyNonEmptyLecterns(level, blockPos, range, 20)
                                && AdvancedBlockFinder.getNearbyNonEmptyChiseledBookshelves(level, blockPos, range, 16)
                                && AdvancedBlockFinder.getNearbyCauldrons(level, blockPos, "WATER", range, 4);
        }

        private boolean checkIllusionerEnvironment(Level level, BlockPos blockPos, int range) {
                Function<ItemStack, Boolean> mirrorFocusCheck = stack -> stack
                                .getItem() == com.Polarice3.Goety.common.items.ModItems.ILLUSION_FOCUS.get();
                return AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                blockState -> blockState.is(Blocks.TARGET), range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.WHITE_WOOL)
                                                                || blockState.is(Blocks.ORANGE_WOOL)
                                                                || blockState.is(Blocks.MAGENTA_WOOL)
                                                                || blockState.is(Blocks.LIGHT_BLUE_WOOL)
                                                                || blockState.is(Blocks.YELLOW_WOOL)
                                                                || blockState.is(Blocks.LIME_WOOL)
                                                                || blockState.is(Blocks.PINK_WOOL)
                                                                || blockState.is(Blocks.GRAY_WOOL)
                                                                || blockState.is(Blocks.LIGHT_GRAY_WOOL)
                                                                || blockState.is(Blocks.CYAN_WOOL)
                                                                || blockState.is(Blocks.PURPLE_WOOL)
                                                                || blockState.is(Blocks.BLUE_WOOL)
                                                                || blockState.is(Blocks.BROWN_WOOL)
                                                                || blockState.is(Blocks.GREEN_WOOL)
                                                                || blockState.is(Blocks.RED_WOOL)
                                                                || blockState.is(Blocks.BLACK_WOOL),
                                                range, 24)
                                && AdvancedBlockFinder.getNearbyPedestalsWithItem(level, blockPos, mirrorFocusCheck,
                                                range, 1);
        }

        private boolean checkSkirmisherEnvironment(Level level, BlockPos blockPos, int range) {
                return AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                blockState -> blockState.is(BlockTags.BANNERS), range, 1)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(BlockTags.PLANKS), range, 64)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState
                                                                .getBlock() == com.Polarice3.Goety.common.blocks.ModBlocks.OMINOUS_STONE_BLOCK
                                                                                .get()
                                                                || blockState.getBlock().getDescriptionId()
                                                                                .contains("ominous_stone"),
                                                range, 60)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(BlockTags.WALLS), range, 10)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(BlockTags.WOODEN_FENCES), range, 10)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.getBlock() instanceof FurnaceBlock
                                                                || blockState.getBlock() instanceof BlastFurnaceBlock,
                                                range, 2)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.getBlock() instanceof CraftingTableBlock,
                                                range, 1);
        }

        private boolean checkArcherEnvironment(Level level, BlockPos blockPos, int range) {
                return AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                blockState -> blockState.is(Blocks.HAY_BLOCK) || blockState.is(Blocks.TARGET), range, 2)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.getBlock() instanceof CarvedPumpkinBlock,
                                                range, 2)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(BlockTags.WOODEN_FENCES), range, 16)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState
                                                                .getBlock() == com.Polarice3.Goety.common.blocks.ModBlocks.OMINOUS_STONE_BLOCK
                                                                                .get()
                                                                || blockState.getBlock().getDescriptionId()
                                                                                .contains("ominous_stone"),
                                                range, 20);
        }

        private boolean checkLegionerEnvironment(Level level, BlockPos blockPos, int range) {
                return AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                blockState -> blockState.getBlock() instanceof GrindstoneBlock, range, 2)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.getBlock() instanceof SmithingTableBlock,
                                                range, 2)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.IRON_ORE)
                                                                || blockState.is(Blocks.DEEPSLATE_IRON_ORE),
                                                range, 16)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(BlockTags.LOGS), range, 32)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.getBlock() instanceof BarrelBlock, range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.getBlock() instanceof BedBlock, range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.getBlock() instanceof AnvilBlock, range, 2);
        }

        private boolean checkAnglerEnvironment(Level level, BlockPos blockPos, int range) {
                return AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                blockState -> blockState.getFluidState().is(FluidTags.WATER)
                                                && blockState.getFluidState().isSource(),
                                range, 100)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(BlockTags.WOODEN_FENCES), range, 16)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(BlockTags.LOGS), range, 8)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.getBlock() instanceof BarrelBlock, range, 8)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(Blocks.DRIED_KELP_BLOCK), range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.getBlock() instanceof SmokerBlock,
                                                range, 2);
        }

        private boolean checkHunterEnvironment(Level level, BlockPos blockPos, int range) {
                return AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                blockState -> blockState.is(Blocks.TARGET), range, 4)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(BlockTags.STONE_BRICKS), range, 16)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.WINDSWEPT_LAMP
                                                                                .get()),
                                                range, 2)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.SHADE_BRAZIER
                                                                                .get()),
                                                range, 2)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.WINDSWEPT_LOG
                                                                                .get()),
                                                range, 8)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(BlockTags.PLANKS), range, 8)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(BlockTags.WOODEN_FENCES), range, 16)
                                && AdvancedBlockFinder.getNearbyBlocks(level, blockPos,
                                                blockState -> blockState.is(
                                                                com.Polarice3.Goety.common.blocks.ModBlocks.WINDSWEPT_LEAVES
                                                                                .get()),
                                                range, 16);
        }
}