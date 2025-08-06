package net.daplumer.brewing.recipe;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.recipe.custom.CiderRecipe;
import net.daplumer.brewing.recipe.custom.CocktailRecipe;
import net.daplumer.brewing.recipe.custom.FermentationRecipe;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class CustomRecipeTypes {
    public static final RecipeType<CocktailRecipe> COCKTAIL_STIRRING = register("cocktails");
    public static final RecipeType<FermentationRecipe> FERMENTING = register("fermenting");
    public static final RecipeType<CiderRecipe> CIDER_PRESSING = register("cider_pressing");

    static <T extends Recipe<?>> RecipeType<T> register(String id) {
        return Registry.register(Registries.RECIPE_TYPE, Identifier.of(Brewing.MOD_ID, id), new RecipeType<T>() {
            public String toString() {
                return id;
            }
        });
    }
    public static void initialize(){}
}
