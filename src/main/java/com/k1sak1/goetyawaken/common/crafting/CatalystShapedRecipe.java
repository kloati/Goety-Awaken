package com.k1sak1.goetyawaken.common.crafting;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

public class CatalystShapedRecipe extends ShapedRecipe {

    private final Ingredient catalyst;

    public CatalystShapedRecipe(ResourceLocation id, String group, CraftingBookCategory category, int width,
            int height, NonNullList<Ingredient> ingredients, ItemStack result, boolean showNotification,
            Ingredient catalyst) {
        super(id, group, category, width, height, ingredients, result, showNotification);
        this.catalyst = catalyst;
    }

    public Ingredient getCatalyst() {
        return this.catalyst;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> remaining = super.getRemainingItems(container);
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (!this.catalyst.test(container.getItem(i))) {
                continue;
            }
            remaining.set(i, container.getItem(i).copyWithCount(1));
            break;
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.CATALYST_SHAPED_RECIPE.get();
    }

    public static class Serializer implements RecipeSerializer<CatalystShapedRecipe> {

        @Override
        public CatalystShapedRecipe fromJson(ResourceLocation id, JsonObject json) {
            if (!json.has("catalyst")) {
                throw new JsonParseException("Catalyst shaped recipe " + id + " is missing catalyst");
            }
            Ingredient catalyst = Ingredient.fromJson(json.get("catalyst"));
            return fromBase(id, RecipeSerializer.SHAPED_RECIPE.fromJson(id, json), catalyst);
        }

        @Override
        public CatalystShapedRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            Ingredient catalyst = Ingredient.fromNetwork(buffer);
            return fromBase(id, RecipeSerializer.SHAPED_RECIPE.fromNetwork(id, buffer), catalyst);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, CatalystShapedRecipe recipe) {
            recipe.getCatalyst().toNetwork(buffer);
            RecipeSerializer.SHAPED_RECIPE.toNetwork(buffer, recipe);
        }

        private static CatalystShapedRecipe fromBase(ResourceLocation id, ShapedRecipe base, Ingredient catalyst) {
            return new CatalystShapedRecipe(id, base.getGroup(), base.category(), base.getWidth(), base.getHeight(),
                    base.getIngredients(), base.getResultItem(null), base.showNotification(), catalyst);
        }
    }
}
