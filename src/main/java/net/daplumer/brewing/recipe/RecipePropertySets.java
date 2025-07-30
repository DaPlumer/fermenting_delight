package net.daplumer.brewing.recipe;

import net.daplumer.brewing.Brewing;
import net.minecraft.recipe.RecipePropertySet;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;

import static net.minecraft.recipe.RecipePropertySet.REGISTRY;

public class RecipePropertySets {

    private static RegistryKey<RecipePropertySet> register(String id) {
        return RegistryKey.of(REGISTRY, Identifier.of(Brewing.MOD_ID,id));
    }
    public static void initialize(){}
}