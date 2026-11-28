package com.k1sak1.goetyawaken.init;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.ModIntegrationRegistry;
import com.k1sak1.goetyawaken.common.items.ModItems;
import com.k1sak1.goetyawaken.common.items.ThreatBanner;
import com.Polarice3.Goety.common.items.ServantSpawnEggItem;
import com.Polarice3.Goety.common.items.magic.MagicFocus;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public class ModCreativeTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister
            .create(Registries.CREATIVE_MODE_TAB, GoetyAwaken.MODID);

    public static final RegistryObject<CreativeModeTab> TAB = CREATIVE_MODE_TABS.register(GoetyAwaken.MODID,
            () -> CreativeModeTab.builder()
                    .icon(() -> ModItems.BAKASMUSIC_DISC.get().getDefaultInstance())
                    .title(Component.translatable("itemGroup.goetyawaken"))
                    .withSearchBar()
                    .displayItems((parameters, output) -> acceptItems(output,
                            item -> (!(item instanceof BlockItem) || item instanceof ThreatBanner)
                                    && !(item instanceof MagicFocus)
                                    && !(item instanceof ServantSpawnEggItem)))
                    .build());

    public static final RegistryObject<CreativeModeTab> BLOCK_TAB = CREATIVE_MODE_TABS.register(
            GoetyAwaken.MODID + "_block",
            () -> CreativeModeTab.builder()
                    .icon(() -> ModItems.SOUL_SAPPHIRE_BLOCK.get().getDefaultInstance())
                    .title(Component.translatable("itemGroup.goetyawaken.block"))
                    .withSearchBar()
                    .displayItems((parameters, output) -> acceptItems(output, BlockItem.class::isInstance))
                    .build());

    public static final RegistryObject<CreativeModeTab> FOCUS_TAB = CREATIVE_MODE_TABS.register(
            GoetyAwaken.MODID + "_focus",
            () -> CreativeModeTab.builder()
                    .icon(() -> ModItems.OBLIVION_GALE_FOCUS.get().getDefaultInstance())
                    .title(Component.translatable("itemGroup.goetyawaken.focus"))
                    .displayItems((parameters, output) -> {
                        List<Item> focuses = new ArrayList<>();
                        ModItems.ITEMS.getEntries().forEach(entry -> {
                            if (entry.isPresent() && entry.get() instanceof MagicFocus) {
                                focuses.add(entry.get());
                            }
                        });
                        focuses.sort(Comparator.comparingInt(ModCreativeTab::focusOrder));
                        focuses.forEach(output::accept);
                        ModIntegrationRegistry.INTEGRATION_ITEMS.getEntries().forEach(entry -> {
                            if (entry.isPresent() && entry.get() instanceof MagicFocus) {
                                output.accept(entry.get());
                            }
                        });
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> SPAWN_EGG_TAB = CREATIVE_MODE_TABS.register(
            GoetyAwaken.MODID + "_spawn_egg",
            () -> CreativeModeTab.builder()
                    .icon(() -> ModItems.PARCHED_NECROMANCER_SOUL_JAR.get().getDefaultInstance())
                    .title(Component.translatable("itemGroup.goetyawaken.spawn_egg"))
                    .withSearchBar()
                    .displayItems((parameters, output) -> acceptItems(output, ServantSpawnEggItem.class::isInstance))
                    .build());

    private static int focusOrder(Item item) {
        if (item instanceof MagicFocus focus && focus.getSpell() != null
                && focus.getSpell().getSpellType() != null) {
            return focus.getSpell().getSpellType().ordinal();
        }
        return Integer.MAX_VALUE;
    }

    private static void acceptItems(CreativeModeTab.Output output, Predicate<Item> predicate) {
        ModItems.ITEMS.getEntries().forEach(entry -> {
            if (entry.isPresent() && predicate.test(entry.get())) {
                output.accept(entry.get());
            }
        });
        ModIntegrationRegistry.INTEGRATION_ITEMS.getEntries().forEach(entry -> {
            if (entry.isPresent() && predicate.test(entry.get())) {
                output.accept(entry.get());
            }
        });
    }
}
