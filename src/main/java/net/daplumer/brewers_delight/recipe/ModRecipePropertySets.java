package net.daplumer.brewers_delight.recipe;

import net.minecraft.recipe.RecipePropertySet;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public class ModRecipePropertySets {
	public static final RegistryKey<RecipePropertySet> KEG_INGREDIENTS = register("keg_ingredients");
	public static final RegistryKey<RecipePropertySet> DISTILLING = register("distilling");
	public static final RegistryKey<RecipePropertySet> DISTILLING_CONTAINER = register("distilling_container");
	private static RegistryKey<RecipePropertySet> register(String id) {
		return RegistryKey.of(RecipePropertySet.REGISTRY, Identifier.ofVanilla(id));
	}
}
