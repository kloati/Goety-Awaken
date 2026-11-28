package com.k1sak1.goetyawaken.common.entities.util;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class AuraCircle extends RitualCircle {

    public static final int COLOR = 0xB0236E;
    public static final int GOLD_COLOR = 0xE8B84A;
    public static final float RADIUS = 3.0F;

    public AuraCircle(EntityType<? extends AuraCircle> type, Level level) {
        super(type, level);
        this.setColor(COLOR);
        this.setAlpha(0.60F);
        this.setScale(RADIUS / 8.0F);
        this.setExpandTicks(6);
        this.setLifespan(-1);
        this.setFollowOwner(true);
    }
}
