package com.k1sak1.goetyawaken.common.entities;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.entity.BoulderClusterFactory;
import com.k1sak1.goetyawaken.client.entity.RockClusterFactory;
import com.k1sak1.goetyawaken.common.entities.ally.PaleGolemServant;
import com.k1sak1.goetyawaken.common.entities.ally.SnowGolemServant;
import com.k1sak1.goetyawaken.common.entities.ally.SilverfishServant;
import com.k1sak1.goetyawaken.common.entities.ally.CreeperServant;
import com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.JITBZombieServant;
import com.k1sak1.goetyawaken.common.entities.ally.GiantServant;
import com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.PoisonousPotatoZombieServant;
import com.k1sak1.goetyawaken.common.entities.ally.PoisonousPotatoSkeletonServant;
import com.k1sak1.goetyawaken.common.entities.ally.PoisonousPotatoCreeperServant;
import com.k1sak1.goetyawaken.common.entities.ally.ToxifinServant;
import com.k1sak1.goetyawaken.common.entities.ally.PlaguewhaleSlabServant;
import com.k1sak1.goetyawaken.common.entities.ally.EndermanServant;
import com.k1sak1.goetyawaken.common.entities.ally.ShulkerServant;
import com.k1sak1.goetyawaken.common.entities.ally.EndermiteServant;
import com.k1sak1.goetyawaken.common.entities.ally.WitherServant;
import com.k1sak1.goetyawaken.common.entities.ally.WardenServant;
import com.k1sak1.goetyawaken.common.entities.ally.WightServant;
import com.k1sak1.goetyawaken.common.entities.ally.illager.VizierCloneServant;
import com.k1sak1.goetyawaken.common.entities.ally.illager.VizierServant;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.skeleton.SkeletonVanguard;
import com.k1sak1.goetyawaken.common.entities.ally.undead.skeleton.ParchedServant;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.skeleton.Parched;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.skeleton.SunkenSkeleton;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.zombie.ZombieDarkguard;
import com.k1sak1.goetyawaken.common.entities.ally.illager.RoyalguardServant;
import com.k1sak1.goetyawaken.common.entities.ally.illager.SoulBoundRoyalguardServant;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.SoulBoundRoyalguard;
import com.k1sak1.goetyawaken.common.entities.ally.IceCreeperServant;
import com.k1sak1.goetyawaken.common.entities.hostile.IceCreeper;
import com.k1sak1.goetyawaken.common.entities.ally.golem.MushroomMonstrosity;
import com.k1sak1.goetyawaken.common.entities.ally.CaerbannogRabbitServant;
import com.k1sak1.goetyawaken.common.entities.projectiles.ModShulkerBullet;
import com.k1sak1.goetyawaken.common.entities.projectiles.IceBall;
import com.k1sak1.goetyawaken.common.entities.projectiles.SnowGolemSnowball;
import com.k1sak1.goetyawaken.common.entities.projectiles.MelonSeed;
import com.k1sak1.goetyawaken.common.entities.projectiles.ModWitherSkullNoBlockBreak;
import com.k1sak1.goetyawaken.common.entities.projectiles.GiantGhastFireball;
import com.k1sak1.goetyawaken.common.entities.projectiles.GiantHellBlast;
import com.k1sak1.goetyawaken.common.entities.projectiles.EchoingStrikeEntity;
import com.k1sak1.goetyawaken.common.entities.projectiles.FrostScytheSlash;
import com.k1sak1.goetyawaken.common.entities.projectiles.SilverfishEggEntity;
import com.k1sak1.goetyawaken.common.entities.projectiles.EndermiteEggEntity;
import com.k1sak1.goetyawaken.common.entities.projectiles.GhostFireBolt;
import com.k1sak1.goetyawaken.common.entities.projectiles.CursechanterPage;
import com.k1sak1.goetyawaken.common.entities.projectiles.MushroomMissile;
import com.k1sak1.goetyawaken.common.entities.projectiles.MushroomScatterBomb;
import com.k1sak1.goetyawaken.common.entities.projectiles.NewScatterBomb;
import com.k1sak1.goetyawaken.common.entities.projectiles.BlockClusterEntity;
import com.k1sak1.goetyawaken.common.entities.projectiles.RockClusterEntity;
import com.k1sak1.goetyawaken.common.entities.projectiles.ExplosiveArrow;
import com.k1sak1.goetyawaken.common.entities.projectiles.FangTrapArrow;
import com.k1sak1.goetyawaken.common.entities.projectiles.DeathFire;
import com.k1sak1.goetyawaken.common.entities.projectiles.CorruptedSoulBolt;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.necromancer.WraithNecromancer;
import com.k1sak1.goetyawaken.common.entities.ally.undead.necromancer.WraithNecromancerServant;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.necromancer.NamelessOne;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.necromancer.ParchedNecromancer;
import com.k1sak1.goetyawaken.common.entities.hostile.HostileDrownedNecromancer;
import com.k1sak1.goetyawaken.common.entities.ally.undead.SkullLordServant;
import com.k1sak1.goetyawaken.common.entities.ally.undead.BoneLordServant;
import com.k1sak1.goetyawaken.common.entities.ally.undead.BoundCursechanter;
import com.k1sak1.goetyawaken.common.entities.ally.undead.BoundEnvioker;
import com.k1sak1.goetyawaken.common.entities.ally.undead.BoundFangMaster;
import com.k1sak1.goetyawaken.common.entities.ally.undead.BoundMinister;
import com.k1sak1.goetyawaken.common.entities.ally.undead.BoundPreacher;
import com.k1sak1.goetyawaken.common.entities.ally.undead.BoundSorcerer;
import com.k1sak1.goetyawaken.common.entities.ally.undead.tower_wraith.AbstractTowerWraith;
import com.k1sak1.goetyawaken.common.entities.hostile.HostileTowerWraith;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.TowerWitch;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.HostileRampartCaptain.HostileRampartCaptain;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.FangMaster;
import com.k1sak1.goetyawaken.common.entities.util.FangTrap;
import com.k1sak1.goetyawaken.common.entities.util.FangSerpent;
import com.k1sak1.goetyawaken.common.entities.util.FangVortex;
import com.k1sak1.goetyawaken.common.entities.util.ShadowFang;
import com.k1sak1.goetyawaken.common.entities.util.RitualCircle;
import com.k1sak1.goetyawaken.common.entities.util.AuraCircle;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.RubySorcerer;
import com.k1sak1.goetyawaken.common.entities.ally.illager.TowerWitchServant;
import com.k1sak1.goetyawaken.common.entities.ally.illager.FangMasterServant;
import com.k1sak1.goetyawaken.common.entities.hostile.HostileTwilightGoat;
import com.k1sak1.goetyawaken.common.entities.ally.ObsidianMonolithServant;
import com.k1sak1.goetyawaken.common.entities.util.OminousPainting;
import com.k1sak1.goetyawaken.common.entities.util.EmergingUndead;
import com.k1sak1.goetyawaken.common.entities.hostile.MushroomMonstrosityHostile;
import com.k1sak1.goetyawaken.common.entities.hostile.HostileWildfire;
import com.k1sak1.goetyawaken.common.entities.hostile.HostileGnasher;
import com.k1sak1.goetyawaken.common.entities.hostile.HostileTropicalSlime;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.zombie.BoulderingZombie;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.zombie.JungleZombie;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.zombie.FrozenZombie;
import com.k1sak1.goetyawaken.common.entities.hostile.MiniGhastHostile;
import com.k1sak1.goetyawaken.common.entities.hostile.HostileSnapper;
import com.k1sak1.goetyawaken.common.entities.ally.SpiderCreeder;
import com.k1sak1.goetyawaken.common.entities.ally.StatueCreeper;
import com.k1sak1.goetyawaken.common.entities.hostile.HostileStatueCreeper;
import com.k1sak1.goetyawaken.common.entities.ally.CorruptedSlime;
import com.k1sak1.goetyawaken.common.entities.projectiles.PureLightEntity;
import com.k1sak1.goetyawaken.common.entities.projectiles.ModSwordProjectile;
import com.k1sak1.goetyawaken.common.entities.projectiles.FlyingAxeEntity;
import com.k1sak1.goetyawaken.common.entities.projectiles.NamelessBolt;
import com.k1sak1.goetyawaken.common.entities.ally.illager.RampartCaptain;
import com.k1sak1.goetyawaken.common.entities.ally.BurningShield;
import com.k1sak1.goetyawaken.common.entities.ally.illager.TowerGuardServant;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.HostileTowerGuard;
import com.k1sak1.goetyawaken.common.entities.neutral.BlastingWraith;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntityType {
        public static final DeferredRegister<EntityType<?>> ENTITY_TYPE = DeferredRegister
                        .create(ForgeRegistries.ENTITY_TYPES, GoetyAwaken.MODID);

        public static final RegistryObject<EntityType<ZombieDarkguard>> ZOMBIE_DARKGUARD = ENTITY_TYPE.register(
                        "zombie_darkguard",
                        () -> EntityType.Builder.of(ZombieDarkguard::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.95F)
                                        .clientTrackingRange(8)
                                        .build("zombie_darkguard"));

        public static final RegistryObject<EntityType<SkeletonVanguard>> SKELETON_VANGUARD = ENTITY_TYPE.register(
                        "skeleton_vanguard",
                        () -> EntityType.Builder.of(SkeletonVanguard::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.99F)
                                        .clientTrackingRange(8)
                                        .build("skeleton_vanguard"));

        public static final RegistryObject<EntityType<Parched>> PARCHED = ENTITY_TYPE.register(
                        "parched",
                        () -> EntityType.Builder.of(Parched::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.99F)
                                        .clientTrackingRange(8)
                                        .build("parched"));

        public static final RegistryObject<EntityType<SunkenSkeleton>> SUNKEN_SKELETON = ENTITY_TYPE.register(
                        "sunken_skeleton",
                        () -> EntityType.Builder.of(SunkenSkeleton::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.99F)
                                        .clientTrackingRange(8)
                                        .build("sunken_skeleton"));

        public static final RegistryObject<EntityType<ParchedServant>> PARCHED_SERVANT = ENTITY_TYPE.register(
                        "parched_servant",
                        () -> EntityType.Builder.of(ParchedServant::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.99F)
                                        .clientTrackingRange(8)
                                        .build("parched_servant"));

        public static final RegistryObject<EntityType<PaleGolemServant>> PALE_GOLEM_SERVANT = ENTITY_TYPE.register(
                        "pale_golem_servant",
                        () -> EntityType.Builder.of(PaleGolemServant::new, MobCategory.MONSTER)
                                        .sized(1.4F, 2.7F)
                                        .clientTrackingRange(10)
                                        .build("pale_golem_servant"));

        public static final RegistryObject<EntityType<SilverfishServant>> SILVERFISH_SERVANT = ENTITY_TYPE.register(
                        "silverfish_servant",
                        () -> EntityType.Builder.of(SilverfishServant::new, MobCategory.MONSTER)
                                        .sized(0.4F, 0.3F)
                                        .clientTrackingRange(8)
                                        .build("silverfish_servant"));

        public static final RegistryObject<EntityType<CreeperServant>> CREEPER_SERVANT = ENTITY_TYPE.register(
                        "creeper_servant",
                        () -> EntityType.Builder.of(CreeperServant::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.7F)
                                        .clientTrackingRange(8)
                                        .build("creeper_servant"));

        public static final RegistryObject<EntityType<JITBZombieServant>> JITB_ZOMBIE_SERVANT = ENTITY_TYPE.register(
                        "jitb_zombie_servant",
                        () -> EntityType.Builder.of(JITBZombieServant::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.95F)
                                        .clientTrackingRange(8)
                                        .build("jitb_zombie_servant"));

        public static final RegistryObject<EntityType<GiantServant>> GIANT_SERVANT = ENTITY_TYPE.register(
                        "giant_servant",
                        () -> EntityType.Builder.of(GiantServant::new, MobCategory.MONSTER)
                                        .sized(3.6F, 12.0F)
                                        .clientTrackingRange(10)
                                        .build("giant_servant"));

        public static final RegistryObject<EntityType<PoisonousPotatoZombieServant>> POISONOUS_POTATO_ZOMBIE_SERVANT = ENTITY_TYPE
                        .register(
                                        "poisonous_potato_zombie_servant",
                                        () -> EntityType.Builder.of(
                                                        PoisonousPotatoZombieServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("poisonous_potato_zombie_servant"));

        public static final RegistryObject<EntityType<PoisonousPotatoSkeletonServant>> POISONOUS_POTATO_SKELETON_SERVANT = ENTITY_TYPE
                        .register(
                                        "poisonous_potato_skeleton_servant",
                                        () -> EntityType.Builder.of(
                                                        PoisonousPotatoSkeletonServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("poisonous_potato_skeleton_servant"));

        public static final RegistryObject<EntityType<PoisonousPotatoCreeperServant>> POISONOUS_POTATO_CREEPER_SERVANT = ENTITY_TYPE
                        .register(
                                        "poisonous_potato_creeper_servant",
                                        () -> EntityType.Builder.of(
                                                        PoisonousPotatoCreeperServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.7F)
                                                        .clientTrackingRange(8)
                                                        .build("poisonous_potato_creeper_servant"));

        public static final RegistryObject<EntityType<ToxifinServant>> TOXIFIN_SERVANT = ENTITY_TYPE.register(
                        "toxifin_servant",
                        () -> EntityType.Builder.of(ToxifinServant::new, MobCategory.MONSTER)
                                        .sized(0.85F, 0.425F)
                                        .clientTrackingRange(8)
                                        .build("toxifin_servant"));

        public static final RegistryObject<EntityType<PlaguewhaleSlabServant>> PLAGUEWHALE_SLAB_SERVANT = ENTITY_TYPE
                        .register(
                                        "plaguewhale_slab_servant",
                                        () -> EntityType.Builder.of(PlaguewhaleSlabServant::new, MobCategory.MONSTER)
                                                        .sized(1.9975F, 0.99875F)
                                                        .clientTrackingRange(8)
                                                        .build("plaguewhale_slab_servant"));

        public static final RegistryObject<EntityType<EndermanServant>> ENDERMAN_SERVANT = ENTITY_TYPE.register(
                        "enderman_servant",
                        () -> EntityType.Builder.of(EndermanServant::new, MobCategory.MONSTER)
                                        .sized(0.6F, 2.9F)
                                        .clientTrackingRange(8)
                                        .build("enderman_servant"));

        public static final RegistryObject<EntityType<ShulkerServant>> SHULKER_SERVANT = ENTITY_TYPE.register(
                        "shulker_servant",
                        () -> EntityType.Builder.of(ShulkerServant::new, MobCategory.MONSTER)
                                        .sized(1.0F, 1.0F)
                                        .clientTrackingRange(8)
                                        .build("shulker_servant"));

        public static final RegistryObject<EntityType<EndermiteServant>> ENDERMITE_SERVANT = ENTITY_TYPE.register(
                        "endermite_servant",
                        () -> EntityType.Builder.of(EndermiteServant::new, MobCategory.MONSTER)
                                        .sized(0.4F, 0.3F)
                                        .clientTrackingRange(8)
                                        .build("endermite_servant"));

        public static final RegistryObject<EntityType<WitherServant>> WITHER_SERVANT = ENTITY_TYPE.register(
                        "wither_servant",
                        () -> EntityType.Builder.of(WitherServant::new, MobCategory.MONSTER)
                                        .sized(1.5F, 3.5F)
                                        .clientTrackingRange(10)
                                        .fireImmune()
                                        .build("wither_servant"));

        public static final RegistryObject<EntityType<WardenServant>> WARDEN_SERVANT = ENTITY_TYPE.register(
                        "warden_servant",
                        () -> EntityType.Builder.of(WardenServant::new, MobCategory.MONSTER)
                                        .sized(0.9F, 2.9F)
                                        .clientTrackingRange(10)
                                        .fireImmune()
                                        .build("warden_servant"));

        public static final RegistryObject<EntityType<WightServant>> WIGHT_SERVANT = ENTITY_TYPE.register(
                        "wight_servant",
                        () -> EntityType.Builder.of(WightServant::new, MobCategory.MONSTER)
                                        .sized(0.6F, 2.9F)
                                        .clientTrackingRange(16)
                                        .build("wight_servant"));

        public static final RegistryObject<EntityType<ModShulkerBullet>> MOD_SHULKER_BULLET = ENTITY_TYPE.register(
                        "mod_shulker_bullet",
                        () -> EntityType.Builder.<ModShulkerBullet>of(ModShulkerBullet::new, MobCategory.MISC)
                                        .sized(0.3125F, 0.3125F)
                                        .clientTrackingRange(8)
                                        .updateInterval(2)
                                        .build("mod_shulker_bullet"));

        public static final RegistryObject<EntityType<ModWitherSkullNoBlockBreak>> MOD_WITHER_SKULL_NO_BLOCK_BREAK = ENTITY_TYPE
                        .register(
                                        "mod_wither_skull_no_block_break",
                                        () -> EntityType.Builder
                                                        .<ModWitherSkullNoBlockBreak>of(ModWitherSkullNoBlockBreak::new,
                                                                        MobCategory.MISC)
                                                        .sized(0.3125F, 0.3125F)
                                                        .clientTrackingRange(4)
                                                        .updateInterval(10)
                                                        .build("mod_wither_skull_no_block_break"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.illager.TormentorServant>> TORMENTOR_SERVANT = ENTITY_TYPE
                        .register(
                                        "tormentor_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.illager.TormentorServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .fireImmune()
                                                        .clientTrackingRange(8)
                                                        .build("tormentor_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.ender.EndersentServant>> ENDERSENT_SERVANT = ENTITY_TYPE
                        .register(
                                        "endersent_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.ender.EndersentServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.8F, 5.6F)
                                                        .clientTrackingRange(8)
                                                        .build("endersent_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.illager.EnviokerServant>> ENVIOKER_SERVANT = ENTITY_TYPE
                        .register(
                                        "envioker_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.illager.EnviokerServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("envioker_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.illager.PreacherServant>> PREACHER_SERVANT = ENTITY_TYPE
                        .register(
                                        "preacher_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.illager.PreacherServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("preacher_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.illager.CursechanterServant>> CURSECHANTER_SERVANT = ENTITY_TYPE
                        .register(
                                        "cursechanter_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.illager.CursechanterServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("cursechanter_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.illager.CroneServant>> CRONE_SERVANT = ENTITY_TYPE
                        .register(
                                        "crone_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.illager.CroneServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("crone_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.illager.MinisterServant>> MINISTER_SERVANT = ENTITY_TYPE
                        .register(
                                        "minister_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.illager.MinisterServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("minister_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.illager.SorcererServant>> SORCERER_SERVANT = ENTITY_TYPE
                        .register(
                                        "sorcerer_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.illager.SorcererServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("sorcerer_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.illager.IllusionerServant>> ILLUSIONER_SERVANT = ENTITY_TYPE
                        .register(
                                        "illusioner_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.illager.IllusionerServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("illusioner_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.illager.ArchIllusionerServant>> ARCH_ILLUSIONER_SERVANT = ENTITY_TYPE
                        .register(
                                        "arch_illusioner_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.illager.ArchIllusionerServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("arch_illusioner_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.hostile.illager.ArchIllusioner>> ARCH_ILLUSIONER = ENTITY_TYPE
                        .register(
                                        "arch_illusioner",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.hostile.illager.ArchIllusioner::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("arch_illusioner"));

        public static final RegistryObject<EntityType<VizierCloneServant>> VIZIER_CLONE_SERVANT = ENTITY_TYPE
                        .register(
                                        "vizier_clone_servant",
                                        () -> EntityType.Builder.of(
                                                        VizierCloneServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("vizier_clone_servant"));

        public static final RegistryObject<EntityType<VizierServant>> VIZIER_SERVANT = ENTITY_TYPE
                        .register(
                                        "vizier_servant",
                                        () -> EntityType.Builder.of(
                                                        VizierServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("vizier_servant"));

        public static final RegistryObject<EntityType<RoyalguardServant>> ROYALGUARD_SERVANT = ENTITY_TYPE
                        .register(
                                        "royalguard_servant",
                                        () -> EntityType.Builder.of(
                                                        RoyalguardServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("royalguard_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.hostile.illager.HostileRoyalguard>> HOSTILE_ROYALGUARD = ENTITY_TYPE
                        .register(
                                        "hostile_royalguard",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.hostile.illager.HostileRoyalguard::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("hostile_royalguard"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieRoyalGuardServant>> ZOMBIE_ROYAL_GUARD_SERVANT = ENTITY_TYPE
                        .register(
                                        "zombie_royal_guard_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieRoyalGuardServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("zombie_royal_guard_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieMountaineerServant>> ZOMBIE_MOUNTAINEER_SERVANT = ENTITY_TYPE
                        .register(
                                        "zombie_mountaineer_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieMountaineerServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("zombie_mountaineer_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieNeoIllager>> ZOMBIE_NEO_ILLAGER_SERVANT = ENTITY_TYPE
                        .register(
                                        "zombie_neollager_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieNeoIllager::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("zombie_neollager_servant"));

        public static final RegistryObject<EntityType<EchoingStrikeEntity>> ECHOING_STRIKE = ENTITY_TYPE
                        .register(
                                        "echoing_strike",
                                        () -> EntityType.Builder
                                                        .<EchoingStrikeEntity>of(EchoingStrikeEntity::new,
                                                                        MobCategory.MISC)
                                                        .sized(0.5F, 0.5F)
                                                        .clientTrackingRange(10)
                                                        .updateInterval(1)
                                                        .build("echoing_strike"));

        public static final RegistryObject<EntityType<IceCreeperServant>> ICE_CREEPER_SERVANT = ENTITY_TYPE
                        .register(
                                        "ice_creeper_servant",
                                        () -> EntityType.Builder.of(
                                                        IceCreeperServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.7F)
                                                        .clientTrackingRange(8)
                                                        .build("ice_creeper_servant"));

        public static final RegistryObject<EntityType<IceCreeper>> ICE_CREEPER = ENTITY_TYPE
                        .register(
                                        "ice_creeper",
                                        () -> EntityType.Builder.of(
                                                        IceCreeper::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.7F)
                                                        .clientTrackingRange(8)
                                                        .build("ice_creeper"));

        public static final RegistryObject<EntityType<SilverfishEggEntity>> SILVERFISH_EGG = ENTITY_TYPE
                        .register(
                                        "silverfish_egg",
                                        () -> EntityType.Builder.<SilverfishEggEntity>of(
                                                        (entityType, level) -> new SilverfishEggEntity(entityType,
                                                                        level),
                                                        MobCategory.MISC)
                                                        .sized(0.25F, 0.25F)
                                                        .clientTrackingRange(4)
                                                        .updateInterval(10)
                                                        .build("silverfish_egg"));

        public static final RegistryObject<EntityType<EndermiteEggEntity>> ENDERMITE_EGG = ENTITY_TYPE
                        .register(
                                        "endermite_egg",
                                        () -> EntityType.Builder.<EndermiteEggEntity>of(
                                                        (entityType, level) -> new EndermiteEggEntity(entityType,
                                                                        level),
                                                        MobCategory.MISC)
                                                        .sized(0.25F, 0.25F)
                                                        .clientTrackingRange(4)
                                                        .updateInterval(10)
                                                        .build("endermite_egg"));

        public static final RegistryObject<EntityType<CursechanterPage>> CURSECHANTER_PAGE = ENTITY_TYPE.register(
                        "cursechanter_page",
                        () -> EntityType.Builder.<CursechanterPage>of(CursechanterPage::new, MobCategory.MISC)
                                        .sized(0.25F, 0.25F)
                                        .clientTrackingRange(4)
                                        .updateInterval(1)
                                        .build("cursechanter_page"));

        public static final RegistryObject<EntityType<GhostFireBolt>> GHOST_FIRE_BOLT = ENTITY_TYPE.register(
                        "ghost_fire_bolt",
                        () -> EntityType.Builder.<GhostFireBolt>of(GhostFireBolt::new, MobCategory.MISC)
                                        .sized(0.3125F, 0.3125F)
                                        .clientTrackingRange(4)
                                        .updateInterval(1)
                                        .build("ghost_fire_bolt"));

        public static final RegistryObject<EntityType<WraithNecromancer>> WRAITH_NECROMANCER = ENTITY_TYPE.register(
                        "wraith_necromancer",
                        () -> EntityType.Builder.of(WraithNecromancer::new, MobCategory.MONSTER)
                                        .sized(1.2F, 3.0F)
                                        .clientTrackingRange(8)
                                        .build("wraith_necromancer"));

        public static final RegistryObject<EntityType<ParchedNecromancer>> PARCHED_NECROMANCER = ENTITY_TYPE.register(
                        "parched_necromancer",
                        () -> EntityType.Builder.of(ParchedNecromancer::new, MobCategory.MONSTER)
                                        .sized(0.75F, 2.8875F)
                                        .clientTrackingRange(8)
                                        .build("parched_necromancer"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.undead.necromancer.ParchedNecromancerServant>> PARCHED_NECROMANCER_SERVANT = ENTITY_TYPE
                        .register(
                                        "parched_necromancer_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.undead.necromancer.ParchedNecromancerServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.75F, 2.8875F)
                                                        .clientTrackingRange(8)
                                                        .build("parched_necromancer_servant"));

        public static final RegistryObject<EntityType<WraithNecromancerServant>> WRAITH_NECROMANCER_SERVANT = ENTITY_TYPE
                        .register(
                                        "wraith_necromancer_servant",
                                        () -> EntityType.Builder.of(WraithNecromancerServant::new, MobCategory.MONSTER)
                                                        .sized(1.2F, 3.0F)
                                                        .clientTrackingRange(8)
                                                        .build("wraith_necromancer_servant"));

        public static final RegistryObject<EntityType<MushroomMonstrosity>> MUSHROOM_MONSTROSITY = ENTITY_TYPE.register(
                        "mushroom_monstrosity",
                        () -> EntityType.Builder.of(MushroomMonstrosity::new, MobCategory.MONSTER)
                                        .sized(4.0F, 5.4F)
                                        .fireImmune()
                                        .clientTrackingRange(10)
                                        .build("mushroom_monstrosity"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.AngryMooshroom>> ANGRY_MOOSHROOM = ENTITY_TYPE
                        .register(
                                        "angry_mooshroom",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.AngryMooshroom::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.9F, 1.4F)
                                                        .clientTrackingRange(10)
                                                        .build("angry_mooshroom"));

        public static final RegistryObject<EntityType<MushroomMissile>> MUSHROOM_MISSILE = ENTITY_TYPE.register(
                        "mushroom_missile",
                        () -> EntityType.Builder.<MushroomMissile>of(MushroomMissile::new, MobCategory.MISC)
                                        .sized(1.0F, 1.0F)
                                        .clientTrackingRange(4)
                                        .updateInterval(1)
                                        .build("mushroom_missile"));

        public static final RegistryObject<EntityType<BlockClusterEntity>> BOULDER_CLUSTER = ENTITY_TYPE.register(
                        "boulder_cluster",
                        () -> EntityType.Builder.<BlockClusterEntity>of(BlockClusterEntity::new, MobCategory.MISC)
                                        .sized(2.0F, 2.0F)
                                        .clientTrackingRange(8)
                                        .updateInterval(1)
                                        .setCustomClientFactory(BoulderClusterFactory::make)
                                        .build("boulder_cluster"));

        public static final RegistryObject<EntityType<RockClusterEntity>> ROCK_CLUSTER = ENTITY_TYPE.register(
                        "rock_cluster",
                        () -> EntityType.Builder.<RockClusterEntity>of(RockClusterEntity::new, MobCategory.MISC)
                                        .sized(1.0F, 1.0F)
                                        .clientTrackingRange(10)
                                        .updateInterval(1)
                                        .setShouldReceiveVelocityUpdates(true)
                                        .setCustomClientFactory(RockClusterFactory::make)
                                        .build("rock_cluster"));

        public static final RegistryObject<EntityType<MushroomScatterBomb>> MUSHROOM_SCATTER_BOMB = ENTITY_TYPE
                        .register(
                                        "mushroom_scatter_bomb",
                                        () -> EntityType.Builder
                                                        .<MushroomScatterBomb>of(MushroomScatterBomb::new,
                                                                        MobCategory.MISC)
                                                        .sized(0.3125F, 0.3125F)
                                                        .clientTrackingRange(4)
                                                        .updateInterval(10)
                                                        .build("mushroom_scatter_bomb"));

        public static final RegistryObject<EntityType<NewScatterBomb>> NEW_SCATTER_BOMB = ENTITY_TYPE.register(
                        "new_scatter_bomb",
                        () -> EntityType.Builder.<NewScatterBomb>of(NewScatterBomb::new, MobCategory.MISC)
                                        .sized(0.5F, 0.5F)
                                        .clientTrackingRange(8)
                                        .updateInterval(1)
                                        .build("new_scatter_bomb"));

        public static final RegistryObject<EntityType<FrostScytheSlash>> FROST_SCYTHE_SLASH = ENTITY_TYPE
                        .register(
                                        "frost_scythe_slash",
                                        () -> EntityType.Builder
                                                        .<FrostScytheSlash>of(FrostScytheSlash::new,
                                                                        MobCategory.MISC)
                                                        .sized(0.5F, 0.5F)
                                                        .clientTrackingRange(4)
                                                        .updateInterval(10)
                                                        .build("frost_scythe_slash"));

        public static final RegistryObject<EntityType<CaerbannogRabbitServant>> CAERBANNOG_RABBIT_SERVANT = ENTITY_TYPE
                        .register(
                                        "caerbannog_rabbit_servant",
                                        () -> EntityType.Builder.of(CaerbannogRabbitServant::new, MobCategory.MONSTER)
                                                        .sized(0.4F, 0.5F)
                                                        .clientTrackingRange(8)
                                                        .build("caerbannog_rabbit_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.EnderKeeperServant>> ENDER_KEEPER_SERVANT = ENTITY_TYPE
                        .register(
                                        "ender_keeper_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.EnderKeeperServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(1.5F, 3.0F)
                                                        .clientTrackingRange(8)
                                                        .fireImmune()
                                                        .build("ender_keeper_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.illager.ApostleServant>> APOSTLE_SERVANT = ENTITY_TYPE
                        .register(
                                        "apostle_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.illager.ApostleServant::new,
                                                        MobCategory.MONSTER)
                                                        .fireImmune()
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("apostle_servant"));

        public static final RegistryObject<EntityType<ObsidianMonolithServant>> OBSIDIAN_MONOLITH_SERVANT = ENTITY_TYPE
                        .register(
                                        "obsidian_monolith_servant",
                                        () -> EntityType.Builder.of(
                                                        ObsidianMonolithServant::new,
                                                        MobCategory.MONSTER)
                                                        .fireImmune().sized(1.0F, 3.1F)
                                                        .clientTrackingRange(8)
                                                        .updateInterval(1)
                                                        .build("obsidian_monolith_servant"));

        public static final RegistryObject<EntityType<SpiderCreeder>> SPIDER_CREEDER = ENTITY_TYPE.register(
                        "spider_creeder_servant",
                        () -> EntityType.Builder.of(SpiderCreeder::new, MobCategory.MONSTER)
                                        .sized(0.8F, 1.7F)
                                        .clientTrackingRange(8)
                                        .fireImmune()
                                        .build("spider_creeder_servant"));

        public static final RegistryObject<EntityType<StatueCreeper>> STATUE_CREEPER = ENTITY_TYPE.register(
                        "statue_creeper",
                        () -> EntityType.Builder.of(StatueCreeper::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.7F)
                                        .clientTrackingRange(8)
                                        .fireImmune()
                                        .build("statue_creeper"));

        public static final RegistryObject<EntityType<HostileStatueCreeper>> HOSTILE_STATUE_CREEPER = ENTITY_TYPE
                        .register(
                                        "hostile_statue_creeper",
                                        () -> EntityType.Builder.of(
                                                        HostileStatueCreeper::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.7F)
                                                        .clientTrackingRange(8)
                                                        .fireImmune()
                                                        .build("hostile_statue_creeper"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.hostile.HostileSpiderCreeder>> HOSTILE_SPIDER_CREEDER = ENTITY_TYPE
                        .register(
                                        "hostile_spider_creeder",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.hostile.HostileSpiderCreeder::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.8F, 1.7F)
                                                        .clientTrackingRange(8)
                                                        .fireImmune()
                                                        .build("hostile_spider_creeder"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.hostile.illager.VindicatorChef>> VINDICATOR_CHEF = ENTITY_TYPE
                        .register(
                                        "vindicator_chef",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.hostile.illager.VindicatorChef::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("vindicator_chef"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.util.EyeOfOverwatchItemEntity>> EYE_OF_OVERWATCH_ENTITY = ENTITY_TYPE
                        .register(
                                        "eye_of_overwatch_entity",
                                        () -> EntityType.Builder.of(
                                                        (EntityType.EntityFactory<com.k1sak1.goetyawaken.common.entities.util.EyeOfOverwatchItemEntity>) com.k1sak1.goetyawaken.common.entities.util.EyeOfOverwatchItemEntity::new,
                                                        MobCategory.MISC)
                                                        .sized(0.25F, 0.25F)
                                                        .clientTrackingRange(8)
                                                        .updateInterval(1)
                                                        .build("eye_of_overwatch_entity"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.hostile.HostileAngryMooshroom>> HOSTILE_ANGRY_MOOSHROOM = ENTITY_TYPE
                        .register(
                                        "hostile_angry_mooshroom",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.hostile.HostileAngryMooshroom::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.9F, 1.4F)
                                                        .clientTrackingRange(10)
                                                        .build("hostile_angry_mooshroom"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.util.SummonApostleServant>> SUMMON_APOSTLE_SERVANT = ENTITY_TYPE
                        .register(
                                        "summon_apostle_servant",
                                        () -> EntityType.Builder.of(
                                                        (EntityType.EntityFactory<com.k1sak1.goetyawaken.common.entities.util.SummonApostleServant>) com.k1sak1.goetyawaken.common.entities.util.SummonApostleServant::new,
                                                        MobCategory.MISC)
                                                        .sized(2.0F, 0.5F)
                                                        .fireImmune()
                                                        .clientTrackingRange(10)
                                                        .updateInterval(Integer.MAX_VALUE)
                                                        .build("summon_apostle_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.util.SummonProphet>> SUMMON_PROPHET = ENTITY_TYPE
                        .register(
                                        "summon_prophet",
                                        () -> EntityType.Builder.of(
                                                        (EntityType.EntityFactory<com.k1sak1.goetyawaken.common.entities.util.SummonProphet>) com.k1sak1.goetyawaken.common.entities.util.SummonProphet::new,
                                                        MobCategory.MISC)
                                                        .sized(2.0F, 0.5F)
                                                        .fireImmune()
                                                        .clientTrackingRange(10)
                                                        .updateInterval(Integer.MAX_VALUE)
                                                        .build("summon_prophet"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.util.SummonProphetServant>> SUMMON_PROPHET_SERVANT = ENTITY_TYPE
                        .register(
                                        "summon_prophet_servant",
                                        () -> EntityType.Builder.of(
                                                        (EntityType.EntityFactory<com.k1sak1.goetyawaken.common.entities.util.SummonProphetServant>) com.k1sak1.goetyawaken.common.entities.util.SummonProphetServant::new,
                                                        MobCategory.MISC)
                                                        .sized(2.0F, 0.5F)
                                                        .fireImmune()
                                                        .clientTrackingRange(10)
                                                        .updateInterval(Integer.MAX_VALUE)
                                                        .build("summon_prophet_servant"));

        public static final RegistryObject<EntityType<OminousPainting>> OMINOUS_PAINTING = ENTITY_TYPE.register(
                        "ominous_painting",
                        () -> EntityType.Builder.<OminousPainting>of(
                                        (entityType, level) -> new OminousPainting(entityType, level),
                                        MobCategory.MISC)
                                        .sized(0.5F, 0.5F)
                                        .fireImmune()
                                        .clientTrackingRange(10)
                                        .updateInterval(Integer.MAX_VALUE)
                                        .build("ominous_painting"));

        public static final RegistryObject<EntityType<MushroomMonstrosityHostile>> HOSTILE_MUSHROOM_MONSTROSITY = ENTITY_TYPE
                        .register(
                                        "hostile_mushroom_monstrosity",
                                        () -> EntityType.Builder.of(
                                                        MushroomMonstrosityHostile::new,
                                                        MobCategory.MONSTER)
                                                        .sized(4.0F, 5.4F)
                                                        .fireImmune()
                                                        .clientTrackingRange(10)
                                                        .build("hostile_mushroom_monstrosity"));

        public static final RegistryObject<EntityType<HostileGnasher>> HOSTILE_GNASHER = ENTITY_TYPE
                        .register(
                                        "hostile_gnasher",
                                        () -> EntityType.Builder.of(
                                                        HostileGnasher::new,
                                                        MobCategory.MONSTER)
                                                        .sized(1.4F, 0.9F)
                                                        .clientTrackingRange(10)
                                                        .build("hostile_gnasher"));

        public static final RegistryObject<EntityType<BurningShield>> BURNING_SHIELD = ENTITY_TYPE.register(
                        "burning_shield",
                        () -> EntityType.Builder.of(BurningShield::new, MobCategory.MISC)
                                        .sized(0.7F, 1.4F)
                                        .clientTrackingRange(10)
                                        .fireImmune()
                                        .updateInterval(1)
                                        .build("burning_shield"));

        public static final RegistryObject<EntityType<HostileWildfire>> HOSTILE_WILDFIRE = ENTITY_TYPE
                        .register(
                                        "hostile_wildfire",
                                        () -> EntityType.Builder.of(
                                                        HostileWildfire::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.9F, 2.25F)
                                                        .clientTrackingRange(10)
                                                        .fireImmune()
                                                        .build("hostile_wildfire"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.OminousEyeEntity>> OMINOUS_EYE = ENTITY_TYPE
                        .register(
                                        "ominous_eye",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.projectiles.OminousEyeEntity>of(
                                                        (entityType, level) -> new com.k1sak1.goetyawaken.common.entities.projectiles.OminousEyeEntity(
                                                                        entityType,
                                                                        level),
                                                        MobCategory.MISC)
                                                        .sized(0.25F, 0.25F)
                                                        .clientTrackingRange(4)
                                                        .updateInterval(10)
                                                        .build("ominous_eye"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.PrisonEyeEntity>> PRISON_EYE = ENTITY_TYPE
                        .register(
                                        "prison_eye",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.projectiles.PrisonEyeEntity>of(
                                                        (entityType, level) -> new com.k1sak1.goetyawaken.common.entities.projectiles.PrisonEyeEntity(
                                                                        entityType,
                                                                        level),
                                                        MobCategory.MISC)
                                                        .sized(0.25F, 0.25F)
                                                        .clientTrackingRange(4)
                                                        .updateInterval(10)
                                                        .build("prison_eye"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.MirageEyeEntity>> MIRAGE_EYE = ENTITY_TYPE
                        .register(
                                        "mirage_eye",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.projectiles.MirageEyeEntity>of(
                                                        (entityType, level) -> new com.k1sak1.goetyawaken.common.entities.projectiles.MirageEyeEntity(
                                                                        entityType,
                                                                        level),
                                                        MobCategory.MISC)
                                                        .sized(0.25F, 0.25F)
                                                        .clientTrackingRange(4)
                                                        .updateInterval(10)
                                                        .build("mirage_eye"));

        public static final RegistryObject<EntityType<HostileTropicalSlime>> HOSTILE_TROPICAL_SLIME = ENTITY_TYPE
                        .register(
                                        "hostile_tropical_slime",
                                        () -> EntityType.Builder.of(
                                                        HostileTropicalSlime::new,
                                                        MobCategory.MONSTER)
                                                        .sized(2.04F, 2.04F)
                                                        .clientTrackingRange(10)
                                                        .build("hostile_tropical_slime"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.DesertPlaguesCloud>> DESERT_PLAGUES_CLOUD = ENTITY_TYPE
                        .register(
                                        "desert_plagues_cloud",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.projectiles.DesertPlaguesCloud>of(
                                                        (entityType, level) -> new com.k1sak1.goetyawaken.common.entities.projectiles.DesertPlaguesCloud(
                                                                        entityType,
                                                                        level),
                                                        MobCategory.MISC)
                                                        .sized(2.0F, 0.5F)
                                                        .fireImmune()
                                                        .clientTrackingRange(10)
                                                        .updateInterval(1)
                                                        .build("desert_plagues_cloud"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.TyphoonEntity>> TYPHOON = ENTITY_TYPE
                        .register(
                                        "typhoon",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.projectiles.TyphoonEntity>of(
                                                        (entityType, level) -> new com.k1sak1.goetyawaken.common.entities.projectiles.TyphoonEntity(
                                                                        entityType,
                                                                        level),
                                                        MobCategory.MISC)
                                                        .sized(0.5F, 0.5F)
                                                        .fireImmune()
                                                        .clientTrackingRange(10)
                                                        .updateInterval(10)
                                                        .build("typhoon"));

        public static final RegistryObject<EntityType<BoulderingZombie>> BOULDERING_ZOMBIE = ENTITY_TYPE.register(
                        "bouldering_zombie",
                        () -> EntityType.Builder.of(BoulderingZombie::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.95F)
                                        .clientTrackingRange(8)
                                        .build("bouldering_zombie"));

        public static final RegistryObject<EntityType<MiniGhastHostile>> HOSTILE_MINI_GHAST = ENTITY_TYPE.register(
                        "hostile_mini_ghast",
                        () -> EntityType.Builder.of(MiniGhastHostile::new, MobCategory.MONSTER)
                                        .sized(1.2F, 1.2F)
                                        .fireImmune()
                                        .clientTrackingRange(10)
                                        .build("hostile_mini_ghast"));

        public static final RegistryObject<EntityType<JungleZombie>> JUNGLE_ZOMBIE = ENTITY_TYPE.register(
                        "jungle_zombie",
                        () -> EntityType.Builder.of(JungleZombie::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.95F)
                                        .clientTrackingRange(8)
                                        .build("jungle_zombie"));

        public static final RegistryObject<EntityType<HostileSnapper>> HOSTILE_SNAPPER = ENTITY_TYPE.register(
                        "hostile_snapper",
                        () -> EntityType.Builder.of(HostileSnapper::new, MobCategory.MONSTER)
                                        .sized(0.85F, 0.6F)
                                        .clientTrackingRange(10)
                                        .build("hostile_snapper"));

        public static final RegistryObject<EntityType<ExplosiveArrow>> EXPLOSIVE_ARROW = ENTITY_TYPE.register(
                        "explosive_arrow",
                        () -> EntityType.Builder.<ExplosiveArrow>of(ExplosiveArrow::new, MobCategory.MISC)
                                        .sized(0.5F, 0.5F)
                                        .clientTrackingRange(4)
                                        .updateInterval(20)
                                        .build("explosive_arrow"));

        public static final RegistryObject<EntityType<NamelessBolt>> NAMELESS_BOLT = ENTITY_TYPE.register(
                        "nameless_bolt",
                        () -> EntityType.Builder.<NamelessBolt>of(NamelessBolt::new, MobCategory.MISC)
                                        .sized(1.0F, 1.0F)
                                        .clientTrackingRange(4)
                                        .updateInterval(1)
                                        .build("nameless_bolt"));
        public static final RegistryObject<EntityType<NamelessOne>> NAMELESS_ONE = ENTITY_TYPE.register(
                        "nameless_one",
                        () -> EntityType.Builder.of(NamelessOne::new, MobCategory.MONSTER)
                                        .sized(0.75F, 2.8875F)
                                        .clientTrackingRange(8)
                                        .build("nameless_one"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.undead.necromancer.NamelessOneServant>> NAMELESS_ONE_SERVANT = ENTITY_TYPE
                        .register(
                                        "nameless_one_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.undead.necromancer.NamelessOneServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.75F, 2.8875F)
                                                        .clientTrackingRange(8)
                                                        .build("nameless_one_servant"));

        public static final RegistryObject<EntityType<DeathFire>> DEATH_FIRE = ENTITY_TYPE.register(
                        "death_fire",
                        () -> EntityType.Builder.<DeathFire>of(DeathFire::new, MobCategory.MISC)
                                        .sized(0.8F, 1.0F)
                                        .fireImmune()
                                        .clientTrackingRange(10)
                                        .build("death_fire"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.DeathRay>> DEATH_RAY = ENTITY_TYPE
                        .register(
                                        "death_ray",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.projectiles.DeathRay>of(
                                                        com.k1sak1.goetyawaken.common.entities.projectiles.DeathRay::new,
                                                        MobCategory.MISC)
                                                        .sized(0.25F, 0.25F)
                                                        .clientTrackingRange(10)
                                                        .fireImmune()
                                                        .updateInterval(1)
                                                        .build("death_ray"));

        public static final RegistryObject<EntityType<PureLightEntity>> PURE_LIGHT = ENTITY_TYPE
                        .register(
                                        "pure_light",
                                        () -> EntityType.Builder
                                                        .<PureLightEntity>of(PureLightEntity::new, MobCategory.MISC)
                                                        .sized(1.5F, 14F)
                                                        .clientTrackingRange(64)
                                                        .build("pure_light"));

        public static final RegistryObject<EntityType<SkullLordServant>> SKULL_LORD_SERVANT = ENTITY_TYPE
                        .register(
                                        "skull_lord_servant",
                                        () -> EntityType.Builder.of(SkullLordServant::new, MobCategory.MONSTER)
                                                        .sized(0.5F, 0.5F)
                                                        .clientTrackingRange(8)
                                                        .build("skull_lord_servant"));

        public static final RegistryObject<EntityType<BoneLordServant>> BONE_LORD_SERVANT = ENTITY_TYPE
                        .register(
                                        "bone_lord_servant",
                                        () -> EntityType.Builder.of(BoneLordServant::new, MobCategory.MONSTER)
                                                        .sized(0.6F, 1.99F)
                                                        .clientTrackingRange(8)
                                                        .build("bone_lord_servant"));

        public static final RegistryObject<EntityType<BoundSorcerer>> BOUND_SORCERER = ENTITY_TYPE.register(
                        "bound_sorcerer",
                        () -> EntityType.Builder.of(BoundSorcerer::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.95F)
                                        .clientTrackingRange(8)
                                        .build("bound_sorcerer"));

        public static final RegistryObject<EntityType<BoundPreacher>> BOUND_PREACHER = ENTITY_TYPE.register(
                        "bound_preacher",
                        () -> EntityType.Builder.of(BoundPreacher::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.95F)
                                        .clientTrackingRange(8)
                                        .build("bound_preacher"));

        public static final RegistryObject<EntityType<BoundCursechanter>> BOUND_CURSECHANTER = ENTITY_TYPE.register(
                        "bound_cursechanter",
                        () -> EntityType.Builder.of(BoundCursechanter::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.95F)
                                        .clientTrackingRange(8)
                                        .build("bound_cursechanter"));

        public static final RegistryObject<EntityType<BoundEnvioker>> BOUND_ENVIOKER = ENTITY_TYPE.register(
                        "bound_envioker",
                        () -> EntityType.Builder.of(BoundEnvioker::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.95F)
                                        .clientTrackingRange(8)
                                        .build("bound_envioker"));

        public static final RegistryObject<EntityType<BoundMinister>> BOUND_MINISTER = ENTITY_TYPE.register(
                        "bound_minister",
                        () -> EntityType.Builder.of(BoundMinister::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.95F)
                                        .clientTrackingRange(8)
                                        .build("bound_minister"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.undead.skeleton.VanguardChampion>> VANGUARD_CHAMPION = ENTITY_TYPE
                        .register(
                                        "vanguard_champion",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.undead.skeleton.VanguardChampion::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.99F)
                                                        .clientTrackingRange(12)
                                                        .build("vanguard_champion"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.hostile.undead.skeleton.HostileVanguardChampion>> HOSTILE_VANGUARD_CHAMPION = ENTITY_TYPE
                        .register(
                                        "hostile_vanguard_champion",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.hostile.undead.skeleton.HostileVanguardChampion::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.99F)
                                                        .clientTrackingRange(12)
                                                        .build("hostile_vanguard_champion"));

        public static final RegistryObject<EntityType<HostileDrownedNecromancer>> HOSTILE_DROWNED_NECROMANCER = ENTITY_TYPE
                        .register(
                                        "hostile_drowned_necromancer",
                                        () -> EntityType.Builder.of(HostileDrownedNecromancer::new, MobCategory.MONSTER)
                                                        .sized(0.75F, 2.8875F)
                                                        .clientTrackingRange(8)
                                                        .build("hostile_drowned_necromancer"));

        public static final RegistryObject<EntityType<FrozenZombie>> FROZEN_ZOMBIE = ENTITY_TYPE.register(
                        "frozen_zombie",
                        () -> EntityType.Builder.of(FrozenZombie::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.95F)
                                        .clientTrackingRange(8)
                                        .build("frozen_zombie"));

        public static final RegistryObject<EntityType<ModSwordProjectile>> MOD_SWORD_PROJECTILE = ENTITY_TYPE
                        .register(
                                        "mod_sword_projectile",
                                        () -> EntityType.Builder
                                                        .<ModSwordProjectile>of(
                                                                        (type, level) -> new ModSwordProjectile(type,
                                                                                        level),
                                                                        MobCategory.MISC)
                                                        .sized(0.5F, 0.5F)
                                                        .clientTrackingRange(4)
                                                        .fireImmune()
                                                        .updateInterval(1)
                                                        .build("mod_sword_projectile"));

        public static final RegistryObject<EntityType<FlyingAxeEntity>> FLYING_AXE = ENTITY_TYPE
                        .register(
                                        "flying_axe",
                                        () -> EntityType.Builder
                                                        .<FlyingAxeEntity>of(
                                                                        (type, level) -> new FlyingAxeEntity(type,
                                                                                        level),
                                                                        MobCategory.MISC)
                                                        .sized(0.5F, 0.5F)
                                                        .clientTrackingRange(4)
                                                        .fireImmune()
                                                        .updateInterval(1)
                                                        .build("flying_axe"));

        public static final RegistryObject<EntityType<GiantGhastFireball>> GIANT_GHAST_FIREBALL = ENTITY_TYPE
                        .register(
                                        "giant_ghast_fireball",
                                        () -> EntityType.Builder
                                                        .<GiantGhastFireball>of(
                                                                        (type, level) -> new GiantGhastFireball(type,
                                                                                        level),
                                                                        MobCategory.MISC)
                                                        .sized(3.0F, 3.0F)
                                                        .clientTrackingRange(10)
                                                        .updateInterval(1)
                                                        .fireImmune()
                                                        .build("giant_ghast_fireball"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.TrackingFireball>> TRACKING_FIREBALL = ENTITY_TYPE
                        .register(
                                        "tracking_fireball",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.projectiles.TrackingFireball>of(
                                                        (type, level) -> new com.k1sak1.goetyawaken.common.entities.projectiles.TrackingFireball(
                                                                        type,
                                                                        level),
                                                        MobCategory.MISC)
                                                        .sized(0.9375F, 0.9375F)
                                                        .clientTrackingRange(10)
                                                        .updateInterval(1)
                                                        .fireImmune()
                                                        .build("tracking_fireball"));

        public static final RegistryObject<EntityType<GiantHellBlast>> GIANT_HELL_BLAST = ENTITY_TYPE
                        .register(
                                        "giant_hell_blast",
                                        () -> EntityType.Builder.<GiantHellBlast>of(
                                                        (type, level) -> new GiantHellBlast(type,
                                                                        level),
                                                        MobCategory.MISC)
                                                        .sized(3.0F, 3.0F)
                                                        .clientTrackingRange(10)
                                                        .updateInterval(1)
                                                        .fireImmune()
                                                        .build("giant_hell_blast"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.undead.ScarletVex>> SCARLET_VEX = ENTITY_TYPE
                        .register(
                                        "scarlet_vex",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.undead.ScarletVex::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.4F, 0.8F)
                                                        .clientTrackingRange(8)
                                                        .fireImmune()
                                                        .build("scarlet_vex"));

        public static final RegistryObject<EntityType<AbstractTowerWraith>> TOWER_WRAITH_SERVANT = ENTITY_TYPE
                        .register(
                                        "tower_wraith_servant",
                                        () -> EntityType.Builder.of(
                                                        AbstractTowerWraith::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.99F)
                                                        .clientTrackingRange(8)
                                                        .fireImmune()
                                                        .build("tower_wraith"));

        public static final RegistryObject<EntityType<HostileTowerWraith>> HOSTILE_TOWER_WRAITH = ENTITY_TYPE
                        .register(
                                        "hostile_tower_wraith",
                                        () -> EntityType.Builder.of(
                                                        HostileTowerWraith::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.99F)
                                                        .clientTrackingRange(8)
                                                        .fireImmune()
                                                        .build("hostile_tower_wraith"));

        public static final RegistryObject<EntityType<HostileTwilightGoat>> HOSTILE_TWILIGHT_GOAT = ENTITY_TYPE
                        .register(
                                        "hostile_twilight_goat",
                                        () -> EntityType.Builder.of(
                                                        HostileTwilightGoat::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.9F, 1.3F)
                                                        .clientTrackingRange(10)
                                                        .build("hostile_twilight_goat"));

        public static final RegistryObject<EntityType<TowerWitch>> TOWER_WITCH = ENTITY_TYPE
                        .register(
                                        "tower_witch",
                                        () -> EntityType.Builder.of(
                                                        TowerWitch::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.8F, 2.5F)
                                                        .clientTrackingRange(10)
                                                        .build("tower_witch"));

        public static final RegistryObject<EntityType<TowerWitchServant>> TOWER_WITCH_SERVANT = ENTITY_TYPE
                        .register(
                                        "tower_witch_servant",
                                        () -> EntityType.Builder.of(
                                                        TowerWitchServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.8F, 2.5F)
                                                        .clientTrackingRange(10)
                                                        .build("tower_witch_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.WitchLargeBrew>> WITCH_LARGE_BREW = ENTITY_TYPE
                        .register(
                                        "witch_large_brew",
                                        () -> EntityType.Builder
                                                        .<com.k1sak1.goetyawaken.common.entities.projectiles.WitchLargeBrew>of(
                                                                        com.k1sak1.goetyawaken.common.entities.projectiles.WitchLargeBrew::new,
                                                                        MobCategory.MISC)
                                                        .sized(0.5F, 0.5F)
                                                        .clientTrackingRange(16)
                                                        .updateInterval(1)
                                                        .build("witch_large_brew"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.WitchPotionPool>> WITCH_POTION_POOL = ENTITY_TYPE
                        .register(
                                        "witch_potion_pool",
                                        () -> EntityType.Builder
                                                        .<com.k1sak1.goetyawaken.common.entities.projectiles.WitchPotionPool>of(
                                                                        com.k1sak1.goetyawaken.common.entities.projectiles.WitchPotionPool::new,
                                                                        MobCategory.MISC)
                                                        .fireImmune()
                                                        .sized(2.0F, 0.5F)
                                                        .clientTrackingRange(10)
                                                        .updateInterval(Integer.MAX_VALUE)
                                                        .build("witch_potion_pool"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.util.WitchPotionField>> WITCH_POTION_FIELD = ENTITY_TYPE
                        .register(
                                        "witch_potion_field",
                                        () -> EntityType.Builder
                                                        .<com.k1sak1.goetyawaken.common.entities.util.WitchPotionField>of(
                                                                        com.k1sak1.goetyawaken.common.entities.util.WitchPotionField::new,
                                                                        MobCategory.MISC)
                                                        .fireImmune()
                                                        .sized(0.1F, 0.1F)
                                                        .clientTrackingRange(10)
                                                        .updateInterval(20)
                                                        .build("witch_potion_field"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.WitchIceSpike>> WITCH_ICE_SPIKE = ENTITY_TYPE
                        .register(
                                        "witch_ice_spike",
                                        () -> EntityType.Builder
                                                        .<com.k1sak1.goetyawaken.common.entities.projectiles.WitchIceSpike>of(
                                                                        com.k1sak1.goetyawaken.common.entities.projectiles.WitchIceSpike::new,
                                                                        MobCategory.MISC)
                                                        .sized(0.5F, 0.5F)
                                                        .clientTrackingRange(8)
                                                        .updateInterval(1)
                                                        .build("witch_ice_spike"));

        public static final RegistryObject<EntityType<CorruptedSlime>> CORRUPTED_SLIME = ENTITY_TYPE
                        .register(
                                        "corrupted_slime_servant",
                                        () -> EntityType.Builder.of(
                                                        CorruptedSlime::new,
                                                        MobCategory.MONSTER)
                                                        .sized(2.04F, 2.04F)
                                                        .clientTrackingRange(10)
                                                        .build("corrupted_slime_servant"));

        public static final RegistryObject<EntityType<CorruptedSoulBolt>> CORRUPTED_SOUL_BOLT = ENTITY_TYPE
                        .register(
                                        "corrupted_soul_bolt",
                                        () -> EntityType.Builder
                                                        .<CorruptedSoulBolt>of(CorruptedSoulBolt::new, MobCategory.MISC)
                                                        .sized(0.3125F, 0.3125F)
                                                        .clientTrackingRange(4)
                                                        .updateInterval(1)
                                                        .build("corrupted_soul_bolt"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.hostile.GiantGhast>> GIANT_GHAST = ENTITY_TYPE
                        .register(
                                        "giant_ghast",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.hostile.GiantGhast>of(
                                                        com.k1sak1.goetyawaken.common.entities.hostile.GiantGhast::new,
                                                        MobCategory.MONSTER)
                                                        .sized(8.0F, 8.0F)
                                                        .fireImmune()
                                                        .clientTrackingRange(10)
                                                        .build("giant_ghast"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.hostile.HostileGiantGhast>> HOSTILE_GIANT_GHAST = ENTITY_TYPE
                        .register(
                                        "hostile_giant_ghast",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.hostile.HostileGiantGhast>of(
                                                        com.k1sak1.goetyawaken.common.entities.hostile.HostileGiantGhast::new,
                                                        MobCategory.MONSTER)
                                                        .sized(8.0F, 8.0F)
                                                        .fireImmune()
                                                        .clientTrackingRange(10)
                                                        .build("hostile_giant_ghast"));

        public static final RegistryObject<EntityType<RampartCaptain>> RAMPART_CAPTAIN = ENTITY_TYPE.register(
                        "rampart_captain",
                        () -> EntityType.Builder.of(RampartCaptain::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.95F)
                                        .clientTrackingRange(8)
                                        .build("rampart_captain"));

        public static final RegistryObject<EntityType<HostileRampartCaptain>> HOSTILE_RAMPART_CAPTAIN = ENTITY_TYPE
                        .register("hostile_rampart_captain",
                                        () -> EntityType.Builder.of(HostileRampartCaptain::new, MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("hostile_rampart_captain"));

        public static final RegistryObject<EntityType<RubySorcerer>> RUBY_SORCERER = ENTITY_TYPE
                        .register("ruby_sorcerer",
                                        () -> EntityType.Builder.of(RubySorcerer::new, MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("ruby_sorcerer"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.hostile.illager.Mountaineer>> MOUNTAINEER = ENTITY_TYPE
                        .register("mountaineer",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.hostile.illager.Mountaineer::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("mountaineer"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.hostile.illager.WindCaller>> WIND_CALLER = ENTITY_TYPE
                        .register("wind_caller",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.hostile.illager.WindCaller::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("wind_caller"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.hostile.illager.Cursechanter>> CURSECHANTER = ENTITY_TYPE
                        .register("cursechanter",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.hostile.illager.Cursechanter::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("cursechanter"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.illager.HeresiarchServant>> HERESIARCH_SERVANT = ENTITY_TYPE
                        .register("heresiarch_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.illager.HeresiarchServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.75F, 2.4375F)
                                                        .clientTrackingRange(8)
                                                        .build("heresiarch_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.Sprites>> SPRITES = ENTITY_TYPE
                        .register("sprites",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.Sprites::new,
                                                        MobCategory.CREATURE)
                                                        .sized(0.5F, 0.5F)
                                                        .clientTrackingRange(8)
                                                        .build("sprites"));

        public static final RegistryObject<EntityType<TowerGuardServant>> TOWER_GUARD_SERVANT = ENTITY_TYPE.register(
                        "tower_guard_servant",
                        () -> EntityType.Builder.of(TowerGuardServant::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.95F)
                                        .clientTrackingRange(8)
                                        .build("tower_guard_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.undead.skeleton.SkeletonTowerGuardServant>> SKELETON_TOWER_GUARD_SERVANT = ENTITY_TYPE
                        .register(
                                        "skeleton_tower_guard_servant",
                                        () -> EntityType.Builder
                                                        .of(com.k1sak1.goetyawaken.common.entities.ally.undead.skeleton.SkeletonTowerGuardServant::new,
                                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("skeleton_tower_guard_servant"));

        public static final RegistryObject<EntityType<HostileTowerGuard>> HOSTILE_TOWER_GUARD = ENTITY_TYPE.register(
                        "hostile_tower_guard",
                        () -> EntityType.Builder.of(HostileTowerGuard::new, MobCategory.MONSTER)
                                        .sized(0.6F, 1.95F)
                                        .clientTrackingRange(8)
                                        .build("hostile_tower_guard"));

        public static final RegistryObject<EntityType<BlastingWraith>> BLASTING_WRAITH = ENTITY_TYPE.register(
                        "blasting_wraith",
                        () -> EntityType.Builder
                                        .<BlastingWraith>of((type, level) -> new BlastingWraith(type, level),
                                                        MobCategory.MISC)
                                        .sized(0.6F, 1.99F)
                                        .clientTrackingRange(8)
                                        .fireImmune()
                                        .build("blasting_wraith"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.SeismicMonolith>> SEISMIC_MONOLITH = ENTITY_TYPE
                        .register(
                                        "seismic_monolith",
                                        () -> EntityType.Builder
                                                        .of(com.k1sak1.goetyawaken.common.entities.ally.SeismicMonolith::new,
                                                                        MobCategory.MISC)
                                                        .fireImmune()
                                                        .sized(1.5F, 5.4F)
                                                        .clientTrackingRange(10)
                                                        .updateInterval(1)
                                                        .build("seismic_monolith"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.SeismicWaveEntity>> SEISMIC_WAVE = ENTITY_TYPE
                        .register(
                                        "seismic_wave",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.projectiles.SeismicWaveEntity>of(
                                                        com.k1sak1.goetyawaken.common.entities.projectiles.SeismicWaveEntity::new,
                                                        MobCategory.MISC)
                                                        .fireImmune()
                                                        .sized(0.5F, 0.5F)
                                                        .clientTrackingRange(10)
                                                        .updateInterval(Integer.MAX_VALUE)
                                                        .noSummon()
                                                        .build("seismic_wave"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.TremorBlockEntity>> TREMOR_BLOCK = ENTITY_TYPE
                        .register(
                                        "tremor_block",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.projectiles.TremorBlockEntity>of(
                                                        com.k1sak1.goetyawaken.common.entities.projectiles.TremorBlockEntity::new,
                                                        MobCategory.MISC)
                                                        .sized(0.98F, 0.98F)
                                                        .clientTrackingRange(10)
                                                        .updateInterval(1)
                                                        .build("tremor_block"));

        public static final RegistryObject<EntityType<EmergingUndead>> EMERGING_UNDEAD = ENTITY_TYPE.register(
                        "emerging_undead",
                        () -> EntityType.Builder.of(EmergingUndead::new, MobCategory.MISC)
                                        .sized(0.6F, 1.8F)
                                        .clientTrackingRange(10)
                                        .build("emerging_undead"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.Prophet>> PROPHET = ENTITY_TYPE
                        .register(
                                        "prophet",
                                        () -> EntityType.Builder
                                                        .of(com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.Prophet::new,
                                                                        MobCategory.MONSTER)
                                                        .sized(0.76F, 2.46F)
                                                        .clientTrackingRange(10)
                                                        .fireImmune()
                                                        .build("prophet"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.illager.ProphetServant>> PROPHET_SERVANT = ENTITY_TYPE
                        .register(
                                        "prophet_servant",
                                        () -> EntityType.Builder
                                                        .of(com.k1sak1.goetyawaken.common.entities.ally.illager.ProphetServant::new,
                                                                        MobCategory.MONSTER)
                                                        .sized(0.76F, 2.46F)
                                                        .clientTrackingRange(10)
                                                        .fireImmune()
                                                        .build("prophet_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.RiftEye>> RIFT_EYE = ENTITY_TYPE
                        .register(
                                        "rift_eye",
                                        () -> EntityType.Builder
                                                        .of(com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.RiftEye::new,
                                                                        MobCategory.MISC)
                                                        .sized(1.0F, 1.0F)
                                                        .clientTrackingRange(10)
                                                        .updateInterval(1)
                                                        .fireImmune()
                                                        .noSummon()
                                                        .build("rift_eye"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.SulfurBeam>> SULFUR_BEAM = ENTITY_TYPE
                        .register(
                                        "sulfur_beam",
                                        () -> EntityType.Builder
                                                        .of(com.k1sak1.goetyawaken.common.entities.projectiles.SulfurBeam::new,
                                                                        MobCategory.MISC)
                                                        .sized(0.5F, 0.5F)
                                                        .clientTrackingRange(10)
                                                        .updateInterval(1)
                                                        .fireImmune()
                                                        .noSummon()
                                                        .build("sulfur_beam"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.util.FireRainEntity>> FIRE_RAIN = ENTITY_TYPE
                        .register(
                                        "fire_rain",
                                        () -> EntityType.Builder
                                                        .of(com.k1sak1.goetyawaken.common.entities.util.FireRainEntity::new,
                                                                        MobCategory.MISC)
                                                        .sized(1.0F, 1.0F)
                                                        .clientTrackingRange(4)
                                                        .updateInterval(Integer.MAX_VALUE)
                                                        .fireImmune()
                                                        .noSummon()
                                                        .build("fire_rain"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.util.FireRainFireballEntity>> FIRE_RAIN_FIREBALL = ENTITY_TYPE
                        .register(
                                        "fire_rain_fireball",
                                        () -> EntityType.Builder
                                                        .of(com.k1sak1.goetyawaken.common.entities.util.FireRainFireballEntity::new,
                                                                        MobCategory.MISC)
                                                        .sized(1.0F, 1.0F)
                                                        .clientTrackingRange(4)
                                                        .updateInterval(Integer.MAX_VALUE)
                                                        .fireImmune()
                                                        .noSummon()
                                                        .build("fire_rain_fireball"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.FireRainArrow>> FIRE_RAIN_ARROW = ENTITY_TYPE
                        .register(
                                        "fire_rain_arrow",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.projectiles.FireRainArrow>of(
                                                        (type, level) -> new com.k1sak1.goetyawaken.common.entities.projectiles.FireRainArrow(
                                                                        type, level),
                                                        MobCategory.MISC)
                                                        .sized(0.5F, 0.5F)
                                                        .clientTrackingRange(6)
                                                        .build("fire_rain_arrow"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.util.AdvancedLightningTrap>> ADVANCED_LIGHTNING_TRAP = ENTITY_TYPE
                        .register(
                                        "advanced_lightning_trap",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.util.AdvancedLightningTrap>of(
                                                        (type, level) -> new com.k1sak1.goetyawaken.common.entities.util.AdvancedLightningTrap(
                                                                        type, level),
                                                        MobCategory.MISC)
                                                        .sized(0.0F, 0.0F)
                                                        .clientTrackingRange(10)
                                                        .build("advanced_lightning_trap"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.util.AdvancedLightningField>> ADVANCED_LIGHTNING_FIELD = ENTITY_TYPE
                        .register(
                                        "advanced_lightning_field",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.util.AdvancedLightningField>of(
                                                        (type, level) -> new com.k1sak1.goetyawaken.common.entities.util.AdvancedLightningField(
                                                                        type, level),
                                                        MobCategory.MISC)
                                                        .sized(0.0F, 0.0F)
                                                        .clientTrackingRange(10)
                                                        .build("advanced_lightning_field"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant>> ANGLER_SERVANT = ENTITY_TYPE
                        .register(
                                        "angler_servant",
                                        () -> EntityType.Builder.of(
                                                        com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("angler_servant"));

        public static final RegistryObject<EntityType<com.k1sak1.goetyawaken.common.entities.projectiles.AnglerFishingHook>> ANGLER_FISHING_HOOK = ENTITY_TYPE
                        .register(
                                        "angler_fishing_hook",
                                        () -> EntityType.Builder.<com.k1sak1.goetyawaken.common.entities.projectiles.AnglerFishingHook>of(
                                                        (type, level) -> new com.k1sak1.goetyawaken.common.entities.projectiles.AnglerFishingHook(
                                                                        type, level),
                                                        MobCategory.MISC)
                                                        .noSave()
                                                        .noSummon()
                                                        .sized(0.25F, 0.25F)
                                                        .clientTrackingRange(4)
                                                        .updateInterval(5)
                                                        .build("angler_fishing_hook"));

        public static final RegistryObject<EntityType<SoulBoundRoyalguardServant>> SOUL_BOUND_ROYALGUARD_SERVANT = ENTITY_TYPE
                        .register(
                                        "soul_bound_royalguard_servant",
                                        () -> EntityType.Builder.of(
                                                        SoulBoundRoyalguardServant::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("soul_bound_royalguard_servant"));

        public static final RegistryObject<EntityType<SoulBoundRoyalguard>> SOUL_BOUND_ROYALGUARD = ENTITY_TYPE
                        .register(
                                        "soul_bound_royalguard",
                                        () -> EntityType.Builder.of(
                                                        SoulBoundRoyalguard::new,
                                                        MobCategory.MONSTER)
                                                        .sized(0.6F, 1.95F)
                                                        .clientTrackingRange(8)
                                                        .build("soul_bound_royalguard"));

        public static final RegistryObject<EntityType<FangMaster>> FANG_MASTER = ENTITY_TYPE.register(
                        "fang_master",
                        () -> EntityType.Builder.of(FangMaster::new, MobCategory.MONSTER)
                                        .sized(1.0F, 2.34F)
                                        .clientTrackingRange(10)
                                        .build("fang_master"));

        public static final RegistryObject<EntityType<FangMasterServant>> FANG_MASTER_SERVANT = ENTITY_TYPE.register(
                        "fang_master_servant",
                        () -> EntityType.Builder.of(FangMasterServant::new, MobCategory.MONSTER)
                                        .sized(1.0F, 2.34F)
                                        .clientTrackingRange(10)
                                        .build("fang_master_servant"));

        public static final RegistryObject<EntityType<BoundFangMaster>> BOUND_FANG_MASTER = ENTITY_TYPE.register(
                        "bound_fang_master",
                        () -> EntityType.Builder.of(BoundFangMaster::new, MobCategory.MONSTER)
                                        .sized(1.0F, 2.34F)
                                        .clientTrackingRange(10)
                                        .build("bound_fang_master"));

        public static final RegistryObject<EntityType<FangTrap>> FANG_TRAP = ENTITY_TYPE.register(
                        "fang_trap",
                        () -> EntityType.Builder.<FangTrap>of(FangTrap::new, MobCategory.MISC)
                                        .sized(0.45F, 0.45F)
                                        .clientTrackingRange(10)
                                        .updateInterval(Integer.MAX_VALUE)
                                        .build("fang_trap"));

        public static final RegistryObject<EntityType<FangTrapArrow>> FANG_TRAP_ARROW = ENTITY_TYPE.register(
                        "fang_trap_arrow",
                        () -> EntityType.Builder.<FangTrapArrow>of(FangTrapArrow::new, MobCategory.MISC)
                                        .sized(0.5F, 0.5F)
                                        .clientTrackingRange(4)
                                        .updateInterval(20)
                                        .build("fang_trap_arrow"));

        public static final RegistryObject<EntityType<RitualCircle>> RITUAL_CIRCLE = ENTITY_TYPE.register(
                        "ritual_circle",
                        () -> EntityType.Builder.<RitualCircle>of(RitualCircle::new, MobCategory.MISC)
                                        .sized(0.01F, 0.01F)
                                        .clientTrackingRange(10)
                                        .updateInterval(5)
                                        .build("ritual_circle"));

        public static final RegistryObject<EntityType<AuraCircle>> AURA_CIRCLE = ENTITY_TYPE.register(
                        "aura_circle",
                        () -> EntityType.Builder
                                        .<AuraCircle>of(AuraCircle::new, MobCategory.MISC)
                                        .sized(0.01F, 0.01F)
                                        .clientTrackingRange(10)
                                        .updateInterval(2)
                                        .build("aura_circle"));

        public static final RegistryObject<EntityType<FangSerpent>> FANG_SERPENT = ENTITY_TYPE.register(
                        "fang_serpent",
                        () -> EntityType.Builder.<FangSerpent>of(FangSerpent::new, MobCategory.MISC)
                                        .sized(0.8F, 1.2F)
                                        .clientTrackingRange(10)
                                        .updateInterval(2)
                                        .noSave()
                                        .build("fang_serpent"));

        public static final RegistryObject<EntityType<FangVortex>> FANG_VORTEX = ENTITY_TYPE.register(
                        "fang_vortex",
                        () -> EntityType.Builder.<FangVortex>of(FangVortex::new, MobCategory.MISC)
                                        .sized(0.01F, 0.01F)
                                        .clientTrackingRange(10)
                                        .updateInterval(Integer.MAX_VALUE)
                                        .noSave()
                                        .build("fang_vortex"));

        public static final RegistryObject<EntityType<ShadowFang>> SHADOW_FANG = ENTITY_TYPE.register(
                        "shadow_fang",
                        () -> EntityType.Builder.<ShadowFang>of(ShadowFang::new, MobCategory.MISC)
                                        .sized(0.9F, 0.9F)
                                        .clientTrackingRange(10)
                                        .updateInterval(1)
                                        .noSave()
                                        .build("shadow_fang"));

        public static final RegistryObject<EntityType<SnowGolemServant>> SNOW_GOLEM_SERVANT = ENTITY_TYPE.register(
                        "snow_golem_servant",
                        () -> EntityType.Builder.of(SnowGolemServant::new, MobCategory.MONSTER)
                                        .sized(0.7F, 1.9F)
                                        .clientTrackingRange(8)
                                        .build("snow_golem_servant"));

        public static final RegistryObject<EntityType<SnowGolemSnowball>> SNOW_GOLEM_SNOWBALL = ENTITY_TYPE.register(
                        "snow_golem_snowball",
                        () -> EntityType.Builder.<SnowGolemSnowball>of(SnowGolemSnowball::new, MobCategory.MISC)
                                        .sized(0.25F, 0.25F)
                                        .clientTrackingRange(4)
                                        .updateInterval(1)
                                        .build("snow_golem_snowball"));

        public static final RegistryObject<EntityType<IceBall>> ICE_BALL = ENTITY_TYPE.register(
                        "ice_ball",
                        () -> EntityType.Builder.<IceBall>of(IceBall::new, MobCategory.MISC)
                                        .sized(0.25F, 0.25F)
                                        .clientTrackingRange(4)
                                        .updateInterval(1)
                                        .build("ice_ball"));

        public static final RegistryObject<EntityType<MelonSeed>> MELON_SEED = ENTITY_TYPE.register(
                        "melon_seed",
                        () -> EntityType.Builder.<MelonSeed>of(MelonSeed::new, MobCategory.MISC)
                                        .sized(0.25F, 0.25F)
                                        .clientTrackingRange(4)
                                        .updateInterval(1)
                                        .build("melon_seed"));

}
