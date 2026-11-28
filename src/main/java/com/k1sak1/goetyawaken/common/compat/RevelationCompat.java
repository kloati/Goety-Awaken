package com.k1sak1.goetyawaken.common.compat;

import net.minecraft.world.entity.LivingEntity;

import java.lang.reflect.Method;

public final class RevelationCompat {

    private static volatile boolean initialized;
    private static Class<?> apollyonHelperClass;
    private static Method apollyonMethod;

    private RevelationCompat() {
    }

    public static boolean isApollyon(LivingEntity entity) {
        ensureInitialized();
        Class<?> helperClass = apollyonHelperClass;
        Method method = apollyonMethod;
        if (helperClass == null || method == null || !helperClass.isInstance(entity)) {
            return false;
        }
        try {
            return (Boolean) method.invoke(entity);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static synchronized void ensureInitialized() {
        if (initialized) {
            return;
        }
        initialized = true;
        try {
            apollyonHelperClass = Class.forName("z1gned.goetyrevelation.util.ApollyonAbilityHelper");
            apollyonMethod = apollyonHelperClass.getMethod("allTitlesApostle_1_20_1$isApollyon");
        } catch (Throwable ignored) {
            apollyonHelperClass = null;
            apollyonMethod = null;
        }
    }
}
