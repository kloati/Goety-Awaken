package com.k1sak1.goetyawaken.common.entities.ai.apostle;

import com.Polarice3.Goety.common.entities.boss.Apostle;

public final class ApostleThreadContext {

    private static final ThreadLocal<Apostle> CURRENT = new ThreadLocal<>();

    private ApostleThreadContext() {
    }

    public static void set(Apostle apostle) {
        CURRENT.set(apostle);
    }

    public static Apostle get() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
