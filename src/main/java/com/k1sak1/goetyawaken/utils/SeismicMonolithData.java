package com.k1sak1.goetyawaken.utils;

public final class SeismicMonolithData {

    private SeismicMonolithData() {
    }

    public static final int ELEMENT_MASK = 0xF;
    public static final int ELEMENT_SHIFT = 0;
    public static final int WILD_POWER_BIT = 1 << 4;
    public static final int POTATO_BIT = 1 << 5;
    public static final int READY_BIT = 1 << 6;
    public static final int CHARGING_BIT = 1 << 7;
    public static final int DESCENDING_BIT = 1 << 8;
    public static final int CHARGE_SHIFT = 9;
    public static final int CHARGE_MASK = 0xFF;
    public static final int COOLDOWN_SHIFT = 17;
    public static final int COOLDOWN_MASK = 0x7F;

    public static final int MAX_CHARGE = CHARGE_MASK;
    public static final int MAX_COOLDOWN = COOLDOWN_MASK;

    public static final int WAVE_DAMAGE_MASK = 0xFF;
    public static final int WAVE_DAMAGE_SHIFT = 0;
    public static final int WAVE_RADIUS_SHIFT = 8;
    public static final int WAVE_RADIUS_MASK = 0xF;
    public static final int WAVE_DURATION_SHIFT = 12;
    public static final int WAVE_DURATION_MASK = 0xF;
    public static final int WAVE_BURNING_SHIFT = 16;
    public static final int WAVE_BURNING_MASK = 0xF;
    public static final int WAVE_VELOCITY_SHIFT = 20;
    public static final int WAVE_VELOCITY_MASK = 0xF;

    public static final int MAX_WAVE_DAMAGE = WAVE_DAMAGE_MASK;
    public static final int MAX_LEVEL = 0xF;

    public static int packFlags(int element, boolean wildPower, boolean potato, boolean ready,
            boolean charging, boolean descending, int charge, int cooldown) {
        int flags = (element & ELEMENT_MASK) << ELEMENT_SHIFT;
        if (wildPower) {
            flags |= WILD_POWER_BIT;
        }
        if (potato) {
            flags |= POTATO_BIT;
        }
        if (ready) {
            flags |= READY_BIT;
        }
        if (charging) {
            flags |= CHARGING_BIT;
        }
        if (descending) {
            flags |= DESCENDING_BIT;
        }
        flags |= (charge & CHARGE_MASK) << CHARGE_SHIFT;
        flags |= (cooldown & COOLDOWN_MASK) << COOLDOWN_SHIFT;
        return flags;
    }

    public static int element(int flags) {
        return flags >>> ELEMENT_SHIFT & ELEMENT_MASK;
    }

    public static boolean wildPower(int flags) {
        return (flags & WILD_POWER_BIT) != 0;
    }

    public static boolean potato(int flags) {
        return (flags & POTATO_BIT) != 0;
    }

    public static boolean ready(int flags) {
        return (flags & READY_BIT) != 0;
    }

    public static boolean charging(int flags) {
        return (flags & CHARGING_BIT) != 0;
    }

    public static boolean descending(int flags) {
        return (flags & DESCENDING_BIT) != 0;
    }

    public static int charge(int flags) {
        return flags >>> CHARGE_SHIFT & CHARGE_MASK;
    }

    public static int cooldown(int flags) {
        return flags >>> COOLDOWN_SHIFT & COOLDOWN_MASK;
    }

    public static int withElement(int flags, int element) {
        return flags & ~(ELEMENT_MASK << ELEMENT_SHIFT) | (element & ELEMENT_MASK) << ELEMENT_SHIFT;
    }

    public static int withWildPower(int flags, boolean value) {
        return value ? flags | WILD_POWER_BIT : flags & ~WILD_POWER_BIT;
    }

    public static int withPotato(int flags, boolean value) {
        return value ? flags | POTATO_BIT : flags & ~POTATO_BIT;
    }

    public static int withReady(int flags, boolean value) {
        return value ? flags | READY_BIT : flags & ~READY_BIT;
    }

    public static int withCharging(int flags, boolean value) {
        return value ? flags | CHARGING_BIT : flags & ~CHARGING_BIT;
    }

    public static int withDescending(int flags, boolean value) {
        return value ? flags | DESCENDING_BIT : flags & ~DESCENDING_BIT;
    }

    public static int withCharge(int flags, int charge) {
        return flags & ~(CHARGE_MASK << CHARGE_SHIFT) | (charge & CHARGE_MASK) << CHARGE_SHIFT;
    }

    public static int withCooldown(int flags, int cooldown) {
        return flags & ~(COOLDOWN_MASK << COOLDOWN_SHIFT) | (cooldown & COOLDOWN_MASK) << COOLDOWN_SHIFT;
    }

    public static int packWave(int extraDamage, int radiusLevel, int durationLevel, int burningLevel,
            int velocityLevel) {
        int wave = (extraDamage & WAVE_DAMAGE_MASK) << WAVE_DAMAGE_SHIFT;
        wave |= (radiusLevel & WAVE_RADIUS_MASK) << WAVE_RADIUS_SHIFT;
        wave |= (durationLevel & WAVE_DURATION_MASK) << WAVE_DURATION_SHIFT;
        wave |= (burningLevel & WAVE_BURNING_MASK) << WAVE_BURNING_SHIFT;
        wave |= (velocityLevel & WAVE_VELOCITY_MASK) << WAVE_VELOCITY_SHIFT;
        return wave;
    }

    public static int waveExtraDamage(int wave) {
        return wave >>> WAVE_DAMAGE_SHIFT & WAVE_DAMAGE_MASK;
    }

    public static int waveRadiusLevel(int wave) {
        return wave >>> WAVE_RADIUS_SHIFT & WAVE_RADIUS_MASK;
    }

    public static int waveDurationLevel(int wave) {
        return wave >>> WAVE_DURATION_SHIFT & WAVE_DURATION_MASK;
    }

    public static int waveBurningLevel(int wave) {
        return wave >>> WAVE_BURNING_SHIFT & WAVE_BURNING_MASK;
    }

    public static int waveVelocityLevel(int wave) {
        return wave >>> WAVE_VELOCITY_SHIFT & WAVE_VELOCITY_MASK;
    }

    public static boolean selfTest() {
        int flags = packFlags(SeismicElement.ILL.ordinal(), true, true, true, true, true,
                MAX_CHARGE, MAX_COOLDOWN);
        boolean flagsOk = element(flags) == SeismicElement.ILL.ordinal()
                && wildPower(flags) && potato(flags) && ready(flags) && charging(flags) && descending(flags)
                && charge(flags) == MAX_CHARGE
                && cooldown(flags) == MAX_COOLDOWN;

        int cleared = packFlags(0, false, false, false, false, false, 0, 0);
        boolean clearOk = element(cleared) == 0 && !wildPower(cleared) && !potato(cleared) && !ready(cleared)
                && !charging(cleared) && !descending(cleared)
                && charge(cleared) == 0 && cooldown(cleared) == 0;

        int wave = packWave(MAX_WAVE_DAMAGE, MAX_LEVEL, MAX_LEVEL, MAX_LEVEL, MAX_LEVEL);
        boolean waveOk = waveExtraDamage(wave) == MAX_WAVE_DAMAGE
                && waveRadiusLevel(wave) == MAX_LEVEL
                && waveDurationLevel(wave) == MAX_LEVEL
                && waveBurningLevel(wave) == MAX_LEVEL
                && waveVelocityLevel(wave) == MAX_LEVEL;

        boolean singleOk = element(withElement(flags, 3)) == 3
                && charge(withCharge(flags, 7)) == 7
                && cooldown(withCooldown(flags, 5)) == 5
                && !wildPower(withWildPower(flags, false))
                && !potato(withPotato(flags, false));

        return flagsOk && clearOk && waveOk && singleOk;
    }
}
