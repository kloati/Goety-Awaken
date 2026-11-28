package com.k1sak1.goetyawaken.init;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.container.AnglerPanelMenu;
import com.k1sak1.goetyawaken.common.container.EntityFocusBagMenu;
import com.k1sak1.goetyawaken.common.storage.container.EnderAccessLecternContainer;
import com.k1sak1.goetyawaken.common.storage.container.SoulBlastFurnaceMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModContainerTypes {
    public static final DeferredRegister<MenuType<?>> CONTAINER_TYPES = DeferredRegister
            .create(ForgeRegistries.MENU_TYPES, GoetyAwaken.MODID);

    public static final RegistryObject<MenuType<EnderAccessLecternContainer>> ENDER_ACCESS_LECTERN = CONTAINER_TYPES
            .register("ender_access_lectern",
                    () -> IForgeMenuType.create(EnderAccessLecternContainer::new));

    public static final RegistryObject<MenuType<SoulBlastFurnaceMenu>> SOUL_BLAST_FURNACE = CONTAINER_TYPES
            .register("soul_blast_furnace",
                    () -> IForgeMenuType.create((id, inv, buf) -> new SoulBlastFurnaceMenu(id, inv)));

    public static final RegistryObject<MenuType<EntityFocusBagMenu>> ENTITY_FOCUS_BAG = CONTAINER_TYPES
            .register("entity_focus_bag",
                    () -> IForgeMenuType.create(EntityFocusBagMenu::new));

    public static final RegistryObject<MenuType<AnglerPanelMenu>> ANGLER_PANEL = CONTAINER_TYPES
            .register("angler_panel",
                    () -> IForgeMenuType.create(AnglerPanelMenu::new));

}
