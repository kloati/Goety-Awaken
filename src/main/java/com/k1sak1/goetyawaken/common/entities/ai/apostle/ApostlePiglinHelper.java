package com.k1sak1.goetyawaken.common.entities.ai.apostle;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.common.entities.neutral.ZPiglinBruteServant;
import com.Polarice3.Goety.common.entities.neutral.ZPiglinServant;
import com.Polarice3.Goety.common.entities.util.SummonCircle;
import com.k1sak1.goetyawaken.Config;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

public final class ApostlePiglinHelper {

    public static final String MONOLITH_TAG = "GoetyAwakenMonolithPiglin";

    private ApostlePiglinHelper() {
    }

    public static Owned prepareSummon(Owned summon, IApostle apostle) {
        if (!Config.apostleSummonArmoredZombiePiglin) {
            return summon;
        }
        Owned result = summon;
        if (summon.level().dimension() == Level.NETHER && !(summon instanceof ZPiglinBruteServant)
                && summon.level().random.nextFloat() < bruteChance(apostle.difficultyLevel())) {
            ZPiglinBruteServant brute = new ZPiglinBruteServant(ModEntityType.ZPIGLIN_BRUTE_SERVANT.get(),
                    summon.level());
            brute.moveTo(summon.getX(), summon.getY(), summon.getZ(), summon.getYRot(), summon.getXRot());
            brute.setTrueOwner(summon.getTrueOwner());
            brute.setLifespan(summon.getLifespan());
            brute.setHasLifespan(summon.hasLifespan());
            result = brute;
        }
        result.getPersistentData().putBoolean(MONOLITH_TAG, true);
        return result;
    }

    public static void prepareCircle(SummonCircle circle, IApostle apostle) {
        if (circle.entity instanceof Owned owned) {
            Owned result = prepareSummon(owned, apostle);
            if (result != owned) {
                circle.entity = result;
            }
        }
    }

    public static void applyEquipment(ZPiglinServant piglin) {
        CompoundTag data = piglin.getPersistentData();
        if (!data.getBoolean(MONOLITH_TAG)) {
            return;
        }
        data.remove(MONOLITH_TAG);
        if (!Config.apostleSummonArmoredZombiePiglin) {
            return;
        }
        if (!(piglin.getTrueOwner() instanceof IApostle apostle)) {
            return;
        }
        int difficulty = apostle.difficultyLevel();
        RandomSource random = piglin.getRandom();
        if (!(piglin instanceof ZPiglinBruteServant)) {
            if (difficulty >= 2 && random.nextFloat() < goldenChance(difficulty)) {
                equipGolden(piglin);
            }
            return;
        }
        if (piglin.level().dimension() != Level.NETHER) {
            return;
        }
        if (random.nextFloat() >= netheriteChance(difficulty)) {
            return;
        }
        boolean enchanted = random.nextFloat() < Math.min(0.85F, 0.20F + 0.08F * difficulty);
        int enchantLevel = 10 + 3 * difficulty + random.nextInt(5);
        EquipmentSlot[] armorSlots = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET };
        for (EquipmentSlot slot : armorSlots) {
            ItemStack armor = netheriteArmor(slot);
            if (enchanted) {
                EnchantmentHelper.enchantItem(random, armor, enchantLevel, false);
            }
            armor.enchant(Enchantments.BINDING_CURSE, 1);
            armor.enchant(Enchantments.VANISHING_CURSE, 1);
            piglin.setItemSlot(slot, armor);
            piglin.setDropChance(slot, 0.0F);
        }
        ItemStack weapon = new ItemStack(Items.NETHERITE_AXE);
        if (enchanted) {
            EnchantmentHelper.enchantItem(random, weapon, enchantLevel, false);
        }
        weapon.enchant(Enchantments.BINDING_CURSE, 1);
        weapon.enchant(Enchantments.VANISHING_CURSE, 1);
        piglin.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        piglin.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    private static float bruteChance(int difficulty) {
        return Math.min(0.45F, 0.05F + 0.05F * difficulty);
    }

    private static float netheriteChance(int difficulty) {
        return Math.min(0.40F, 0.05F + 0.05F * difficulty);
    }

    private static float goldenChance(int difficulty) {
        return Math.min(0.50F, 0.10F + 0.05F * difficulty);
    }

    private static void equipGolden(ZPiglinServant piglin) {
        EquipmentSlot[] armorSlots = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET };
        for (EquipmentSlot slot : armorSlots) {
            piglin.setItemSlot(slot, goldenArmor(slot));
            piglin.setDropChance(slot, 0.0F);
        }
        piglin.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, -1, 1, false, false));
    }

    private static ItemStack goldenArmor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> new ItemStack(Items.GOLDEN_HELMET);
            case CHEST -> new ItemStack(Items.GOLDEN_CHESTPLATE);
            case LEGS -> new ItemStack(Items.GOLDEN_LEGGINGS);
            case FEET -> new ItemStack(Items.GOLDEN_BOOTS);
            default -> ItemStack.EMPTY;
        };
    }

    private static ItemStack netheriteArmor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> new ItemStack(Items.NETHERITE_HELMET);
            case CHEST -> new ItemStack(Items.NETHERITE_CHESTPLATE);
            case LEGS -> new ItemStack(Items.NETHERITE_LEGGINGS);
            case FEET -> new ItemStack(Items.NETHERITE_BOOTS);
            default -> ItemStack.EMPTY;
        };
    }
}
