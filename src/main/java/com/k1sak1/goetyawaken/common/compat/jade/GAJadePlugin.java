package com.k1sak1.goetyawaken.common.compat.jade;

import com.k1sak1.goetyawaken.GoetyAwaken;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin(GoetyAwaken.MODID)
public class GAJadePlugin implements IWailaPlugin {

    public static final ResourceLocation MOB_ENCHANT = new ResourceLocation(GoetyAwaken.MODID, "mob_enchant");
    public static final ResourceLocation ANGLER_STATUS = new ResourceLocation(GoetyAwaken.MODID, "angler_status");

    @Override
    public void register(IWailaCommonRegistration registration) {
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(new MobEnchantProvider(), net.minecraft.world.entity.LivingEntity.class);
        registration.registerEntityComponent(new AnglerStatusProvider(),
                com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant.class);
    }
}
