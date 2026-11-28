package com.k1sak1.goetyawaken.common.blocks;

import com.k1sak1.goetyawaken.GoetyAwaken;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import com.k1sak1.goetyawaken.common.blocks.CarvedMelonBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
        public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS,
                        GoetyAwaken.MODID);

        public static void init() {
                ModBlocks.BLOCKS.register(FMLJavaModLoadingContext.get().getModEventBus());
        }

        public static boolean never(BlockState state, BlockGetter getter, BlockPos pos) {
                return false;
        }

        public enum LootTableType {
                EMPTY,
                DROP
        }

        public static final RegistryObject<Block> SHADOW_SHRIEKER = BLOCKS.register("shadow_shrieker",
                        () -> new ShadowShriekerBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_BLACK)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(5.0F, 6.0F)
                                        .sound(SoundType.SCULK_SHRIEKER)
                                        .lightLevel(state -> 7)));

        public static final RegistryObject<Block> SOUL_RUBY_BLOCK = BLOCKS.register("soul_ruby_block",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_BLACK)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(5.0F, 6.0F)
                                        .sound(SoundType.METAL)
                                        .lightLevel(state -> 7)));

        public static final RegistryObject<Block> SOUL_SAPPHIRE_BLOCK = BLOCKS.register("soul_sapphire_block",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_BLUE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(5.0F, 6.0F)
                                        .sound(SoundType.METAL)
                                        .lightLevel(state -> 7)));

        public static final RegistryObject<Block> NETHER_REACTOR_CORE = BLOCKS.register("nether_reactor_core",
                        () -> new NetherReactorCoreBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_BLACK)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(5.0F, 6.0F)
                                        .sound(SoundType.STONE)
                                        .lightLevel(state -> state.getValue(NetherReactorCoreBlock.STATE)
                                                        == NetherReactorCoreBlock.ReactorState.DEPLETED ? 0 : 15)));

        public static final RegistryObject<Block> ENDER_ACCESS_LECTERN = BLOCKS.register("ender_access_lectern",
                        () -> new EnderAccessLecternBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.WOOD)
                                        .instrument(NoteBlockInstrument.BASS)
                                        .strength(2.5F)
                                        .sound(SoundType.WOOD)
                                        .lightLevel(state -> 7)));

        public static final RegistryObject<Block> ECHOING_ENDER_SHELF = BLOCKS.register("echoing_ender_shelf",
                        () -> new EchoingEnderShelfBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.WOOD)
                                        .instrument(NoteBlockInstrument.BASS)
                                        .strength(1.5F)
                                        .sound(SoundType.CHISELED_BOOKSHELF)
                                        .ignitedByLava()));

        public static final RegistryObject<Block> WIGHT_BAIT = BLOCKS.register("wight_bait",
                        () -> new WightBaitBlock());

        public static final RegistryObject<Block> ENDERSENT_GENERATOR = BLOCKS.register("endersent_generator",
                        () -> new EndersentGeneratorBlock());

        public static final RegistryObject<Block> PROPHET_GENERATOR = BLOCKS.register("prophet_generator",
                        () -> new ProphetGeneratorBlock());

        public static final RegistryObject<Block> RAVAGER_HUNT_TRIGGER = BLOCKS.register("ravager_hunt_trigger",
                        () -> new RavagerHuntTriggerBlock());

        public static final RegistryObject<Block> WRAITH_NECROMANCER_GENERATOR = BLOCKS.register(
                        "wraith_necromancer_generator",
                        () -> new WraithNecromancerGeneratorBlock());

        public static final RegistryObject<Block> DROWNED_NECROMANCER_GENERATOR = BLOCKS.register(
                        "drowned_necromancer_generator",
                        () -> new DrownedNecromancerGeneratorBlock());

        public static final RegistryObject<Block> WILDFIRE_GENERATOR = BLOCKS.register("wildfire_generator",
                        () -> new WildfireGeneratorBlock());

        public static final RegistryObject<Block> ELITE_HUNT_TRIGGER = BLOCKS.register("elite_hunt_trigger",
                        () -> new EliteHuntTriggerBlock());

        public static final RegistryObject<Block> MUSHROOM_COATED_ALLOY_BLOCK = BLOCKS.register(
                        "mushroom_coated_alloy_block",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.METAL)
                                        .requiresCorrectToolForDrops()
                                        .strength(100.0F, 1000.0F)
                                        .sound(SoundType.NETHERITE_BLOCK)));

        public static final RegistryObject<MushroomBlock> POISONOUS_MUSHROOM = BLOCKS.register("poisonous_mushroom",
                        () -> new PoisonousMushroomBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_RED)
                                        .noCollission()
                                        .instabreak()
                                        .sound(SoundType.GRASS)
                                        .offsetType(BlockBehaviour.OffsetType.XZ)
                                        .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY),
                                        net.minecraft.data.worldgen.features.TreeFeatures.HUGE_RED_MUSHROOM));

        public static final RegistryObject<Block> ANCIENT_RUNE_ALTAR = BLOCKS.register("ancient_rune_altar",
                        () -> new AncientRuneAltarBlock());

        public static final RegistryObject<Block> ANCIENT_SERVANT_ALTAR = BLOCKS.register("ancient_servant_altar",
                        () -> new AncientServantAltarBlock());

        public static final RegistryObject<Block> ALLY_PITHOS = BLOCKS.register("ally_pithos",
                        () -> new AllyPithosBlock(BlockBehaviour.Properties.of()
                                        .pushReaction(PushReaction.BLOCK)
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(5F, 6.0F)
                                        .sound(SoundType.BONE_BLOCK)));

        public static final RegistryObject<Block> TRIAL_SPAWNER = BLOCKS.register("trial_spawner",
                        () -> new TrialSpawnerBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_PURPLE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .lightLevel(l -> l.getValue(TrialSpawnerBlock.STATE).lightLevel())
                                        .strength(50.0F)
                                        .sound(SoundType.METAL)
                                        .isViewBlocking(ModBlocks::never)
                                        .noOcclusion()));

        public static final RegistryObject<Block> VAULT = BLOCKS.register("vault", VaultBlock::new);

        public static final RegistryObject<Block> TABOO_BRICKS_CHISELED = BLOCKS.register("taboo_bricks_chiseled",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_TORCH = BLOCKS.register("taboo_torch",
                        () -> new TabooTorchBlock(BlockBehaviour.Properties.of()
                                        .noCollission()
                                        .instabreak()
                                        .lightLevel(state -> 14)));

        public static final RegistryObject<Block> WALL_TABOO_TORCH = BLOCKS.register("wall_taboo_torch",
                        () -> new WallTabooTorchBlock(BlockBehaviour.Properties.of()
                                        .noCollission()
                                        .instabreak()
                                        .lightLevel(state -> 14)));

        public static final RegistryObject<Block> TABOO_GLASS = BLOCKS.register("taboo_glass",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.NONE)
                                        .strength(5.0F, 600.0F)
                                        .sound(SoundType.GLASS)
                                        .noOcclusion()));

        public static final RegistryObject<Block> TABOO_LAMP = BLOCKS.register("taboo_lamp",
                        () -> new TabooLampBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.METAL)
                                        .requiresCorrectToolForDrops()
                                        .strength(5.0F, 1200.0F)
                                        .sound(SoundType.METAL)
                                        .lightLevel(state -> state.getValue(
                                                        net.minecraft.world.level.block.RedstoneLampBlock.LIT) ? 15
                                                                        : 0)));

        public static final RegistryObject<Block> SMOOTH_TABOO_STONE = BLOCKS.register("smooth_taboo_stone",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_STONE = BLOCKS.register("taboo_stone",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_LAMP_CHISELED = BLOCKS.register("taboo_lamp_chiseled",
                        () -> new TabooLampChiseledBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.METAL)
                                        .requiresCorrectToolForDrops()
                                        .strength(5.0F, 1200.0F)
                                        .sound(SoundType.METAL)
                                        .lightLevel(state -> state.getValue(
                                                        net.minecraft.world.level.block.RedstoneLampBlock.LIT) ? 15
                                                                        : 0)));

        public static final RegistryObject<Block> TABOO_LAMP_ENGRAVED = BLOCKS.register("taboo_lamp_engraved",
                        () -> new TabooLampEngravedBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.METAL)
                                        .requiresCorrectToolForDrops()
                                        .strength(5.0F, 1200.0F)
                                        .sound(SoundType.METAL)
                                        .lightLevel(state -> state.getValue(
                                                        net.minecraft.world.level.block.RedstoneLampBlock.LIT) ? 15
                                                                        : 0)));

        public static final RegistryObject<Block> TABOO_BOOKSHELF = BLOCKS.register("taboo_bookshelf",
                        () -> new TabooBookshelfBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.WOOD)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.WOOD)));

        public static final RegistryObject<Block> TABOO_TERRACOTTA = BLOCKS.register("taboo_terracotta",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_BRICKS = BLOCKS.register("taboo_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_BRICKS_ENGRAVED = BLOCKS.register("taboo_bricks_engraved",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SMOOTH_TABOO_STONE_STAIRS = BLOCKS.register(
                        "smooth_taboo_stone_stairs",
                        () -> new StairBlock(() -> SMOOTH_TABOO_STONE.get().defaultBlockState(),
                                        BlockBehaviour.Properties.of()
                                                        .mapColor(MapColor.STONE)
                                                        .requiresCorrectToolForDrops()
                                                        .strength(50.0F, 1200.0F)
                                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SMOOTH_TABOO_STONE_SLAB = BLOCKS.register("smooth_taboo_stone_slab",
                        () -> new SlabBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SMOOTH_TABOO_STONE_WALL = BLOCKS.register("smooth_taboo_stone_wall",
                        () -> new WallBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_STONE_STAIRS = BLOCKS.register("taboo_stone_stairs",
                        () -> new StairBlock(() -> TABOO_STONE.get().defaultBlockState(),
                                        BlockBehaviour.Properties.of()
                                                        .mapColor(MapColor.STONE)
                                                        .requiresCorrectToolForDrops()
                                                        .strength(50.0F, 1200.0F)
                                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_STONE_SLAB = BLOCKS.register("taboo_stone_slab",
                        () -> new SlabBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_STONE_WALL = BLOCKS.register("taboo_stone_wall",
                        () -> new WallBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_TERRACOTTA_STAIRS = BLOCKS.register("taboo_terracotta_stairs",
                        () -> new StairBlock(() -> TABOO_TERRACOTTA.get().defaultBlockState(),
                                        BlockBehaviour.Properties.of()
                                                        .mapColor(MapColor.STONE)
                                                        .requiresCorrectToolForDrops()
                                                        .strength(50.0F, 1200.0F)
                                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_TERRACOTTA_SLAB = BLOCKS.register("taboo_terracotta_slab",
                        () -> new SlabBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_TERRACOTTA_WALL = BLOCKS.register("taboo_terracotta_wall",
                        () -> new WallBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_BRICKS_STAIRS = BLOCKS.register("taboo_bricks_stairs",
                        () -> new StairBlock(() -> TABOO_BRICKS.get().defaultBlockState(),
                                        BlockBehaviour.Properties.of()
                                                        .mapColor(MapColor.STONE)
                                                        .requiresCorrectToolForDrops()
                                                        .strength(50.0F, 1200.0F)
                                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_BRICKS_SLAB = BLOCKS.register("taboo_bricks_slab",
                        () -> new SlabBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_BRICKS_WALL = BLOCKS.register("taboo_bricks_wall",
                        () -> new WallBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_PILLAR = BLOCKS.register("taboo_pillar",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_PILLAR_TOP = BLOCKS.register("taboo_pillar_top",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> TABOO_PILLAR_BASE = BLOCKS.register("taboo_pillar_base",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1200.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SAND_PILE = BLOCKS.register("sand_pile",
                        () -> new SandPileBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .instrument(NoteBlockInstrument.SNARE)
                                        .strength(0.5F)
                                        .sound(SoundType.SAND)));

        public static final RegistryObject<Block> GORGEOUS_URN_INDIGO = BLOCKS.register("gorgeous_urn_indigo",
                        () -> new GorgeousUrnBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_BLUE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(10.0F, 1000.0F)
                                        .sound(SoundType.DECORATED_POT)
                                        .lightLevel(state -> 5)
                                        .emissiveRendering((state, world, pos) -> true)));

        public static final RegistryObject<Block> GORGEOUS_URN_VERDANT = BLOCKS.register("gorgeous_urn_verdant",
                        () -> new GorgeousUrnBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_GREEN)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(10.0F, 1000.0F)
                                        .sound(SoundType.DECORATED_POT)
                                        .lightLevel(state -> 5)
                                        .emissiveRendering((state, world, pos) -> true)));

        public static final RegistryObject<Block> GORGEOUS_URN_PALE = BLOCKS.register("gorgeous_urn_pale",
                        () -> new GorgeousUrnBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.TERRACOTTA_WHITE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(10.0F, 1000.0F)
                                        .sound(SoundType.DECORATED_POT)));

        public static final RegistryObject<Block> GORGEOUS_URN_CRIMSON = BLOCKS.register("gorgeous_urn_crimson",
                        () -> new GorgeousUrnBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_RED)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(10.0F, 1000.0F)
                                        .sound(SoundType.DECORATED_POT)));

        public static final RegistryObject<Block> DARK_SOUL_CANDLE = BLOCKS.register("dark_soul_candle",
                        () -> new DarkSoulCandleBlock());

        public static final RegistryObject<NamelessChestBlock> NAMELESS_CHEST = BLOCKS.register("nameless_chest",
                        () -> new NamelessChestBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.METAL)
                                        .instrument(NoteBlockInstrument.BASS)
                                        .requiresCorrectToolForDrops()
                                        .strength(50.0F, 1000.0F)
                                        .sound(SoundType.METAL)
                                        .lightLevel(state -> 12)
                                        .emissiveRendering((state, level, pos) -> true)));

        public static final RegistryObject<Block> SLANT_SANDSTONE = BLOCKS.register("slant_sandstone",
                        () -> new SlantSandstoneBlock());

        public static final RegistryObject<Block> SANDSTONE_COLUMN = BLOCKS.register("sandstone_column",
                        () -> new SandstoneColumnBlock());

        public static final RegistryObject<Block> TOWER_FLOWER_POT = BLOCKS.register("tower_flowerpot",
                        () -> new TowerFlowerPotBlock());

        public static final RegistryObject<Block> REDSTONE_CLUSTER = BLOCKS.register("redstone_cluster",
                        () -> new RedstoneClusterBlock(15));

        public static final RegistryObject<Block> REDSTONE_CLUSTER_MIDDLE = BLOCKS.register("redstone_cluster_middle",
                        () -> new RedstoneClusterMiddleBlock(10));

        public static final RegistryObject<Block> REDSTONE_CLUSTER_SMALL = BLOCKS.register("redstone_cluster_small",
                        () -> new RedstoneClusterSmallBlock(5));

        public static final RegistryObject<Block> DARK_MENDER = BLOCKS.register("dark_mender",
                        () -> new DarkMenderBlock());

        public static final RegistryObject<Block> MOOSHROOM_MONSTROSITY_HEAD = BLOCKS.register(
                        "mooshroom_monstrosity_head",
                        () -> new MushroomMonstrosityHeadBlock());

        public static final RegistryObject<Block> WALL_MOOSHROOM_MONSTROSITY_HEAD = BLOCKS.register(
                        "wall_mooshroom_monstrosity_head",
                        () -> new WallMushroomMonstrosityHeadBlock());

        public static final RegistryObject<Block> CORNER_LARGE_CARPET = BLOCKS.register("corner_large_carpet",
                        () -> new LargeCarpetBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .strength(0.1F)
                                        .sound(SoundType.WOOL)
                                        .noOcclusion()));

        public static final RegistryObject<Block> EDGE_LARGE_CARPET = BLOCKS.register("edge_large_carpet",
                        () -> new LargeCarpetBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .strength(0.1F)
                                        .sound(SoundType.WOOL)
                                        .noOcclusion()));

        public static final RegistryObject<Block> CENTER_LARGE_CARPET = BLOCKS.register("center_large_carpet",
                        () -> new LargeCarpetBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .strength(0.1F)
                                        .sound(SoundType.WOOL)
                                        .noOcclusion()));

        public static final RegistryObject<Block> SANDY_CHISELED_SANDSTONE_BRICKS = BLOCKS.register(
                        "sandy_chiseled_sandstone_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDY_CARVED_SANDSTONE_BRICKS = BLOCKS.register(
                        "sandy_carved_sandstone_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDY_SMOOTH_SANDSTONE_BRICKS = BLOCKS.register(
                        "sandy_smooth_sandstone_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDY_SANDSTONE_BRICKS = BLOCKS.register("sandy_sandstone_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDY_CHISELED_VARIANT_SANDSTONE_BRICKS = BLOCKS.register(
                        "sandy_chiseled_variant_sandstone_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDY_SANDSTONE_PILLAR = BLOCKS.register("sandy_sandstone_pillar",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDY_CRACKED_SANDSTONE_BRICKS = BLOCKS.register(
                        "sandy_cracked_sandstone_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> LIGHTLY_SANDED_ANDESITE_ROCK = BLOCKS.register(
                        "lightly_sanded_andesite_rock",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> HEAVILY_SANDED_ANDESITE_ROCK = BLOCKS.register(
                        "heavily_sanded_andesite_rock",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDED_ANDESITE_BRICKS = BLOCKS.register("sanded_andesite_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDED_ANDESITE_BRICKS_STAIRS = BLOCKS.register(
                        "sanded_andesite_bricks_stairs",
                        () -> new StairBlock(() -> ModBlocks.SANDED_ANDESITE_BRICKS.get().defaultBlockState(),
                                        BlockBehaviour.Properties.of()
                                                        .mapColor(MapColor.STONE)
                                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                                        .requiresCorrectToolForDrops()
                                                        .strength(1.5F, 6.0F)
                                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDED_ANDESITE_BRICKS_SLAB = BLOCKS.register(
                        "sanded_andesite_bricks_slab",
                        () -> new SlabBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> LIGHTLY_SANDED_ANDESITE_BRICKS = BLOCKS.register(
                        "lightly_sanded_andesite_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> MODERATELY_SANDED_ANDESITE_BRICKS = BLOCKS.register(
                        "moderately_sanded_andesite_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> HEAVILY_SANDED_ANDESITE_BRICKS = BLOCKS.register(
                        "heavily_sanded_andesite_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> HEAVILY_SANDED_ANDESITE_BRICKS_VARIANT = BLOCKS.register(
                        "heavily_sanded_andesite_bricks_variant",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> CHISELED_SANDED_ANDESITE_BRICKS = BLOCKS.register(
                        "chiseled_sanded_andesite_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> CRACKED_SANDED_ANDESITE_BRICKS = BLOCKS.register(
                        "cracked_sanded_andesite_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> POLISHED_SANDED_ANDESITE = BLOCKS.register("polished_sanded_andesite",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> POLISHED_SANDED_ANDESITE_STAIRS = BLOCKS.register(
                        "polished_sanded_andesite_stairs",
                        () -> new StairBlock(() -> ModBlocks.POLISHED_SANDED_ANDESITE.get().defaultBlockState(),
                                        BlockBehaviour.Properties.of()
                                                        .mapColor(MapColor.STONE)
                                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                                        .requiresCorrectToolForDrops()
                                                        .strength(1.5F, 6.0F)
                                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> POLISHED_SANDED_ANDESITE_SLAB = BLOCKS.register(
                        "polished_sanded_andesite_slab",
                        () -> new SlabBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> BOTTOM_SANDED_POLISHED_ANDESITE = BLOCKS.register(
                        "bottom_sanded_polished_andesite",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> CARVED_POLISHED_SANDED_ANDESITE = BLOCKS.register(
                        "carved_polished_sanded_andesite",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> CARVED_POLISHED_SANDED_ANDESITE_BRICKS = BLOCKS.register(
                        "carved_polished_sanded_andesite_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDED_ANDESITE_TILES = BLOCKS.register("sanded_andesite_tiles",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> LIGHTLY_SANDED_ANDESITE_TILES = BLOCKS.register(
                        "lightly_sanded_andesite_tiles",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDED_ANDESITE_PILLAR = BLOCKS.register("sanded_andesite_pillar",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDED_DIRT_PATH = BLOCKS.register("sanded_dirt_path",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.DIRT)
                                        .strength(0.5F)
                                        .sound(SoundType.GRAVEL)));

        public static final RegistryObject<Block> LIGHTLY_SANDED_DIRT_PATH = BLOCKS.register("lightly_sanded_dirt_path",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.DIRT)
                                        .strength(0.5F)
                                        .sound(SoundType.GRAVEL)));

        public static final RegistryObject<Block> YELLOW_SAND = BLOCKS.register("yellow_sand",
                        () -> new YellowSandBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .strength(0.5F)
                                        .sound(SoundType.SAND)));

        public static final RegistryObject<Block> COIN_PILE = BLOCKS.register("coin_pile",
                        () -> new CoinPileBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.GOLD)
                                        .strength(3.0F, 6.0F)
                                        .sound(SoundType.METAL)));

        public static final RegistryObject<Block> TOWER_KEEPER_STATUE = BLOCKS.register("tower_keeper_statue",
                        () -> new TowerKeeperStatueBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .noOcclusion()
                                        .noLootTable()
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> APOSTLE_STATUE = BLOCKS.register("apostle_statue",
                        () -> new ApostleStatueBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .noOcclusion()
                                        .noLootTable()
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> CREEPER_STATUE = BLOCKS.register("creeper_statue",
                        () -> new CreeperStatueBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .noOcclusion()
                                        .noLootTable()
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> VILLAGER_STATUE = BLOCKS.register("villager_statue",
                        () -> new VillagerStatueBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.5F, 6.0F)
                                        .noOcclusion()
                                        .noLootTable()
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> WILDFIRE_STATUE = BLOCKS.register("wildfire_statue",
                        () -> new WildfireStatueBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(5.5F, 10.0F)
                                        .noOcclusion()
                                        .noLootTable()
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> GARGOYLE_STATUE = BLOCKS.register("gargoyle_statue",
                        () -> new GargoyleStatueBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(5.5F, 10.0F)
                                        .noOcclusion()
                                        .noLootTable()
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SPIKE_TRAP_BLOCK = BLOCKS.register("spike_trap_block",
                        () -> new SpikeTrapBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(3.0F, 9.0F)
                                        .noOcclusion()
                                        .isViewBlocking((state, getter, pos) -> false)
                                        .sound(SoundType.METAL)));

        public static final RegistryObject<Block> CHISELED_SANDSTONE_CLASSIC = BLOCKS.register(
                        "chiseled_sandstone_classic",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(0.8F, 4.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> RIGHT_SLANT_SANDSTONE = BLOCKS.register("right_slant_sandstone",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(0.8F, 4.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> LEFT_SLANT_SANDSTONE = BLOCKS.register("left_slant_sandstone",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(0.8F, 4.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> STAINED_CUT_SANDSTONE = BLOCKS.register("stained_cut_sandstone",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(0.8F, 4.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> STAINED_SANDSTONE_GRAVEL = BLOCKS.register("stained_sandstone_gravel",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(0.8F, 4.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> STAINED_SANDSTONE_GRAVEL_STAIRS = BLOCKS.register(
                        "stained_sandstone_gravel_stairs",
                        () -> new StairBlock(() -> ModBlocks.STAINED_SANDSTONE_GRAVEL.get().defaultBlockState(),
                                        BlockBehaviour.Properties.of()
                                                        .mapColor(MapColor.SAND)
                                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                                        .requiresCorrectToolForDrops()
                                                        .strength(0.8F, 4.0F)
                                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> STAINED_SANDSTONE_GRAVEL_SLAB = BLOCKS.register(
                        "stained_sandstone_gravel_slab",
                        () -> new SlabBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(0.8F, 4.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> VARIANT_SANDSTONE_COLUMN = BLOCKS.register("variant_sandstone_column",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(0.8F, 4.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDSTONE_BRICKS = BLOCKS.register("sandstone_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(0.8F, 4.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDSTONE_BRICKS_STAIRS = BLOCKS.register(
                        "sandstone_bricks_stairs",
                        () -> new StairBlock(() -> ModBlocks.SANDSTONE_BRICKS.get().defaultBlockState(),
                                        BlockBehaviour.Properties.of()
                                                        .mapColor(MapColor.SAND)
                                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                                        .requiresCorrectToolForDrops()
                                                        .strength(0.8F, 4.0F)
                                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SANDSTONE_BRICKS_SLAB = BLOCKS.register(
                        "sandstone_bricks_slab",
                        () -> new SlabBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(0.8F, 4.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> COBBLESTONE_SANDSTONE = BLOCKS.register("cobblestone_sandstone",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(0.8F, 4.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> COBBLESTONE_SANDSTONE_STAIRS = BLOCKS.register(
                        "cobblestone_sandstone_stairs",
                        () -> new StairBlock(() -> ModBlocks.COBBLESTONE_SANDSTONE.get().defaultBlockState(),
                                        BlockBehaviour.Properties.of()
                                                        .mapColor(MapColor.SAND)
                                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                                        .requiresCorrectToolForDrops()
                                                        .strength(0.8F, 4.0F)
                                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> COBBLESTONE_SANDSTONE_SLAB = BLOCKS.register(
                        "cobblestone_sandstone_slab",
                        () -> new SlabBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(0.8F, 4.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> SOUL_BLAST_FURNACE = BLOCKS.register("soul_blast_furnace",
                        () -> new SoulBlastFurnaceBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.METAL)
                                        .requiresCorrectToolForDrops()
                                        .strength(3.5F)
                                        .sound(SoundType.METAL)
                                        .lightLevel(state -> state
                                                        .getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)
                                                        ? 13
                                                        : 0)));

        public static final RegistryObject<Block> THREAT_BANNER = BLOCKS.register("threat_banner",
                        () -> new ThreatBannerBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.WOOD)
                                        .forceSolidOn()
                                        .instrument(NoteBlockInstrument.BASS)
                                        .noCollission()
                                        .strength(1.0F)
                                        .sound(SoundType.WOOD)
                                        .ignitedByLava()));

        public static final RegistryObject<Block> WALL_THREAT_BANNER = BLOCKS.register("wall_threat_banner",
                        () -> new ThreatBannerWallBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.WOOD)
                                        .forceSolidOn()
                                        .instrument(NoteBlockInstrument.BASS)
                                        .noCollission()
                                        .strength(1.0F)
                                        .sound(SoundType.WOOD)
                                        .ignitedByLava()));

        public static final RegistryObject<Block> CARVED_MELON = BLOCKS.register("carved_melon",
                        () -> new CarvedMelonBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_ORANGE)
                                        .strength(1.0F)
                                        .sound(SoundType.WOOD)));

        public static final RegistryObject<Block> CARVED_MELON_SHOOT = BLOCKS.register("carved_melon_shoot",
                        () -> new CarvedMelonBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_ORANGE)
                                        .strength(1.0F)
                                        .sound(SoundType.WOOD)));

        public static final RegistryObject<Block> HELL_FIRE_TRAP = BLOCKS.register("hell_fire_trap",
                        () -> new HellFireTrapBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .instrument(NoteBlockInstrument.BASEDRUM)
                                        .requiresCorrectToolForDrops()
                                        .strength(5.0F, 100.0F)
                                        .sound(SoundType.STONE)));

        public static final RegistryObject<Block> GLOWING_OBSIDIAN = BLOCKS.register("glowing_obsidian",
                        () -> new GlowingObsidianBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_BLACK)
                                        .requiresCorrectToolForDrops()
                                        .strength(35.0F, 1200.0F)
                                        .sound(SoundType.STONE)
                                        .lightLevel(state -> 12)));
}
