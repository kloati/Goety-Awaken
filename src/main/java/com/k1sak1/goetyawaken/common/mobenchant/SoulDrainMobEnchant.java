package com.k1sak1.goetyawaken.common.mobenchant;

import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken")
public class SoulDrainMobEnchant {

    private static final int INTERVAL_TICKS = 20;
    private static final int SOULS_PER_LEVEL = 10;
    private static final int EXPERIENCE_DRAIN = 5;

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) {
            return;
        }
        MobEnchantCapability capability = MobEnchantEventHandler.getCapability(player);
        if (capability == null) {
            return;
        }
        int level = capability.getMobEnchantLevel(MobEnchantType.SOUL_DRAIN);
        if (level <= 0) {
            return;
        }
        if (player.level().getGameTime() % INTERVAL_TICKS != 0L) {
            return;
        }
        if (SEHelper.decreaseSESouls(player, SOULS_PER_LEVEL * level)) {
            SEHelper.sendSEUpdatePacket(player);
        }
        player.giveExperiencePoints(-EXPERIENCE_DRAIN);
    }
}