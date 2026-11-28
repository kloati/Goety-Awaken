package com.k1sak1.goetyawaken.common.entities.ai.apostle;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.IBreathingSpell;
import com.Polarice3.Goety.api.magic.IChargingSpell;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.SummonSpell;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.common.magic.focus.ApostleFocusCaster;
import com.k1sak1.goetyawaken.common.magic.focus.FocusCastState;
import com.k1sak1.goetyawaken.common.magic.sorcerer.SorcererSpellData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

public class ApostleFocusCastGoal extends Goal {

    private static final int MAX_CAST_DURATION = 150;
    private static final int POST_CAST_COOLDOWN = 160;

    private final Mob mob;
    private final ApostleFocusCaster caster;
    private ItemStack focusStack = ItemStack.EMPTY;
    private Spell spell;
    private ItemStack wandStack = ItemStack.EMPTY;
    private int maxDuration;
    private int effectiveCastUp;
    private int elapsedTicks;
    private int shotTimer;
    private int shotsFired;
    private boolean spellResultCalled;
    private boolean spellStopped;
    private final List<Integer> rotation = new ArrayList<>();
    private int rotationIndex;

    public ApostleFocusCastGoal(ApostleFocusCaster caster) {
        this.caster = caster;
        this.mob = caster.self();
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.caster.isFocusCastingEnabled()) {
            return false;
        }
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive() || this.mob.isDeadOrDying() || this.mob.isRemoved()) {
            return false;
        }
        FocusCastState state = this.caster.getFocusCastState();
        if (state.getPostCastCooldown() > 0 || this.caster.isFocusCastBlocked()) {
            return false;
        }
        if (!this.mob.hasLineOfSight(target)) {
            return false;
        }
        return this.selectFocus();
    }

    private boolean selectFocus() {
        IItemHandler bag = this.caster.getFocusBag();
        FocusCastState state = this.caster.getFocusCastState();
        List<Integer> candidates = new ArrayList<>();
        for (int i = 0; i < bag.getSlots(); i++) {
            ItemStack stack = bag.getStackInSlot(i);
            if (stack.isEmpty() || !(stack.getItem() instanceof IFocus focus)) {
                continue;
            }
            if (!(focus.getSpell() instanceof Spell candidate)) {
                continue;
            }
            if (!this.caster.isFocusAllowed(stack)) {
                continue;
            }
            if (state.getFocusCooldown(stack) > 0) {
                continue;
            }
            if (candidate instanceof SummonSpell && this.mob.hasEffect(GoetyEffects.SUMMON_DOWN.get())) {
                continue;
            }
            if (!candidate.conditionsMet(this.mob.level(), this.mob)) {
                continue;
            }
            candidates.add(i);
        }
        if (candidates.isEmpty()) {
            return false;
        }
        int index = -1;
        while (this.rotationIndex < this.rotation.size()) {
            int slot = this.rotation.get(this.rotationIndex);
            ++this.rotationIndex;
            if (candidates.contains(slot)) {
                index = slot;
                break;
            }
        }
        if (index < 0) {
            this.rotation.clear();
            this.rotation.addAll(candidates);
            for (int i = this.rotation.size() - 1; i > 0; --i) {
                int j = this.mob.getRandom().nextInt(i + 1);
                Collections.swap(this.rotation, i, j);
            }
            index = this.rotation.get(0);
            this.rotationIndex = 1;
        }
        ItemStack selected = bag.getStackInSlot(index).copy();
        if (!(selected.getItem() instanceof IFocus focus) || !(focus.getSpell() instanceof Spell selectedSpell)) {
            return false;
        }
        this.focusStack = selected;
        this.spell = selectedSpell;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive() || this.spell == null || this.mob.isDeadOrDying()
                || this.mob.isRemoved() || !this.caster.isFocusCasting()) {
            return false;
        }
        if (this.caster.getSpellData().spellUseTimeRemaining <= 0) {
            return false;
        }
        return true;
    }

    @Override
    public void start() {
        this.wandStack = this.buildWandStack();
        this.maxDuration = this.calcDuration(this.spell);
        SorcererSpellData data = this.caster.getSpellData();
        data.virtualWand = this.wandStack.copy();
        data.spellUseTimeRemaining = this.maxDuration;
        data.castingTime = this.maxDuration;
        this.elapsedTicks = 0;
        this.shotTimer = 0;
        this.shotsFired = 0;
        this.spellResultCalled = false;
        this.spellStopped = false;
        this.caster.setCasting(true);
        this.caster.setFocusCastVisual(focusVisualId(this.spell));
        this.caster.getFocusCastState().setFocusCooldown(this.focusStack, this.getCastingInterval());
        SoundEvent soundevent = this.getSpellPrepareSound();
        if (soundevent != null) {
            this.mob.playSound(soundevent, 1.0F, 1.0F);
        }
    }

    @Override
    public void tick() {
        SorcererSpellData data = this.caster.getSpellData();
        if (data.spellUseTimeRemaining > 0) {
            --data.spellUseTimeRemaining;
        }
        data.castingTime = data.spellUseTimeRemaining;
        LivingEntity target = this.mob.getTarget();
        if (target != null) {
            MobUtil.instaLook(this.mob, target);
        }
        if (this.spell == null || this.wandStack.isEmpty()) {
            return;
        }
        SpellStat spellStat = WandUtil.getStats(this.mob, this.spell);
        int potencyBonus = this.caster.focusPotencyBonus(this.spell);
        if (potencyBonus != 0) {
            spellStat.increasePotency(potencyBonus);
        }
        if (this.elapsedTicks == 0) {
            if (this.mob.level() instanceof ServerLevel serverLevel) {
                this.spell.startSpell(serverLevel, this.mob, this.wandStack, spellStat);
            }
        }
        this.elapsedTicks++;
        if (this.mob.level() instanceof ServerLevel serverLevel) {
            this.spell.useSpell(serverLevel, this.mob, this.wandStack, this.elapsedTicks, spellStat);
        }

        boolean charging = this.spell instanceof IChargingSpell;
        boolean instant = !charging && this.spell.castDuration(this.mob, this.wandStack) <= 0;

        if (this.spell instanceof IChargingSpell chargingSpell) {
            int castUp = this.effectiveCastUp;
            if (this.elapsedTicks >= castUp || castUp <= 0) {
                this.shotTimer++;
                int cooldown = chargingSpell.Cooldown(this.mob, this.wandStack, this.shotsFired);
                if (cooldown < 0) {
                    cooldown = 0;
                }
                if (cooldown <= 0 || this.shotTimer >= cooldown) {
                    this.shotTimer = 0;
                    if (this.mob.level() instanceof ServerLevel serverLevel) {
                        this.spell.SpellResult(serverLevel, this.mob, this.wandStack, spellStat);
                    }
                    this.shotsFired++;
                    if (this.spell instanceof IBreathingSpell breathingSpell) {
                        breathingSpell.showWandBreath(this.mob, this.wandStack, spellStat);
                    }
                }
            }
        } else if (instant) {
            if (!this.spellResultCalled) {
                this.spellResultCalled = true;
                if (this.mob.level() instanceof ServerLevel serverLevel) {
                    this.spell.SpellResult(serverLevel, this.mob, this.wandStack, spellStat);
                }
            }
        } else if (!this.spellResultCalled && this.elapsedTicks >= this.maxDuration - 1) {
            this.spellResultCalled = true;
            if (this.mob.level() instanceof ServerLevel serverLevel) {
                this.spell.SpellResult(serverLevel, this.mob, this.wandStack, spellStat);
            }
        }

        this.spell.useParticle(this.mob.level(), this.mob, this.wandStack);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        super.stop();
        this.cleanup();
    }

    private void cleanup() {
        if (this.spell != null && !this.spellStopped && this.mob.level() instanceof ServerLevel serverLevel) {
            this.spell.stopSpell(serverLevel, this.mob, this.wandStack, this.focusStack, this.elapsedTicks,
                    WandUtil.getStats(this.mob, this.spell));
            this.spellStopped = true;
        }
        SorcererSpellData data = this.caster.getSpellData();
        data.virtualWand = ItemStack.EMPTY;
        data.castingTime = 0;
        data.spellUseTimeRemaining = 0;
        this.caster.setCasting(false);
        this.caster.setFocusCastVisual(0);
        this.caster.getFocusCastState().setPostCastCooldown(POST_CAST_COOLDOWN);
        this.focusStack = ItemStack.EMPTY;
        this.wandStack = ItemStack.EMPTY;
        this.spell = null;
    }

    private ItemStack buildWandStack() {
        ItemStack wand = new ItemStack(ModItems.NETHER_STAFF.get());
        if (!this.focusStack.isEmpty()) {
            IItemHandler handler = IWand.getItemHandler(wand);
            if (handler != null && handler.getSlots() > 0) {
                handler.insertItem(0, this.focusStack.copy(), false);
            }
        }
        return wand;
    }

    private static int focusVisualId(Spell castSpell) {
        if (castSpell == null) {
            return 5;
        }
        SpellType type = castSpell.getSpellType();
        if (type == null) {
            return 5;
        }
        return switch (type) {
            case NETHER -> 1;
            case NECROMANCY -> 2;
            case ILL -> 3;
            case WIND, STORM -> 4;
            case FROST, GEOMANCY, ABYSS, VOID -> 6;
            case WILD -> 7;
            default -> 5;
        };
    }

    private int calcDuration(Spell castSpell) {
        float warmupMultiplier = this.caster.focusWarmupMultiplier();
        if (castSpell instanceof IChargingSpell chargingSpell) {
            int castUp = chargingSpell.castUp(this.mob, this.wandStack);
            this.effectiveCastUp = Math.max(1, Math.round(castUp * warmupMultiplier));
            if (chargingSpell.everCharge()) {
                return MAX_CAST_DURATION;
            }
            int shots = chargingSpell.shotsNumber(this.mob, this.wandStack);
            int cooldown = Math.max(1, chargingSpell.Cooldown(this.mob, this.wandStack, 0));
            if (shots <= 0) {
                return MAX_CAST_DURATION;
            }
            return Math.min(shots * cooldown + this.effectiveCastUp, MAX_CAST_DURATION);
        }
        int base = Math.max(1, castSpell.castDuration(this.mob, this.wandStack));
        return Math.max(1, Math.round(base * warmupMultiplier));
    }

    private int getCastingInterval() {
        int base;
        if (this.spell instanceof IChargingSpell chargingSpell) {
            base = chargingSpell.defaultSpellCooldown() * 2;
        } else {
            base = this.spell.defaultSpellCooldown();
        }
        return Math.max(1, Math.round(base * this.caster.focusCooldownMultiplier()));
    }

    @Nullable
    private SoundEvent getSpellPrepareSound() {
        return this.spell != null ? this.spell.CastingSound(this.mob) : null;
    }
}
