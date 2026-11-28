package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.common.effects.brew.BrewEffectInstance;
import com.Polarice3.Goety.common.entities.projectiles.AcidPool;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.init.ModSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WitchPotionPool extends AcidPool {

    public static final byte POISON = 0;
    public static final byte BREW = 1;
    public static final byte RESIDUE = 2;

    private static final int EQUIPMENT_DAMAGE = 2;
    private static final int BREW_REAPPLY_TICKS = 20;
    private static final EquipmentSlot[] DAMAGE_SLOTS = { EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };

    private static final EntityDataAccessor<Byte> DATA_SUBTYPE = SynchedEntityData.defineId(WitchPotionPool.class,
            EntityDataSerializers.BYTE);

    private final List<BrewEffectInstance> brewEffects = new ArrayList<>();
    private final Map<LivingEntity, Integer> brewVictims = new HashMap<>();
    @Nullable
    private MobEffectInstance poison;

    private float startRadius;
    private float targetRadius;
    private int growTicks;
    private int growAge;

    public WitchPotionPool(EntityType<? extends WitchPotionPool> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.getEntityData().define(DATA_SUBTYPE, POISON);
    }

    public byte getSubType() {
        return this.getEntityData().get(DATA_SUBTYPE);
    }

    public void setSubType(byte subType) {
        this.getEntityData().set(DATA_SUBTYPE, subType);
    }

    public void initPoison(float start, float target, int ticks, int life, float damage, int color,
            MobEffectInstance effect) {
        this.setSubType(POISON);
        this.setPotion(Potions.EMPTY);
        if (effect != null) {
            this.addEffect(effect);
        }
        this.setColor(color);
        this.setRadius(start);
        this.setDamage(damage);
        this.setInvTime(-1);
        this.setDuration(life);
        this.setSoundEvent(ModSounds.BREW_POOL_ACID.get());
        this.setExplodeEffect(true);
        this.startRadius = start;
        this.targetRadius = target;
        this.growTicks = ticks;
        this.growAge = 0;
    }

    public void initBrew(float radius, int life, float damage, int color, MobEffectInstance effect) {
        this.setSubType(BREW);
        this.setPotion(Potions.EMPTY);
        if (effect != null) {
            this.addEffect(effect);
        }
        this.setColor(color);
        this.setRadius(radius);
        this.setDamage(damage);
        this.setInvTime(-1);
        this.setDuration(life);
        this.setSoundEvent(ModSounds.BREW_POOL_ACID.get());
        this.setExplodeEffect(true);
        this.growTicks = 0;
    }

    public void setPoison(@Nullable MobEffectInstance effect) {
        this.poison = effect;
    }

    public void addBrewEffect(BrewEffectInstance effect) {
        this.brewEffects.add(effect);
    }

    public List<BrewEffectInstance> getBrewEffects() {
        return this.brewEffects;
    }

    @Override
    public void poolTick() {
        int tick = this.tickCount;
        if (!this.brewEffects.isEmpty() && tick % 5 == 0) {
            this.tickBrewEffects();
        }
        if (tick % 10 != 0) {
            return;
        }
        if (this.getSubType() == POISON) {
            this.tickPoison();
        }
        if (this.getDamage() > 0.0F) {
            super.poolTick();
        }
    }

    private void tickPoison() {
        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox())) {
            if (!this.canAffect(target) || !this.inRadius(target)) {
                continue;
            }
            if (this.poison != null) {
                target.addEffect(new MobEffectInstance(this.poison), this);
            }
            for (EquipmentSlot slot : DAMAGE_SLOTS) {
                ItemStack stack = target.getItemBySlot(slot);
                if (stack.isDamageableItem()) {
                    stack.hurtAndBreak(EQUIPMENT_DAMAGE, target, entity -> entity.broadcastBreakEvent(slot));
                }
            }
        }
    }

    private void tickBrewEffects() {
        int tick = this.tickCount;
        this.brewVictims.entrySet().removeIf(entry -> tick >= entry.getValue() || !entry.getKey().isAlive());
        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox())) {
            if (!this.canAffect(target) || !this.inRadius(target)) {
                continue;
            }
            Integer next = this.brewVictims.get(target);
            if (next != null && tick < next) {
                continue;
            }
            this.brewVictims.put(target, tick + BREW_REAPPLY_TICKS);
            for (BrewEffectInstance instance : this.brewEffects) {
                if (instance.getEffect().canLinger()) {
                    instance.getEffect().applyInstantenousEffect(this, this.getOwner(), target,
                            instance.getAmplifier(), 0.5D);
                }
            }
        }
    }

    private boolean canAffect(LivingEntity target) {
        if (!target.isAffectedByPotions() || !EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(target)) {
            return false;
        }
        LivingEntity owner = this.getOwner();
        return owner == null || (target != owner && !MobUtil.areAllies(owner, target));
    }

    private boolean inRadius(LivingEntity target) {
        float radius = this.radius();
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        return dx * dx + dz * dz <= (double) (radius * radius);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("SubType", this.getSubType());
        if (!this.brewEffects.isEmpty()) {
            ListTag list = new ListTag();
            for (BrewEffectInstance instance : this.brewEffects) {
                list.add(instance.save(new CompoundTag()));
            }
            tag.put("BrewEffects", list);
        }
        if (this.poison != null) {
            tag.put("Poison", this.poison.save(new CompoundTag()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setSubType(tag.getByte("SubType"));
        if (tag.contains("BrewEffects", 9)) {
            ListTag list = tag.getList("BrewEffects", 10);
            for (int i = 0; i < list.size(); i++) {
                BrewEffectInstance instance = BrewEffectInstance.load(list.getCompound(i));
                if (instance != null) {
                    this.brewEffects.add(instance);
                }
            }
        }
        if (tag.contains("Poison", 10)) {
            this.poison = MobEffectInstance.load(tag.getCompound("Poison"));
        }
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide && this.growTicks > 0 && this.growAge < this.growTicks) {
            this.growAge++;
            float progress = this.growAge / (float) this.growTicks;
            this.setRadius(this.startRadius + (this.targetRadius - this.startRadius) * progress);
        }
        super.tick();
        if (this.level() instanceof ServerLevel server && this.tickCount % 2 == 0) {
            this.spawnPoolParticles(server);
        }
    }

    private void spawnPoolParticles(ServerLevel server) {
        int color = this.getColor();
        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        float radius = this.radius();
        for (int i = 0; i < 10; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(this.random.nextDouble()) * radius;
            double x = this.getX() + Math.cos(angle) * distance;
            double z = this.getZ() + Math.sin(angle) * distance;
            server.sendParticles(new DustParticleOptions(new Vector3f(red, green, blue), 1.0F), x,
                    this.getY() + 0.1D + this.random.nextDouble() * 0.15D, z, 1, 0.0D, 0.01D, 0.0D, 0.0D);
            if (this.random.nextFloat() < 0.35F) {
                server.sendParticles(ParticleTypes.WITCH, x, this.getY() + 0.15D, z, 1, 0.0D, 0.02D, 0.0D, 0.0D);
            }
        }
    }
}
