package com.k1sak1.goetyawaken.common.entities.ai.prophet;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.client.particles.GatherTrailParticleOption;
import com.Polarice3.Goety.client.particles.WindGatherParticleOption;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import com.Polarice3.Goety.common.entities.neutral.AbstractObsidianMonolith;
import com.Polarice3.Goety.common.entities.projectiles.HellBlast;
import com.Polarice3.Goety.common.entities.util.FireBlastTrap;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.nether.FireBlastSpell;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ai.aura.AuraEffect;
import com.k1sak1.goetyawaken.common.entities.ai.aura.IAuraUser;
import com.k1sak1.goetyawaken.common.entities.ally.ObsidianMonolithServant;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.Prophet;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.ProphetRoarGoal;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.ProphetSpell;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.ProphetSpellRotationGoal;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.RiftEye;
import com.k1sak1.goetyawaken.common.entities.projectiles.SulfurBeam;
import com.k1sak1.goetyawaken.common.entities.util.AuraCircle;
import com.k1sak1.goetyawaken.common.entities.util.FireRainEntity;
import com.k1sak1.goetyawaken.common.entities.util.AdvancedLightningTrap;
import com.k1sak1.goetyawaken.common.entities.util.RitualCircle;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.k1sak1.goetyawaken.utils.ProphetOffsets;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

public class ProphetCaster implements IAuraUser {

    public static final int AURA_STAGE1_COLOR = 0xFFEC00;
    public static final int AURA_STAGE2_COLOR = 0x860000;
    private static final int AURA_STAGE1_TICKS = 40;
    private static final int AURA_STAGE2_TICKS = 100;
    private static final float TRANSFORM_HEAL_RATIO = 0.005F;
    private static final int LIGHTNING_RING_INNER_BASE = 4;
    private static final double LIGHTNING_RING_INNER_RADIUS = 4.0D;
    private static final double LIGHTNING_RING_OUTER_RADIUS = 8.0D;
    private static final int LIGHTNING_RING_DELAY = 10;
    private static final int LIGHTNING_LINE_BASE_COUNT = 6;
    private static final double LIGHTNING_LINE_SPACING = 3.0D;
    private static final int LIGHTNING_LINE_WARN_STEP = 3;
    private static final double LIGHTNING_LINE_RANGE_BASE = 18.0D;
    private static final double LIGHTNING_LINE_RANGE_PER_DIFFICULTY = 4.0D;
    private static final int LIGHTNING_WARN_BASE = 40;
    private static final int LIGHTNING_WARN_PER_DIFFICULTY = 2;
    private static final float LIGHTNING_RADIUS_BASE = 3.0F;
    private static final float LIGHTNING_RADIUS_PER_DIFFICULTY = 0.3F;
    private static final int LIGHTNING_STORM_BASE_TICKS = 90;
    private static final int LIGHTNING_STORM_TICKS_PER_DIFFICULTY = 8;
    private static final int LIGHTNING_STORM_INTERVAL = 5;
    private static final double LIGHTNING_STORM_RADIUS = 18.0D;

    private final IProphet prophet;
    private final int[] spellCooldowns = new int[ProphetSpell.values().length];
    private int spellGlobalCool;
    private int roarCool;
    private int roarSpellTicks;
    private int bowCool;
    private int fightTick;
    private int regenTicks;
    private int ringBurstTicks = -1;
    private double ringBurstX;
    private double ringBurstY;
    private double ringBurstZ;
    private int ringBurstCount;
    private double ringBurstBaseAngle;
    private float ringBurstDamage;
    private float ringBurstRadius;
    private int ringBurstWarn;
    private int stormTicks = -1;
    private int stormClock;
    private float stormDamage;
    private float stormRadius;
    private int stormWarn;
    @Nullable
    private AbstractMonolith monolith;
    @Nullable
    private AuraCircle aura;
    private List<AuraEffect> stage1Aura;
    private List<AuraEffect> stage2Aura;

    public ProphetCaster(IProphet prophet) {
        this.prophet = prophet;
    }

    public IProphet master() {
        return this.prophet;
    }

    public Mob mob() {
        return this.prophet.prophetMob();
    }

    public void tick() {
        Mob mob = this.mob();
        if (mob.level().isClientSide) {
            return;
        }
        if (this.spellGlobalCool > 0) {
            --this.spellGlobalCool;
        }
        if (this.roarCool > 0) {
            --this.roarCool;
        }
        if (this.fightTick > 0 && mob.getTarget() == null) {
            --this.fightTick;
        }
        for (int i = 0; i < this.spellCooldowns.length; ++i) {
            if (this.spellCooldowns[i] > 0) {
                --this.spellCooldowns[i];
            }
        }
        if (this.bowCool > 0) {
            --this.bowCool;
        }
        if (this.roarSpellTicks > 0) {
            --this.roarSpellTicks;
        }
        if (this.prophet.prophetIsCasting() && !this.prophet.prophetIsPreaching()) {
            this.castHandParticles();
        }
        this.handleTransform();
        this.tickRegen(mob);
        this.updateMonolith();
        this.tickAura();
        this.tickLightningRing();
        this.tickLightningStorm();
    }

    private void tickRegen(Mob mob) {
        if (this.prophet.prophetDifficultyLevel() < 4 || mob.getHealth() >= mob.getMaxHealth()) {
            this.regenTicks = 0;
            return;
        }
        if (++this.regenTicks >= 20) {
            this.regenTicks = 0;
            mob.heal(1.0F);
        }
    }

    public int spellCooldown(ProphetSpell spell) {
        return this.spellCooldowns[spell.ordinal()];
    }

    public void setSpellCooldown(ProphetSpell spell, int cooldown) {
        this.spellCooldowns[spell.ordinal()] = cooldown;
    }

    public int globalCooldown() {
        return this.spellGlobalCool;
    }

    public void setGlobalCooldown(int cooldown) {
        this.spellGlobalCool = cooldown;
    }

    public int roarCooldown() {
        return this.roarCool;
    }

    public void setRoarCooldown(int cooldown) {
        this.roarCool = cooldown;
    }

    public int roarSpellTicks() {
        return this.roarSpellTicks;
    }

    public void setRoarSpellTicks(int ticks) {
        this.roarSpellTicks = ticks;
    }

    public int bowCooldown() {
        return this.bowCool;
    }

    public void setBowCooldown(int cooldown) {
        this.bowCool = cooldown;
    }

    public int fightTicks() {
        return this.fightTick;
    }

    public void setFightTicks(int ticks) {
        this.fightTick = ticks;
    }

    public int spellCooldownReduction() {
        return 20 + 5 * this.prophet.prophetDifficultyLevel();
    }

    public boolean canStartTransform() {
        Mob mob = this.mob();
        return !this.prophet.prophetIsSecondPhase() && !this.prophet.prophetIsTransforming()
                && mob.getHealth() <= mob.getMaxHealth() / 2.0F;
    }

    public void startTransform() {
        this.prophet.prophetSetTransforming(true);
        this.prophet.prophetSetTransformed(true);
        this.mob().goalSelector.getRunningGoals()
                .filter(wrapped -> wrapped.getGoal() instanceof ProphetSpellRotationGoal
                        || wrapped.getGoal() instanceof ProphetRoarGoal)
                .forEach(WrappedGoal::stop);
        this.mob().getNavigation().stop();
        this.prophet.prophetSetAnimation(IProphet.PROPHET_PRAY);
        this.mob().playSound(ModSounds.APOSTLE_PREPARE_SPELL.get(), 2.0F, 0.75F);
    }

    private void handleTransform() {
        if (!this.prophet.prophetIsTransforming()) {
            return;
        }
        Mob mob = this.mob();
        if (mob.isDeadOrDying()) {
            this.prophet.prophetSetTransforming(false);
            return;
        }
        mob.removeAllEffects();
        mob.getNavigation().stop();
        mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.6D, mob.onGround() ? 0.0D : 1.0D, 0.6D));
        mob.setHealth(Math.min(mob.getMaxHealth(), mob.getHealth() + TRANSFORM_HEAL_RATIO * mob.getMaxHealth()));
        if (!this.prophet.prophetIsAnimation(IProphet.PROPHET_PRAY)) {
            this.prophet.prophetSetAnimation(IProphet.PROPHET_PRAY);
        }
        this.faceTarget(mob);
        for (LivingEntity living : mob.level().getEntitiesOfClass(LivingEntity.class,
                mob.getBoundingBox().inflate(1.5D), Entity::isAlive)) {
            if (!MobUtil.areAllies(mob, living)) {
                this.barrier(living);
            }
        }
        if (mob.level() instanceof ServerLevel serverLevel) {
            ServerParticleUtil.windParticle(serverLevel, ColorUtil.DARK_RED, 1.0F, 0.75F, mob.getId(),
                    mob.position());
            ServerParticleUtil.windParticle(serverLevel, ColorUtil.DARK_RED, 2.0F, 0.25F, mob.getId(),
                    mob.position());
            if (mob.tickCount % 3 == 0) {
                double dx = (mob.getRandom().nextDouble() * 3.0D + 1.0D)
                        * (mob.getRandom().nextBoolean() ? 1.0D : -1.0D);
                double dz = (mob.getRandom().nextDouble() * 3.0D + 1.0D)
                        * (mob.getRandom().nextBoolean() ? 1.0D : -1.0D);
                serverLevel.sendParticles(new WindGatherParticleOption(
                        new ColorUtil(mob.getRandom().nextInt(3) == 0 ? ChatFormatting.DARK_RED : ChatFormatting.BLACK),
                        4, 0.15F, 90, mob.getId()), mob.getX() + dx, mob.getY() + mob.getBbHeight(),
                        mob.getZ() + dz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        if (mob.getHealth() >= mob.getMaxHealth()) {
            this.finishTransform();
        }
    }

    private void faceTarget(Mob mob) {
        LivingEntity target = mob.getTarget();
        if (target == null) {
            return;
        }
        float yaw = (float) Math.toDegrees(Math.atan2(target.getZ() - mob.getZ(), target.getX() - mob.getX())) - 90.0F;
        mob.setYRot(yaw);
        mob.yRotO = yaw;
        mob.setYHeadRot(yaw);
        mob.yHeadRotO = yaw;
        mob.yBodyRot = yaw;
        mob.yBodyRotO = yaw;
    }

    private void finishTransform() {
        Mob mob = this.mob();
        this.prophet.prophetSetTransforming(false);
        this.prophet.prophetSetStage(1);
        this.prophet.prophetSetAnimation(IProphet.PROPHET_IDLE);
        if (mob.level() instanceof ServerLevel serverLevel) {
            for (int k = 0; k < 60; ++k) {
                float f2 = mob.getRandom().nextFloat() * 4.0F;
                float f1 = mob.getRandom().nextFloat() * ((float) Math.PI * 2F);
                double d1 = net.minecraft.util.Mth.cos(f1) * f2;
                double d2 = 0.01D + mob.getRandom().nextDouble() * 0.5D;
                double d3 = net.minecraft.util.Mth.sin(f1) * f2;
                serverLevel.sendParticles(ParticleTypes.FLAME, mob.getX() + d1 * 0.1D, mob.getY() + 0.3D,
                        mob.getZ() + d3 * 0.1D, 0, d1, d2, d3, 0.25F);
            }
        }
        mob.playSound(ModSounds.SHOCK_CAST.get(), 2.0F, 0.6F);
    }

    private void barrier(Entity entity) {
        Mob mob = this.mob();
        double d0 = entity.getX() - mob.getX();
        double d1 = entity.getZ() - mob.getZ();
        double d2 = Math.max(d0 * d0 + d1 * d1, 0.001D);
        MobUtil.forcePush(entity, d0 / d2 * 1.0D, 0.05D, d1 / d2 * 1.0D);
    }

    public void resetCombatState() {
        this.roarSpellTicks = 0;
        this.spellGlobalCool = 0;
    }

    public int countOwnedSummons() {
        Mob mob = this.mob();
        return mob.level().getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(32.0D),
                living -> living.isAlive() && living instanceof com.Polarice3.Goety.api.entities.IOwned owned
                        && owned.getTrueOwner() == mob)
                .size();
    }

    public boolean isSpellAvailable(ProphetSpell spell) {
        if (this.spellCooldowns[spell.ordinal()] > 0) {
            return false;
        }
        return switch (spell) {
            case SUMMON -> this.countOwnedSummons() <= 2;
            case RIFT_EYE_WAVE -> this.prophet.prophetDifficultyLevel() >= 3;
            case BEAM -> this.prophet.prophetIsSecondPhase();
            default -> true;
        };
    }

    public boolean hasUsableSpell() {
        if (this.spellGlobalCool > 0) {
            return false;
        }
        for (ProphetSpell spell : ProphetSpell.values()) {
            if (this.isSpellAvailable(spell)) {
                return true;
            }
        }
        return false;
    }

    public float getRoarRadius() {
        Mob mob = this.mob();
        if (!this.prophet.prophetIsSecondPhase()) {
            return 3.0F;
        }
        if (mob.getHealth() < mob.getMaxHealth() / 2.0F) {
            return 6.0F;
        }
        if (mob.getHealth() < mob.getMaxHealth() / 4.0F) {
            return 4.5F;
        }
        return 3.0F;
    }

    public void castRoarSpell() {
        if (this.prophet.prophetIsSecondPhase()) {
            return;
        }
        FireBlastSpell spell = new FireBlastSpell();
        SpellStat stat = WandUtil.getStats(this.mob(), spell).setRadius(3.0D);
        spell.mobSpellResult(this.mob(), new ItemStack(ModItems.NETHER_STAFF.get()), stat);
    }

    public void spawnRoarTrap() {
        Mob mob = this.mob();
        if (mob.level() instanceof ServerLevel serverLevel) {
            FireBlastTrap trap = new FireBlastTrap(serverLevel, mob.getX(), mob.getY() + 0.25D, mob.getZ());
            trap.setOwner(mob);
            trap.setAreaOfEffect(this.getRoarRadius());
            serverLevel.addFreshEntity(trap);
        }
    }

    private void castHandParticles() {
        Mob mob = this.mob();
        if (!(mob.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        for (int side = 0; side < 2; ++side) {
            double modelX = side == 0 ? 4.0D : -4.0D;
            double jitterX = (mob.getRandom().nextDouble() - 0.5D) * 1.6D;
            double jitterY = (mob.getRandom().nextDouble() - 0.5D) * 1.6D;
            double jitterZ = (mob.getRandom().nextDouble() - 0.5D) * 1.6D;
            Vec3 pos = mob.position().add(ProphetOffsets.modelToWorldOffset(mob.yBodyRot, modelX + jitterX,
                    2.0D + jitterY, -6.0D + jitterZ));
            serverLevel.sendParticles(ModParticleTypes.CULT_SPELL.get(), pos.x, pos.y, pos.z, 0, 0.8F, 0.3F, 0.8F,
                    1.0F);
        }
    }

    public void roarGatherParticles() {
        Mob mob = this.mob();
        if (mob.level() instanceof ServerLevel serverLevel) {
            ServerParticleUtil.gatheringParticles(
                    new com.Polarice3.Goety.client.particles.GatherTrailParticleOption(ColorUtil.DARK_RED,
                            mob.position().add(0, mob.getBbHeight() / 2.0D, 0)),
                    mob, serverLevel, 2);
        }
    }

    public void castFireRain() {
        Mob mob = this.mob();
        LivingEntity target = mob.getTarget();
        if (!(mob.level() instanceof ServerLevel serverLevel) || target == null) {
            return;
        }
        int difficulty = this.prophet.prophetDifficultyLevel();
        float radius = 3.5F + 0.2F * difficulty;
        int duration = (int) ((3.5F + difficulty) * 20.0F);
        float atkScale = mob.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)
                ? (float) (mob.getAttributeValue(Attributes.ATTACK_DAMAGE) / 4.0D)
                : 1.0F;
        float arrowDamage = (4.0F + difficulty) * atkScale;
        BlockPos ground = Prophet.findGround(serverLevel, target.getX(), target.getY() + 1.0D, target.getZ());
        FireRainEntity rain = new FireRainEntity(ModEntityType.FIRE_RAIN.get(), serverLevel);
        rain.setup(ground.getX() + 0.5D, ground.getY(), ground.getZ() + 0.5D, radius, duration, arrowDamage, mob);
        serverLevel.addFreshEntity(rain);
        mob.playSound(ModSounds.APOSTLE_CAST_SPELL.get(), 2.0F, 0.9F);
    }

    public void castLightningTraps() {
        Mob mob = this.mob();
        LivingEntity target = mob.getTarget();
        if (!(mob.level() instanceof ServerLevel serverLevel) || target == null) {
            return;
        }
        int difficulty = this.prophet.prophetDifficultyLevel();
        float damage = (float) (mob.getAttributeValue(Attributes.ATTACK_DAMAGE) + difficulty) * 1.25F;
        float radius = LIGHTNING_RADIUS_BASE + LIGHTNING_RADIUS_PER_DIFFICULTY * difficulty;
        int warn = LIGHTNING_WARN_BASE + LIGHTNING_WARN_PER_DIFFICULTY * difficulty;
        double dx = target.getX() - mob.getX();
        double dz = target.getZ() - mob.getZ();
        double range = LIGHTNING_LINE_RANGE_BASE + LIGHTNING_LINE_RANGE_PER_DIFFICULTY * difficulty;
        boolean lineAllowed = dx * dx + dz * dz <= range * range;
        int pattern = lineAllowed ? mob.getRandom().nextInt(3) : mob.getRandom().nextInt(2) * 2;
        switch (pattern) {
            case 0 -> this.castRingTraps(serverLevel, mob, target, difficulty, damage, radius, warn);
            case 1 -> this.castLineTraps(serverLevel, mob, target, difficulty, damage, radius, warn);
            default -> this.castStormTraps(serverLevel, mob, difficulty, damage, radius, warn);
        }
        mob.playSound(ModSounds.APOSTLE_PREPARE_SPELL.get(), 1.5F, 1.2F);
    }

    private void castRingTraps(ServerLevel level, Mob mob, LivingEntity target, int difficulty, float damage,
            float radius, int warn) {
        int inner = LIGHTNING_RING_INNER_BASE + difficulty / 2;
        double baseAngle = mob.getRandom().nextDouble() * Math.PI * 2.0D;
        this.spawnTrapRing(level, mob, target.getX(), target.getY(), target.getZ(), inner,
                LIGHTNING_RING_INNER_RADIUS, baseAngle, damage, radius, warn);
        this.ringBurstTicks = LIGHTNING_RING_DELAY;
        this.ringBurstX = target.getX();
        this.ringBurstY = target.getY();
        this.ringBurstZ = target.getZ();
        this.ringBurstCount = inner * 2;
        this.ringBurstBaseAngle = baseAngle + Math.PI / (inner * 2);
        this.ringBurstDamage = damage;
        this.ringBurstRadius = radius;
        this.ringBurstWarn = warn;
    }

    private void castLineTraps(ServerLevel level, Mob mob, LivingEntity target, int difficulty, float damage,
            float radius, int warn) {
        double dx = target.getX() - mob.getX();
        double dz = target.getZ() - mob.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 1.0E-3D) {
            return;
        }
        double nx = dx / distance;
        double nz = dz / distance;
        int count = LIGHTNING_LINE_BASE_COUNT + difficulty * 2;
        for (int i = 0; i < count; ++i) {
            double travel = LIGHTNING_LINE_SPACING * (i + 1);
            this.spawnLightningTrap(level, mob, mob.getX() + nx * travel, Math.max(mob.getY(), target.getY()),
                    mob.getZ() + nz * travel, damage, radius, warn + i * LIGHTNING_LINE_WARN_STEP);
        }
    }

    private void castStormTraps(ServerLevel level, Mob mob, int difficulty, float damage, float radius, int warn) {
        this.stormTicks = LIGHTNING_STORM_BASE_TICKS + LIGHTNING_STORM_TICKS_PER_DIFFICULTY * difficulty;
        this.stormClock = 0;
        this.stormDamage = damage;
        this.stormRadius = radius;
        this.stormWarn = warn;
    }

    private void tickLightningRing() {
        if (this.ringBurstTicks < 0) {
            return;
        }
        if (!this.mob().isAlive()) {
            this.ringBurstTicks = -1;
            return;
        }
        if (--this.ringBurstTicks > 0) {
            return;
        }
        this.ringBurstTicks = -1;
        if (!(this.mob().level() instanceof ServerLevel level)) {
            return;
        }
        this.spawnTrapRing(level, this.mob(), this.ringBurstX, this.ringBurstY, this.ringBurstZ,
                this.ringBurstCount, LIGHTNING_RING_OUTER_RADIUS, this.ringBurstBaseAngle,
                this.ringBurstDamage, this.ringBurstRadius, this.ringBurstWarn);
    }

    private void tickLightningStorm() {
        if (this.stormTicks < 0) {
            return;
        }
        if (this.stormTicks == 0 || !this.mob().isAlive()) {
            this.stormTicks = -1;
            return;
        }
        --this.stormTicks;
        if (++this.stormClock % LIGHTNING_STORM_INTERVAL != 0) {
            return;
        }
        Mob mob = this.mob();
        if (!(mob.level() instanceof ServerLevel level)) {
            this.stormTicks = -1;
            return;
        }
        int strikes = 1 + mob.getRandom().nextInt(2);
        for (int i = 0; i < strikes; ++i) {
            double angle = mob.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(mob.getRandom().nextDouble()) * LIGHTNING_STORM_RADIUS;
            this.spawnLightningTrap(level, mob, mob.getX() + Math.cos(angle) * distance, mob.getY() + 4.0D,
                    mob.getZ() + Math.sin(angle) * distance, this.stormDamage, this.stormRadius, this.stormWarn);
        }
    }

    private void spawnTrapRing(ServerLevel level, Mob mob, double cx, double cy, double cz, int count,
            double ringRadius, double baseAngle, float damage, float radius, int warn) {
        for (int i = 0; i < count; ++i) {
            double angle = baseAngle + i * Math.PI * 2.0D / count;
            this.spawnLightningTrap(level, mob, cx + Math.cos(angle) * ringRadius, cy,
                    cz + Math.sin(angle) * ringRadius, damage, radius, warn);
        }
    }

    private void spawnLightningTrap(ServerLevel level, Mob mob, double x, double y, double z, float damage,
            float radius, int warn) {
        BlockPos ground = Prophet.findGround(level, x, y + 1.0D, z);
        AdvancedLightningTrap trap = new AdvancedLightningTrap(level, ground.getX() + 0.5D, ground.getY(),
                ground.getZ() + 0.5D);
        trap.setOwner(mob);
        trap.setDuration(warn);
        trap.setDamage(damage);
        trap.setBlastRadius(radius);
        int difficulty = this.prophet.prophetDifficultyLevel();
        trap.setChainMode(difficulty >= 3);
        trap.setLingeringMode(difficulty >= 4);
        level.addFreshEntity(trap);
    }

    public void castRiftEyeWave() {
        Mob mob = this.mob();
        LivingEntity target = mob.getTarget();
        if (!(mob.level() instanceof ServerLevel serverLevel) || target == null) {
            return;
        }
        BlockPos ground = Prophet.findGround(serverLevel, target.getX(), target.getY() + 1.0D, target.getZ());
        RiftEye eye = new RiftEye(ModEntityType.RIFT_EYE.get(), serverLevel);
        eye.setPos(ground.getX() + 0.5D, ground.getY() + 0.05D, ground.getZ() + 0.5D);
        eye.setOwner(mob);
        eye.setFacingDir(new Vec3(0.0D, 1.0D, 0.0D));
        serverLevel.addFreshEntity(eye);
        mob.playSound(ModSounds.WALL_SPAWN.get(), 1.5F, 0.7F);
    }

    public void castHaloBlast(int haloIndex) {
        Mob mob = this.mob();
        LivingEntity target = mob.getTarget();
        if (target == null) {
            return;
        }
        float time = switch (haloIndex) {
            case 0 -> ProphetOffsets.HALO1_TIME;
            case 1 -> ProphetOffsets.HALO2_TIME;
            case 2 -> ProphetOffsets.HALO3_TIME;
            default -> ProphetOffsets.HALO4_TIME;
        };
        Vec3 spawn = this.prophet.prophetHaloWorldPos(haloIndex, time);
        Vec3 dir = target.getEyePosition().subtract(spawn);
        if (dir.lengthSqr() < 1.0E-6D) {
            return;
        }
        dir = dir.normalize();
        if (mob.level() instanceof ServerLevel serverLevel) {
            ServerParticleUtil.gatheringParticles(
                    new com.Polarice3.Goety.client.particles.GatherTrailParticleOption(ColorUtil.DARK_RED, spawn), mob,
                    serverLevel, 4);
            serverLevel.sendParticles(ParticleTypes.FLAME, spawn.x, spawn.y, spawn.z, 8, 0.15D, 0.15D, 0.15D, 0.05D);
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, spawn.x, spawn.y, spawn.z, 4, 0.1D, 0.1D, 0.1D,
                    0.02D);
        }
        HellBlast blast = new HellBlast(mob, dir.x, dir.y, dir.z, mob.level());
        blast.setPos(spawn.x, spawn.y, spawn.z);
        blast.setDamage((float) (mob.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5D));
        blast.setExtraDamage(this.prophet.prophetDifficultyLevel());
        mob.level().addFreshEntity(blast);
        mob.playSound(com.k1sak1.goetyawaken.init.ModSounds.PROPHET_IDLE.get(), 1.0F, 1.4F);
    }

    public void spawnSulfurBeam() {
        Mob mob = this.mob();
        if (!(mob.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        SulfurBeam beam = new SulfurBeam(ModEntityType.SULFUR_BEAM.get(), serverLevel);
        beam.setOwner(mob);
        beam.alignToOwner();
        serverLevel.addFreshEntity(beam);
        mob.playSound(ModSounds.APOSTLE_CAST_SPELL.get(), 2.0F, 0.7F);
    }

    @Nullable
    public AbstractMonolith monolith() {
        return this.monolith;
    }

    public void setMonolith(@Nullable AbstractMonolith monolith) {
        this.monolith = monolith;
    }

    private void updateMonolith() {
        Mob mob = this.mob();
        if (this.monolith != null && (!this.monolith.isAlive() || this.monolith.isRemoved())) {
            this.monolith = null;
        }
        if (this.monolith == null) {
            List<AbstractMonolith> list = mob.level().getEntitiesOfClass(AbstractMonolith.class,
                    mob.getBoundingBox().inflate(64.0D, 8.0D, 64.0D),
                    monolith -> monolith.isAlive() && this.prophet.prophetAcceptsMonolith(monolith));
            if (!list.isEmpty()) {
                this.monolith = list.get(0);
            }
        }
    }

    public static void empower(AbstractMonolith monolith) {
        if (monolith instanceof AbstractObsidianMonolith obsidian) {
            obsidian.empowered = 10;
        } else if (monolith instanceof ObsidianMonolithServant servant) {
            servant.empowered = 10;
        }
    }

    @Override
    public LivingEntity auraMob() {
        return this.mob();
    }

    @Override
    public AuraCircle auraCircle() {
        return this.aura;
    }

    @Override
    public void setAuraCircle(AuraCircle circle) {
        this.aura = circle;
    }

    @Override
    public int auraColor() {
        return this.prophet.prophetIsSecondPhase() ? AURA_STAGE2_COLOR : AURA_STAGE1_COLOR;
    }

    @Override
    public int auraStyle() {
        return RitualCircle.STYLE_PROPHET;
    }

    @Override
    public List<AuraEffect> auraEnemyEffects() {
        if (this.prophet.prophetIsSecondPhase()) {
            if (this.stage2Aura == null) {
                this.stage2Aura = List.of(
                        new AuraEffect(GoetyEffects.BURN_HEX.get(), AURA_STAGE2_TICKS, 0, false, false),
                        new AuraEffect(GoetyEffects.FLAMMABLE.get(), AURA_STAGE2_TICKS, 0, false, false));
            }
            return this.stage2Aura;
        }
        if (this.stage1Aura == null) {
            this.stage1Aura = List.of(
                    new AuraEffect(GoetyEffects.FLAMMABLE.get(), AURA_STAGE1_TICKS, 0, false, false));
        }
        return this.stage1Aura;
    }
}
