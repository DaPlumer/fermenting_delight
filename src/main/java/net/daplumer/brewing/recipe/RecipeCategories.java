package net.daplumer.brewing.recipe;

import net.daplumer.brewing.Brewing;
import net.minecraft.recipe.book.RecipeBookCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class RecipeCategories {
    public static final RecipeBookCategory COCKTAILS = register("cocktails");
    public static final RecipeBookCategory FERMENTING = register("fermenting");
    public static final RecipeBookCategory CIDER_PRESSING = register("cider_pressing");

    private static RecipeBookCategory register(String id) {
        return Registry.register(Registries.RECIPE_BOOK_CATEGORY, Identifier.of(Brewing.MOD_ID, id), new RecipeBookCategory());
    }
    public static void initialize(){}
}
