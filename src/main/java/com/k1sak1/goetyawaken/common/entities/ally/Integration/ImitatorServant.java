package com.k1sak1.goetyawaken.common.entities.ally.Integration;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.ally.illager.SpellcasterIllagerServant;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.common.entities.projectiles.FlyingItem;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.SEHelper;
import com.entityfish.imitator.config.ImitatorConfig;
import com.entityfish.imitator.init.ImitatorItems;
import com.entityfish.imitator.init.ImitatorSounds;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.ModIntegrationRegistry;
import com.k1sak1.goetyawaken.common.events.ImitatorServantEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;
import java.util.List;

public class ImitatorServant extends SpellcasterIllagerServant {

    private boolean imitationCoreReturned;

    public ImitatorServant(EntityType<? extends ImitatorServant> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.4D)
                .add(Attributes.MAX_HEALTH, ImitatorConfig.IMITATOR_HEALTH.get());
    }

    @Override
    public void setConfigurableAttributes() {
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), ImitatorConfig.IMITATOR_HEALTH.get());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new SpellcasterCastingSpellGoal());
        this.goalSelector.addGoal(1, new ImitatorMorphSpellGoal());
    }

    @Override
    public void miscGoal() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(8, new RaiderServant.RaiderWanderGoal<>(this, 0.6D));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            this.level().addParticle(ParticleTypes.ENCHANT, this.getRandomX(0.5D), this.getRandomY(),
                    this.getRandomZ(0.5D), (this.random.nextDouble() - 0.5D) * 2.0D, -this.random.nextDouble(),
                    (this.random.nextDouble() - 0.5D) * 2.0D);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ImitatorSounds.IMITATOR_AMBIENT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ImitatorSounds.IMITATOR_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ImitatorSounds.IMITATOR_HURT.get();
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return ImitatorSounds.IMITATOR_AMBIENT.get();
    }

    @Override
    protected SoundEvent getCastingSoundEvent() {
        return ImitatorSounds.IMITATOR_TRANSFORM.get();
    }

    @Override
    public int getSummonLimit(LivingEntity owner) {
        return Config.IMITATOR_SERVANT_LIMIT.get();
    }

    @Override
    public void die(DamageSource cause) {
        super.die(cause);
        if (!this.level().isClientSide && this.dead && !this.imitationCoreReturned && !this.canRevive(cause)) {
            this.imitationCoreReturned = true;
            ItemStack imitationCore = new ItemStack(ImitatorItems.IMITATION_CORE.get());
            if (this.getTrueOwner() != null) {
                FlyingItem flyingItem = new FlyingItem(ModEntityType.FLYING_ITEM.get(), this.level(), this.getX(),
                        this.getY() + 1.0D, this.getZ());
                flyingItem.setOwner(this.getTrueOwner());
                flyingItem.setItem(imitationCore);
                flyingItem.setParticle(ParticleTypes.SOUL);
                flyingItem.setSecondsCool(30);
                this.level().addFreshEntity(flyingItem);
            } else {
                ItemEntity itemEntity = this.spawnAtLocation(imitationCore);
                if (itemEntity != null) {
                    itemEntity.setExtendedLifetime();
                }
            }
        }
    }

    private void startMorph() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        List<EntityType<?>> candidates = ImitatorServantMorphCache.getValidTargets(serverLevel).stream()
                .filter(type -> type != this.getType())
                .toList();
        if (candidates.isEmpty()) {
            return;
        }
        EntityType<?> targetType = candidates.get(this.random.nextInt(candidates.size()));
        if (!ForgeEventFactory.canLivingConvert(this, (EntityType) targetType, timer -> {
        })) {
            return;
        }
        float sharedHealth = this.getHealth();
        float sharedMax = this.getMaxHealth();
        Mob converted = this.convertTo((EntityType) targetType, true);
        if (!(converted instanceof Summoned newMob)) {
            return;
        }
        copyOwnedState(this, newMob);
        ForgeEventFactory.onFinalizeSpawn(newMob, serverLevel,
                serverLevel.getCurrentDifficultyAt(newMob.blockPosition()), MobSpawnType.CONVERSION, null, null);
        copyServantState(this, newMob);
        copyExtras(this, newMob);
        if (newMob.getType().is(ModTags.EntityTypes.POWERFUL_SERVANTS)) {
            newMob.setCustomName(Component.translatable("entity.goetyawaken.imitator_servant"));
            newMob.setCustomNameVisible(false);
        }
        AttributeInstance maxHealth = newMob.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.setBaseValue(sharedMax);
        }
        newMob.setHealth(sharedHealth);
        CompoundTag morphData = new CompoundTag();
        morphData.putInt("Time", ImitatorConfig.IMITATOR_MORPH_TIME.get());
        morphData.putFloat("Health", sharedHealth);
        morphData.putFloat("MaxHealth", sharedMax);
        newMob.getPersistentData().put(ImitatorServantEvents.MORPH_TAG, morphData);
        spawnTransformRing(this, serverLevel);
        ForgeEventFactory.onLivingConvert(this, newMob);
    }

    public static boolean canConvertToServant(Mob form) {
        EntityType<?> servantType = ModIntegrationRegistry.IMITATOR_SERVANT.get();
        return servantType != null && ForgeEventFactory.canLivingConvert(form, (EntityType) servantType, timer -> {
        });
    }

    @Nullable
    public static ImitatorServant morphBack(Mob form, float sharedHealth, float sharedMax) {
        if (!(form.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        EntityType<?> servantType = ModIntegrationRegistry.IMITATOR_SERVANT.get();
        if (servantType == null) {
            return null;
        }
        Mob converted = form.convertTo((EntityType) servantType, true);
        if (!(converted instanceof ImitatorServant servant)) {
            return null;
        }
        copyOwnedState(form, servant);
        ForgeEventFactory.onFinalizeSpawn(servant, serverLevel,
                serverLevel.getCurrentDifficultyAt(servant.blockPosition()), MobSpawnType.CONVERSION, null, null);
        copyServantState(form, servant);
        copyExtras(form, servant);
        if (form.getType().is(ModTags.EntityTypes.POWERFUL_SERVANTS)) {
            servant.setCustomName(null);
        }
        AttributeInstance maxHealth = servant.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.setBaseValue(sharedMax);
        }
        servant.setHealth(sharedHealth);
        spawnTransformRing(form, serverLevel);
        serverLevel.playSound(null, form.getX(), form.getY(), form.getZ(), ImitatorSounds.IMITATOR_REVEAL.get(),
                form.getSoundSource(), 1.0F, 1.0F);
        ForgeEventFactory.onLivingConvert(form, servant);
        return servant;
    }

    private static void copyOwnedState(Mob from, Summoned to) {
        IOwned fromOwned = (IOwned) from;
        IOwned toOwned = (IOwned) to;
        toOwned.copyTrueOwner(fromOwned);
        LivingEntity owner = fromOwned.getTrueOwner();
        if (owner instanceof Player player && SEHelper.isGrounded(player, from)) {
            SEHelper.removeGroundedEntity(player, from);
            SEHelper.addGroundedEntity(player, to);
        }
        CompoundTag ownedData = new CompoundTag();
        fromOwned.saveOwnedData(ownedData);
        toOwned.readOwnedData(ownedData);
    }

    private static void copyServantState(Mob from, Summoned to) {
        IServant fromServant = (IServant) from;
        IServant toServant = (IServant) to;
        CompoundTag servantData = new CompoundTag();
        fromServant.saveServantData(servantData);
        toServant.readServantData(servantData);
    }

    private static void copyExtras(Mob from, Mob to) {
        to.setTarget(from.getTarget());
        for (MobEffectInstance effect : from.getActiveEffects()) {
            to.addEffect(new MobEffectInstance(effect));
        }
        for (String tag : from.getTags()) {
            to.addTag(tag);
        }
    }

    private static void spawnTransformRing(LivingEntity center, ServerLevel level) {
        for (int i = 0; i < 16; ++i) {
            level.sendParticles(ParticleTypes.CLOUD, center.getRandomX(0.5D), center.getRandomY(),
                    center.getRandomZ(0.5D), 1, 0.5D, 0.0D, 0.5D, 0.0D);
        }
        level.sendParticles(ParticleTypes.FLASH, center.getX(), center.getY(), center.getZ(), 1, 0.0D, 0.0D, 0.0D,
                0.0D);
    }

    class ImitatorMorphSpellGoal extends SpellcasterUseSpellGoal {

        @Override
        protected int getCastingTime() {
            return ImitatorConfig.IMITATOR_CAST_TIME.get();
        }

        @Override
        protected int getCastWarmupTime() {
            return ImitatorConfig.IMITATOR_CAST_TIME.get();
        }

        @Override
        protected int getCastingInterval() {
            return 200;
        }

        @Override
        protected void performSpellCasting() {
            ImitatorServant.this.startMorph();
        }

        @Override
        protected SoundEvent getSpellPrepareSound() {
            return ImitatorSounds.IMITATOR_PREPARE_MORPH.get();
        }

        @Override
        protected IllagerServantSpell getSpell() {
            return IllagerServantSpell.BLINDNESS;
        }
    }
}
