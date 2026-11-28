package com.k1sak1.goetyawaken.common.entities.ai;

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
import com.k1sak1.goetyawaken.common.entities.ally.illager.VizierServant;
import com.k1sak1.goetyawaken.common.magic.sorcerer.SorcererSpellData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class VizierFocusCastGoal extends Goal {
    private static final int MAX_CAST_DURATION = 150;
    private static final int POST_CAST_COOLDOWN = 100;

    private final VizierServant vizier;
    private ItemStack focusStack = ItemStack.EMPTY;
    private Spell spell;
    private ItemStack wandStack = ItemStack.EMPTY;
    private int maxDuration;
    private int elapsedTicks;
    private int shotTimer;
    private int shotsFired;
    private boolean spellResultCalled;
    private boolean spellStopped;
    private final List<Integer> rotation = new ArrayList<>();
    private int rotationIndex = 0;

    public VizierFocusCastGoal(VizierServant vizier) {
        this.vizier = vizier;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = vizier.getTarget();
        if (target == null || !target.isAlive() || vizier.isDeadOrDying() || vizier.isRemoved()) {
            return false;
        }
        if (vizier.isSpellcasting() || vizier.isCharging() || vizier.focusCastCoolDown > 0) {
            return false;
        }
        if (!vizier.hasLineOfSight(target)) {
            return false;
        }
        return this.selectFocus();
    }

    private boolean selectFocus() {
        IItemHandler bag = vizier.getFocusBag();
        List<Integer> candidates = new ArrayList<>();
        for (int i = 0; i < bag.getSlots(); i++) {
            ItemStack stack = bag.getStackInSlot(i);
            if (stack.isEmpty() || !(stack.getItem() instanceof IFocus focus)) {
                continue;
            }
            if (!(focus.getSpell() instanceof Spell candidate)) {
                continue;
            }
            SpellType type = candidate.getSpellType();
            if (type != SpellType.NONE && type != SpellType.ILL) {
                continue;
            }
            if (vizier.getFocusSpellCooldown(stack) > 0) {
                continue;
            }
            if (candidate instanceof SummonSpell && vizier.hasEffect(GoetyEffects.SUMMON_DOWN.get())) {
                continue;
            }
            if (!candidate.conditionsMet(vizier.level(), vizier)) {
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
                int j = vizier.getRandom().nextInt(i + 1);
                java.util.Collections.swap(this.rotation, i, j);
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
        LivingEntity target = vizier.getTarget();
        if (target == null || !target.isAlive() || this.spell == null) {
            return false;
        }
        if (vizier.getSpellData().spellUseTimeRemaining <= 0) {
            return false;
        }
        return this.spell.conditionsMet(vizier.level(), vizier);
    }

    @Override
    public void start() {
        this.wandStack = this.buildWandStack();
        this.maxDuration = this.calcDuration(this.spell);
        SorcererSpellData sd = vizier.getSpellData();
        sd.virtualWand = this.wandStack.copy();
        sd.spellUseTimeRemaining = this.maxDuration;
        sd.castingTime = this.maxDuration;
        this.elapsedTicks = 0;
        this.shotTimer = 0;
        this.shotsFired = 0;
        this.spellResultCalled = false;
        this.spellStopped = false;
        vizier.setIsCastingSpell(1);
        vizier.setCurrentSpellName(net.minecraftforge.registries.ForgeRegistries.ITEMS
                .getKey(this.focusStack.getItem()).toString());
        vizier.setSpellcasting(true);
        vizier.setFocusSpellCooldown(this.focusStack, this.getCastingInterval());
        SoundEvent soundevent = this.getSpellPrepareSound();
        if (soundevent != null) {
            vizier.playSound(soundevent, 1.0F, 1.0F);
        }
    }

    @Override
    public void tick() {
        SorcererSpellData sd = vizier.getSpellData();
        if (sd.spellUseTimeRemaining > 0) {
            --sd.spellUseTimeRemaining;
        }
        sd.castingTime = sd.spellUseTimeRemaining;
        LivingEntity target = vizier.getTarget();
        if (target != null) {
            MobUtil.instaLook(vizier, target);
        }
        if (this.spell == null || this.wandStack.isEmpty()) {
            return;
        }
        SpellStat spellStat = WandUtil.getStats(vizier, this.spell);
        if (this.spell.getSpellType() == SpellType.ILL) {
            spellStat.increasePotency(1);
        }
        if (this.elapsedTicks == 0) {
            if (vizier.level() instanceof ServerLevel serverLevel) {
                this.spell.startSpell(serverLevel, vizier, this.wandStack, spellStat);
            }
        }
        this.elapsedTicks++;
        if (vizier.level() instanceof ServerLevel serverLevel) {
            this.spell.useSpell(serverLevel, vizier, this.wandStack, this.elapsedTicks, spellStat);
        }

        boolean charging = this.spell instanceof IChargingSpell;
        boolean instant = !charging && this.spell.castDuration(vizier, this.wandStack) <= 0;

        if (this.spell instanceof IChargingSpell chargingSpell) {
            int castUp = chargingSpell.castUp(vizier, this.wandStack);
            if (this.elapsedTicks >= castUp || castUp <= 0) {
                this.shotTimer++;
                int cooldown = chargingSpell.Cooldown(vizier, this.wandStack, this.shotsFired);
                if (cooldown < 0) {
                    cooldown = 0;
                }
                if (cooldown <= 0 || this.shotTimer >= cooldown) {
                    this.shotTimer = 0;
                    if (vizier.level() instanceof ServerLevel serverLevel) {
                        this.spell.SpellResult(serverLevel, vizier, this.wandStack, spellStat);
                    }
                    this.shotsFired++;
                    if (this.spell instanceof IBreathingSpell breathingSpell) {
                        breathingSpell.showWandBreath(vizier, this.wandStack, spellStat);
                    }
                }
            }
        } else if (instant) {
            if (!this.spellResultCalled) {
                this.spellResultCalled = true;
                if (vizier.level() instanceof ServerLevel serverLevel) {
                    this.spell.SpellResult(serverLevel, vizier, this.wandStack, spellStat);
                }
            }
        } else if (!this.spellResultCalled && this.elapsedTicks >= this.maxDuration - 1) {
            this.spellResultCalled = true;
            if (vizier.level() instanceof ServerLevel serverLevel) {
                this.spell.SpellResult(serverLevel, vizier, this.wandStack, spellStat);
            }
        }

        this.spell.useParticle(vizier.level(), vizier, this.wandStack);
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
        if (this.spell != null && !this.spellStopped && vizier.level() instanceof ServerLevel serverLevel) {
            this.spell.stopSpell(serverLevel, vizier, this.wandStack, this.focusStack, this.elapsedTicks,
                    WandUtil.getStats(vizier, this.spell));
            this.spellStopped = true;
        }
        SorcererSpellData sd = vizier.getSpellData();
        sd.virtualWand = ItemStack.EMPTY;
        sd.castingTime = 0;
        sd.spellUseTimeRemaining = 0;
        vizier.setIsCastingSpell(0);
        vizier.setCurrentSpellName("");
        vizier.setSpellcasting(false);
        vizier.focusCastCoolDown = POST_CAST_COOLDOWN;
        this.focusStack = ItemStack.EMPTY;
        this.wandStack = ItemStack.EMPTY;
        this.spell = null;
    }

    private ItemStack buildWandStack() {
        ItemStack wand = new ItemStack(ModItems.OMINOUS_STAFF.get());
        if (!this.focusStack.isEmpty()) {
            IItemHandler handler = IWand.getItemHandler(wand);
            if (handler != null && handler.getSlots() > 0) {
                handler.insertItem(0, this.focusStack.copy(), false);
            }
        }
        return wand;
    }

    private int calcDuration(Spell castSpell) {
        int base;
        if (castSpell instanceof IChargingSpell chargingSpell) {
            if (chargingSpell.everCharge()) {
                base = MAX_CAST_DURATION;
            } else {
                int shots = chargingSpell.shotsNumber(vizier, this.wandStack);
                int cd = Math.max(1, chargingSpell.Cooldown(vizier, this.wandStack, 0));
                int castUp = chargingSpell.castUp(vizier, this.wandStack);
                if (shots <= 0) {
                    base = MAX_CAST_DURATION;
                } else {
                    base = Math.min(shots * cd + castUp, MAX_CAST_DURATION);
                }
            }
        } else {
            base = Math.max(1, castSpell.castDuration(vizier, this.wandStack));
        }
        return Math.max(1, base);
    }

    private int getCastingInterval() {
        if (this.spell instanceof IChargingSpell chargingSpell) {
            return chargingSpell.defaultSpellCooldown() * 2;
        }
        return this.spell.defaultSpellCooldown();
    }

    @Nullable
    private SoundEvent getSpellPrepareSound() {
        return this.spell != null ? this.spell.CastingSound(vizier) : null;
    }
}
