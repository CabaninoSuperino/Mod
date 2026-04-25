package com.example.recipe;

import com.example.items.ModItems;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class SenbonWeaknessRecipe extends CustomRecipe {

    public SenbonWeaknessRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, net.minecraft.world.level.Level level) {
        boolean hasWeakness = false;
        boolean hasSenbon = false;

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) continue;

            if (stack.is(Items.POTION) && PotionUtils.getPotion(stack) == Potions.WEAKNESS) {
                hasWeakness = true;
            } else if (stack.is(ModItems.SENBON)) {
                hasSenbon = true;
            } else {
                return false;
            }
        }

        return hasWeakness && hasSenbon;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.is(ModItems.SENBON)) {
                return new ItemStack(ModItems.SENBON_WEAKNESS, stack.getCount());
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.is(Items.POTION)) {
                remaining.set(i, new ItemStack(Items.GLASS_BOTTLE));
            } else if (stack.is(ModItems.SENBON)) {
                // Возвращаем стак минус то что использовали
                remaining.set(i, ItemStack.EMPTY);
                // Убираем все сенбоны вручную
                stack.setCount(0);
            }
        }
        return remaining;
    }



    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.SENBON_WEAKNESS_SERIALIZER;
    }
}