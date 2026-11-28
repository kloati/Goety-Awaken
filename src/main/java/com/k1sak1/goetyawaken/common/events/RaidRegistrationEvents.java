package com.k1sak1.goetyawaken.common.events;

import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = GoetyAwaken.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RaidRegistrationEvents {

    private static final int RAID_WAVES = 8;
    private static boolean registered;

    private RaidRegistrationEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLevelLoad(LevelEvent.Load event) {
        if (registered || !(event.getLevel() instanceof ServerLevel)) {
            return;
        }
        registered = true;
        if (Config.cursechanterRaid) {
            addRaider("GOETYAWAKEN_CURSECHANTER", ModEntityType.CURSECHANTER.get(),
                    Config.cursechanterRaidCount);
        }
        if (Config.fangMasterRaid) {
            addRaider("GOETYAWAKEN_FANG_MASTER", ModEntityType.FANG_MASTER.get(),
                    Config.fangMasterRaidCount);
        }
    }

    private static void addRaider(String name, EntityType<? extends Raider> entityType,
            List<? extends Integer> counts) {
        int[] spawns = new int[RAID_WAVES];
        for (int i = 0; i < RAID_WAVES && i < counts.size(); ++i) {
            Integer count = counts.get(i);
            if (count != null && count > 0) {
                spawns[i] = count;
            }
        }
        Raid.RaiderType.create(name, entityType, spawns);
    }
}
