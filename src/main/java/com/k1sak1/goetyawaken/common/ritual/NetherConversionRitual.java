package com.k1sak1.goetyawaken.common.ritual;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import com.Polarice3.Goety.common.ritual.Ritual;
import com.Polarice3.Goety.utils.ColorUtil;
import com.k1sak1.goetyawaken.common.particle.AltarGatherParticleOption;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

public class NetherConversionRitual extends Ritual {
    private final int radius;

    public NetherConversionRitual(RitualRecipe recipe, int radius) {
        super(recipe);
        this.radius = radius;
    }

    public static NetherConversionRitual create8(RitualRecipe recipe) {
        return new NetherConversionRitual(recipe, 8);
    }

    public static NetherConversionRitual create36(RitualRecipe recipe) {
        return new NetherConversionRitual(recipe, 36);
    }

    public static NetherConversionRitual create64(RitualRecipe recipe) {
        return new NetherConversionRitual(recipe, 64);
    }

    @Override
    public void update(Level world, BlockPos darkAltarPos, DarkAltarBlockEntity tileEntity, Player castingPlayer,
            ItemStack activationItem, List remainingAdditionalIngredients, int time, int totalTime) {
        super.update(world, darkAltarPos, tileEntity, castingPlayer, activationItem, remainingAdditionalIngredients,
                time, totalTime);
        if (!(world instanceof ServerLevel serverLevel) || world.getGameTime() % 2L != 0L) {
            return;
        }
        double targetX = darkAltarPos.getX() + 0.5D;
        double targetY = darkAltarPos.getY() + 1.0D;
        double targetZ = darkAltarPos.getZ() + 0.5D;
        for (int i = 0; i < 2; i++) {
            double angle = serverLevel.random.nextDouble() * Math.PI * 2.0D;
            double distance = 3.0D + serverLevel.random.nextDouble() * 3.0D;
            double x = targetX + Math.cos(angle) * distance;
            double y = darkAltarPos.getY() + 0.2D + serverLevel.random.nextDouble() * 2.5D;
            double z = targetZ + Math.sin(angle) * distance;
            int life = 50 + serverLevel.random.nextInt(30);
            ColorUtil color = new ColorUtil(
                    serverLevel.random.nextInt(3) == 0 ? ChatFormatting.DARK_RED : ChatFormatting.BLACK);
            serverLevel.sendParticles(new AltarGatherParticleOption(color, 8 + serverLevel.random.nextInt(8),
                    0.3F + serverLevel.random.nextFloat() * 0.6F, life, targetX, targetY, targetZ),
                    x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public boolean isValid(Level world, BlockPos darkAltarPos, DarkAltarBlockEntity tileEntity,
            Player castingPlayer, ItemStack activationItem, List remainingAdditionalIngredients) {
        if (world.dimension() == Level.NETHER) {
            return false;
        }
        return super.isValid(world, darkAltarPos, tileEntity, castingPlayer, activationItem,
                remainingAdditionalIngredients);
    }

    @Override
    public void finish(Level world, BlockPos darkAltarPos, DarkAltarBlockEntity tileEntity,
            Player castingPlayer, ItemStack activationItem) {
        super.finish(world, darkAltarPos, tileEntity, castingPlayer, activationItem);
        activationItem.shrink(1);
        if (world instanceof ServerLevel serverLevel) {
            NetherConversionTask.start(serverLevel, darkAltarPos, this.radius);
        }
    }
}
