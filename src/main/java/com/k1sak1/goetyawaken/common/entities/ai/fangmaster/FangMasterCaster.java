package com.k1sak1.goetyawaken.common.entities.ai.fangmaster;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.projectiles.Fangs;
import com.Polarice3.Goety.common.entities.projectiles.MasterFangs;
import com.Polarice3.Goety.common.entities.projectiles.Spike;
import com.Polarice3.Goety.init.ModSounds;
import com.k1sak1.goetyawaken.common.entities.ai.aura.AuraEffect;
import com.k1sak1.goetyawaken.common.entities.ai.aura.IAuraUser;
import com.k1sak1.goetyawaken.common.entities.util.FangTrap;
import com.k1sak1.goetyawaken.common.entities.util.RitualCircle;
import com.k1sak1.goetyawaken.common.entities.util.AuraCircle;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FangMasterCaster implements IAuraUser {

    public static final int MAX_TRAPS = 16;
    private static final int AURA_EFFECT_DURATION = 10;

    private final IFangMaster master;
    private int globalCooldown;
    private int cachedTrapCount;
    private int cachedArmedTrapCount;
    private int trapCacheTick = -1;
    private boolean cachedBossGround;
    private int groundCacheTick = -1;
    private final int[] cooldowns = new int[FangMasterSpell.values().length];
    private FangMasterSpell lastSpell = FangMasterSpell.NONE;
    private final List<FangMasterSpell> bag = new ArrayList<>();
    private String bagKey = "";
    private final ArrayDeque<FangMasterPatterns.FangSpawn> pending = new ArrayDeque<>();
    @Nullable
    private RitualCircle activeRitual;
    private boolean activeRitualAtTarget;
    @Nullable
    private AuraCircle aura;
    private List<AuraEffect> soulBurnEffects;
    private FangMasterSpell casting;
    private int castTick;

    public FangMasterCaster(IFangMaster master) {
        this.master = master;
    }

    public IFangMaster master() {
        return this.master;
    }

    public Mob mob() {
        return this.master.fangMasterMob();
    }

    public int difficulty() {
        return this.master.fangMasterDifficulty();
    }

    public float attackScale() {
        return this.master.getAttackScale();
    }

    public float extraDamage() {
        return this.master.getExtraDamage();
    }

    public float fangDamage() {
        return this.master.getFangDamage();
    }

    public int fangExtraDamage() {
        return this.master.getFangExtraDamage();
    }

    public float trapExtraDamage() {
        return this.master.getTrapExtraDamage();
    }

    public float spikeExtraDamage() {
        return this.master.getSpikeExtraDamage();
    }

    public float summonDamage() {
        return this.master.getSummonDamage();
    }

    public boolean isCasting() {
        return this.casting != null;
    }

    public FangMasterSpell castingSpell() {
        return this.casting;
    }

    public int globalCooldown() {
        return this.globalCooldown;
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
        return AuraCircle.GOLD_COLOR;
    }

    @Override
    public List<AuraEffect> auraEnemyEffects() {
        if (this.soulBurnEffects == null) {
            this.soulBurnEffects = List.of(
                    new AuraEffect(GoetyEffects.SOUL_BURN.get(), AURA_EFFECT_DURATION, 0, false, false));
        }
        return this.soulBurnEffects;
    }

    public boolean canStart() {
        Mob mob = this.mob();
        if (this.casting != null || this.globalCooldown > 0 || this.master.fangMasterIsCelebrating()) {
            return false;
        }
        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        int level = this.master.fangMasterDifficulty();
        boolean airborne = this.isTargetAirborne();
        for (FangMasterSpell spell : FangMasterSpell.values()) {
            if (this.isSpellAvailable(spell, level, airborne)) {
                return true;
            }
        }
        return false;
    }

    public void begin() {
        Mob mob = this.mob();
        FangMasterSpell spell = this.selectSpell();
        if (spell == FangMasterSpell.NONE) {
            return;
        }
        this.pending.clear();
        this.casting = spell;
        this.castTick = 0;
        this.master.fangMasterSetActiveSpell(spell);
        this.master.fangMasterSetCasting(true);
        int level = this.master.fangMasterDifficulty();
        this.globalCooldown = spell.duration + 30;
        this.cooldowns[spell.ordinal()] = Math.max(1, Math.round(spell.cooldown * (1.0F - 0.05F * level)));
        this.spawnSpellCircle(spell);
        mob.getNavigation().stop();
        if (spell == FangMasterSpell.SHADOW_FANG) {
            FangMasterPatterns.spawnShadowFangs(this);
        }
        if (spell == FangMasterSpell.VEX || spell == FangMasterSpell.SERPENT) {
            mob.playSound(ModSounds.PREPARE_SUMMON.get(), 1.0F, 0.8F);
        } else if (spell == FangMasterSpell.SHADOW_FANG) {
            mob.playSound(ModSounds.MASTER_FANG_SUMMON.get(), 1.0F, 0.8F);
        } else {
            mob.playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.0F, 0.8F);
        }
    }

    public void abort() {
        if (this.casting == null) {
            return;
        }
        if (this.castTick <= this.casting.castFrame && this.activeRitual != null && this.activeRitual.isAlive()) {
            this.activeRitual.discard();
        }
        this.stop();
    }

    private void stop() {
        this.casting = null;
        this.castTick = 0;
        this.activeRitual = null;
        this.activeRitualAtTarget = false;
        this.master.fangMasterSetActiveSpell(FangMasterSpell.NONE);
        this.master.fangMasterSetCasting(false);
    }

    public void tick() {
        this.tickAura();
        if (this.globalCooldown > 0) {
            --this.globalCooldown;
        }
        for (int i = 0; i < this.cooldowns.length; i++) {
            if (this.cooldowns[i] > 0) {
                --this.cooldowns[i];
            }
        }
        if (this.casting != null) {
            ++this.castTick;
            FangMasterSpell spell = this.casting;
            if (spell == FangMasterSpell.SERPENT) {
                FangMasterPatterns.serpentWave(this, this.castTick);
            }
            if (this.castTick == spell.castFrame) {
                this.alignRitualToTarget();
                FangMasterPatterns.cast(this, spell);
                this.mob().playSound(SoundEvents.EVOKER_CAST_SPELL, 1.0F, 0.8F);
            }
            if (this.castTick >= spell.duration) {
                this.stop();
            }
        }
        this.drainPending();
    }

    public FangMasterSpell selectSpell() {
        LivingEntity target = this.mob().getTarget();
        if (target == null) {
            return FangMasterSpell.NONE;
        }
        int level = this.master.fangMasterDifficulty();
        double distance = this.mob().distanceTo(target);
        boolean far = !target.onGround() || distance > 8.0D;
        boolean close = distance < 2.5D;
        boolean airborne = this.isTargetAirborne();
        String key = level + ":" + far + ":" + close;
        if (!key.equals(this.bagKey)) {
            this.bag.clear();
            this.bagKey = key;
        }
        if (this.bag.isEmpty()) {
            this.rebuildBag(level, close, far, airborne);
        }
        FangMasterSpell spell = this.pollAvailableSpell(level, airborne);
        if (spell == FangMasterSpell.NONE) {
            this.rebuildBag(level, close, far, airborne);
            spell = this.pollAvailableSpell(level, airborne);
        }
        if (spell != FangMasterSpell.NONE) {
            this.lastSpell = spell;
        }
        return spell;
    }

    private FangMasterSpell pollAvailableSpell(int level, boolean airborne) {
        while (!this.bag.isEmpty()) {
            FangMasterSpell spell = this.bag.remove(0);
            if (this.isSpellAvailable(spell, level, airborne)) {
                return spell;
            }
        }
        return FangMasterSpell.NONE;
    }

    private void rebuildBag(int level, boolean close, boolean far, boolean airborne) {
        for (FangMasterSpell spell : FangMasterSpell.values()) {
            if (!this.isSpellAvailable(spell, level, airborne)) {
                continue;
            }
            int weight = 1;
            if (spell == FangMasterSpell.SWORD && far) {
                weight = 4;
            }
            if (spell == FangMasterSpell.SHADOW_FANG) {
                weight = 4;
            }
            if (close && (spell == FangMasterSpell.RING || spell == FangMasterSpell.SOW
                    || spell == FangMasterSpell.VORTEX || spell == FangMasterSpell.SPIKES)) {
                weight = 4;
            }
            for (int i = 0; i < weight; i++) {
                this.bag.add(spell);
            }
        }
        Collections.shuffle(this.bag, new java.util.Random(this.mob().getRandom().nextLong()));
        if (this.bag.stream().anyMatch(spell -> spell != this.lastSpell)) {
            this.bag.removeIf(spell -> spell == this.lastSpell);
        }
    }

    private boolean isSpellAvailable(FangMasterSpell spell, int level, boolean airborne) {
        if (spell == FangMasterSpell.NONE || spell.unlock > level) {
            return false;
        }
        if (this.cooldowns[spell.ordinal()] > 0) {
            return false;
        }
        if (!this.bossHasGround() && isBossGroundFang(spell)) {
            return false;
        }
        if (airborne && spell != FangMasterSpell.SHADOW_FANG && spell != FangMasterSpell.SWORD
                && spell != FangMasterSpell.VEX) {
            return false;
        }
        if (spell == FangMasterSpell.SHADOW_FANG && !airborne) {
            return false;
        }
        if (spell == FangMasterSpell.SOW && this.countTraps() > MAX_TRAPS) {
            return false;
        }
        if (spell == FangMasterSpell.HARVEST && !this.hasArmedTrap()) {
            return false;
        }
        LivingEntity target = this.mob().getTarget();
        if (target != null) {
            double distance = this.mob().distanceTo(target);
            if (spell == FangMasterSpell.RING && distance > 7.5D) {
                return false;
            }
            if (spell == FangMasterSpell.SPIKES && distance > 9.5D) {
                return false;
            }
        }
        return true;
    }

    private static boolean isBossGroundFang(FangMasterSpell spell) {
        return switch (spell) {
            case RING, LINE, SOW, SERPENT, TRIDENT, SQUARE, TRIANGLE, VORTEX, SPIKES -> true;
            default -> false;
        };
    }

    private boolean isTargetAirborne() {
        LivingEntity target = this.mob().getTarget();
        if (target == null || target.onGround()) {
            return false;
        }
        BlockPos ground = this.groundAt(target.getX(), target.getZ(), target.getY());
        return ground == null || target.getY() - ground.getY() > 1.5D;
    }

    private void spawnSpellCircle(FangMasterSpell spell) {
        FangMasterCircles.Style style = FangMasterCircles.forSpell(spell);
        if (style == null) {
            return;
        }
        Mob mob = this.mob();
        RitualCircle circle = new RitualCircle(mob.level());
        if (style.atTarget()) {
            LivingEntity target = mob.getTarget();
            if (target != null) {
                circle.setPos(target.getX(), target.getY(), target.getZ());
            } else {
                circle.setPos(mob.getX(), mob.getY(), mob.getZ());
            }
        } else {
            circle.setPos(mob.getX(), mob.getY(), mob.getZ());
        }
        circle.setOwner(mob);
        circle.setColor(style.color());
        circle.setAlpha(style.alpha());
        circle.setScale(style.scale());
        circle.setExpandTicks(style.expandTicks());
        circle.setLifespan(spell.duration + style.extraLifespan());
        circle.setFollowOwner(style.follow());
        circle.setSpinSpeed(style.spinSpeed());
        mob.level().addFreshEntity(circle);
        this.activeRitual = circle;
        this.activeRitualAtTarget = style.atTarget();
    }

    public void alignRitualToTarget() {
        if (this.activeRitual == null || !this.activeRitualAtTarget || !this.activeRitual.isAlive()) {
            return;
        }
        LivingEntity target = this.mob().getTarget();
        if (target != null) {
            this.activeRitual.setPos(target.getX(), target.getY(), target.getZ());
            this.activeRitualAtTarget = false;
        }
    }

    public void enqueue(List<FangMasterPatterns.FangSpawn> spawns) {
        this.pending.addAll(spawns);
    }

    public void enqueue(FangMasterPatterns.FangSpawn spawn) {
        this.pending.addLast(spawn);
    }

    @Nullable
    public BlockPos groundAt(double x, double z, double refY) {
        Mob mob = this.mob();
        BlockPos.MutableBlockPos mut = BlockPos.containing(x, refY + 2.0D, z).mutable();
        for (int i = 0; i < 10; i++) {
            BlockPos below = mut.below();
            if (mob.level().getBlockState(below).isFaceSturdy(mob.level(), below, Direction.UP)) {
                return mut.immutable();
            }
            mut.move(0, -1, 0);
        }
        return null;
    }

    private boolean bossHasGround() {
        Mob mob = this.mob();
        if (this.groundCacheTick != mob.tickCount) {
            this.groundCacheTick = mob.tickCount;
            this.cachedBossGround = this.groundAt(mob.getX(), mob.getZ(), mob.getY()) != null;
        }
        return this.cachedBossGround;
    }

    public void placeFang(FangMasterPatterns.FangSpawn spawn) {
        BlockPos ground = this.groundAt(spawn.x(), spawn.z(), spawn.refY());
        if (ground == null) {
            return;
        }
        Mob mob = this.mob();
        double x = ground.getX() + 0.5D;
        double z = ground.getZ() + 0.5D;
        double y = ground.getY();
        if (spawn.master()) {
            MasterFangs fang = new MasterFangs(mob.level(), x, y, z, spawn.yaw(), spawn.warmup(), mob);
            fang.setDamage(this.master.getFangExtraDamage());
            mob.level().addFreshEntity(fang);
        } else {
            Fangs fang = new Fangs(mob.level(), x, y, z, spawn.yaw(), spawn.warmup(), mob);
            fang.setDamage(this.master.getFangExtraDamage());
            if (spawn.lifeTicks() >= 0) {
                fang.lifeTicks = spawn.lifeTicks();
            }
            mob.level().addFreshEntity(fang);
        }
    }

    public void placeSpike(double x, double z, double refY, float yaw, int warmup) {
        BlockPos ground = this.groundAt(x, z, refY);
        if (ground == null) {
            return;
        }
        Mob mob = this.mob();
        Spike spike = new Spike(mob.level(), ground.getX() + 0.5D, ground.getY(), ground.getZ() + 0.5D, yaw, warmup,
                mob);
        spike.setExtraDamage(this.master.getSpikeExtraDamage());
        spike.lifeTicks = 240;
        mob.level().addFreshEntity(spike);
    }

    public void placeTrap(double x, double z, double refY, float yaw) {
        BlockPos ground = this.groundAt(x, z, refY);
        if (ground == null) {
            return;
        }
        Mob mob = this.mob();
        FangTrap trap = new FangTrap(mob.level(), x, ground.getY(), z);
        trap.setOwner(mob);
        trap.setExtraDamage(this.master.getTrapExtraDamage());
        trap.setDuration(600);
        trap.setYRot(yaw);
        trap.yRotO = yaw;
        mob.level().addFreshEntity(trap);
    }

    private void drainPending() {
        if (this.pending.isEmpty()) {
            return;
        }
        int count = 2 + this.mob().getRandom().nextInt(2);
        for (int i = 0; i < count && !this.pending.isEmpty(); i++) {
            this.placeFang(this.pending.pollFirst());
        }
    }

    public int countTraps() {
        this.refreshTrapCache();
        return this.cachedTrapCount;
    }

    public boolean hasArmedTrap() {
        this.refreshTrapCache();
        return this.cachedArmedTrapCount > 0;
    }

    private void refreshTrapCache() {
        Mob mob = this.mob();
        if (this.trapCacheTick == mob.tickCount) {
            return;
        }
        int total = 0;
        int armed = 0;
        for (FangTrap trap : mob.level().getEntitiesOfClass(FangTrap.class, mob.getBoundingBox().inflate(48.0D),
                trap -> trap.getOwner() == mob)) {
            total++;
            if (trap.getTrapState() == FangTrap.STATE_ARMED) {
                armed++;
            }
        }
        this.cachedTrapCount = total;
        this.cachedArmedTrapCount = armed;
        this.trapCacheTick = mob.tickCount;
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        CompoundTag data = new CompoundTag();
        data.putInt("GlobalCooldown", this.globalCooldown);
        data.putInt("LastSpell", this.lastSpell.id);
        int[] saved = new int[this.cooldowns.length];
        for (int i = 0; i < this.cooldowns.length; i++) {
            saved[i] = this.cooldowns[i];
        }
        data.putIntArray("SpellCooldowns", saved);
        tag.put("FangMasterCaster", data);
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        this.casting = null;
        this.castTick = 0;
        this.activeRitual = null;
        this.activeRitualAtTarget = false;
        this.master.fangMasterSetCasting(false);
        this.master.fangMasterSetActiveSpell(FangMasterSpell.NONE);
        if (!tag.contains("FangMasterCaster")) {
            return;
        }
        CompoundTag data = tag.getCompound("FangMasterCaster");
        this.globalCooldown = data.getInt("GlobalCooldown");
        this.lastSpell = FangMasterSpell.byId(data.getInt("LastSpell"));
        int[] saved = data.getIntArray("SpellCooldowns");
        for (int i = 0; i < Math.min(saved.length, this.cooldowns.length); i++) {
            this.cooldowns[i] = saved[i];
        }
    }
}
