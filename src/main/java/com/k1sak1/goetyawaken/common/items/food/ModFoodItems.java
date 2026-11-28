package com.k1sak1.goetyawaken.common.items.food;

import com.k1sak1.goetyawaken.common.items.ModItems;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

public final class ModFoodItems {
    private ModFoodItems() {
    }

    public static void init() {
    }

    public static final RegistryObject<Item> DEATH_CAP_MUSHROOM_STEW = ModItems.ITEMS.register(
            "death_cap_mushroom_stew", DeathCapMushroomStewItem::new);

    public static final RegistryObject<Item> FANG_CRUNCH = ModItems.ITEMS.register(
            "fang_crunch", FangCrunchItem::new);

    public static final RegistryObject<Item> GLOOMY_TEAR_FISH_SOUP = ModItems.ITEMS.register(
            "gloomy_tear_fish_soup", GloomyTearFishSoupItem::new);
}
