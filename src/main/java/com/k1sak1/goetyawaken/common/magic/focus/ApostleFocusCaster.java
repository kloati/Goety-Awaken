package com.k1sak1.goetyawaken.common.magic.focus;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.api.magic.SpellType;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.IApostle;
import com.k1sak1.goetyawaken.common.magic.sorcerer.SorcererSpellCaster;
import com.k1sak1.goetyawaken.common.magic.sorcerer.SorcererSpellData;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

public interface ApostleFocusCaster extends SorcererSpellCaster {

    FocusBagHandler getFocusBag();

    FocusCastState getFocusCastState();

    int getTitleNumber();

    boolean isSecondPhase();

    boolean isSettingUpSecond();

    boolean isCasting();

    void setCasting(boolean casting);

    default void setFocusCastVisual(int spellTypeId) {
    }

    default boolean isFocusCastingEnabled() {
        return true;
    }

    default boolean isFocusCasting() {
        SorcererSpellData data = this.getSpellData();
        return data != null && this.isCasting() && data.castingTime > 0 && !data.virtualWand.isEmpty();
    }

    default boolean isFocusCastingActive() {
        SorcererSpellData data = this.getSpellData();
        return data != null && this.isCasting() && !data.virtualWand.isEmpty();
    }

    default boolean isFocusCastBlocked() {
        boolean spellcasting = this instanceof IApostle apostle && apostle.apostleIsSpellcasting();
        return this.isSettingUpSecond() || this.isCasting() || spellcasting
                || this.self().isUsingItem();
    }

    default boolean isFocusAllowed(ItemStack stack) {
        if (!(stack.getItem() instanceof IFocus focus)) {
            return false;
        }
        ISpell spell = focus.getSpell();
        if (spell == null) {
            return false;
        }
        int title = this.getTitleNumber();
        return switch (spell.getSpellType()) {
            case NETHER, WIND, STORM -> true;
            case FROST -> title == 8;
            case WILD -> title == 2;
            case ILL -> title == 10 || title == 11;
            case NONE -> title == 5 || title == 1;
            case NECROMANCY -> title == 3 || title == 4;
            default -> false;
        };
    }

    default float focusCooldownMultiplier() {
        return this.getTitleNumber() == 7 ? 0.5F : 1.0F;
    }

    default float focusWarmupMultiplier() {
        return this.getTitleNumber() == 9 ? 0.7F : 1.0F;
    }

    default int focusPotencyBonus(ISpell spell) {
        if (spell == null || !spell.getSpellTypes().contains(SpellType.NETHER)) {
            return 0;
        }
        return this.getTitleNumber() == 6 ? 2 : 1;
    }

    @Override
    default Mob self() {
        return (Mob) (Object) this;
    }

    @Override
    default int getSorcererLevel() {
        return 6;
    }

    @Override
    default boolean shouldReduceCastTime() {
        return false;
    }

    @Override
    default boolean isCastingSpell2() {
        return this.isFocusCasting();
    }

    @Override
    default void setIsCastingSpell(int id) {
    }

    @Override
    default boolean isCharging() {
        return false;
    }

    @Override
    default void setCharging(boolean charging) {
    }

    @Override
    default boolean isShoot() {
        return false;
    }

    @Override
    default void setShoot(boolean shoot) {
    }

    @Override
    default String getCurrentSpellName() {
        return "";
    }

    @Override
    default void setCurrentSpellName(String name) {
    }
}
