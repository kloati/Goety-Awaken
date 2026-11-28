package com.k1sak1.goetyawaken.common.events;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.magic.IMold;
import com.Polarice3.Goety.common.blocks.entities.AnimatorBlockEntity;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.Leapleaf;
import com.Polarice3.Goety.common.entities.ally.golem.SquallGolem;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.Polarice3.Goety.common.entities.ally.illager.PikerServant;
import com.Polarice3.Goety.common.entities.ally.spider.BroodMotherServant;
import com.Polarice3.Goety.common.entities.boss.EnderKeeper;
import com.Polarice3.Goety.common.entities.hostile.BroodMother;
import com.Polarice3.Goety.common.entities.hostile.illagers.Piker;
import com.Polarice3.Goety.common.entities.neutral.Wildfire;
import com.Polarice3.Goety.common.entities.neutral.ender.AbstractBlastling;
import com.Polarice3.Goety.common.entities.neutral.ender.AbstractSnareling;
import com.Polarice3.Goety.common.entities.neutral.ender.AbstractWatchling;
import com.Polarice3.Goety.common.entities.hostile.WitherNecromancer;
import com.Polarice3.Goety.common.entities.hostile.servants.Damned;
import com.Polarice3.Goety.common.items.magic.AnimationCore;
import com.Polarice3.Goety.utils.SEHelper;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.advancements.ModCriteriaTriggers;
import com.k1sak1.goetyawaken.common.entities.ally.BurningShield;
import com.k1sak1.goetyawaken.common.entities.ally.ObsidianMonolithServant;
import com.k1sak1.goetyawaken.common.entities.ally.WitherServant;
import com.k1sak1.goetyawaken.common.entities.ally.ender.EndersentServant;
import com.k1sak1.goetyawaken.common.entities.ally.illager.ApostleServant;
import com.k1sak1.goetyawaken.common.entities.ally.illager.RoyalguardServant;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.RosalyneServant;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.RoseSpiritServant;
import com.k1sak1.goetyawaken.common.entities.ally.undead.skeleton.VanguardChampion;
import com.k1sak1.goetyawaken.common.entities.neutral.AbstractNamelessOne;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.zombie.FrozenZombie;
import com.k1sak1.goetyawaken.common.items.ModItems;
import com.k1sak1.goetyawaken.common.blocks.ModBlocks;
import com.k1sak1.goetyawaken.common.items.curios.RippleWalkItem;
import com.k1sak1.goetyawaken.common.items.curios.JellyRibbonItem;
import com.k1sak1.goetyawaken.common.magic.GolemTypeRegistry;
import com.k1sak1.goetyawaken.api.IAncientGlint;
import com.k1sak1.goetyawaken.common.world.data.GAWorldData;
import com.k1sak1.goetyawaken.utils.AnimatorBlockEntityHelper;
import com.k1sak1.goetyawaken.utils.GolemTypeHelper;
import com.k1sak1.goetyawaken.utils.JellyRibbonHelper;
import com.k1sak1.goetyawaken.utils.ModDamageSource;
import com.k1sak1.goetyawaken.utils.SpellBounceHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = "goetyawaken", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModEvents {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<UUID, Boolean> playerHighAndDryAwarded = new HashMap<>();
    private static final ResourceKey<Structure> MIRAGE_STRUCTURE = ResourceKey.create(
            Registries.STRUCTURE,
            new ResourceLocation("goetyawaken", "mirage"));
    private static final ResourceKey<Structure> CHAOS_PRISON_STRUCTURE = ResourceKey.create(
            Registries.STRUCTURE,
            new ResourceLocation("goetyawaken", "chaos_prison"));
    private static final Map<UUID, Boolean> playerChaosPrisonAwarded = new HashMap<>();
    private static final String ENHANCED_NBT_KEY = "GoetyAwakenEnhanced";

    private static final UUID BLASTLING_DAMAGE_MODIFIER_UUID = UUID.fromString("cbbac6d5-7cc0-4b96-b7ba-35b02967f0bc");
    private static final UUID BLASTLING_HEALTH_MODIFIER_UUID = UUID.fromString("4289232c-04a8-49d5-bf1b-4e3a251e3b2a");
    private static final UUID SNARELING_DAMAGE_MODIFIER_UUID = UUID.fromString("8e7d1a3b-2f4c-4c9d-8e7d-1a3b2f4c9d8e");
    private static final UUID SNARELING_HEALTH_MODIFIER_UUID = UUID.fromString("9f8e2b4c-3a5d-5d0e-9f8e-2b4c3a5d0e9f");
    private static final UUID WATCHLING_DAMAGE_MODIFIER_UUID = UUID.fromString("a0f1d3e5-4a6b-6b1f-a0f1-d3e54a6b6b1f");
    private static final UUID WATCHLING_HEALTH_MODIFIER_UUID = UUID.fromString("b1c2e4f6-5c7d-7d2c-b1c2-e4f65c7d7d2c");
    private static final UUID SQUALLGOLEM_ARMOR_MODIFIER_UUID = UUID.fromString("c2d3f5a7-6e8f-8f3c-c2d3-f5a76e8f8f3c");
    private static final UUID SQUALLGOLEM_HEALTH_MODIFIER_UUID = UUID
            .fromString("d3e4a6b8-7a9b-9b4d-d3e4-a6b87a9b9b4d");
    private static final UUID LEAPLEAF_DAMAGE_MODIFIER_UUID = UUID.fromString("e4f5a7b9-8c0d-0d5e-e4f5-a7b98c0d0d5e");
    private static final UUID LEAPLEAF_HEALTH_MODIFIER_UUID = UUID.fromString("f5a6b8c0-9d1e-1e6f-f5a6-b8c09d1e1e6f");
    private static final UUID WILDFIRE_ARMOR_MODIFIER_UUID = UUID.fromString("a6b7c9d1-0e2f-2f7a-a6b7-c9d10e2f2f7a");
    private static final UUID WILDFIRE_HEALTH_MODIFIER_UUID = UUID.fromString("b7c8d0e2-1f3a-3a8b-b7c8-d0e21f3a3a8b");
    private static final UUID PIKER_ARMOR_MODIFIER_UUID = UUID.fromString("c8d9e1f3-2a4b-4b9c-c8d9-e1f32a4b4b9c");
    private static final UUID BROODMOTHER_BUFF_UUID = UUID.fromString("d9e0f2a4-3b5c-5c0d-d9e0-f2a43b5c5c0d");

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity killed = event.getEntity();
        Entity killer = event.getSource().getEntity();
        if (killer instanceof WitherServant witherServant) {
            witherServant.onKillEntity(killed);
        }

        if (!killed.level().isClientSide() && killed instanceof IAncientGlint glint) {
            if (glint.hasAncientGlint() && "ancient".equals(glint.getGlintTextureType())) {
                int dropAmount = killed.level().random.nextInt(2) + 1;
                net.minecraft.world.item.ItemStack emberStack = new net.minecraft.world.item.ItemStack(
                        ModItems.GLOWING_EMBER.get(), dropAmount);
                killed.spawnAtLocation(emberStack);
                net.minecraft.world.item.ItemStack treasureBagStack = new net.minecraft.world.item.ItemStack(
                        com.Polarice3.Goety.common.items.ModItems.TREASURE_POUCH.get(), 1);
                killed.spawnAtLocation(treasureBagStack);
            }
        }

        if (killed.getType() == com.k1sak1.goetyawaken.common.entities.ModEntityType.HOSTILE_MUSHROOM_MONSTROSITY
                .get()) {
            ServerPlayer triggeringPlayer = null;
            if (killer instanceof ServerPlayer serverPlayer) {
                triggeringPlayer = serverPlayer;
            } else if (killer instanceof com.Polarice3.Goety.common.entities.ally.Summoned ownedKiller) {
                if (ownedKiller.getMasterOwner() instanceof ServerPlayer masterPlayer) {
                    triggeringPlayer = masterPlayer;
                }
            } else if (killer instanceof net.minecraft.world.entity.projectile.Projectile projectile) {
                if (projectile.getOwner() instanceof ServerPlayer ownerPlayer) {
                    triggeringPlayer = ownerPlayer;
                }
            }

            if (triggeringPlayer != null) {
                ModCriteriaTriggers.MUSHROOM_MONSTROSITY_KILL.trigger(triggeringPlayer);
            }
        }

        if (killed.getType() == com.k1sak1.goetyawaken.common.entities.ModEntityType.PARCHED_NECROMANCER.get()) {
            ServerPlayer triggeringPlayer = null;
            if (killer instanceof ServerPlayer serverPlayer) {
                triggeringPlayer = serverPlayer;
            } else if (killer instanceof com.Polarice3.Goety.common.entities.ally.Summoned ownedKiller) {
                if (ownedKiller.getMasterOwner() instanceof ServerPlayer masterPlayer) {
                    triggeringPlayer = masterPlayer;
                }
            } else if (killer instanceof net.minecraft.world.entity.projectile.Projectile projectile) {
                if (projectile.getOwner() instanceof ServerPlayer ownerPlayer) {
                    triggeringPlayer = ownerPlayer;
                }
            }

            if (triggeringPlayer != null) {
                ModCriteriaTriggers.WALK_LIKE_NAMELESS.trigger(triggeringPlayer);
            }
        }

        if (killed.getType() == com.k1sak1.goetyawaken.common.entities.ModEntityType.HOSTILE_MUSHROOM_MONSTROSITY
                .get()) {
            if (killer != null) {
                if (killer instanceof com.Polarice3.Goety.common.entities.ally.Summoned ownedKiller) {
                    if (ownedKiller.getMasterOwner() instanceof ServerPlayer masterPlayer) {
                        ModCriteriaTriggers.SPOREARM_RACE.trigger(masterPlayer);
                    }
                } else if (killed
                        .getLastHurtByMob() instanceof com.Polarice3.Goety.common.entities.ally.Summoned ownedHurtBy) {
                    if (ownedHurtBy.getMasterOwner() instanceof ServerPlayer masterPlayer) {
                        ModCriteriaTriggers.SPOREARM_RACE.trigger(masterPlayer);
                    }
                }
            }
        }

        Level world = killed.level();
        if (world instanceof ServerLevel serverLevel) {
            if (killed instanceof AbstractIllager || killed instanceof AbstractVillager
                    || killed instanceof WanderingTrader || killed instanceof AbstractIllagerServant) {
                List<ApostleServant> nearbyApostles = world.getEntitiesOfClass(
                        ApostleServant.class,
                        killed.getBoundingBox().inflate(64.0D));

                for (ApostleServant apostle : nearbyApostles) {
                    if (apostle.hasLineOfSight(killed)) {
                        Damned damned = new Damned(ModEntityType.DAMNED.get(), world);
                        damned.moveTo(killed.blockPosition().below(2), apostle.getYHeadRot(), apostle.getXRot());
                        damned.setTrueOwner(apostle);
                        damned.setHuman(false);
                        damned.finalizeSpawn(serverLevel,
                                serverLevel.getCurrentDifficultyAt(killed.blockPosition().below()),
                                net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED, null, null);
                        if (killed.hasCustomName()) {
                            damned.setCustomName(killed.getCustomName());
                        }
                        if (apostle.getTarget() != null) {
                            damned.setTarget(apostle.getTarget());
                        }
                        damned.setLimitedLife(1000);
                        com.Polarice3.Goety.utils.ServerParticleUtil.addParticlesAroundSelf(serverLevel,
                                com.Polarice3.Goety.client.particles.ModParticleTypes.BIG_FIRE.get(), damned);
                        world.addFreshEntity(damned);
                    }
                }
            }
        }

        if (!killed.level().isClientSide()) {
            boolean isAbstractNecromancer = killed instanceof com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer;

            net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> goetyNecromancersTag = net.minecraft.tags.TagKey
                    .create(
                            net.minecraft.core.registries.Registries.ENTITY_TYPE,
                            new net.minecraft.resources.ResourceLocation("goety", "necromancers"));
            boolean hasGoetyNecromancerTag = killed.getType().is(goetyNecromancersTag);

            if (isAbstractNecromancer || hasGoetyNecromancerTag) {
                Entity killerEntity = event.getSource().getEntity();
                if (killerEntity instanceof Player player) {
                    if (event.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) {
                        ItemStack mainHandItem = player.getMainHandItem();
                        if (mainHandItem.getItem() instanceof com.k1sak1.goetyawaken.common.items.MoonlightCutItem) {
                            if (killed.level().getGameRules()
                                    .getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT)) {
                                killed.spawnAtLocation(new ItemStack(ModItems.MUCILAGE.get(), 1));
                            }
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLeftClickEmpty(PlayerInteractEvent.LeftClickEmpty event) {
        com.k1sak1.goetyawaken.common.items.FrostScytheItem.emptyClick(event.getItemStack());
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        com.k1sak1.goetyawaken.common.items.FrostScytheItem.entityClick(event.getEntity(), event.getEntity().level());
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        BlockState blockState = event.getLevel().getBlockState(event.getPos());
        Player player = event.getEntity();
        Level level = event.getLevel();
        if (stack.is(Items.SHEARS) && blockState.is(Blocks.MELON)) {
            BlockState carved = ModBlocks.CARVED_MELON.get().defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, player.getDirection().getOpposite());
            if (!level.isClientSide) {
                level.setBlockAndUpdate(event.getPos(), carved);
                level.playSound(null, event.getPos(), SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);
                ItemEntity seed = new ItemEntity(level, event.getPos().getX() + 0.5D,
                        event.getPos().getY() + 0.5D, event.getPos().getZ() + 0.5D,
                        new ItemStack(Items.MELON_SEEDS));
                seed.setDefaultPickUpDelay();
                level.addFreshEntity(seed);
                if (!player.getAbilities().instabuild) {
                    stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
                }
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            return;
        }
        if (stack.getItem() instanceof AnimationCore) {
            if (GolemTypeRegistry.isAdditionalGolemType(blockState)) {
                IMold mold = GolemTypeRegistry.getMoldForBlockState(blockState);
                if (mold != null && mold.isStructureValid(event.getLevel(), event.getPos())) {
                    mold.spawnServant(event.getEntity(), stack, event.getLevel(), event.getPos());
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onBlockEvent(net.minecraftforge.event.level.BlockEvent.NeighborNotifyEvent event) {
        BlockEntity blockEntity = event.getLevel().getBlockEntity(event.getPos());
        if (blockEntity instanceof AnimatorBlockEntity) {
            AnimatorBlockEntity animator = (AnimatorBlockEntity) blockEntity;
            AnimatorBlockEntityHelper.enhancedSummonGolem(animator);
        }
    }

    @SubscribeEvent
    public static void onServerStarting(net.minecraftforge.event.server.ServerStartingEvent event) {
        GolemTypeHelper.initialize();
    }

    @SubscribeEvent
    public static void onEntityJoinWorld(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide()) {
            Entity entity = event.getEntity();
            if (entity instanceof RoyalguardServant royalguardServant) {
                LivingEntity owner = royalguardServant.getTrueOwner();
                if (owner instanceof ServerPlayer serverPlayer) {
                    ModCriteriaTriggers.CLASH_ROYALE.trigger(serverPlayer);
                }
            }

            if (entity instanceof EndersentServant endersentServant) {
                LivingEntity owner = endersentServant.getTrueOwner();
                if (owner instanceof ServerPlayer serverPlayer) {
                    ModCriteriaTriggers.THE_SWARM.trigger(serverPlayer);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityLeaveLevel(net.minecraftforge.event.entity.EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide()) {
            com.k1sak1.goetyawaken.utils.AttributeModifierManager.onEntityRemoved(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(
            net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        UUID playerId = event.getEntity().getUUID();
        playerHighAndDryAwarded.remove(playerId);
        playerChaosPrisonAwarded.remove(playerId);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.level().isClientSide()) {
            Player player = event.player;
            UUID playerId = player.getUUID();
            boolean needsMirageCheck = !playerHighAndDryAwarded.getOrDefault(playerId, false);
            boolean needsChaosPrisonCheck = !playerChaosPrisonAwarded.getOrDefault(playerId, false);
            if (!needsMirageCheck && !needsChaosPrisonCheck) {
                return;
            }
            if (player.tickCount % 100 != 0) {
                return;
            }
            if (needsMirageCheck) {
                if (isPlayerInMirageStructure(player)) {
                    if (player instanceof ServerPlayer serverPlayer) {
                        ModCriteriaTriggers.HIGH_AND_DRY.trigger(serverPlayer);
                        playerHighAndDryAwarded.put(playerId, true);
                    }
                }
            }

            if (needsChaosPrisonCheck) {
                if (isPlayerInChaosPrisonStructure(player)) {
                    if (player instanceof ServerPlayer serverPlayer) {
                        ModCriteriaTriggers.CHAOS_PRISON.trigger(serverPlayer);
                        playerChaosPrisonAwarded.put(playerId, true);
                    }
                }
            }
        }
    }

    private static boolean isPlayerInMirageStructure(Player player) {
        Level level = player.level();
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.structureManager()
                    .getStructureWithPieceAt(player.blockPosition(), MIRAGE_STRUCTURE)
                    .isValid();
        }
        return false;
    }

    private static boolean isPlayerInChaosPrisonStructure(Player player) {
        Level level = player.level();
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.structureManager()
                    .getStructureWithPieceAt(player.blockPosition(), CHAOS_PRISON_STRUCTURE)
                    .isValid();
        }
        return false;
    }

    @SubscribeEvent
    public static void LivingEffects(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity != null && livingEntity.isAlive()) {
            if (livingEntity instanceof Mob mob) {
                double followRange = 32.0D;
                if (mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE) != null) {
                    followRange = mob
                            .getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE)
                            * 2;
                }
                if (mob.getTarget() instanceof ApostleServant apostleServant) {
                    if (apostleServant.obsidianInvul > 5) {
                        for (ObsidianMonolithServant obsidianMonolithServant : mob.level().getEntitiesOfClass(
                                ObsidianMonolithServant.class,
                                mob.getBoundingBox().inflate(followRange, 8.0D, followRange))) {
                            if (obsidianMonolithServant.getTrueOwner() == apostleServant) {
                                mob.setTarget(obsidianMonolithServant);
                            }
                        }
                    }
                }
                if (mob.getTarget() instanceof AbstractNamelessOne namelessone) {
                    for (VanguardChampion vanguardchampion : mob.level().getEntitiesOfClass(
                            VanguardChampion.class,
                            mob.getBoundingBox().inflate(followRange, 8.0D, followRange))) {
                        if (vanguardchampion.getTrueOwner() == namelessone) {
                            mob.setTarget(vanguardchampion);
                            break;
                        }
                    }
                }
                if (mob.getTarget() instanceof RosalyneServant rosalyneServant) {
                    if (rosalyneServant.isPowered()) {
                        for (RoseSpiritServant roseSpiritServant : mob.level().getEntitiesOfClass(
                                RoseSpiritServant.class,
                                mob.getBoundingBox().inflate(followRange, 12.0D, followRange))) {
                            if (roseSpiritServant.getTrueOwner() == rosalyneServant) {
                                mob.setTarget(roseSpiritServant);
                                break;
                            }
                        }
                    }
                }
            }
        }

    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity victim = event.getEntity();
        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof FrozenZombie) {
            if (!victim.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, false));
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        if ((ModDamageSource.isDeathFire(event.getEntity().getLastDamageSource()))
                && event.getAmount() > 0.0F) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        if (JellyRibbonHelper.isSlimeServantOfRibbonWearer(entity) || JellyRibbonItem.hasJellyRibbon(entity)) {
            event.setDistance(0.0F);
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getSource().is(DamageTypes.FLY_INTO_WALL)
                && JellyRibbonItem.hasJellyRibbon(event.getEntity())) {
            event.setAmount(event.getAmount() * (1.0F - JellyRibbonHelper.DAMAGE_RESISTANCE));
        }
    }

    @SubscribeEvent
    public static void onLivingEntityTickWithSunGrace(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (!entity.level().isClientSide()) {
            boolean hasSunGrace = entity.getMainHandItem().is(ModItems.SUN_GRACE.get()) ||
                    entity.getOffhandItem().is(ModItems.SUN_GRACE.get());
            if (hasSunGrace && entity.tickCount % 100 == 0) {
                entity.addEffect(new MobEffectInstance(
                        GoetyEffects.RADIANCE.get(),
                        200,
                        0,
                        false,
                        false,
                        true));
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer
                && SEHelper.hasResearch(serverPlayer, com.k1sak1.goetyawaken.common.research.ResearchList.ROYAL)) {
            ModCriteriaTriggers.ROYAL_RESEARCH_COMPLETED.trigger(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onWitherNecromancerDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof WitherNecromancer witherNecromancer) {
            Level level = witherNecromancer.level();
            GAWorldData worldData = GAWorldData.get(level, Level.NETHER);
            if (worldData != null) {
                boolean prev = worldData.isWitherNecromancerDefeatedOnce();
                if (!prev) {
                    worldData.setWitherNecromancerDefeatedOnce(true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onFluidWalkTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }

        LivingEntity player = event.player;

        if (RippleWalkItem.hasRippleWalkItem(player) && RippleWalkItem.shouldEnableFluidWalking(player)) {
            BlockPos blockUnderPlayer = new BlockPos((int) Math.floor(player.getX()),
                    (int) Math.floor(player.getY() - 0.2), (int) Math.floor(player.getZ()));
            FluidState fluidState = player.level().getFluidState(blockUnderPlayer);
            if (!player.level().getBlockState(blockUnderPlayer).isCollisionShapeFullBlock(player.level(),
                    blockUnderPlayer)) {
                if (!fluidState.isEmpty() && fluidState.isSource()) {
                    if (RippleWalkItem.canWalkOnFluid(player, fluidState)) {
                        player.setOnGround(true);
                        player.fallDistance = 0.0F;
                        if (player.getDeltaMovement().y() < 0) {
                            player.setDeltaMovement(
                                    player.getDeltaMovement().x(),
                                    0,
                                    player.getDeltaMovement().z());
                            if (fluidState.is(net.minecraft.tags.FluidTags.LAVA) && !player.fireImmune()
                                    && !net.minecraft.world.item.enchantment.EnchantmentHelper.hasFrostWalker(player)) {
                                player.hurt(player.damageSources().hotFloor(), 1);
                            }
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onMiscDeathDrops(LivingDeathEvent event) {
        if (event.getEntity() instanceof EnderKeeper enderKeeper) {
            if (event.getSource().getEntity() != null
                    && event.getSource().getEntity() instanceof Player) {
                if (enderKeeper.getRandom().nextFloat() < 0.075F) {
                    ItemStack eyeOfOverwatchStack = new ItemStack(ModItems.EYE_OF_OVERWATCH.get());
                    ItemEntity itemEntity = enderKeeper.spawnAtLocation(eyeOfOverwatchStack);
                    if (itemEntity != null) {
                        itemEntity.setExtendedLifetime();
                    }
                }
            }
        }
        AbstractNamelessOne namelessOne = getNamelessOneFromKiller(event);
        if (namelessOne != null) {
            if (!namelessOne.level().isClientSide) {
                float healAmount = (float) (namelessOne.getMaxHealth() * 0.002);
                namelessOne.heal(healAmount);
            }
        }
    }

    private static AbstractNamelessOne getNamelessOneFromKiller(LivingDeathEvent event) {
        Entity killer = event.getSource().getEntity();
        if (killer instanceof AbstractNamelessOne namelessOne) {
            return namelessOne;
        }
        if (killer instanceof IOwned owned) {
            LivingEntity trueOwner = owned.getTrueOwner();
            if (trueOwner instanceof AbstractNamelessOne namelessOne) {
                return namelessOne;
            }
            LivingEntity masterOwner = owned.getMasterOwner();
            if (masterOwner instanceof AbstractNamelessOne namelessOne) {
                return namelessOne;
            }
        }
        return null;
    }

    @SubscribeEvent
    public static void onBurningShieldOwnerHurt(LivingHurtEvent event) {
        BurningShield.handleOwnerHurt(event);
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }

        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity)) {
            return;
        }

        LivingEntity livingEntity = (LivingEntity) entity;
        CompoundTag persistentData = livingEntity.getPersistentData();
        if (persistentData.getBoolean(ENHANCED_NBT_KEY)) {
            return;
        }

        boolean enhanced = false;

        if (Config.enableBlastlingEnhancement) {
            if (isBlastlingType(livingEntity)) {
                applyBlastlingEnhancement(livingEntity);
                enhanced = true;
            }
        }
        if (Config.enableSnarelingEnhancement) {
            if (isSnarelingType(livingEntity)) {
                applySnarelingEnhancement(livingEntity);
                enhanced = true;
            }
        }
        if (Config.enableWatchlingEnhancement) {
            if (isWatchlingType(livingEntity)) {
                applyWatchlingEnhancement(livingEntity);
                enhanced = true;
            }
        }
        if (Config.enableSquallGolemEnhancement) {
            if (isSquallGolemType(livingEntity)) {
                applySquallGolemEnhancement(livingEntity);
                enhanced = true;
            }
        }
        if (Config.enableLeapleafEnhancement) {
            if (isLeapleafType(livingEntity)) {
                applyLeapleafEnhancement(livingEntity);
                enhanced = true;
            }
        }
        if (Config.enableWildfireEnhancement) {
            if (isWildfireType(livingEntity)) {
                applyWildfireEnhancement(livingEntity);
                enhanced = true;
            }
        }
        if (Config.enablePikerEnhancement) {
            if (isPikerType(livingEntity)) {
                applyPikerEnhancement(livingEntity);
                enhanced = true;
            }
        }
        if (Config.enableBroodMotherEnhancement) {
            if (isBroodMotherType(livingEntity)) {
                applyBroodMotherEnhancement(livingEntity);
                enhanced = true;
            }
        }

        if (enhanced) {
            persistentData.putBoolean(ENHANCED_NBT_KEY, true);
        }
    }

    private static boolean isBlastlingType(LivingEntity entity) {
        return entity instanceof AbstractBlastling;
    }

    private static boolean isSnarelingType(LivingEntity entity) {
        return entity instanceof AbstractSnareling;
    }

    private static boolean isWatchlingType(LivingEntity entity) {
        return entity instanceof AbstractWatchling;
    }

    private static boolean isSquallGolemType(LivingEntity entity) {
        return entity instanceof SquallGolem;
    }

    private static boolean isLeapleafType(LivingEntity entity) {
        return entity instanceof Leapleaf;
    }

    private static boolean isWildfireType(LivingEntity entity) {
        return entity instanceof Wildfire;
    }

    private static boolean isPikerType(LivingEntity entity) {
        return entity instanceof Piker || entity instanceof PikerServant;
    }

    private static boolean isBroodMotherType(LivingEntity entity) {
        return entity instanceof BroodMother || entity instanceof BroodMotherServant;
    }

    private static void applyBlastlingEnhancement(LivingEntity entity) {
        AttributeInstance attackDamage = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage != null && attackDamage.getModifier(BLASTLING_DAMAGE_MODIFIER_UUID) == null) {
            AttributeModifier damageModifier = new AttributeModifier(
                    BLASTLING_DAMAGE_MODIFIER_UUID,
                    "Blastling Enhancement Damage Bonus",
                    3.5D,
                    AttributeModifier.Operation.ADDITION);
            attackDamage.addPermanentModifier(damageModifier);
        }

        AttributeInstance maxHealth = entity.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && maxHealth.getModifier(BLASTLING_HEALTH_MODIFIER_UUID) == null) {
            AttributeModifier healthModifier = new AttributeModifier(
                    BLASTLING_HEALTH_MODIFIER_UUID,
                    "Blastling Enhancement Health Bonus",
                    8.0D,
                    AttributeModifier.Operation.ADDITION);
            maxHealth.addPermanentModifier(healthModifier);
            entity.setHealth(Math.min(entity.getMaxHealth(), entity.getHealth() + 8.0F));
        }
    }

    private static void applySnarelingEnhancement(LivingEntity entity) {
        AttributeInstance attackDamage = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage != null && attackDamage.getModifier(SNARELING_DAMAGE_MODIFIER_UUID) == null) {
            AttributeModifier damageModifier = new AttributeModifier(
                    SNARELING_DAMAGE_MODIFIER_UUID,
                    "Snareling Enhancement Damage Bonus",
                    6.0D,
                    AttributeModifier.Operation.ADDITION);
            attackDamage.addPermanentModifier(damageModifier);
        }

        AttributeInstance maxHealth = entity.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && maxHealth.getModifier(SNARELING_HEALTH_MODIFIER_UUID) == null) {
            AttributeModifier healthModifier = new AttributeModifier(
                    SNARELING_HEALTH_MODIFIER_UUID,
                    "Snareling Enhancement Health Bonus",
                    14.0D,
                    AttributeModifier.Operation.ADDITION);
            maxHealth.addPermanentModifier(healthModifier);
            entity.setHealth(Math.min(entity.getMaxHealth(), entity.getHealth() + 14.0F));
        }
    }

    private static void applyWatchlingEnhancement(LivingEntity entity) {
        AttributeInstance attackDamage = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage != null && attackDamage.getModifier(WATCHLING_DAMAGE_MODIFIER_UUID) == null) {
            AttributeModifier damageModifier = new AttributeModifier(
                    WATCHLING_DAMAGE_MODIFIER_UUID,
                    "Watchling Enhancement Damage Bonus",
                    2.0D,
                    AttributeModifier.Operation.ADDITION);
            attackDamage.addPermanentModifier(damageModifier);
        }
        AttributeInstance maxHealth = entity.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && maxHealth.getModifier(WATCHLING_HEALTH_MODIFIER_UUID) == null) {
            AttributeModifier healthModifier = new AttributeModifier(
                    WATCHLING_HEALTH_MODIFIER_UUID,
                    "Watchling Enhancement Health Bonus",
                    8.0D,
                    AttributeModifier.Operation.ADDITION);
            maxHealth.addPermanentModifier(healthModifier);
            entity.setHealth(Math.min(entity.getMaxHealth(), entity.getHealth() + 8.0F));
        }
    }

    private static void applySquallGolemEnhancement(LivingEntity entity) {
        AttributeInstance armor = entity.getAttribute(Attributes.ARMOR);
        if (armor != null && armor.getModifier(SQUALLGOLEM_ARMOR_MODIFIER_UUID) == null) {
            AttributeModifier armorModifier = new AttributeModifier(
                    SQUALLGOLEM_ARMOR_MODIFIER_UUID,
                    "Squall Golem Enhancement Armor Bonus",
                    6.0D,
                    AttributeModifier.Operation.ADDITION);
            armor.addPermanentModifier(armorModifier);
        }

        AttributeInstance maxHealth = entity.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && maxHealth.getModifier(SQUALLGOLEM_HEALTH_MODIFIER_UUID) == null) {
            AttributeModifier healthModifier = new AttributeModifier(
                    SQUALLGOLEM_HEALTH_MODIFIER_UUID,
                    "Squall Golem Enhancement Health Bonus",
                    52.0D,
                    AttributeModifier.Operation.ADDITION);
            maxHealth.addPermanentModifier(healthModifier);
            entity.setHealth(Math.min(entity.getMaxHealth(), entity.getHealth() + 52.0F));
        }
    }

    private static void applyLeapleafEnhancement(LivingEntity entity) {
        AttributeInstance attackDamage = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage != null && attackDamage.getModifier(LEAPLEAF_DAMAGE_MODIFIER_UUID) == null) {
            AttributeModifier damageModifier = new AttributeModifier(
                    LEAPLEAF_DAMAGE_MODIFIER_UUID,
                    "Leapleaf Enhancement Damage Bonus",
                    2.0D,
                    AttributeModifier.Operation.ADDITION);
            attackDamage.addPermanentModifier(damageModifier);
        }
        AttributeInstance maxHealth = entity.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && maxHealth.getModifier(LEAPLEAF_HEALTH_MODIFIER_UUID) == null) {
            AttributeModifier healthModifier = new AttributeModifier(
                    LEAPLEAF_HEALTH_MODIFIER_UUID,
                    "Leapleaf Enhancement Health Bonus",
                    30.0D,
                    AttributeModifier.Operation.ADDITION);
            maxHealth.addPermanentModifier(healthModifier);
            entity.setHealth(Math.min(entity.getMaxHealth(), entity.getHealth() + 30.0F));
        }
    }

    private static void applyWildfireEnhancement(LivingEntity entity) {
        AttributeInstance armor = entity.getAttribute(Attributes.ARMOR);
        if (armor != null && armor.getModifier(WILDFIRE_ARMOR_MODIFIER_UUID) == null) {
            AttributeModifier armorModifier = new AttributeModifier(
                    WILDFIRE_ARMOR_MODIFIER_UUID,
                    "Wildfire Enhancement Armor Bonus",
                    10.0D,
                    AttributeModifier.Operation.ADDITION);
            armor.addPermanentModifier(armorModifier);
        }
        AttributeInstance maxHealth = entity.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && maxHealth.getModifier(WILDFIRE_HEALTH_MODIFIER_UUID) == null) {
            AttributeModifier healthModifier = new AttributeModifier(
                    WILDFIRE_HEALTH_MODIFIER_UUID,
                    "Wildfire Enhancement Health Bonus",
                    25.0D,
                    AttributeModifier.Operation.ADDITION);
            maxHealth.addPermanentModifier(healthModifier);
            entity.setHealth(Math.min(entity.getMaxHealth(), entity.getHealth() + 25.0F));
        }
    }

    private static void applyPikerEnhancement(LivingEntity entity) {
        AttributeInstance armor = entity.getAttribute(Attributes.ARMOR);
        if (armor != null && armor.getModifier(PIKER_ARMOR_MODIFIER_UUID) == null) {
            AttributeModifier armorModifier = new AttributeModifier(
                    PIKER_ARMOR_MODIFIER_UUID,
                    "Piker Enhancement Armor Bonus",
                    6.0D,
                    AttributeModifier.Operation.ADDITION);
            armor.addPermanentModifier(armorModifier);
        }
    }

    private static void applyBroodMotherEnhancement(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, MobEffectInstance.INFINITE_DURATION, 0, false,
                false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0,
                false, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, MobEffectInstance.INFINITE_DURATION, 0, false,
                false, false));
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof BlockHitResult blockHit)) {
            return;
        }
        if (SpellBounceHelper.tryBounce(event.getProjectile(), blockHit)) {
            event.setCanceled(true);
        }
    }
}
