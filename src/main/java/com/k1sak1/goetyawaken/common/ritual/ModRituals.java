package com.k1sak1.goetyawaken.common.ritual;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.ritual.ModRitualFactory;
import com.k1sak1.goetyawaken.GoetyAwaken;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModRituals {
    public static final DeferredRegister<ModRitualFactory> RITUALS = DeferredRegister
            .create(Goety.location("ritual_factory"), GoetyAwaken.MODID);

    public static final RegistryObject<ModRitualFactory> SUMMON_APOSTLE_SERVANT = RITUALS
            .register("summon_apostle_servant",
                    () -> new ModRitualFactory(SummonApostleServantRitual::new));

    public static final RegistryObject<ModRitualFactory> SUMMON_PROPHET = RITUALS
            .register("summon_prophet",
                    () -> new ModRitualFactory(SummonProphetRitual::new));

    public static final RegistryObject<ModRitualFactory> SUMMON_PROPHET_SERVANT = RITUALS
            .register("summon_prophet_servant",
                    () -> new ModRitualFactory(SummonProphetServantRitual::new));

    public static final RegistryObject<ModRitualFactory> NETHER_CONVERSION_8 = RITUALS
            .register("nether_conversion_8",
                    () -> new ModRitualFactory(NetherConversionRitual::create8));

    public static final RegistryObject<ModRitualFactory> NETHER_CONVERSION_36 = RITUALS
            .register("nether_conversion_36",
                    () -> new ModRitualFactory(NetherConversionRitual::create36));

    public static final RegistryObject<ModRitualFactory> NETHER_CONVERSION_64 = RITUALS
            .register("nether_conversion_64",
                    () -> new ModRitualFactory(NetherConversionRitual::create64));
}
