package com.k1sak1.goetyawaken.common.items.armor;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.ally.illager.CrusherServant;
import com.Polarice3.Goety.common.entities.ally.illager.MountaineerServant;
import com.Polarice3.Goety.common.entities.ally.illager.PillagerServant;
import com.Polarice3.Goety.common.entities.ally.illager.VindicatorServant;
import com.Polarice3.Goety.common.entities.hostile.illagers.Crusher;
import com.Polarice3.Goety.common.entities.neutral.AbstractSkeletonPillager;
import com.Polarice3.Goety.common.entities.neutral.AbstractZombieVindicator;
import com.Polarice3.Goety.common.items.ModItems;
import com.k1sak1.goetyawaken.api.IArmorEnhanceable;
import com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieMountaineerServant;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.Mountaineer;
import com.k1sak1.goetyawaken.utils.ArmorEnhancementHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class IllagerArmorSetItem extends Item {

    private final Type type;

    public IllagerArmorSetItem(Type type) {
        super(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON));
        this.type = type;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
            InteractionHand hand) {
        if (player.level().isClientSide) {
            return this.canApply(player, target) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        if (!this.canApply(player, target) || !(target instanceof IArmorEnhanceable enhanced)) {
            return InteractionResult.PASS;
        }
        enhanced.setArmorEnhancement(true);
        if (this.type.replaceWeapon && target instanceof Mob mob) {
            ArmorEnhancementHelper.replaceWeapon(mob, this.type);
        }
        target.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
        if (target.level() instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 7; ++i) {
                double d0 = target.getRandom().nextGaussian() * 0.02D;
                double d1 = target.getRandom().nextGaussian() * 0.02D;
                double d2 = target.getRandom().nextGaussian() * 0.02D;
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getRandomX(1.0D),
                        target.getRandomY() + 0.5D, target.getRandomZ(1.0D), 0, d0, d1, d2, 0.5F);
            }
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    private boolean canApply(Player player, LivingEntity target) {
        if (!this.type.isTarget(target)) {
            return false;
        }
        if (target instanceof IArmorEnhanceable enhanced && enhanced.hasArmorEnhancement()) {
            return false;
        }
        if (player.getAbilities().instabuild) {
            return true;
        }
        return target instanceof IOwned owned && owned.getTrueOwner() == player;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
            TooltipFlag flag) {
        tooltip.add(Component.translatable(this.getDescriptionId() + ".tooltip"));
        tooltip.add(Component.translatable(this.getDescriptionId() + ".tooltip2"));
        if (this.type.replaceWeapon) {
            tooltip.add(Component.translatable(this.getDescriptionId() + ".tooltip3"));
        }
    }

    public Type getType() {
        return this.type;
    }

    public enum Type {
        PILLAGER(entity -> entity instanceof Pillager || entity instanceof PillagerServant
                || entity instanceof AbstractSkeletonPillager,
                () -> com.k1sak1.goetyawaken.common.items.ModItems.THE_SLICER
                        .get(),
                true),
        VINDICATOR(entity -> entity instanceof Vindicator || entity instanceof VindicatorServant
                || entity instanceof AbstractZombieVindicator,
                () -> com.k1sak1.goetyawaken.common.items.ModItems.DOUBLE_AXE
                        .get(),
                true),
        CRUSHER(entity -> entity instanceof Crusher || entity instanceof CrusherServant, () -> Items.IRON_BLOCK,
                false),
        MOUNTAINEER(entity -> entity instanceof Mountaineer || entity instanceof MountaineerServant
                || entity instanceof ZombieMountaineerServant, () -> ModItems.REINFORCED_ICE_AXE.get(),
                true);

        private final Predicate<LivingEntity> targetPredicate;
        private final Supplier<Item> weaponSupplier;
        private final boolean replaceWeapon;

        Type(Predicate<LivingEntity> targetPredicate, Supplier<Item> weaponSupplier, boolean replaceWeapon) {
            this.targetPredicate = targetPredicate;
            this.weaponSupplier = weaponSupplier;
            this.replaceWeapon = replaceWeapon;
        }

        public boolean isTarget(LivingEntity entity) {
            return this.targetPredicate.test(entity);
        }

        public boolean replaceWeapon() {
            return this.replaceWeapon;
        }

        public ItemStack weapon() {
            return new ItemStack(this.weaponSupplier.get());
        }

        public boolean isDefaultWeapon(ItemStack stack) {
            return switch (this) {
                case PILLAGER -> stack.is(Items.CROSSBOW);
                case VINDICATOR -> stack.is(Items.IRON_AXE);
                case MOUNTAINEER -> stack.is(ModItems.IRON_ICE_AXE.get());
                case CRUSHER -> false;
            };
        }
    }
}
