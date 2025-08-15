package net.daplumer.brewers_delight.recipe;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.recipe.custom.CocktailRecipe;
import net.daplumer.brewers_delight.recipe.custom.DistillerRecipe;
import net.daplumer.brewers_delight.recipe.custom.FermentationRecipe;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModRecipeTypes {
    public static final RecipeType<CocktailRecipe> COCKTAIL_STIRRING = register("cocktails");
    public static final RecipeType<FermentationRecipe> FERMENTING = register("fermenting");
    public static final RecipeType<DistillerRecipe> DISTILLING = register("distilling");

    static <T extends Recipe<?>> RecipeType<T> register(String id) {
        return Registry.register(Registries.RECIPE_TYPE, Identifier.of(BrewersDelight.MOD_ID, id), new RecipeType<T>() {public String toString() {return id;}});
    }
    public static void initialize(){}
}
