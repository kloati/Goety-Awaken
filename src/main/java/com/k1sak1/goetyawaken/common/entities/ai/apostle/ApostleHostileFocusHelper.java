package com.k1sak1.goetyawaken.common.entities.ai.apostle;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.magic.focus.ApostleFocusCaster;
import com.k1sak1.goetyawaken.common.magic.focus.FocusBagHandler;
import com.k1sak1.goetyawaken.common.magic.focus.FocusBagHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ApostleHostileFocusHelper {

    private static final String BAG_TAG = "GoetyAwakenFocusBag";
    private static final String INITIALIZED_TAG = "GoetyAwakenFocusBagInitialized";
    private static List<? extends String> cachedList;
    private static final Map<Integer, Set<Item>> cachedByTitle = new HashMap<>();

    private ApostleHostileFocusHelper() {
    }

    public static void initialize(Apostle apostle) {
        if (!Config.apostleHostileFocusCasting) {
            return;
        }
        CompoundTag data = apostle.getPersistentData();
        if (data.getBoolean(INITIALIZED_TAG)) {
            return;
        }
        data.putBoolean(INITIALIZED_TAG, true);
        ApostleFocusCaster caster = (ApostleFocusCaster) apostle;
        List<Item> eligible = new ArrayList<>();
        for (Item item : eligibleItems(apostle.getTitleNumber())) {
            if (caster.isFocusAllowed(new ItemStack(item))) {
                eligible.add(item);
            }
        }
        if (eligible.isEmpty()) {
            return;
        }
        shuffle(eligible, apostle.getRandom());
        float effective = apostle.level()
                .getCurrentDifficultyAt(apostle.blockPosition())
                .getEffectiveDifficulty();
        int count = Mth.clamp(1 + Mth.floor(effective), 1, 5);
        count = Math.min(count, eligible.size());
        int enchantLevel = 10 + Mth.floor(effective * 3.0F);
        FocusBagHandler bag = ((FocusBagHolder) apostle).getFocusBag();
        for (int i = 0; i < count; i++) {
            ItemStack stack = new ItemStack(eligible.get(i));
            if (stack.getItem() instanceof IFocus focus && focus.getSpell() != null) {
                EnchantmentHelper.enchantItem(apostle.getRandom(), stack, enchantLevel, false);
                bag.setStackInSlot(i, stack);
            }
        }
    }

    public static void save(Apostle apostle, CompoundTag tag) {
        if (Config.apostleHostileFocusCasting) {
            tag.put(BAG_TAG, ((FocusBagHolder) apostle).getFocusBag().serializeNBT());
        }
        if (apostle.getPersistentData().getBoolean(INITIALIZED_TAG)) {
            tag.putBoolean(INITIALIZED_TAG, true);
        }
    }

    public static void load(Apostle apostle, CompoundTag tag) {
        if (tag.contains(BAG_TAG)) {
            ((FocusBagHolder) apostle).getFocusBag().deserializeNBT(tag.getCompound(BAG_TAG));
        }
        if (tag.contains(INITIALIZED_TAG)) {
            apostle.getPersistentData().putBoolean(INITIALIZED_TAG, tag.getBoolean(INITIALIZED_TAG));
        }
    }

    private static Set<Item> eligibleItems(int title) {
        if (cachedList != Config.apostleHostileFocusList) {
            cachedList = Config.apostleHostileFocusList;
            cachedByTitle.clear();
        }
        Set<Item> cached = cachedByTitle.get(title);
        if (cached != null) {
            return cached;
        }
        Set<Item> result = new HashSet<>();
        for (String entry : Config.apostleHostileFocusList) {
            if (entry == null) {
                continue;
            }
            int split = entry.indexOf('|');
            String focusName = split < 0 ? entry : entry.substring(0, split);
            String titles = split < 0 ? "" : entry.substring(split + 1);
            if (!titles.isBlank() && !containsTitle(titles, title)) {
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(focusName.trim());
            if (id == null) {
                continue;
            }
            Item item = ForgeRegistries.ITEMS.getValue(id);
            if (item instanceof IFocus focus && focus.getSpell() != null) {
                result.add(item);
            }
        }
        cachedByTitle.put(title, result);
        return result;
    }

    private static boolean containsTitle(String titles, int title) {
        for (String part : titles.split(",")) {
            try {
                if (Integer.parseInt(part.trim()) == title) {
                    return true;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return false;
    }

    private static void shuffle(List<Item> items, RandomSource random) {
        for (int i = items.size() - 1; i > 0; --i) {
            int j = random.nextInt(i + 1);
            Item temp = items.get(i);
            items.set(i, items.get(j));
            items.set(j, temp);
        }
    }
}
