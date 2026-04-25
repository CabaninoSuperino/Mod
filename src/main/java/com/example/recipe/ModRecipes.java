package com.example.recipe;

import com.example.JitsuFight;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

public class ModRecipes {

    public static final RecipeSerializer<SenbonPoisonRecipe> SENBON_POISON_SERIALIZER =
            Registry.register(
                    BuiltInRegistries.RECIPE_SERIALIZER,
                    new ResourceLocation(JitsuFight.MOD_ID, "senbon_poison"),
                    new SimpleCraftingRecipeSerializer<>(SenbonPoisonRecipe::new)
            );

    public static final RecipeSerializer<SenbonSlownessRecipe> SENBON_SLOWNESS_SERIALIZER =
            Registry.register(
                    BuiltInRegistries.RECIPE_SERIALIZER,
                    new ResourceLocation(JitsuFight.MOD_ID, "senbon_slowness"),
                    new SimpleCraftingRecipeSerializer<>(SenbonSlownessRecipe::new)
            );

    public static final RecipeSerializer<SenbonWeaknessRecipe> SENBON_WEAKNESS_SERIALIZER =
            Registry.register(
                    BuiltInRegistries.RECIPE_SERIALIZER,
                    new ResourceLocation(JitsuFight.MOD_ID, "senbon_weakness"),
                    new SimpleCraftingRecipeSerializer<>(SenbonWeaknessRecipe::new)
            );

    public static void register() {}
}