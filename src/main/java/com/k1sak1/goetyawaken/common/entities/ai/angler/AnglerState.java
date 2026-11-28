package com.k1sak1.goetyawaken.common.entities.ai.angler;

import java.util.Locale;

public enum AnglerState {
    IDLE,
    SCAN,
    PREPARE_BOAT,
    TRAVEL,
    CAST,
    WATCH,
    RESUPPLY,
    HAUL_TRAVEL,
    HAUL_STORE,
    DELIVER,
    COLLECT_BOAT;

    public String key() {
        return "gui.goetyawaken.angler.state." + this.name().toLowerCase(Locale.ROOT);
    }

    public static AnglerState byId(int id) {
        AnglerState[] all = values();
        return id >= 0 && id < all.length ? all[id] : IDLE;
    }

    public enum Reason {
        NONE,
        DISABLED,
        NO_OWNER,
        NO_WATER,
        NO_ROD,
        STORAGE_FULL,
        OWNER_FAR,
        OWNER_FULL,
        CONTAINER_FULL,
        CONTAINER_INVALID,
        STAY_OUT_OF_RANGE,
        BOAT_MISSING;

        public String key() {
            return "gui.goetyawaken.angler.reason." + this.name().toLowerCase(Locale.ROOT);
        }

        public static Reason byId(int id) {
            Reason[] all = values();
            return id >= 0 && id < all.length ? all[id] : NONE;
        }
    }
}