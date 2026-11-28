package com.k1sak1.goetyawaken.common.events;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.entities.ally.illager.MountaineerServant;
import com.Polarice3.Goety.common.entities.boss.Vizier;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.MiscCapHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.Polarice3.Goety.utils.WitchBarterHelper;
import com.k1sak1.goetyawaken.Config;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.k1sak1.goetyawaken.common.container.EntityFocusBagMenu;
import com.k1sak1.goetyawaken.common.magic.focus.FocusBagHolder;
import com.k1sak1.goetyawaken.api.IArmorEnhanceable;
import com.k1sak1.goetyawaken.common.ModIntegrationRegistry;
import com.k1sak1.goetyawaken.common.advancements.ModCriteriaTriggers;
import com.k1sak1.goetyawaken.common.compat.ModLoadedUtil;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ally.PaleGolemServant;
import com.k1sak1.goetyawaken.common.entities.ally.illager.EnviokerServant;
import com.k1sak1.goetyawaken.common.entities.ally.illager.TowerGuardServant;
import com.k1sak1.goetyawaken.common.entities.ally.illager.VizierServant;
import com.k1sak1.goetyawaken.common.entities.ally.undead.skeleton.SkeletonTowerGuardServant;
import com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieMountaineerServant;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.HostileTowerGuard;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.Prophet;
import com.k1sak1.goetyawaken.common.entities.neutral.AbstractNamelessOne;
import com.k1sak1.goetyawaken.common.items.ModItems;
import com.k1sak1.goetyawaken.common.mobenchant.DeflectMobEnchant;
import com.k1sak1.goetyawaken.common.network.ModNetwork;
import com.k1sak1.goetyawaken.common.network.server.CApostleProgressRequestPacket;
import com.k1sak1.goetyawaken.common.upgrades.ApostleUpgradeManager;
import com.k1sak1.goetyawaken.common.upgrades.SpecialServantHandlers;
import com.k1sak1.goetyawaken.init.ModAttributeRegistry;
import com.k1sak1.goetyawaken.init.ModSounds;
import com.k1sak1.goetyawaken.utils.ConversionUtil;
import com.k1sak1.goetyawaken.utils.EntityMappingUtil;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LootingLevelEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ServantEvents {

    private static final TagKey<EntityType<?>> GOETY_NECROMANCERS = TagKey.create(
            Registries.ENTITY_TYPE,
            new ResourceLocation("goety", "necromancers"));

    @SubscribeEvent
    public static void onFakeAppointmentInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity() == null || event.getTarget() == null) {
            return;
        }

        if (event.getTarget() instanceof EnviokerServant envioker) {
            Player player = event.getEntity();
            InteractionHand hand = event.getHand();
            ItemStack itemstack = player.getItemInHand(hand);
            if (itemstack != null && itemstack.getItem() == ModItems.FAKE_APPOINTMENT.get()
                    && envioker.getTrueOwner() == player
                    && !envioker.hasFakeAppointment()) {
                if (!player.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }
                envioker.setHasFakeAppointment(true);
                envioker.playSound(SoundEvents.EVOKER_CAST_SPELL, 1.0F, 1.0F);
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHostileApostleFocusBagInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Apostle apostle)) {
            return;
        }
        Player player = event.getEntity();
        if (!player.isCreative() || !Config.apostleHostileFocusCasting) {
            return;
        }
        ItemStack itemstack = player.getItemInHand(event.getHand());
        if (!itemstack.is(com.Polarice3.Goety.common.items.ModItems.FOCUS_BAG.get())) {
            return;
        }
        if (!(apostle instanceof FocusBagHolder holder)) {
            return;
        }
        if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer,
                    new SimpleMenuProvider(
                            (id, inventory, p) -> new EntityFocusBagMenu(id, inventory, apostle),
                            holder.getFocusBagTitle()),
                    buffer -> buffer.writeVarInt(apostle.getId()));
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
    }

    @SubscribeEvent
    public static void onVizierKillConversion(LivingDeathEvent event) {
        if (event.getEntity() instanceof Vizier killedVizier) {
            EnviokerServant envioker = findEnviokerPromoter(event.getSource().getEntity());
            if (envioker == null) {
                envioker = findEnviokerPromoter(event.getSource().getDirectEntity());
            }
            if (envioker != null) {
                convertEnviokerToVizierServant(envioker, killedVizier);
            }
        }
    }

    private static EnviokerServant findEnviokerPromoter(Entity entity) {
        if (entity instanceof EnviokerServant envioker && envioker.hasFakeAppointment()) {
            return envioker;
        }
        if (entity instanceof IOwned owned && owned.getTrueOwner() instanceof EnviokerServant envioker
                && envioker.hasFakeAppointment()) {
            return envioker;
        }
        return null;
    }

    @SubscribeEvent
    public static void onMountaineerServantDeathConversion(LivingDeathEvent event) {
        if (event.getEntity() instanceof MountaineerServant mountaineer && !mountaineer.level().isClientSide) {
            if (mountaineer.getIdol() == null && mountaineer.getTrueOwner() != null
                    && CuriosFinder.hasNamelessSet(mountaineer.getTrueOwner())) {
                ZombieMountaineerServant servant = mountaineer.convertTo(
                        ModEntityType.ZOMBIE_MOUNTAINEER_SERVANT.get(), true);
                if (servant != null) {
                    servant.setTrueOwner(mountaineer.getTrueOwner());
                    net.minecraftforge.event.ForgeEventFactory.onLivingConvert(mountaineer, servant);
                    if (!mountaineer.isSilent()) {
                        mountaineer.level().levelEvent(null, 1026, mountaineer.blockPosition(), 0);
                    }
                }
            }
        }
    }

    private static void convertEnviokerToVizierServant(EnviokerServant envioker, Vizier killedVizier) {
        LivingEntity owner = envioker.getTrueOwner();
        if (!(owner instanceof ServerPlayer player)) {
            return;
        }
        ItemStack originalMainhand = envioker.getMainHandItem().copy();
        Entity newEntity = MobUtil.convertTo(envioker, ModEntityType.VIZIER_SERVANT.get(), true, player);

        if (newEntity instanceof VizierServant vizierServant) {
            copyVizierProperties(vizierServant, envioker);
            vizierServant.setTrueOwner(player);
            if (envioker.level() instanceof ServerLevel serverLevel) {
                vizierServant.finalizeSpawn(serverLevel,
                        serverLevel.getCurrentDifficultyAt(vizierServant.blockPosition()),
                        net.minecraft.world.entity.MobSpawnType.CONVERSION,
                        null, null);
                applyPromotionMainhand(vizierServant, originalMainhand);
                net.minecraftforge.event.ForgeEventFactory.onLivingConvert(envioker, vizierServant);
                grantUsurpationAdvancement(player);
            }
        }
    }

    private static void applyPromotionMainhand(VizierServant vizierServant, ItemStack originalMainhand) {
        if (!originalMainhand.isEmpty() && vizierServant.isMainWeapon(originalMainhand)) {
            vizierServant.setItemSlot(EquipmentSlot.MAINHAND, originalMainhand);
        } else {
            if (!originalMainhand.isEmpty()) {
                vizierServant.spawnAtLocation(originalMainhand);
            }
            vizierServant.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        }
        vizierServant.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    private static void copyVizierProperties(VizierServant vizierServant, EnviokerServant originalEnvioker) {
        float healthRatio = originalEnvioker.getHealth() / originalEnvioker.getMaxHealth();
        vizierServant.setHealth(vizierServant.getMaxHealth() * healthRatio);
        for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            net.minecraft.world.item.ItemStack itemStack = originalEnvioker.getItemBySlot(slot);
            if (!itemStack.isEmpty()) {
                vizierServant.setItemSlot(slot, itemStack.copy());
            }
        }
        for (int i = 0; i < originalEnvioker.getInventory().getContainerSize()
                && i < vizierServant.getInventory().getContainerSize(); i++) {
            net.minecraft.world.item.ItemStack itemStack = originalEnvioker.getInventory().getItem(i);
            if (!itemStack.isEmpty()) {
                vizierServant.getInventory().setItem(i, itemStack.copy());
            }
        }
    }

    private static void grantUsurpationAdvancement(ServerPlayer player) {
        net.minecraft.advancements.Advancement advancement = player.getServer().getAdvancements().getAdvancement(
                new net.minecraft.resources.ResourceLocation("goetyawaken", "usurpation"));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "envioker_becomes_vizier");
        }
    }

    @SubscribeEvent
    public static void onServantInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity() == null || event.getTarget() == null) {
            return;
        }
        Player player = event.getEntity();
        if (!player.isShiftKeyDown()) {
            return;
        }
        if (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()) {
            return;
        }
        if (!(event.getTarget() instanceof com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant)) {
            return;
        }
        if (player.level().isClientSide) {
            ModNetwork.sendToServer(new CApostleProgressRequestPacket(event.getTarget().getId()));
        } else if (ApostleUpgradeManager.isMarkedForUpgrade((LivingEntity) event.getTarget())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onServantTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity().level().isClientSide || event.getEntity().tickCount % 20 != 0) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity instanceof com.k1sak1.goetyawaken.common.entities.ally.illager.CroneServant crone) {
            if (ApostleUpgradeManager.isMarkedForUpgrade(crone)) {
                int positiveEffects = 0;
                int negativeEffects = 0;
                for (net.minecraft.world.effect.MobEffectInstance effect : crone.getActiveEffects()) {
                    if (effect.getEffect().getCategory() == net.minecraft.world.effect.MobEffectCategory.BENEFICIAL) {
                        positiveEffects++;
                    } else {
                        negativeEffects++;
                    }
                }
                SpecialServantHandlers.handleCroneEffectUpdate(crone, positiveEffects, negativeEffects);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerInteractWithSorcerer(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity() == null || event.getTarget() == null) {
            return;
        }
        if (event.getTarget() instanceof com.k1sak1.goetyawaken.common.entities.ally.illager.SorcererServant sorcerer) {
            ItemStack itemStack = event.getItemStack();
            if (itemStack != null && itemStack.getItem() == net.minecraft.world.item.Items.EMERALD) {
                ApostleUpgradeEvents.lastMoneyAmounts.put(sorcerer.getUUID(), sorcerer.getMoneyAmount());
            }
        }
    }

    @SubscribeEvent
    public static void onServantHeal(LivingHealEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant raider) {
            if (ApostleUpgradeManager.isMarkedForUpgrade(raider)) {
                SpecialServantHandlers.handleRaiderServantHeal(raider, event.getAmount());
            }
        }
    }

    @SubscribeEvent
    public static void onServantHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        LivingEntity source = event.getSource().getEntity() instanceof LivingEntity living ? living : null;
        if (target instanceof com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant raider) {
            if (ApostleUpgradeManager.isMarkedForUpgrade(raider)) {
                if (event.getSource().getMsgId().contains("freeze")) {
                    SpecialServantHandlers.handleRaiderServantFrozenDamage(raider, event.getAmount());
                }
            }
        }
        if (source instanceof com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant raider) {
            if (ApostleUpgradeManager.isMarkedForUpgrade(raider)) {
                SpecialServantHandlers.handleRaiderServantDamageDealt(raider, event.getAmount());
            }
        }
    }

    @SubscribeEvent
    public static void onServantLeaveLevel(EntityLeaveLevelEvent event) {
        ApostleUpgradeEvents.lastMoneyAmounts.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onVanguardChampionKill(LivingDeathEvent event) {
        Entity killer = event.getSource().getEntity();

        if (killer instanceof com.k1sak1.goetyawaken.common.entities.ally.undead.skeleton.VanguardChampion vanguardchampion
                && !vanguardchampion.isHostile()) {
            LivingEntity victim = event.getEntity();
            if (!victim.level().isClientSide) {
                boolean isAbstractNecromancer = victim instanceof com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer;
                boolean hasGoetyNecromancerTag = victim.getType().is(GOETY_NECROMANCERS);
                boolean shouldDropMucilage = isAbstractNecromancer || hasGoetyNecromancerTag;

                if (victim.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT)) {
                    victim.spawnAtLocation(
                            new ItemStack(com.Polarice3.Goety.common.items.ModItems.GRAVE_DUST.get(), 1));
                    victim.spawnAtLocation(new ItemStack(com.Polarice3.Goety.common.items.ModItems.ECTOPLASM.get(), 1));

                    if (shouldDropMucilage) {
                        victim.spawnAtLocation(new ItemStack(ModItems.MUCILAGE.get(), 1));
                    }
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onNamelessOneKillConversion(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();

        Entity killer = getActualKiller(event.getSource());

        if (killer == null) {
            return;
        }

        AbstractNamelessOne namelessOne = getNamelessOneKiller(killer);
        if (namelessOne == null) {
            return;
        }

        if (!EntityMappingUtil.canBeConverted(victim.getType())) {
            return;
        }

        if (!ConversionUtil.canConvert(victim, namelessOne)) {
            return;
        }

        LivingEntity servant = ConversionUtil.convertToServant(victim, namelessOne);

        if (servant != null) {
            event.setCanceled(true);
            victim.remove(Entity.RemovalReason.DISCARDED);
        }
    }

    private static Entity getActualKiller(net.minecraft.world.damagesource.DamageSource damageSource) {
        Entity directEntity = damageSource.getDirectEntity();
        if (directEntity instanceof AbstractNamelessOne) {
            return directEntity;
        }

        Entity causingEntity = damageSource.getEntity();
        if (causingEntity instanceof AbstractNamelessOne) {
            return causingEntity;
        }

        if (directEntity != null && isOwnedByNamelessOne(directEntity)) {
            return directEntity;
        }

        if (causingEntity != null && isOwnedByNamelessOne(causingEntity)) {
            return causingEntity;
        }

        return null;
    }

    private static boolean isOwnedByNamelessOne(Entity entity) {
        if (entity instanceof com.Polarice3.Goety.api.entities.IOwned owned) {
            LivingEntity owner = owned.getTrueOwner();
            return owner instanceof AbstractNamelessOne;
        }
        return false;
    }

    private static AbstractNamelessOne getNamelessOneKiller(Entity killer) {
        if (killer instanceof AbstractNamelessOne namelessOne) {
            return namelessOne;
        }

        if (killer instanceof com.Polarice3.Goety.api.entities.IOwned owned) {
            LivingEntity owner = owned.getTrueOwner();
            if (owner instanceof AbstractNamelessOne namelessOne) {
                return namelessOne;
            }
        }

        return null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onServantAttributeHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide || !(target instanceof IOwned owned)) {
            return;
        }
        LivingEntity owner = owned.getTrueOwner();
        if (owner == null || !owner.isAlive()) {
            return;
        }
        double multiplier = ModAttributeRegistry.getServantDamageReductionMultiplier(owner);
        if (multiplier != 1.0D) {
            event.setAmount((float) (event.getAmount() * multiplier));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onServantAttributeTick(LivingEvent.LivingTickEvent event) {
        LivingEntity self = event.getEntity();
        if (self.level().isClientSide || self.tickCount % 20 != 0 || !(self instanceof IOwned owned)) {
            return;
        }
        LivingEntity owner = owned.getTrueOwner();
        if (owner == null || !owner.isAlive()) {
            return;
        }
        double healAmount = ModAttributeRegistry.getServantHealing(owner);
        if (healAmount <= 0.0D) {
            return;
        }
        int noHealTime = self instanceof IServant servant ? servant.getNoHealTime()
                : MiscCapHelper.getNoHealTime(self);
        if (noHealTime > 0 || self.getType().is(ModTags.EntityTypes.NO_HEAL_SERVANTS) || self.isOnFire()
                || self.isDeadOrDying() || self.getHealth() >= self.getMaxHealth()) {
            return;
        }
        boolean canPay = true;
        if (owner instanceof Player player) {
            canPay = SEHelper.getSoulsAmount(player, 1);
        }
        if (!canPay) {
            return;
        }
        self.heal((float) healAmount);
        if (owner instanceof Player player) {
            SEHelper.decreaseSouls(player, 1);
        }
        if (self.level() instanceof ServerLevel serverLevel) {
            Vec3 movement = self.getDeltaMovement();
            serverLevel.sendParticles(ParticleTypes.SCULK_SOUL, self.getRandomX(0.5D), self.getRandomY(),
                    self.getRandomZ(0.5D), 0, movement.x * -0.2D, 0.1D, movement.z * -0.2D, 0.5F);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onServantAttributeLoot(LootingLevelEvent event) {
        if (event.getDamageSource() == null || event.getEntity() == null || event.getEntity().level().isClientSide) {
            return;
        }
        Entity killer = event.getDamageSource().getEntity();
        int looting = event.getLootingLevel();
        if (killer instanceof IOwned owned) {
            LivingEntity owner = owned.getTrueOwner();
            if (owner != null && owner.isAlive()) {
                looting += ModAttributeRegistry.getServantLootingLevel(owner);
            }
        }
        if (event.getEntity() instanceof Animal && isHunterServant(killer)) {
            looting = Math.max(looting, 5);
        }
        event.setLootingLevel(looting);
    }

    private static boolean isHunterServant(Entity entity) {
        return entity != null
                && ModLoadedUtil.isModLoaded(ModLoadedUtil.HUNTERS_RETURN)
                && ModIntegrationRegistry.HUNTER_SERVANT != null
                && entity.getType() == ModIntegrationRegistry.HUNTER_SERVANT.get();
    }

    @SubscribeEvent
    public static void onArmorEnhancementConvert(LivingConversionEvent.Post event) {
        LivingEntity source = event.getEntity();
        LivingEntity outcome = event.getOutcome();
        if (source == null || outcome == null || source.level().isClientSide) {
            return;
        }
        if (source instanceof IArmorEnhanceable armorSource && armorSource.hasArmorEnhancement()
                && outcome instanceof IArmorEnhanceable armorTarget) {
            armorTarget.setArmorEnhancement(true);
            return;
        }
        if (com.k1sak1.goetyawaken.Config.ringOfForgeConversionEnhancement
                && outcome instanceof IArmorEnhanceable armorTarget
                && !armorTarget.hasArmorEnhancement()
                && source instanceof IOwned owned
                && owned.getTrueOwner() != null
                && owned.getTrueOwner().isAlive()
                && CuriosFinder.hasCurio(owned.getTrueOwner(),
                        com.Polarice3.Goety.common.items.ModItems.RING_OF_THE_FORGE.get())) {
            armorTarget.setArmorEnhancement(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onProphetBarterInteract(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getLevel().isClientSide || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        if (!(event.getTarget() instanceof Prophet prophet)) {
            return;
        }
        if (prophet.isAggressive() || prophet.isTransforming() || prophet.isDeadOrDying()) {
            return;
        }
        if (WitchBarterHelper.getTimer(prophet) > 0 || !prophet.getOffhandItem().isEmpty()) {
            return;
        }
        Player player = event.getEntity();
        if (!CuriosFinder.isWitchFriendly(player)) {
            return;
        }
        ItemStack held = event.getItemStack();
        if (!held.is(ModTags.Items.WITCH_CURRENCY)) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        prophet.setTarget(null);
        prophet.getNavigation().stop();
        prophet.playSound(prophet.getCelebrateSound());
        ItemStack currency = player.isCreative() ? held.copy() : held.split(1);
        prophet.setItemSlot(EquipmentSlot.OFFHAND, currency);
        WitchBarterHelper.setTrader(prophet, player);
    }

    @SubscribeEvent
    public static void onTowerGuardProjectileImpact(ProjectileImpactEvent event) {
        if (event.getProjectile().level().isClientSide) {
            return;
        }
        if (!(event.getRayTraceResult() instanceof EntityHitResult entityHitResult)) {
            return;
        }
        Entity entity = entityHitResult.getEntity();
        if (!hasTowerGuardShield(entity)) {
            return;
        }
        Projectile projectile = event.getProjectile();
        if (projectile.getOwner() == entity) {
            return;
        }
        Vec3 toProjectile = projectile.position().subtract(entity.position()).normalize();
        Vec3 facing = entity.getViewVector(1.0F);
        if (facing.dot(toProjectile) <= 0.3) {
            return;
        }
        event.setCanceled(true);
        DeflectMobEnchant.deflectProjectile(projectile, 0.6F, entity);
        entity.playSound(ModSounds.TOWER_GUARD_DEFLECT.get(), 1.0F, 1.0F);
    }

    private static boolean hasTowerGuardShield(Entity entity) {
        if (entity instanceof TowerGuardServant servant) {
            return servant.hasShield();
        }
        if (entity instanceof SkeletonTowerGuardServant skeleton) {
            return skeleton.hasShield();
        }
        if (entity instanceof HostileTowerGuard hostile) {
            return hostile.hasShield();
        }
        return false;
    }

    @SubscribeEvent
    public static void onPaleGolemInteract(PlayerInteractEvent.EntityInteract event) {
        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        if (!(event.getTarget() instanceof IronGolem ironGolem)) {
            return;
        }

        if (!ironGolem.isPlayerCreated() || ironGolem.isRemoved() || !ironGolem.isAlive()) {
            return;
        }

        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (!stack.is(ModItems.SOUL_BLAST_FURNACE.get())) {
            return;
        }

        int paleGolemCount = 0;
        for (Entity entity : serverLevel.getAllEntities()) {
            if (entity instanceof PaleGolemServant servant) {
                if (servant.getTrueOwner() == player && servant.isAlive()) {
                    ++paleGolemCount;
                }
            }
        }

        if (paleGolemCount >= Config.paleGolemLimit) {
            player.displayClientMessage(Component.translatable("info.goety.summon.limit"), true);
            return;
        }

        PaleGolemServant paleGolem = ModEntityType.PALE_GOLEM_SERVANT.get().create(serverLevel);
        if (paleGolem == null) {
            return;
        }

        paleGolem.setTrueOwner(player);
        paleGolem.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(ironGolem.blockPosition()),
                MobSpawnType.MOB_SUMMONED, null, null);
        paleGolem.moveTo(ironGolem.getX(), ironGolem.getY(), ironGolem.getZ(), ironGolem.getYRot(),
                ironGolem.getXRot());
        paleGolem.setHealth(paleGolem.getMaxHealth());
        if (ironGolem.hasCustomName()) {
            paleGolem.setCustomName(ironGolem.getCustomName());
        }
        paleGolem.setPersistenceRequired();

        if (!serverLevel.addFreshEntity(paleGolem)) {
            return;
        }

        for (int i = 0; i < 8; ++i) {
            ServerParticleUtil.addParticlesAroundSelf(serverLevel, ParticleTypes.SOUL_FIRE_FLAME, paleGolem);
            ServerParticleUtil.addParticlesAroundSelf(serverLevel, ParticleTypes.POOF, paleGolem);
            ServerParticleUtil.addParticlesAroundSelf(serverLevel, ParticleTypes.SCULK_SOUL, paleGolem);
        }
        paleGolem.playSound(SoundEvents.SOUL_ESCAPE, 1.0F, 0.8F);
        paleGolem.playSound(SoundEvents.IRON_GOLEM_DEATH, 1.0F, 0.6F);

        ironGolem.discard();

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, paleGolem);
            ModCriteriaTriggers.SUMMON_PALE_GOLEM.trigger(serverPlayer);
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }
}
